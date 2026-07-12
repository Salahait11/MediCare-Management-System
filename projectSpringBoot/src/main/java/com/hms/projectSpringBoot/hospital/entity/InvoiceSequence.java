package com.hms.projectSpringBoot.hospital.entity;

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
        @UniqueConstraint(name = "uk_invoice_seq_year_prefix", columnNames = {"series_year", "prefix"})
})
public class InvoiceSequence {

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
