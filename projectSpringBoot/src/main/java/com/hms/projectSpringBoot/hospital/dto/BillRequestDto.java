package com.hms.projectSpringBoot.hospital.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BillRequestDto {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private Date invoiceDate;
    private Integer totalAmount;
    private Integer amountPaid;
    private Integer balance;
    private String status;
    private String description;
    private String currency;
    /** Optional VAT rate override (0,7,10,14,20). */
    private Integer tvaRate;
    private String clientIce;
    private String clientIf;
    /** When true (default), totalAmount is treated as TTC for fiscal split. */
    private Boolean amountIsTtc;
    /** When true (default), assign sequential invoice number + HT/TVA/TTC. */
    private Boolean finalizeFiscal;
    private Long patientId;
    private Long doctorId;
    private Long pharmacistId;
    private List<Long> medicineIds;
    /** Nested FE compatibility */
    private IdRef patient;
    private IdRef doctor;
    private IdRef pharmacist;
    private List<IdRef> medicineList;

    public Long resolvePatientId() {
        return patientId != null ? patientId : (patient != null ? patient.getId() : null);
    }

    public Long resolveDoctorId() {
        return doctorId != null ? doctorId : (doctor != null ? doctor.getId() : null);
    }

    public Long resolvePharmacistId() {
        return pharmacistId != null ? pharmacistId : (pharmacist != null ? pharmacist.getId() : null);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IdRef {
        private Long id;
    }
}
