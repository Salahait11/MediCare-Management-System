package com.hms.projectSpringBoot.security.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity(name = "SecurityAuditLog")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_created_at", columnList = "createdAt"),
        @Index(name = "idx_audit_username", columnList = "username")
})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Email / principal, or "anonymous". */
    @Column(length = 150)
    private String username;

    /** e.g. LOGIN_SUCCESS, LOGIN_FAILURE, TOKEN_REFRESH, ACCESS_DENIED */
    @Column(nullable = false, length = 80)
    private String action;

    /** Optional resource path or entity reference. */
    @Column(length = 255)
    private String resource;

    @Column(length = 64)
    private String ipAddress;

    @Column(length = 500)
    private String details;

    private boolean success;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
