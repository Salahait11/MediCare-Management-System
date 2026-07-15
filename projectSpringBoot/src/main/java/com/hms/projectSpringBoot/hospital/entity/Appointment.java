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
        @Index(name = "idx_appointments_user_date", columnList = "userId,date")
})
public class Appointment extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String name;
    private String email;
    private String phone;
    private String gender;
    private String age;
    private Date birthday;
    private Date date;
    private Time time;
    private String notes;

    @Column(name = "status", length = 50)
    private String status = "PENDING";

    /** LAZY — use AppointmentRepository entity graphs (doctor, requestedBy). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId")
    private User requestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctorId")
    private User doctor;

}
