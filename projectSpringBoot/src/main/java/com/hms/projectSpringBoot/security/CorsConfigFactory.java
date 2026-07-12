package com.hms.projectSpringBoot.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Builds a strict {@link CorsConfigurationSource} from {@link CorsProperties}.
 * Rejects wildcard {@code *} origins; localhost patterns only when explicitly enabled.
 */
public final class CorsConfigFactory {

    private static final Logger log = LoggerFactory.getLogger(CorsConfigFactory.class);

    private CorsConfigFactory() {
    }

    public static CorsConfigurationSource build(CorsProperties props) {
        List<String> origins = parseOrigins(props.getAllowedOrigins());
        if (origins.isEmpty()) {
            throw new IllegalStateException(
                    "cors.allowed-origins must list at least one exact origin (never *)");
        }
        for (String o : origins) {
            if ("*".equals(o) || o.contains("*")) {
                throw new IllegalStateException(
                        "cors.allowed-origins must not contain wildcards: " + o);
            }
            if (!o.startsWith("http://") && !o.startsWith("https://")) {
                throw new IllegalStateException(
                        "cors.allowed-origins entry must be absolute http(s) URL: " + o);
            }
        }

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origins);

        if (props.isAllowLocalhostPatterns()) {
            List<String> patterns = List.of(
                    "http://localhost:*",
                    "http://127.0.0.1:*",
                    "http://[::1]:*"
            );
            config.setAllowedOriginPatterns(patterns);
            log.warn("CORS localhost patterns ENABLED (dev only). Set cors.allow-localhost-patterns=false in production.");
        } else {
            // Explicit empty — no broad patterns
            config.setAllowedOriginPatterns(List.of());
            log.info("CORS strict mode: exact origins only → {}", origins);
        }

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With",
                "X-XSRF-TOKEN"
        ));
        config.setExposedHeaders(List.of("Authorization", "X-RateLimit-Backend"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    static List<String> parseOrigins(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String part : raw.split(",")) {
            String o = part.trim();
            if (o.isEmpty()) {
                continue;
            }
            // Normalize trailing slash for consistency
            if (o.endsWith("/") && o.length() > 8) {
                o = o.substring(0, o.length() - 1);
            }
            out.add(o);
        }
        return out;
    }

    /** True if origin looks like local developer host (informational). */
    static boolean isLocalOrigin(String origin) {
        if (origin == null) {
            return false;
        }
        String lower = origin.toLowerCase(Locale.ROOT);
        return lower.contains("localhost") || lower.contains("127.0.0.1") || lower.contains("[::1]");
    }

    public static List<String> defaultLocalOrigins() {
        return Arrays.asList(
                "http://localhost:4200",
                "http://localhost:80",
                "http://localhost",
                "http://127.0.0.1:4200",
                "http://127.0.0.1"
        );
    }
}
