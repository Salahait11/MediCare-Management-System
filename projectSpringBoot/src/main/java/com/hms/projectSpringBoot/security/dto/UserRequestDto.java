package com.hms.projectSpringBoot.security.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hms.projectSpringBoot.security.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * API write model for user create/update.
 * Role on public registration is ignored server-side (forced PATIENT).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank
    @Email
    private String email;

    /** Write-only — never returned in responses. */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(min = 6, max = 100)
    private String password;

    private String cell;
    private String cin;
    private String amoNumber;
    private String preferredLanguage;
    private Integer age;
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
    /** Preferred over nested entity graph. */
    private Integer departmentId;
    private Role role;
}
