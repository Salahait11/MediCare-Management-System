package com.hms.projectSpringBoot.security.ratelimit;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mono-JVM sliding window (dev / single-node). Not safe across multiple backend replicas.
 */
public class InMemoryLoginRateLimiter implements LoginRateLimiter {

    private final int maxAttempts;
    private final long windowMs;
    private final Map<String, Deque<Long>> attemptsByKey = new ConcurrentHashMap<>();

    public InMemoryLoginRateLimiter(int maxAttempts, long windowMs) {
        this.maxAttempts = maxAttempts;
        this.windowMs = windowMs;
    }

    @Override
    public boolean allowAttempt(String clientKey) {
        long now = Instant.now().toEpochMilli();
        Deque<Long> attempts = attemptsByKey.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
        synchronized (attempts) {
            while (!attempts.isEmpty() && now - attempts.peekFirst() > windowMs) {
                attempts.pollFirst();
            }
            if (attempts.size() >= maxAttempts) {
                return false;
            }
            attempts.addLast(now);
            return true;
        }
    }

    @Override
    public String backendName() {
        return "memory";
    }
}
