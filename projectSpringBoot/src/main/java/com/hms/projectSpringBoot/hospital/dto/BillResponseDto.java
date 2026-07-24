package com.hms.projectSpringBoot.hospital.dto;

import com.hms.projectSpringBoot.security.dto.UserSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillResponseDto {
    private long id;
    private String invoiceNumber;
    private String invoiceType;
    private Long relatedInvoiceId;
    /** ID of the linked encounter (non-null for auto-generated consultation invoices). */
    private Long encounterId;
    private String name;
    private String phone;
    private String email;
    private String address;
    private Date invoiceDate;
    private int totalAmount;
    private int amountPaid;
    private int balance;
    private String status;
    private String description;
    private String currency;
    private int amountHt;
    private int tvaRate;
    private int amountTva;
    private int amountTtc;
    private String clientIce;
    private String clientIf;
    private String sellerSnapshot;
    private boolean fiscalFinalized;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserSummaryDto patient;
    private UserSummaryDto doctor;
    private UserSummaryDto pharmacist;
    private List<MedicineResponseDto> medicineList;
}
