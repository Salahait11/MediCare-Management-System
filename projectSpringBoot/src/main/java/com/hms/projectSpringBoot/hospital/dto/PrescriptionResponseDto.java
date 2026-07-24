package com.hms.projectSpringBoot.hospital.dto;

import com.hms.projectSpringBoot.security.dto.UserSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionResponseDto {
    private long id;
    private Date prescriptionDate;
    private String notes;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserSummaryDto doctor;
    private UserSummaryDto patient;
    private List<MedicineResponseDto> medicines;
    private List<TestSummaryDto> testEntityList;
}
