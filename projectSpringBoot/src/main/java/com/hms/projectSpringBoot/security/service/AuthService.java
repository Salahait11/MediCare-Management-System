package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final AuditService auditService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserService userService,
                       AuditService auditService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
        this.auditService = auditService;
    }

    public ApiResponse authenticate(String email, String password) {
        ApiResponse apiResponse = new ApiResponse();

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
            if (authentication != null && authentication.isAuthenticated()) {
                User user = (User) authentication.getPrincipal();
                if (user != null) {
                    Map<String, Object> map = tokenPair(user);
                    map.put("user", user);
                    apiResponse.setData(map);
                    apiResponse.success("User authenticated");
                    auditService.loginSuccess(email);
                    return apiResponse;
                }
            }
            auditService.loginFailure(email, "Authentication not completed");
            apiResponse.setMessage("Invalid username or password");
        } catch (Exception e) {
            auditService.loginFailure(email, "Invalid credentials");
            apiResponse.setMessage("Invalid username or password");
        }
        return apiResponse;
    }

    /**
     * Exchange a valid refresh token for a new access + refresh token pair.
     */
    public ApiResponse refresh(String refreshToken) {
        ApiResponse apiResponse = new ApiResponse();
        if (refreshToken == null || refreshToken.isBlank()) {
            apiResponse.setMessage("Refresh token is required");
            return apiResponse;
        }

        try {
            if (!jwtService.isRefreshToken(refreshToken)) {
                auditService.tokenRefresh("unknown", false, "Not a refresh token");
                apiResponse.setMessage("Invalid refresh token");
                return apiResponse;
            }

            String email = jwtService.extractUsername(refreshToken);
            UserDetails userDetails = userService.loadUserByUsername(email);

            if (!jwtService.validateRefreshToken(refreshToken, userDetails)) {
                auditService.tokenRefresh(email, false, "Validation failed");
                apiResponse.setMessage("Invalid or expired refresh token");
                return apiResponse;
            }

            User user = (User) userDetails;
            Map<String, Object> map = tokenPair(user);
            map.put("user", user);
            apiResponse.setData(map);
            apiResponse.success("Token refreshed");
            auditService.tokenRefresh(email, true, null);
            return apiResponse;
        } catch (Exception e) {
            auditService.tokenRefresh("unknown", false, e.getMessage());
            apiResponse.setMessage("Invalid or expired refresh token");
            return apiResponse;
        }
    }

    private Map<String, Object> tokenPair(User user) {
        Map<String, Object> map = new HashMap<>();
        String accessToken = jwtService.generateAccessToken(user);
        // "jwt" kept for frontend backward compatibility (= access token)
        map.put("jwt", accessToken);
        map.put("accessToken", accessToken);
        map.put("refreshToken", jwtService.generateRefreshToken(user));
        map.put("tokenType", "Bearer");
        return map;
    }
}
