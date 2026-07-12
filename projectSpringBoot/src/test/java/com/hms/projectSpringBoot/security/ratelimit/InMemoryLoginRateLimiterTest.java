package com.hms.projectSpringBoot.security.ratelimit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryLoginRateLimiterTest {

    @Test
    void allowsUpToMaxThenBlocks() {
        LoginRateLimiter limiter = new InMemoryLoginRateLimiter(3, 60_000);
        assertTrue(limiter.allowAttempt("1.2.3.4"));
        assertTrue(limiter.allowAttempt("1.2.3.4"));
        assertTrue(limiter.allowAttempt("1.2.3.4"));
        assertFalse(limiter.allowAttempt("1.2.3.4"));
        // other IP independent
        assertTrue(limiter.allowAttempt("9.9.9.9"));
        assertEquals("memory", limiter.backendName());
    }
}
