package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Stateless JWT security with role-based access control.
 * Authorities use Spring convention ROLE_* (see User#getAuthorities).
 * CORS: exact origins from config; localhost patterns only when cors.allow-localhost-patterns=true.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserService userService;
    private final JwtFilter jwtFilter;
    private final LoginRateLimitFilter loginRateLimitFilter;
    private final PasswordEncoder passwordEncoder;
    private final CorsProperties corsProperties;

    private static final String ADMIN = "ADMIN";
    private static final String DOCTOR = "DOCTOR";
    private static final String NURSE = "NURSE";
    private static final String RECEPTIONIST = "RECEPTIONIST";
    private static final String PHARMACIST = "PHARMACIST";
    private static final String LAB = "LAB";
    private static final String PATIENT = "PATIENT";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex -> ex
                        // Anonymous → 401 (not 403) when JWT missing/invalid
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write(
                                    "{\"successful\":false,\"message\":\"Unauthorized. Please login.\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write(
                                    "{\"successful\":false,\"message\":\"Access denied for this resource.\"}");
                        })
                )
                .authorizeHttpRequests(request -> request
                        // Preflight must always pass
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ---- Public ----
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout-all").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/health", "/api/health/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Observability — scrape on internal network only (not exposed via public Nginx)
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/actuator/info").permitAll()
                        .requestMatchers("/actuator/prometheus").permitAll()
                        .requestMatchers("/actuator/**").hasRole(ADMIN)
                        // Public self-registration only — role forced to PATIENT in UserService
                        .requestMatchers(HttpMethod.POST, "/api/user/saveUser").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/departments", "/api/departments/", "/api/departments/**", "/api/user/findUsersByRole").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/appointments/save").permitAll()
                        .requestMatchers("/images/**", "/imagesDir/**").permitAll()

                        // ---- Dashboard KPIs: any authenticated role ----
                        .requestMatchers("/api/dashboard/**")
                            .hasAnyRole(ADMIN, DOCTOR, NURSE, RECEPTIONIST, PHARMACIST, LAB, PATIENT)

                        // ---- Users ----
                        .requestMatchers(HttpMethod.GET, "/api/user/findAllUsers")
                            .hasAnyRole(ADMIN, RECEPTIONIST, DOCTOR, PHARMACIST, LAB)
                        // Staff/any-role creation: ADMIN only (not public)
                        .requestMatchers(HttpMethod.POST, "/api/user/createByAdmin").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/user/**").hasRole(ADMIN)
                        .requestMatchers("/api/user/**").authenticated()

                        // ---- Audit ----
                        .requestMatchers("/api/audit/**").hasRole(ADMIN)

                        // ---- Departments write ----
                        .requestMatchers(HttpMethod.POST, "/api/departments", "/api/departments/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/departments/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/departments/**").hasRole(ADMIN)

                        // ---- Appointments ----
                        .requestMatchers("/api/appointments/**")
                            .hasAnyRole(ADMIN, RECEPTIONIST, DOCTOR, NURSE, PATIENT)

                        // ---- Bills ----
                        .requestMatchers("/api/bills/**")
                            .hasAnyRole(ADMIN, PHARMACIST, DOCTOR, PATIENT, RECEPTIONIST)

                        // ---- Fiscal module (Maroc) ----
                        .requestMatchers(HttpMethod.GET, "/api/fiscal/profile", "/api/fiscal/checklist")
                            .hasAnyRole(ADMIN, PHARMACIST, RECEPTIONIST, DOCTOR)
                        .requestMatchers(HttpMethod.PUT, "/api/fiscal/profile").hasRole(ADMIN)
                        .requestMatchers("/api/fiscal/**")
                            .hasAnyRole(ADMIN, PHARMACIST, RECEPTIONIST)

                        // ---- Medicines ----
                        .requestMatchers(HttpMethod.GET, "/api/medicines", "/api/medicines/", "/api/medicines/**")
                            .hasAnyRole(ADMIN, PHARMACIST, DOCTOR)
                        .requestMatchers("/api/medicines/**")
                            .hasAnyRole(ADMIN, PHARMACIST)

                        // ---- Manufacturers ----
                        .requestMatchers(HttpMethod.GET, "/api/manufacturers", "/api/manufacturers/", "/api/manufacturers/**")
                            .hasAnyRole(ADMIN, PHARMACIST)
                        .requestMatchers("/api/manufacturers/**").hasRole(ADMIN)

                        // ---- Prescriptions ----
                        .requestMatchers("/api/prescriptions/**")
                            .hasAnyRole(ADMIN, DOCTOR, PATIENT, PHARMACIST, NURSE)

                        // ---- Lab ----
                        .requestMatchers("/api/reports/**")
                            .hasAnyRole(ADMIN, LAB, DOCTOR, PATIENT)
                        .requestMatchers("/api/tests/**")
                            .hasAnyRole(ADMIN, LAB, DOCTOR)
                        .requestMatchers("/api/diagnostics/**")
                            .hasAnyRole(ADMIN, DOCTOR, LAB, PATIENT)

                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider(passwordEncoder))
                .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        return CorsConfigFactory.build(corsProperties);
    }

    @Bean
    public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setPasswordEncoder(passwordEncoder);
        authProvider.setUserDetailsService(userService);
        authProvider.setHideUserNotFoundExceptions(true);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
