package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.User;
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
@Table(name = "reports", indexes = {
    @Index(name = "idx_reports_tenant", columnList = "tenant_id")
})
public class Report extends TenantScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reportName;
    private String description;
    private String sampleId;
    private String reportResult;
    private String interpretation;

    @Column(length = 30)
    private String status;

    /** LAZY — ReportRepository entity graphs. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id")
    private TestEntity testEntity;

    private LocalDateTime testDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
