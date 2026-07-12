package com.hms.projectSpringBoot.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * CORS policy — strict explicit origins in production; optional localhost patterns only for local dev.
 */
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {

    /**
     * Comma-separated exact origins, e.g. {@code https://clinique.example.ma,http://localhost:4200}.
     * Never use {@code *}.
     */
    private String allowedOrigins = "http://localhost:4200";

    /**
     * When true, also allows {@code http://localhost:*}, {@code http://127.0.0.1:*}, {@code http://[::1]:*}.
     * Must be {@code false} in production.
     */
    private boolean allowLocalhostPatterns = true;

    public String getAllowedOrigins() {
        return allowedOrigins;
    }

    public void setAllowedOrigins(String allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    public boolean isAllowLocalhostPatterns() {
        return allowLocalhostPatterns;
    }

    public void setAllowLocalhostPatterns(boolean allowLocalhostPatterns) {
        this.allowLocalhostPatterns = allowLocalhostPatterns;
    }
}
