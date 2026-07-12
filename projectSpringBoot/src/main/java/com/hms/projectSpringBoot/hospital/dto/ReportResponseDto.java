package com.hms.projectSpringBoot.hospital.dto;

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
public class ReportResponseDto {
    private Long id;
    private String reportName;
    private String description;
    private String sampleId;
    private String reportResult;
    private String interpretation;
    private UserSummaryDto patient;
    private TestSummaryDto testEntity;
    private LocalDateTime testDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
