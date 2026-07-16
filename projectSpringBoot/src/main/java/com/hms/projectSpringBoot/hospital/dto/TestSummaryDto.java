package com.hms.projectSpringBoot.hospital.dto;

import com.hms.projectSpringBoot.hospital.entity.LabPriority;
import com.hms.projectSpringBoot.hospital.entity.LabStatus;
import com.hms.projectSpringBoot.security.dto.UserSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestSummaryDto {
    private Long id;
    private String testName;
    private String description;
    private String result;
    private String instructions;
    private LabStatus status;
    private LabPriority priority;
    private UserSummaryDto patient;
    private UserSummaryDto doctor;
    private UserSummaryDto labTechnician;
    private LocalDateTime collectedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime validatedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
