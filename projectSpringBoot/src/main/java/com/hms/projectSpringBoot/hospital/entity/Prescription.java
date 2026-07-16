package com.hms.projectSpringBoot.hospital.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "prescriptions", indexes = {
    @Index(name = "idx_prescriptions_tenant", columnList = "tenant_id"),
        @Index(name = "idx_prescriptions_doctor", columnList = "doctor_id"),
        @Index(name = "idx_prescriptions_patient", columnList = "patient_id"),
        @Index(name = "idx_prescriptions_date", columnList = "prescriptionDate"),
        @Index(name = "idx_prescriptions_doctor_date", columnList = "doctor_id,prescriptionDate"),
        @Index(name = "idx_prescriptions_patient_date", columnList = "patient_id,prescriptionDate")
})
public class Prescription extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private Date prescriptionDate;
    private String notes;

    @Column(length = 30)
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** LAZY — list views use entity graph on doctor/patient only (avoid multi-bag fetch). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private User doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private User patient;

    @JsonIgnore
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "prescription_id")
    @org.hibernate.annotations.BatchSize(size = 25)
    private List<Medicine> medicines;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "test_id")
    @org.hibernate.annotations.BatchSize(size = 25)
    private List<TestEntity> TestEntityList;

}
