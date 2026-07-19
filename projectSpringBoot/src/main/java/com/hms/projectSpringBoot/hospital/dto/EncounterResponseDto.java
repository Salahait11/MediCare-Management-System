package com.hms.projectSpringBoot.hospital.dto;

import com.hms.projectSpringBoot.hospital.entity.EncounterStatus;
import com.hms.projectSpringBoot.hospital.entity.EncounterType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EncounterResponseDto {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private Long appointmentId;
    private LocalDateTime encounterDate;
    private EncounterStatus status;
    private EncounterType type;
    private String notes;
    private String diagnosis;
}
