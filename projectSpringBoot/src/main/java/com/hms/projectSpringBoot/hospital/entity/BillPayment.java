package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bill_payments", indexes = {
    @Index(name = "idx_payment_bill", columnList = "bill_id"),
    @Index(name = "idx_payment_tenant", columnList = "tenant_id"),
    @Index(name = "idx_payment_date", columnList = "paymentDate")
})
public class BillPayment extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    /** Amount paid in this installment (MAD) */
    @Column(name = "amount", nullable = false)
    private int amount;

    /** Payment method: CASH, CARD, TRANSFER, CHECK, INSURANCE, PARTIAL */
    @Column(name = "payment_method", length = 30)
    private String paymentMethod = "CASH";

    /** Reference number (check #, transaction ID, etc.) */
    @Column(name = "reference", length = 100)
    private String reference;

    /** Payment date */
    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate = LocalDateTime.now();

    /** Who recorded the payment */
    @Column(name = "recorded_by", length = 50)
    private String recordedBy;

    /** Notes */
    @Column(name = "notes", length = 500)
    private String notes;

    /** Payment status: PENDING, CONFIRMED, REFUNDED, FAILED */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.CONFIRMED;
}