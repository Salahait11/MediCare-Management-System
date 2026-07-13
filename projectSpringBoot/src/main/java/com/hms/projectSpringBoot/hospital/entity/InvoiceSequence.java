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
@Builder
@Table(name = "invoice_sequences", uniqueConstraints = {
    @UniqueConstraint(name = "uk_invoice_seq_tenant_year_prefix", columnNames = {"tenant_id", "series_year", "prefix"})
}, indexes = {
    @Index(name = "idx_invoice_sequences_tenant", columnList = "tenant_id")
})
public class InvoiceSequence extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "series_year", nullable = false)
    private int seriesYear;

    @Column(nullable = false, length = 20)
    private String prefix = "FAC";

    @Column(name = "current_value", nullable = false)
    private long lastValue;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
