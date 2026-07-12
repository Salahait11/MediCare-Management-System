package com.hms.projectSpringBoot.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class JwtCookieServiceTest {

    private final JwtCookieService cookies = new JwtCookieService(
            900_000L, 604_800_000L, "Lax", false);

    @Test
    void setsHttpOnlyCookiesAndStripsReadableFromJs() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        cookies.setAuthCookies(response, "access.jwt.token", "refresh.jwt.token", false);

        var headers = response.getHeaders("Set-Cookie");
        assertEquals(2, headers.size());
        assertTrue(headers.stream().anyMatch(h -> h.contains(JwtCookieService.ACCESS_COOKIE)));
        assertTrue(headers.stream().anyMatch(h -> h.contains(JwtCookieService.REFRESH_COOKIE)));
        assertTrue(headers.stream().allMatch(h -> h.toLowerCase().contains("httponly")));
        assertTrue(headers.stream().allMatch(h -> h.contains("SameSite=Lax") || h.contains("SameSite=Lax".toLowerCase()) || h.contains("Lax")));
    }

    @Test
    void readsAccessTokenFromRequestCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new jakarta.servlet.http.Cookie(JwtCookieService.ACCESS_COOKIE, "tok123"));
        assertEquals("tok123", cookies.extractAccessToken(request));
    }

    @Test
    void clearCookiesExpireImmediately() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        cookies.clearAuthCookies(response, false);
        var headers = response.getHeaders("Set-Cookie");
        assertEquals(2, headers.size());
        assertTrue(headers.stream().allMatch(h ->
                h.contains("Max-Age=0") || h.contains("Max-Age=0".toLowerCase()) || h.contains("max-age=0")));
    }
}
