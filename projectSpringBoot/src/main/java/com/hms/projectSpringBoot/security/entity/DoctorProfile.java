package com.hms.projectSpringBoot.security.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Role-specific fields for {@link Role#DOCTOR} users.
 * Shared identity/auth stays on {@link User}.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "doctor_profiles")
public class DoctorProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "degree")
    private String degree;

    @Column(name = "speciality")
    private String speciality;

    @Column(name = "license")
    private String license;

    public static DoctorProfile of(User user, String degree, String speciality, String license) {
        DoctorProfile p = new DoctorProfile();
        p.setUser(user);
        p.setDegree(degree);
        p.setSpeciality(speciality);
        p.setLicense(license);
        return p;
    }
}
