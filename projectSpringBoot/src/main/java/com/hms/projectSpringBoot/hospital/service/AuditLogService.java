package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.AuditLog;
import com.hms.projectSpringBoot.hospital.repository.AuditLogRepository;
import com.hms.projectSpringBoot.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void logCreate(String entityType, Long entityId, User user, Object newState) {
        try {
            AuditLog log = AuditLog.create(entityType, entityId, "CREATE", user, newState);
            auditLogRepository.save(log);
        } catch (Exception e) {
            log.warn("Failed to write audit log for CREATE {}: {}", entityType, e.getMessage());
        }
    }

    @Transactional
    public void logUpdate(String entityType, Long entityId, User user, Object oldState, Object newState, String description) {
        try {
            AuditLog log = AuditLog.update(entityType, entityId, user, oldState, newState, description);
            auditLogRepository.save(log);
        } catch (Exception e) {
            log.warn("Failed to write audit log for UPDATE {}: {}", entityType, e.getMessage());
        }
    }

    @Transactional
    public void logDelete(String entityType, Long entityId, User user, Object oldState) {
        try {
            AuditLog log = AuditLog.delete(entityType, entityId, user, oldState);
            auditLogRepository.save(log);
        } catch (Exception e) {
            log.warn("Failed to write audit log for DELETE {}: {}", entityType, e.getMessage());
        }
    }

    @Transactional
    public void logStatusChange(String entityType, Long entityId, User user, String fromStatus, String toStatus) {
        try {
            AuditLog log = AuditLog.statusChange(entityType, entityId, user, fromStatus, toStatus);
            auditLogRepository.save(log);
        } catch (Exception e) {
            log.warn("Failed to write audit log for STATUS_CHANGE {}: {}", entityType, e.getMessage());
        }
    }

    @Transactional
    public void logAction(String entityType, Long entityId, String action, User user, Object oldState, Object newState, String description) {
        try {
            AuditLog log = new AuditLog();
            log.setEntityType(entityType);
            log.setEntityId(entityId);
            log.setAction(action);
            log.setUserId(user != null ? user.getId() : null);
            log.setUserName(user != null ? user.getName() : "SYSTEM");
            log.setUserRole(user != null && user.getRole() != null ? user.getRole().name() : "SYSTEM");
            log.setOldValues(toJson(oldState));
            log.setNewValues(toJson(newState));
            log.setDescription(description);
            auditLogRepository.save(log);
        } catch (Exception e) {
            log.warn("Failed to write audit log for {} {}: {}", entityType, action, e.getMessage());
        }
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}