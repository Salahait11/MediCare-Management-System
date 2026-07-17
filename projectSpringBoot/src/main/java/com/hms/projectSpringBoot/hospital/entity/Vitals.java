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
@Table(name = "vitals", indexes = {
    @Index(name = "idx_vitals_tenant", columnList = "tenant_id"),
    @Index(name = "idx_vitals_patient", columnList = "patient_id"),
    @Index(name = "idx_vitals_recorded_by", columnList = "recorded_by_id"),
    @Index(name = "idx_vitals_recorded_at", columnList = "recorded_at")
})
public class Vitals extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private com.hms.projectSpringBoot.security.entity.User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by_id")
    private com.hms.projectSpringBoot.security.entity.User recordedBy;

    private Double systolic;
    private Double diastolic;
    private Double temperature;
    private Double weight;
    private Double heartRate;
    private Double oxygenSaturation;
    private Double respiratoryRate;

    @Column(length = 500)
    private String notes;

    private LocalDateTime recordedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (recordedAt == null) recordedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
