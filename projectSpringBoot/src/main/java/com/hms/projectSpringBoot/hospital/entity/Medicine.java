package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
        @Index(name = "idx_medicines_name", columnList = "medicineName")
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

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** LAZY — entity graph on MedicineRepository when needed for DTOs. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_id")
    private Manufacturer manufacturer;

//    @ManyToOne(fetch = FetchType.EAGER)
//    @JoinColumn(name = "prescription_id")
//    private Prescription prescription;

}
