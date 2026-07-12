package com.hms.projectSpringBoot.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
}
