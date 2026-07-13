package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.security.dto.UserMapper;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.service.RefreshTokenService.RefreshTokenException;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final AuditService auditService;
    private final RefreshTokenService refreshTokenService;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final TotpService totpService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserService userService,
                       AuditService auditService,
                       RefreshTokenService refreshTokenService,
                       UserMapper userMapper,
                       UserRepository userRepository,
                       TotpService totpService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
        this.auditService = auditService;
        this.refreshTokenService = refreshTokenService;
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.totpService = totpService;
    }

    @Transactional
    public ApiResponse authenticate(String email, String password, String totpCode) {
        ApiResponse apiResponse = new ApiResponse();

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
            if (authentication != null && authentication.isAuthenticated()) {
                User user = (User) authentication.getPrincipal();
                if (user != null) {
                    if (user.requiresMfa()) {
                        if (totpCode == null || totpCode.isBlank()) {
                            auditService.loginFailure(email, "MFA code required");
                            apiResponse.setMessage("MFA code required");
                            return apiResponse;
                        }
                        if (!totpService.verifyCode(user.getMfaSecret(), totpCode)) {
                            auditService.loginFailure(email, "Invalid MFA code");
                            apiResponse.setMessage("Invalid username or password");
                            return apiResponse;
                        }
                    }
                    Map<String, Object> map = issueTokenPair(user);
                    map.put("user", userMapper.toResponse(user));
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

    @Transactional
    public ApiResponse setupMfa(User user) {
        ApiResponse apiResponse = new ApiResponse();
        if (!isStaff(user)) {
            apiResponse.setMessage("MFA is available for staff accounts only");
            return apiResponse;
        }

        if (user.getMfaSecret() == null || user.getMfaSecret().isBlank()) {
            user.setMfaSecret(totpService.generateSecret());
            userRepository.save(user);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("issuer", "Clinique Atlas Santé");
        data.put("account", user.getEmail());
        data.put("secret", user.getMfaSecret());
        data.put("otpauthUri", totpService.buildOtpAuthUri(user.getEmail(), user.getMfaSecret()));
        data.put("enabled", user.isMfaEnabled());
        apiResponse.setData(data);
        apiResponse.success(user.isMfaEnabled() ? "MFA already configured" : "MFA secret generated");
        return apiResponse;
    }

    @Transactional
    public ApiResponse confirmMfa(User user, String code) {
        ApiResponse apiResponse = new ApiResponse();
        if (!isStaff(user)) {
            apiResponse.setMessage("MFA is available for staff accounts only");
            return apiResponse;
        }
        if (user.getMfaSecret() == null || user.getMfaSecret().isBlank()) {
            apiResponse.setMessage("MFA setup is required first");
            return apiResponse;
        }
        if (!totpService.verifyCode(user.getMfaSecret(), code)) {
            apiResponse.setMessage("Invalid verification code");
            return apiResponse;
        }

        user.setMfaEnabled(true);
        userRepository.save(user);
        Map<String, Object> data = new HashMap<>();
        data.put("enabled", true);
        apiResponse.setData(data);
        apiResponse.success("MFA enabled");
        return apiResponse;
    }

    @Transactional
    public ApiResponse disableMfa(User user, String code) {
        ApiResponse apiResponse = new ApiResponse();
        if (!isStaff(user)) {
            apiResponse.setMessage("MFA is available for staff accounts only");
            return apiResponse;
        }
        if (user.isMfaEnabled() && !totpService.verifyCode(user.getMfaSecret(), code)) {
            apiResponse.setMessage("Invalid verification code");
            return apiResponse;
        }

        user.setMfaEnabled(false);
        user.setMfaSecret(null);
        userRepository.save(user);
        Map<String, Object> data = new HashMap<>();
        data.put("enabled", false);
        apiResponse.setData(data);
        apiResponse.success("MFA disabled");
        return apiResponse;
    }

    /**
     * Validate JWT + server-side store, then rotate refresh token.
     */
    @Transactional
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
                auditService.tokenRefresh(email, false, "JWT validation failed");
                apiResponse.setMessage("Invalid or expired refresh token");
                return apiResponse;
            }

            User user = (User) userDetails;
            String newAccess = jwtService.generateAccessToken(user);
            String newRefresh = jwtService.generateRefreshToken(user);

            // Store rotation: old hash revoked, new hash inserted
            refreshTokenService.consumeForRotation(refreshToken, newRefresh);

            Map<String, Object> map = new HashMap<>();
            map.put("jwt", newAccess);
            map.put("accessToken", newAccess);
            map.put("refreshToken", newRefresh);
            map.put("tokenType", "Bearer");
            map.put("user", userMapper.toResponse(user));
            apiResponse.setData(map);
            apiResponse.success("Token refreshed");
            auditService.tokenRefresh(email, true, "rotated");
            return apiResponse;
        } catch (RefreshTokenException e) {
            auditService.tokenRefresh("unknown", false, e.getMessage());
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        } catch (Exception e) {
            auditService.tokenRefresh("unknown", false, e.getMessage());
            apiResponse.setMessage("Invalid or expired refresh token");
            return apiResponse;
        }
    }

    /**
     * Revoke the presented refresh token (logout current device).
     */
    @Transactional
    public void revokeRefreshToken(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    /**
     * Revoke all refresh tokens for a user (logout all devices / security event).
     */
    @Transactional
    public int revokeAllSessions(Long userId) {
        return refreshTokenService.revokeAllForUser(userId);
    }

    private Map<String, Object> issueTokenPair(User user) {
        Map<String, Object> map = new HashMap<>();
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        refreshTokenService.store(user.getId(), refreshToken);
        map.put("jwt", accessToken);
        map.put("accessToken", accessToken);
        map.put("refreshToken", refreshToken);
        map.put("tokenType", "Bearer");
        return map;
    }

    private void ensureTenant(User user) {
        if (user != null && (user.getTenantId() == null || user.getTenantId().isBlank())) {
            user.setTenantId(TenantScopedEntity.DEFAULT_TENANT_ID);
        }
    }

    private static boolean isStaff(User user) {
        return user != null && user.getRole() != null && user.getRole() != Role.PATIENT;
    }
}
