package com.hms.projectSpringBoot.security.controller;

import com.hms.projectSpringBoot.security.JwtCookieService;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.dto.LoginRequestDto;
import com.hms.projectSpringBoot.security.dto.TotpCodeRequestDto;
import com.hms.projectSpringBoot.security.dto.UserMapper;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.service.AuthService;
import com.hms.projectSpringBoot.security.service.PrivacyService;
import com.hms.projectSpringBoot.util.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthService authService;
    private final JwtCookieService jwtCookieService;
    private final UserMapper userMapper;
    private final PrivacyService privacyService;

    public AuthRestController(AuthService authService,
                              JwtCookieService jwtCookieService,
                              UserMapper userMapper,
                              PrivacyService privacyService) {
        this.authService = authService;
        this.jwtCookieService = jwtCookieService;
        this.userMapper = userMapper;
        this.privacyService = privacyService;
    }

    @PostMapping({"/login", "/login/"})
    public ApiResponse login(@RequestBody(required = false) LoginRequestDto body,
                             HttpServletRequest request,
                             HttpServletResponse response) {
        String email = body != null ? body.email() : null;
        String password = body != null ? body.password() : null;
        String totpCode = body != null ? body.totpCode() : null;
        if (email == null || email.isEmpty()) {
            return new ApiResponse(false, "Email is required");
        }
        if (password == null || password.isEmpty()) {
            return new ApiResponse(false, "Password is required");
        }
        ApiResponse apiResponse = authService.authenticate(email, password, totpCode);
        if (apiResponse.isSuccessful()) {
            attachCookiesAndStripTokens(apiResponse, request, response);
        }
        return apiResponse;
    }

    @PostMapping("/mfa/setup")
    public ApiResponse setupMfa() {
        User user = SecurityUtils.currentUser();
        if (user == null) {
            return new ApiResponse(false, "Unauthorized");
        }
        return authService.setupMfa(user);
    }

    @PostMapping("/mfa/confirm")
    public ApiResponse confirmMfa(@RequestBody(required = false) TotpCodeRequestDto body) {
        User user = SecurityUtils.currentUser();
        if (user == null) {
            return new ApiResponse(false, "Unauthorized");
        }
        String code = body != null ? body.code() : null;
        return authService.confirmMfa(user, code);
    }

    @PostMapping("/mfa/disable")
    public ApiResponse disableMfa(@RequestBody(required = false) TotpCodeRequestDto body) {
        User user = SecurityUtils.currentUser();
        if (user == null) {
            return new ApiResponse(false, "Unauthorized");
        }
        String code = body != null ? body.code() : null;
        return authService.disableMfa(user, code);
    }

    /**
     * Refresh using HttpOnly refresh cookie (preferred) or body.refreshToken (legacy).
     */
    @PostMapping({"/refresh", "/refresh/"})
    public ApiResponse refresh(@RequestBody(required = false) Map<String, String> body,
                               HttpServletRequest request,
                               HttpServletResponse response) {
        String refreshToken = jwtCookieService.extractRefreshToken(request);
        if (refreshToken == null || refreshToken.isBlank()) {
            refreshToken = body != null ? body.get("refreshToken") : null;
        }
        if (refreshToken == null || refreshToken.isBlank()) {
            return new ApiResponse(false, "Refresh token is required");
        }
        ApiResponse apiResponse = authService.refresh(refreshToken);
        if (apiResponse.isSuccessful()) {
            attachCookiesAndStripTokens(apiResponse, request, response);
        } else {
            jwtCookieService.clearAuthCookies(response, request.isSecure());
        }
        return apiResponse;
    }

    /**
     * Revokes refresh token server-side and clears HttpOnly cookies.
     */
    @PostMapping({"/logout", "/logout/"})
    public ApiResponse logout(HttpServletRequest request, HttpServletResponse response) {
        String refresh = jwtCookieService.extractRefreshToken(request);
        authService.revokeRefreshToken(refresh);
        jwtCookieService.clearAuthCookies(response, request.isSecure());
        return new ApiResponse(true, "Logged out");
    }

    /**
     * Logout all devices: revoke every active refresh token for the current user.
     */
    @PostMapping({"/logout-all", "/logout-all/"})
    public ApiResponse logoutAll(HttpServletRequest request, HttpServletResponse response) {
        User user = SecurityUtils.currentUser();
        if (user == null) {
            return new ApiResponse(false, "Unauthorized");
        }
        int n = authService.revokeAllSessions(user.getId());
        // Also revoke the cookie being used
        authService.revokeRefreshToken(jwtCookieService.extractRefreshToken(request));
        jwtCookieService.clearAuthCookies(response, request.isSecure());
        ApiResponse apiResponse = new ApiResponse(true, "All sessions revoked");
        Map<String, Object> data = new HashMap<>();
        data.put("revokedSessions", n);
        apiResponse.setData(data);
        return apiResponse;
    }

    /**
     * Returns the current authenticated user (from cookie/JWT). Used to restore SPA session.
     */
    @GetMapping({"/me", "/me/"})
    public ApiResponse me() {
        User user = SecurityUtils.currentUser();
        if (user == null) {
            return new ApiResponse(false, "Unauthorized");
        }
        ApiResponse apiResponse = new ApiResponse();
        Map<String, Object> data = new HashMap<>();
        data.put("user", userMapper.toResponse(user));
        data.put("authMode", "cookie");
        apiResponse.setData(data);
        apiResponse.success("OK");
        return apiResponse;
    }

    @GetMapping("/privacy/export")
    public ApiResponse exportPersonalData() {
        User user = SecurityUtils.currentUser();
        if (user == null) {
            return new ApiResponse(false, "Unauthorized");
        }
        return privacyService.exportCurrentUserData(user);
    }

    @SuppressWarnings("unchecked")
    private void attachCookiesAndStripTokens(ApiResponse apiResponse,
                                             HttpServletRequest request,
                                             HttpServletResponse response) {
        Object dataObj = apiResponse.getData();
        if (!(dataObj instanceof Map<?, ?> raw)) {
            return;
        }
        Map<String, Object> data = (Map<String, Object>) raw;
        String access = stringVal(data.get("accessToken"));
        if (access == null) {
            access = stringVal(data.get("jwt"));
        }
        String refresh = stringVal(data.get("refreshToken"));
        jwtCookieService.setAuthCookies(response, access, refresh, request.isSecure());

        // Do not expose tokens to JavaScript (XSS mitigation)
        data.remove("jwt");
        data.remove("accessToken");
        data.remove("refreshToken");
        data.put("authMode", "cookie");
        data.put("tokenType", "Cookie");
    }

    private static String stringVal(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
