package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notif_tenant", columnList = "tenant_id"),
    @Index(name = "idx_notif_user", columnList = "user_id"),
    @Index(name = "idx_notif_role", columnList = "target_role"),
    @Index(name = "idx_notif_read", columnList = "is_read"),
    @Index(name = "idx_notif_created", columnList = "created_at")
})
public class Notification extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Target user (null for role-based broadcast) */
    @Column(name = "user_id")
    private Long userId;

    /** Target role for broadcast: RECEPTIONIST, DOCTOR, PHARMACIST, LAB, NURSE, ADMIN */
    @Column(name = "target_role", length = 30)
    private String targetRole;

    /** Notification type: APPOINTMENT_NEW, APPOINTMENT_LATE, PATIENT_ARRIVED, LAB_RESULT, PRESCRIPTION_NEW, STOCK_LOW, etc. */
    @Column(name = "type", length = 50, nullable = false)
    private String type;

    /** Priority: INFO, WARNING, URGENT, CRITICAL */
    @Column(name = "priority", length = 20)
    private String priority = "INFO";

    /** Short title */
    @Column(name = "title", length = 200, nullable = false)
    private String title;

    /** Detailed message */
    @Column(name = "message", length = 1000)
    private String message;

    /** JSON payload with contextual data (patientId, appointmentId, etc.) */
    @Column(name = "payload", columnDefinition = "JSON")
    private String payload;

    /** Action URL for deep linking */
    @Column(name = "action_url", length = 500)
    private String actionUrl;

    /** Read status */
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Factory methods for common notification types
    public static Notification createForReception(String type, String title, String message, Object payload) {
        Notification n = new Notification();
        n.setTargetRole("RECEPTIONIST");
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setPayload(toJson(payload));
        return n;
    }

    public static Notification createForDoctor(Long doctorId, String type, String title, String message, Object payload) {
        Notification n = new Notification();
        n.setUserId(doctorId);
        n.setTargetRole("DOCTOR");
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setPayload(toJson(payload));
        return n;
    }

    public static Notification createForPharmacist(String type, String title, String message, Object payload) {
        Notification n = new Notification();
        n.setTargetRole("PHARMACIST");
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setPayload(toJson(payload));
        return n;
    }

    public static Notification createForLab(String type, String title, String message, Object payload) {
        Notification n = new Notification();
        n.setTargetRole("LAB");
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setPayload(toJson(payload));
        return n;
    }

    public static Notification createForAdmin(String type, String title, String message, Object payload) {
        Notification n = new Notification();
        n.setTargetRole("ADMIN");
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setPayload(toJson(payload));
        return n;
    }

    public static String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}