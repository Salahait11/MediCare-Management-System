package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Stateless JWT security with role-based access control.
 * Authorities use Spring convention ROLE_* (see User#getAuthorities).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserService userService;
    private final JwtFilter jwtFilter;
    private final LoginRateLimitFilter loginRateLimitFilter;

    @Value("${cors.allowed-origins:http://localhost:4200,http://localhost:80,http://localhost,http://127.0.0.1:4200,http://127.0.0.1}")
    private String allowedOrigins;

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
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/health", "/api/health/**").permitAll()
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
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        // Explicit origins only — never "*" with allowCredentials(true)
        // (controllers used to declare @CrossOrigin(origins="*") which crashed JWT responses)
        config.setAllowedOrigins(origins);
        // Patterns cover docker / LAN hostnames without using "*"
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*",
                "http://[::1]:*"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setPasswordEncoder(passwordEncoder());
        authProvider.setUserDetailsService(userService);
        authProvider.setHideUserNotFoundExceptions(false);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
