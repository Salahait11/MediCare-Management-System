package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bills", indexes = {
    @Index(name = "idx_bills_tenant", columnList = "tenant_id"),
        @Index(name = "idx_bills_patient", columnList = "patient_id"),
        @Index(name = "idx_bills_doctor", columnList = "doctor_id"),
        @Index(name = "idx_bills_pharmacist", columnList = "pharmacist_id"),
        @Index(name = "idx_bills_status", columnList = "status"),
        @Index(name = "idx_bills_invoice_date", columnList = "invoiceDate"),
        @Index(name = "idx_bills_patient_invoice", columnList = "patient_id,invoiceDate")
})
public class Bill extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * Legal sequential invoice number (e.g. FAC-2026-000123).
     * Assigned once at fiscal finalization — never reused.
     */
    @Column(name = "invoice_number", length = 40, unique = true)
    private String invoiceNumber;

    /** INVOICE or CREDIT_NOTE (avoir). */
    @Column(name = "invoice_type", length = 20)
    private String invoiceType = InvoiceType.INVOICE.name();

    /** Original invoice id when this bill is a credit note. */
    @Column(name = "related_invoice_id")
    private Long relatedInvoiceId;

    private String name;
    /** Phone as string (e.g. +212 6XX-XXXXXX). */
    @Column(length = 30)
    private String phone;
    private String email;
    private String address;
    private Date invoiceDate;
    /**
     * Legacy total (MAD whole dirhams) — kept for FE compatibility.
     * Prefer amountTtc after fiscal finalization.
     */
    private int totalAmount;
    private int amountPaid;
    private int balance;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BillStatus status = BillStatus.PENDING;
    private String description;
    /** ISO currency code — MAD for Morocco. Amounts are whole dirhams (not centimes). */
    @Column(length = 3)
    private String currency = "MAD";

    /** Hors taxes (MAD). */
    @Column(name = "amount_ht", nullable = false)
    private int amountHt;

    /** TVA rate percent (0, 7, 10, 14, 20). */
    @Column(name = "tva_rate", nullable = false)
    private int tvaRate = 20;

    /** Montant TVA (MAD). */
    @Column(name = "amount_tva", nullable = false)
    private int amountTva;

    /** TTC (MAD) — equals totalAmount when finalized. */
    @Column(name = "amount_ttc", nullable = false)
    private int amountTtc;

    /** Client ICE (B2B). */
    @Column(name = "client_ice", length = 15)
    private String clientIce;

    /** Client Identifiant Fiscal. */
    @Column(name = "client_if", length = 20)
    private String clientIf;

    /** Snapshot of seller legal mentions at issue time (immutable proof). */
    @Column(name = "seller_snapshot", length = 1500)
    private String sellerSnapshot;

    @Column(name = "fiscal_finalized", nullable = false)
    private boolean fiscalFinalized;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * ID of the Encounter that auto-generated this consultation invoice.
     * Null for pharmacy bills and manually created bills.
     */
    @Column(name = "encounter_id")
    private Long encounterId;

    /** LAZY — fetch plans on BillRepository for API mapping / IDOR checks. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private User doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pharmacist_id")
    private User pharmacist;

@ManyToMany(fetch = FetchType.LAZY)
    @org.hibernate.annotations.BatchSize(size = 25)
    private List<Medicine> medicineList = new ArrayList<>();

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @org.hibernate.annotations.BatchSize(size = 25)
    private List<BillPayment> payments = new ArrayList<>();

    // Helper methods for partial payments
    public int getTotalPaid() {
        return payments.stream()
            .filter(p -> p.getPaymentStatus() == PaymentStatus.CONFIRMED)
            .mapToInt(BillPayment::getAmount)
            .sum();
    }

    public int getRemainingBalance() {
        return amountTtc - getTotalPaid();
    }

    public boolean isFullyPaid() {
        return getRemainingBalance() <= 0;
    }

    public void addPayment(BillPayment payment) {
        payments.add(payment);
        payment.setBill(this);
        this.amountPaid = getTotalPaid();
        this.balance = getRemainingBalance();
        if (isFullyPaid()) {
            this.status = BillStatus.PAID;
        } else if (amountPaid > 0) {
            this.status = BillStatus.PARTIALLY_PAID;
        }
    }
}
