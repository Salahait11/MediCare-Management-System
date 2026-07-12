package com.hms.projectSpringBoot.security.ratelimit;

/**
 * Shared login attempt counter — implementations may be local (memory) or distributed (Redis).
 */
public interface LoginRateLimiter {

    /**
     * Record one login attempt for {@code clientKey} (usually client IP).
     *
     * @return {@code true} if the attempt is within the allowed quota, {@code false} if rate-limited
     */
    boolean allowAttempt(String clientKey);

    /** Human-readable backend name for logs / health. */
    String backendName();
}
