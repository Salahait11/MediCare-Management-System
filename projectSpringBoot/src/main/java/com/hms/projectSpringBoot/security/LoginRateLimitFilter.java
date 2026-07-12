package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.ratelimit.LoginRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Login rate limiter (anti brute-force) on POST /api/auth/login.
 * Backend: memory (dev) or Redis (multi-node) via {@link LoginRateLimiter}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginRateLimiter rateLimiter;
    private final boolean trustForwardedHeaders;

    public LoginRateLimitFilter(
            LoginRateLimiter rateLimiter,
            @Value("${security.rate-limit.trust-forwarded-headers:false}") boolean trustForwardedHeaders) {
        this.rateLimiter = rateLimiter;
        this.trustForwardedHeaders = trustForwardedHeaders;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !(request.getRequestURI() != null
                && request.getRequestURI().endsWith("/api/auth/login")
                && "POST".equalsIgnoreCase(request.getMethod()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clientIp = resolveClientIp(request);

        if (!rateLimiter.allowAttempt(clientIp)) {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setHeader("Retry-After", "60");
            response.setHeader("X-RateLimit-Backend", rateLimiter.backendName());
            response.getWriter().write(
                    "{\"successful\":false,\"message\":\"Too many login attempts. Please try again later.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Client IP for rate-limit key.
     * X-Forwarded-For is only trusted when {@code security.rate-limit.trust-forwarded-headers=true}
     * (set behind Nginx; prevents spoofing when clients can hit the backend directly).
     */
    String resolveClientIp(HttpServletRequest request) {
        if (trustForwardedHeaders) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            String realIp = request.getHeader("X-Real-IP");
            if (realIp != null && !realIp.isBlank()) {
                return realIp.trim();
            }
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
