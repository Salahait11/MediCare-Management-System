package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "medicine_lots", indexes = {
    @Index(name = "idx_lot_tenant", columnList = "tenant_id"),
    @Index(name = "idx_lot_medicine", columnList = "medicine_id"),
    @Index(name = "idx_lot_number", columnList = "lotNumber"),
    @Index(name = "idx_lot_expiry", columnList = "expiryDate"),
    @Index(name = "idx_lot_supplier", columnList = "supplierName")
})
public class MedicineLot extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    /** Lot/batch number */
    @Column(name = "lot_number", length = 50, nullable = false)
    private String lotNumber;

    /** Expiration date */
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    /** Quantity received in this lot */
    @Column(name = "quantity_received", nullable = false)
    private int quantityReceived;

    /** Current remaining quantity */
    @Column(name = "quantity_remaining", nullable = false)
    private int quantityRemaining;

    /** Purchase price per unit for this lot */
    @Column(name = "purchase_price")
    private int purchasePrice;

    /** Selling price per unit for this lot (can override medicine price) */
    @Column(name = "selling_price")
    private int sellingPrice;

    /** Supplier name */
    @Column(name = "supplier_name", length = 100)
    private String supplierName;

    /** Supplier contact/reference */
    @Column(name = "supplier_ref", length = 100)
    private String supplierRef;

    /** Received date */
    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate = LocalDate.now();

    /** Notes */
    @Column(name = "notes", length = 500)
    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Helper methods
    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public boolean isExpiringSoon(int days) {
        return expiryDate.isBefore(LocalDate.now().plusDays(days));
    }

    public int getDaysUntilExpiry() {
        return (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    public double getUsagePercentage() {
        if (quantityReceived == 0) return 0;
        return ((double) (quantityReceived - quantityRemaining) / quantityReceived) * 100;
    }
}