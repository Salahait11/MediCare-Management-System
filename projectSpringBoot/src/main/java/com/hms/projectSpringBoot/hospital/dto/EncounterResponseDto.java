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

    /** ID of the auto-generated consultation invoice (set when status = COMPLETED). */
    private Long invoiceId;
    /** Sequential fiscal number of the auto-generated invoice (e.g. FAC-2026-000001). */
    private String invoiceNumber;
    /** TVA breakdown fields of the linked invoice. */
    private Integer invoiceAmountHt;
    private Integer invoiceTvaRate;
    private Integer invoiceAmountTva;
    private Integer invoiceAmountTtc;
    private String invoiceStatus;
}
