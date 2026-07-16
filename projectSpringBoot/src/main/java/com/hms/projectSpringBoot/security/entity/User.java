package com.hms.projectSpringBoot.security.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hms.projectSpringBoot.hospital.entity.Department;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * Core auth + demography. Role-specific sparse fields live in
 * {@link DoctorProfile}, {@link NurseProfile}, {@link PatientProfile}.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users", indexes = {
    @Index(name = "idx_users_tenant", columnList = "tenant_id"),
        @Index(name = "idx_users_role", columnList = "role"),
        @Index(name = "idx_users_department", columnList = "department_id"),
        @Index(name = "idx_users_role_department", columnList = "role,department_id")
})
public class User extends TenantScopedEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @Column(unique = true)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @JsonIgnore
    @Column(name = "mfa_secret", length = 128)
    private String mfaSecret;

    @Column(name = "mfa_enabled", nullable = false)
    private boolean mfaEnabled = false;

    /** Phone number as string (e.g. +212 6XX-XXXXXX). Never use int. */
    @Column(length = 30)
    private String cell;

    /** Preferred UI language: fr | en */
    @Column(length = 5)
    private String preferredLanguage = "fr";

    private String gender;
    private Date birthday;

    @Transient
    public int getAge() {
        if (birthday == null) {
            return 0;
        }
        java.time.LocalDate birth = new java.sql.Date(birthday.getTime()).toLocalDate();
        java.time.LocalDate now = java.time.LocalDate.now();
        int ageYears = java.time.Period.between(birth, now).getYears();
        return ageYears >= 0 ? ageYears : 0;
    }
    private String address;
    private String image;

    /** LAZY — load via {@code UserRepository} entity graphs when mapping DTOs. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private DoctorProfile doctorProfile;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private NurseProfile nurseProfile;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private PatientProfile patientProfile;

    @JsonIgnore
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring Security hasRole("ADMIN") expects authority "ROLE_ADMIN"
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return password;
    }

    @JsonIgnore
    @Override
    public String getUsername() {
        return email;
    }

    @JsonIgnore
    public boolean requiresMfa() {
        return mfaEnabled && role != null && role != Role.PATIENT;
    }
}
