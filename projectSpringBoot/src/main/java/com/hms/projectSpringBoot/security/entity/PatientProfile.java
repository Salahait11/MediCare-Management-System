package com.hms.projectSpringBoot.security.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Role-specific fields for {@link Role#PATIENT} users (CIN, AMO/CNSS).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "patient_profiles", indexes = {
        @Index(name = "idx_patient_profiles_cin", columnList = "cin")
})
public class PatientProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    /** Moroccan national ID (CIN), e.g. AB123456 */
    @Column(length = 20)
    private String cin;

    /** Optional AMO / CNSS coverage number */
    @Column(name = "amo_number", length = 40)
    private String amoNumber;

    public static PatientProfile of(User user, String cin, String amoNumber) {
        PatientProfile p = new PatientProfile();
        p.setUser(user);
        p.setCin(cin);
        p.setAmoNumber(amoNumber);
        return p;
    }
}
