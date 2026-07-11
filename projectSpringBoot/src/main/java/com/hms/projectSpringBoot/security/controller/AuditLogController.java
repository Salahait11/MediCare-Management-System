package com.hms.projectSpringBoot.security.controller;

import com.hms.projectSpringBoot.security.repository.AuditLogRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin-only audit trail (last 50 entries).
 */
@CrossOrigin
@RestController
@RequestMapping("/api/audit")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    public AuditLogController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/recent")
    public ApiResponse recent() {
        ApiResponse response = new ApiResponse();
        response.setData("logs", auditLogRepository.findTop50ByOrderByCreatedAtDesc());
        response.success("Recent audit logs");
        return response;
    }
}
