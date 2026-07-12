package com.hms.projectSpringBoot.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicineResponseDto {
    private Long id;
    private String medicineName;
    private String dosageForm;
    private String instructions;
    private String medicineStrength;
    private int price;
    private int stock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ManufacturerSummaryDto manufacturer;
}
