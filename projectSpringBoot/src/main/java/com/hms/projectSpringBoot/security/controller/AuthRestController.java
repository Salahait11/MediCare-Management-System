package com.hms.projectSpringBoot.security.controller;

import com.hms.projectSpringBoot.security.service.AuthService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthService authService;

    public AuthRestController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse login(@RequestParam(required = false) String email,
                             @RequestParam(required = false) String password) {
        if (email == null || email.isEmpty()) {
            return new ApiResponse(false, "Email is required");
        }
        if (password == null || password.isEmpty()) {
            return new ApiResponse(false, "Password is required");
        }
        return authService.authenticate(email, password);
    }

    /**
     * Body: { "refreshToken": "..." }
     * Returns a new access + refresh token pair.
     */
    @PostMapping("/refresh")
    public ApiResponse refresh(@RequestBody(required = false) Map<String, String> body) {
        String refreshToken = body != null ? body.get("refreshToken") : null;
        if (refreshToken == null || refreshToken.isBlank()) {
            return new ApiResponse(false, "Refresh token is required");
        }
        return authService.refresh(refreshToken);
    }
}
