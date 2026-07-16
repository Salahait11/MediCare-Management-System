package com.hms.projectSpringBoot.security.controller;

import com.hms.projectSpringBoot.security.repository.SecurityAuditLogRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin-only audit trail (last 50 entries).
 */
@RestController
@RequestMapping("/api/audit")
public class AuditLogController {

    private final SecurityAuditLogRepository securityAuditLogRepository;

    public AuditLogController(SecurityAuditLogRepository securityAuditLogRepository) {
        this.securityAuditLogRepository = securityAuditLogRepository;
    }

    @GetMapping("/recent")
    public ApiResponse recent() {
        ApiResponse response = new ApiResponse();
        response.setData("logs", securityAuditLogRepository.findTop50ByOrderByCreatedAtDesc());
        response.success("Recent audit logs");
        return response;
    }
}
