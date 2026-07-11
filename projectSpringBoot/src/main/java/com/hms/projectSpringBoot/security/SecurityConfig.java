package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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

import static org.springframework.security.config.Customizer.withDefaults;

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
                .cors(withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(request -> request
                        // ---- Public (no auth) ----
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/health", "/api/health/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/user/saveUser").permitAll() // registration
                        .requestMatchers(HttpMethod.GET, "/api/departments", "/api/departments/", "/api/departments/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/appointments/save").permitAll() // public booking
                        .requestMatchers("/images/**", "/imagesDir/**").permitAll()

                        // ---- Users / admin ----
                        .requestMatchers(HttpMethod.GET, "/api/user/findAllUsers", "/api/user/findUsersByRole")
                            .hasAnyRole(ADMIN, RECEPTIONIST, DOCTOR, PHARMACIST, LAB)
                        .requestMatchers(HttpMethod.DELETE, "/api/user/**").hasRole(ADMIN)
                        .requestMatchers("/api/user/**").authenticated()

                        // ---- Dashboard KPIs (any authenticated role) ----
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/**").authenticated()

                        // ---- Audit (admin only) ----
                        .requestMatchers("/api/audit/**").hasRole(ADMIN)

                        // ---- Departments write ----
                        .requestMatchers(HttpMethod.POST, "/api/departments", "/api/departments/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/departments/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/departments/**").hasRole(ADMIN)

                        // ---- Appointments ----
                        .requestMatchers("/api/appointments/**")
                            .hasAnyRole(ADMIN, RECEPTIONIST, DOCTOR, NURSE, PATIENT)

                        // ---- Bills / pharmacy billing ----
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

                        // ---- Lab reports & tests ----
                        .requestMatchers("/api/reports/**")
                            .hasAnyRole(ADMIN, LAB, DOCTOR, PATIENT)
                        .requestMatchers("/api/tests/**")
                            .hasAnyRole(ADMIN, LAB, DOCTOR)
                        .requestMatchers("/api/diagnostics/**")
                            .hasAnyRole(ADMIN, DOCTOR, LAB, PATIENT)

                        // ---- Everything else under /api requires authentication ----
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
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
