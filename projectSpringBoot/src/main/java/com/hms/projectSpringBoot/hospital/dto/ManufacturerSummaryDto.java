package com.hms.projectSpringBoot.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManufacturerSummaryDto {
    private Long id;
    private String manufacturerName;
    private String address;
    private String contactNumber;
    private String email;
}
