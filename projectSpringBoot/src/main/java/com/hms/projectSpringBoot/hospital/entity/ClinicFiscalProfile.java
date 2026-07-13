package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Moroccan legal identity of the clinic as invoice issuer (émetteur).
 * Required mentions: ICE, IF, RC, address, TVA rate, sequential invoice series.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "clinic_fiscal_profile", indexes = {
    @Index(name = "idx_clinic_fiscal_profile_tenant", columnList = "tenant_id")
})
public class ClinicFiscalProfile extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "legal_name", nullable = false)
    private String legalName;

    @Column(name = "trade_name")
    private String tradeName;

    /** Identifiant Commun de l'Entreprise — 15 characters. */
    @Column(nullable = false, length = 15)
    private String ice;

    @Column(name = "if_tax_id", length = 20)
    private String ifTaxId;

    @Column(length = 40)
    private String rc;

    @Column(length = 40)
    private String patente;

    @Column(length = 40)
    private String cnss;

    @Column(name = "address_line", nullable = false, length = 500)
    private String addressLine;

    @Column(nullable = false, length = 100)
    private String city = "Casablanca";

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(nullable = false, length = 80)
    private String country = "Maroc";

    @Column(length = 30)
    private String phone;

    @Column(length = 255)
    private String email;

    @Column(length = 255)
    private String website;

    @Column(name = "capital_mad")
    private Integer capitalMad;

    /** Default VAT % for invoices (0, 7, 10, 14, 20). */
    @Column(name = "default_tva_rate", nullable = false)
    private int defaultTvaRate = 20;

    @Column(name = "invoice_prefix", nullable = false, length = 20)
    private String invoicePrefix = "FAC";

    @Column(name = "legal_footer", length = 1000)
    private String legalFooter;

    @Column(name = "bank_rib", length = 64)
    private String bankRib;

    @Column(name = "bank_name", length = 120)
    private String bankName;

    @Column(nullable = false, length = 3)
    private String currency = "MAD";

    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
