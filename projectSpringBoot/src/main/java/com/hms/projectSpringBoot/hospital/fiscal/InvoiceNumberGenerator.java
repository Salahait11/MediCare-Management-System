package com.hms.projectSpringBoot.hospital.fiscal;

import com.hms.projectSpringBoot.hospital.entity.InvoiceSequence;
import com.hms.projectSpringBoot.hospital.repository.InvoiceSequenceRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Continuous sequential invoice numbers per year: {@code PREFIX-YYYY-000001}.
 * Pessimistic lock guarantees uniqueness under concurrency.
 */
@Service
public class InvoiceNumberGenerator {

    private static final ZoneId CASABLANCA = ZoneId.of("Africa/Casablanca");

    private final InvoiceSequenceRepository sequenceRepository;

    public InvoiceNumberGenerator(InvoiceSequenceRepository sequenceRepository) {
        this.sequenceRepository = sequenceRepository;
    }

    @Transactional
    public String nextNumber(String prefix) {
        String p = (prefix == null || prefix.isBlank()) ? "FAC" : prefix.trim().toUpperCase();
        int year = LocalDate.now(CASABLANCA).getYear();

        InvoiceSequence seq = sequenceRepository.findForUpdate(year, p)
                .orElseGet(() -> {
                    InvoiceSequence created = InvoiceSequence.builder()
                            .seriesYear(year)
                            .prefix(p)
                            .lastValue(0L)
                            .updatedAt(LocalDateTime.now(CASABLANCA))
                            .build();
                        created.setTenantId(currentTenantId());
                    return sequenceRepository.saveAndFlush(created);
                });

        // Re-lock if just created without lock in rare race — find again
        seq = sequenceRepository.findForUpdate(year, p).orElse(seq);
        long next = seq.getLastValue() + 1;
        seq.setLastValue(next);
        seq.setUpdatedAt(LocalDateTime.now(CASABLANCA));
        sequenceRepository.save(seq);

        return String.format("%s-%d-%06d", p, year, next);
    }

    private String currentTenantId() {
        return SecurityUtils.currentTenantId(SecurityUtils.currentUser());
    }
}
