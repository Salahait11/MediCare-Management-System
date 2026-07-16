package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.security.entity.AuditLog;
import com.hms.projectSpringBoot.security.repository.SecurityAuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final SecurityAuditLogRepository securityAuditLogRepository;

    public AuditService(SecurityAuditLogRepository securityAuditLogRepository) {
        this.securityAuditLogRepository = securityAuditLogRepository;
    }

    @Transactional
    public void record(String username, String action, String resource, boolean success, String details) {
        try {
            AuditLog entry = new AuditLog();
            entry.setUsername(username != null ? username : "anonymous");
            entry.setAction(action);
            entry.setResource(resource);
            entry.setSuccess(success);
            entry.setDetails(truncate(details, 500));
            entry.setIpAddress(resolveClientIp());
            securityAuditLogRepository.save(entry);
        } catch (Exception e) {
            // Audit must never break the main flow
            log.warn("Failed to write audit log: {}", e.getMessage());
        }
    }

    public void loginSuccess(String email) {
        record(email, "LOGIN_SUCCESS", "/api/auth/login", true, null);
    }

    public void loginFailure(String email, String reason) {
        record(email, "LOGIN_FAILURE", "/api/auth/login", false, reason);
    }

    public void tokenRefresh(String email, boolean success, String details) {
        record(email, "TOKEN_REFRESH", "/api/auth/refresh", success, details);
    }

    public void accessDenied(String username, String resource) {
        record(username, "ACCESS_DENIED", resource, false, null);
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private String resolveClientIp() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return null;
            }
            HttpServletRequest request = attrs.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception e) {
            return null;
        }
    }
}
