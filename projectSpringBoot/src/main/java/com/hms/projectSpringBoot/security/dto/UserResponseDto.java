package com.hms.projectSpringBoot.security.dto;

import com.hms.projectSpringBoot.hospital.dto.DepartmentSummaryDto;
import com.hms.projectSpringBoot.security.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * API response for a user. Password is intentionally absent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    private Long id;
    private String name;
    private String email;
    private String cell;
    private String cin;
    private String amoNumber;
    private String preferredLanguage;
    private int age;
    private String gender;
    private Date birthday;
    private String address;
    private String image;
    private boolean mfaEnabled;
    private String doctorDegree;
    private String doctorSpeciality;
    private String doctorLicense;
    private String nurseDegree;
    private String nurseSpeciality;
    private String nurseLicense;
    private DepartmentSummaryDto department;
    private Role role;
}
