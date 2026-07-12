package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.ratelimit.LoginRateLimiter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginRateLimitFilterTest {

    @Mock LoginRateLimiter limiter;
    @Mock FilterChain chain;

    @Test
    void returns429WhenLimiterDenies() throws Exception {
        when(limiter.allowAttempt(anyString())).thenReturn(false);
        when(limiter.backendName()).thenReturn("redis");
        LoginRateLimitFilter filter = new LoginRateLimitFilter(limiter, false);

        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/auth/login");
        req.setRemoteAddr("8.8.8.8");
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilter(req, res, chain);

        assertEquals(429, res.getStatus());
        assertTrue(res.getContentAsString().contains("Too many login attempts"));
        assertEquals("redis", res.getHeader("X-RateLimit-Backend"));
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void ignoresForwardedHeaderWhenNotTrusted() {
        LoginRateLimitFilter filter = new LoginRateLimitFilter(limiter, false);
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.5");
        req.addHeader("X-Forwarded-For", "1.2.3.4");
        assertEquals("10.0.0.5", filter.resolveClientIp(req));
    }

    @Test
    void usesForwardedHeaderWhenTrusted() {
        LoginRateLimitFilter filter = new LoginRateLimitFilter(limiter, true);
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.5");
        req.addHeader("X-Forwarded-For", "1.2.3.4, 10.0.0.5");
        assertEquals("1.2.3.4", filter.resolveClientIp(req));
    }
}
