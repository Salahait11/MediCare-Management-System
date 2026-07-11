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

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @Column(unique = true)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /** Phone number as string (e.g. +212 6XX-XXXXXX). Never use int. */
    @Column(length = 30)
    private String cell;

    /** Moroccan national ID (CIN), e.g. AB123456 */
    @Column(length = 20)
    private String cin;

    /** Optional AMO / CNSS coverage number */
    @Column(length = 40)
    private String amoNumber;

    /** Preferred UI language: fr | en */
    @Column(length = 5)
    private String preferredLanguage = "fr";

    private int age;
    private String gender;
    private Date birthday;
    private String address;
    private String image;

    private String doctorDegree;
    private String doctorSpeciality;
    private String doctorLicense;

    private String nurseDegree;
    private String nurseSpeciality;
    private String nurseLicense;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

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
}
