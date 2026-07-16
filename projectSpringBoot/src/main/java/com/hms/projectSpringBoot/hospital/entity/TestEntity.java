package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tests", indexes = {
    @Index(name = "idx_tests_tenant", columnList = "tenant_id"),
    @Index(name = "idx_tests_patient", columnList = "patient_id"),
    @Index(name = "idx_tests_doctor", columnList = "doctor_id"),
    @Index(name = "idx_tests_status", columnList = "status"),
    @Index(name = "idx_tests_priority", columnList = "priority")
})
public class TestEntity extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String testName;
    private String description;
    private String result;
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private LabStatus status = LabStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LabPriority priority = LabPriority.NORMAL;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private com.hms.projectSpringBoot.security.entity.User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private com.hms.projectSpringBoot.security.entity.User doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_technician_id")
    private com.hms.projectSpringBoot.security.entity.User labTechnician;

    // Timestamps for workflow tracking
    private LocalDateTime collectedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime validatedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Helper methods
    public boolean isTerminal() {
        return status == LabStatus.COMPLETED || status == LabStatus.VALIDATED;
    }

    public boolean canTransitionTo(LabStatus next) {
        if (status == next) return true;
        return switch (status) {
            case PENDING -> next == LabStatus.COLLECTED || next == LabStatus.CANCELLED;
            case COLLECTED -> next == LabStatus.IN_PROGRESS || next == LabStatus.CANCELLED;
            case IN_PROGRESS -> next == LabStatus.COMPLETED || next == LabStatus.CANCELLED;
            case COMPLETED -> next == LabStatus.VALIDATED || next == LabStatus.CANCELLED;
            case VALIDATED -> false;
            case CANCELLED -> false;
        };
    }
}