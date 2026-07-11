package com.hms.projectSpringBoot.security.service;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS is configured only in {@code SecurityConfig#corsConfigurationSource}.
 * Do NOT add a second CORS mapping here (conflicts with credentials + JWT).
 */
@Configuration
public class CrosConfig implements WebMvcConfigurer {
    // intentionally empty — see SecurityConfig
}
