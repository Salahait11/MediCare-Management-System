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
@Table(name = "medicines", indexes = {
    @Index(name = "idx_medicines_tenant", columnList = "tenant_id"),
        @Index(name = "idx_medicines_manufacturer", columnList = "manufacturer_id"),
        @Index(name = "idx_medicines_stock", columnList = "stock"),
        @Index(name = "idx_medicines_name", columnList = "medicineName"),
        @Index(name = "idx_medicines_expiry", columnList = "expiryDate")
})
public class Medicine extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String medicineName;
    private String dosageForm;
    private String instructions;
    private String medicineStrength;
    private int price;
    private int stock;

    /** Lot/batch number for traceability */
    @Column(name = "lot_number", length = 50)
    private String lotNumber;

    /** Expiration date */
    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    /** Supplier/vendor name */
    @Column(name = "supplier_name", length = 100)
    private String supplierName;

    /** Supplier contact/reference */
    @Column(name = "supplier_ref", length = 100)
    private String supplierRef;

    /** Purchase price per unit */
    @Column(name = "purchase_price")
    private int purchasePrice;

    /** Minimum stock threshold for alerts */
    @Column(name = "min_stock_threshold")
    private int minStockThreshold = 10;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** LAZY — entity graph on MedicineRepository when needed for DTOs. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_id")
    private Manufacturer manufacturer;

    // Helper methods
    public boolean isLowStock() {
        return stock <= minStockThreshold;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isExpiringSoon(int days) {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now().plusDays(days));
    }

    public int getDaysUntilExpiry() {
        if (expiryDate == null) return Integer.MAX_VALUE;
        return (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }
}