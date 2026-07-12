package com.hms.projectSpringBoot.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FiscalProfileDto {
    private Long id;
    private String legalName;
    private String tradeName;
    private String ice;
    private String ifTaxId;
    private String rc;
    private String patente;
    private String cnss;
    private String addressLine;
    private String city;
    private String postalCode;
    private String country;
    private String phone;
    private String email;
    private String website;
    private Integer capitalMad;
    private int defaultTvaRate;
    private String invoicePrefix;
    private String legalFooter;
    private String bankRib;
    private String bankName;
    private String currency;
    private boolean active;
}
