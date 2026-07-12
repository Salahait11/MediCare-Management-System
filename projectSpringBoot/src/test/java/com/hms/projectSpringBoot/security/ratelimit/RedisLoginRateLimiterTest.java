package com.hms.projectSpringBoot.security.ratelimit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisLoginRateLimiterTest {

    @Mock StringRedisTemplate redis;
    @Mock ValueOperations<String, String> values;

    private RedisLoginRateLimiter limiter;

    @BeforeEach
    void setUp() {
        lenient().when(redis.opsForValue()).thenReturn(values);
        limiter = new RedisLoginRateLimiter(redis, 3, 60_000L);
    }

    @Test
    void firstAttemptSetsExpireAndAllows() {
        when(values.increment(anyString())).thenReturn(1L);
        assertTrue(limiter.allowAttempt("10.0.0.1"));
        verify(redis).expire(anyString(), eq(Duration.ofMillis(60_000L)));
    }

    @Test
    void blocksWhenOverMax() {
        when(values.increment(anyString())).thenReturn(4L);
        assertFalse(limiter.allowAttempt("10.0.0.1"));
    }

    @Test
    void keyIsPrefixedAndSanitized() {
        when(values.increment(anyString())).thenReturn(1L);
        limiter.allowAttempt("1.2.3.4");
        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        verify(values).increment(key.capture());
        assertTrue(key.getValue().startsWith("hms:login:rl:"));
        assertTrue(key.getValue().contains("1.2.3.4"));
    }

    @Test
    void backendNameIsRedis() {
        assertEquals("redis", limiter.backendName());
    }
}
