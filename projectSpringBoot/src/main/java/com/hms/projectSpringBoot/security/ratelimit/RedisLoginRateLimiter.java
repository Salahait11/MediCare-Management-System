package com.hms.projectSpringBoot.security.ratelimit;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

/**
 * Fixed-window counter in Redis — shared by all backend instances (multi-node safe).
 * Key: hms:login:rl:{clientKey} → INCR + EXPIRE on first hit.
 */
public class RedisLoginRateLimiter implements LoginRateLimiter {

    private static final String KEY_PREFIX = "hms:login:rl:";

    private final StringRedisTemplate redis;
    private final int maxAttempts;
    private final long windowMs;

    public RedisLoginRateLimiter(StringRedisTemplate redis, int maxAttempts, long windowMs) {
        this.redis = redis;
        this.maxAttempts = maxAttempts;
        this.windowMs = windowMs;
    }

    @Override
    public boolean allowAttempt(String clientKey) {
        String key = KEY_PREFIX + sanitize(clientKey);
        Long count = redis.opsForValue().increment(key);
        if (count == null) {
            // Unexpected null from Redis — fail closed for security
            return false;
        }
        if (count == 1L) {
            redis.expire(key, Duration.ofMillis(Math.max(windowMs, 1000L)));
        }
        return count <= maxAttempts;
    }

    @Override
    public String backendName() {
        return "redis";
    }

    private static String sanitize(String key) {
        if (key == null || key.isBlank()) {
            return "unknown";
        }
        // Avoid huge / weird Redis keys from spoofed headers
        String cleaned = key.trim().replaceAll("[^a-zA-Z0-9:._\\-]", "_");
        return cleaned.length() > 128 ? cleaned.substring(0, 128) : cleaned;
    }
}
