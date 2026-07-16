package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity(name = "HospitalAuditLog")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "entity_audit_logs", indexes = {
    @Index(name = "idx_entity_audit_tenant", columnList = "tenant_id"),
    @Index(name = "idx_entity_audit_entity", columnList = "entity_type,entity_id"),
    @Index(name = "idx_entity_audit_user", columnList = "user_id"),
    @Index(name = "idx_entity_audit_timestamp", columnList = "created_at")
})
public class AuditLog extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Type of entity: APPOINTMENT, BILL, PRESCRIPTION, MEDICINE, USER, REPORT, etc. */
    @Column(name = "entity_type", length = 50, nullable = false)
    private String entityType;

    /** ID of the entity that was modified */
    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    /** Action performed: CREATE, UPDATE, DELETE, STATUS_CHANGE, etc. */
    @Column(name = "action", length = 50, nullable = false)
    private String action;

    /** User who performed the action */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_name", length = 100)
    private String userName;

    @Column(name = "user_role", length = 30)
    private String userRole;

    /** JSON representation of the old state (for UPDATE/DELETE) */
    @Column(name = "old_values", columnDefinition = "JSON")
    private String oldValues;

    /** JSON representation of the new state (for CREATE/UPDATE) */
    @Column(name = "new_values", columnDefinition = "JSON")
    private String newValues;

    /** Human-readable description of what changed */
    @Column(name = "description", length = 500)
    private String description;

    /** Optional: IP address of the requester */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /** Optional: User agent */
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Factory methods for common audit actions
    public static AuditLog create(String entityType, Long entityId, String action, User user, Object newState) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setUserId(user != null ? user.getId() : null);
        log.setUserName(user != null ? user.getName() : "SYSTEM");
        log.setUserRole(user != null && user.getRole() != null ? user.getRole().name() : "SYSTEM");
        log.setNewValues(toJson(newState));
        return log;
    }

    public static AuditLog update(String entityType, Long entityId, User user, Object oldState, Object newState, String description) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction("UPDATE");
        log.setUserId(user != null ? user.getId() : null);
        log.setUserName(user != null ? user.getName() : "SYSTEM");
        log.setUserRole(user != null && user.getRole() != null ? user.getRole().name() : "SYSTEM");
        log.setOldValues(toJson(oldState));
        log.setNewValues(toJson(newState));
        log.setDescription(description);
        return log;
    }

    public static AuditLog delete(String entityType, Long entityId, User user, Object oldState) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction("DELETE");
        log.setUserId(user != null ? user.getId() : null);
        log.setUserName(user != null ? user.getName() : "SYSTEM");
        log.setUserRole(user != null && user.getRole() != null ? user.getRole().name() : "SYSTEM");
        log.setOldValues(toJson(oldState));
        return log;
    }

    public static AuditLog statusChange(String entityType, Long entityId, User user, String fromStatus, String toStatus) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction("STATUS_CHANGE");
        log.setUserId(user != null ? user.getId() : null);
        log.setUserName(user != null ? user.getName() : "SYSTEM");
        log.setUserRole(user != null && user.getRole() != null ? user.getRole().name() : "SYSTEM");
        log.setDescription("Status changed: " + fromStatus + " → " + toStatus);
        log.setOldValues("{\"status\":\"" + fromStatus + "\"}");
        log.setNewValues("{\"status\":\"" + toStatus + "\"}");
        return log;
    }

private static String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}