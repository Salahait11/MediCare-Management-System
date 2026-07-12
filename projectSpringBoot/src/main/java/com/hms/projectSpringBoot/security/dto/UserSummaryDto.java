package com.hms.projectSpringBoot.security.dto;

import com.hms.projectSpringBoot.security.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal user projection for nested relations (appointment doctor, bill patient, …).
 * Never includes password or UserDetails internals.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private String image;
    private String cell;
    private String doctorSpeciality;
}
