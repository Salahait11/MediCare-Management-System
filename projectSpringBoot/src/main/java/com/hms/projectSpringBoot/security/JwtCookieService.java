package com.hms.projectSpringBoot.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * HttpOnly cookie transport for JWT access + refresh tokens.
 * Tokens are not readable by JavaScript (mitigates XSS token theft from localStorage).
 */
@Component
public class JwtCookieService {

    public static final String ACCESS_COOKIE = "HMS_ACCESS";
    public static final String REFRESH_COOKIE = "HMS_REFRESH";

    private final long accessMaxAgeSeconds;
    private final long refreshMaxAgeSeconds;
    private final String sameSite;
    private final boolean cookieSecureForce;

    public JwtCookieService(
            @Value("${security.jwt.access-token-expiration-ms:900000}") long accessMs,
            @Value("${security.jwt.refresh-token-expiration-ms:604800000}") long refreshMs,
            @Value("${security.jwt.cookie.same-site:Lax}") String sameSite,
            @Value("${security.jwt.cookie.secure:false}") boolean cookieSecureForce) {
        this.accessMaxAgeSeconds = Math.max(1, accessMs / 1000);
        this.refreshMaxAgeSeconds = Math.max(1, refreshMs / 1000);
        this.sameSite = sameSite == null || sameSite.isBlank() ? "Lax" : sameSite;
        this.cookieSecureForce = cookieSecureForce;
    }

    public void setAuthCookies(HttpServletResponse response,
                               String accessToken,
                               String refreshToken,
                               boolean requestSecure) {
        boolean secure = cookieSecureForce || requestSecure;
        if (accessToken != null && !accessToken.isBlank()) {
            response.addHeader(HttpHeaders.SET_COOKIE,
                    build(ACCESS_COOKIE, accessToken, accessMaxAgeSeconds, secure).toString());
        }
        if (refreshToken != null && !refreshToken.isBlank()) {
            response.addHeader(HttpHeaders.SET_COOKIE,
                    build(REFRESH_COOKIE, refreshToken, refreshMaxAgeSeconds, secure).toString());
        }
    }

    public void clearAuthCookies(HttpServletResponse response, boolean requestSecure) {
        boolean secure = cookieSecureForce || requestSecure;
        response.addHeader(HttpHeaders.SET_COOKIE, clear(ACCESS_COOKIE, secure).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, clear(REFRESH_COOKIE, secure).toString());
    }

    public String extractAccessToken(HttpServletRequest request) {
        return readCookie(request, ACCESS_COOKIE);
    }

    public String extractRefreshToken(HttpServletRequest request) {
        return readCookie(request, REFRESH_COOKIE);
    }

    private ResponseCookie build(String name, String value, long maxAgeSec, boolean secure) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .path("/")
                .maxAge(Duration.ofSeconds(maxAgeSec))
                .sameSite(sameSite)
                .build();
    }

    private ResponseCookie clear(String name, boolean secure) {
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(secure)
                .path("/")
                .maxAge(Duration.ZERO)
                .sameSite(sameSite)
                .build();
    }

    private static String readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (name.equals(c.getName()) && c.getValue() != null && !c.getValue().isBlank()) {
                return c.getValue();
            }
        }
        return null;
    }
}
