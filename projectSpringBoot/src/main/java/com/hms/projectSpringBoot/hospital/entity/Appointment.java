package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;
import java.sql.Date;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "appointments", indexes = {
    @Index(name = "idx_appointments_tenant", columnList = "tenant_id"),
        @Index(name = "idx_appointments_user", columnList = "userId"),
        @Index(name = "idx_appointments_doctor", columnList = "doctorId"),
        @Index(name = "idx_appointments_date", columnList = "date"),
        @Index(name = "idx_appointments_email", columnList = "email"),
        @Index(name = "idx_appointments_doctor_date", columnList = "doctorId,date"),
        @Index(name = "idx_appointments_user_date", columnList = "userId,date"),
        @Index(name = "idx_appointments_status", columnList = "status")
})
public class Appointment extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String name;
    private String email;
    private String phone;
    private String gender;
    private Date birthday;

    @Transient
    public String getAge() {
        if (birthday == null) {
            return null;
        }
        java.time.LocalDate birth = birthday.toLocalDate();
        java.time.LocalDate now = java.time.LocalDate.now();
        int ageYears = java.time.Period.between(birth, now).getYears();
        return String.valueOf(ageYears >= 0 ? ageYears : 0);
    }
    private Date date;
    private Time time;
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private AppointmentStatus status = AppointmentStatus.PENDING;

    /** Priority/triage level */
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", length = 20)
    private AppointmentPriority priority = AppointmentPriority.NORMAL;

    /** LAZY — use AppointmentRepository entity graphs (doctor, requestedBy). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId")
    private User requestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctorId")
    private User doctor;

    /** Arrival timestamp (when patient physically arrived) */
    @Column(name = "arrived_at")
    private java.time.LocalDateTime arrivedAt;

    /** Consultation start timestamp */
    @Column(name = "consultation_started_at")
    private java.time.LocalDateTime consultationStartedAt;

    /** No-show timestamp */
    @Column(name = "no_show_at")
    private java.time.LocalDateTime noShowAt;

    /** Cancellation reason */
    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    /** Who cancelled: PATIENT, RECEPTIONIST, DOCTOR, SYSTEM */
    @Column(name = "cancelled_by", length = 20)
    private String cancelledBy;

}
