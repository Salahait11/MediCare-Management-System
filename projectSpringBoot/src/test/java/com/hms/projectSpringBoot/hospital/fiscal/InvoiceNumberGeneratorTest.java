package com.hms.projectSpringBoot.hospital.fiscal;

import com.hms.projectSpringBoot.hospital.entity.InvoiceSequence;
import com.hms.projectSpringBoot.hospital.repository.InvoiceSequenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceNumberGeneratorTest {

    @Mock InvoiceSequenceRepository sequenceRepository;
    @InjectMocks InvoiceNumberGenerator generator;

    @Test
    void nextNumberIncrementsAndFormats() {
        int year = LocalDate.now(ZoneId.of("Africa/Casablanca")).getYear();
        InvoiceSequence seq = InvoiceSequence.builder()
                .id(1L)
                .seriesYear(year)
                .prefix("FAC")
                .lastValue(41L)
                .build();
        when(sequenceRepository.findForUpdate(year, "FAC")).thenReturn(Optional.of(seq));
        when(sequenceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String n1 = generator.nextNumber("FAC");
        assertEquals(String.format("FAC-%d-000042", year), n1);
        assertEquals(42L, seq.getLastValue());

        String n2 = generator.nextNumber("fac");
        assertEquals(String.format("FAC-%d-000043", year), n2);
    }

    @Test
    void createsSequenceWhenMissing() {
        int year = LocalDate.now(ZoneId.of("Africa/Casablanca")).getYear();
        when(sequenceRepository.findForUpdate(year, "FAC"))
                .thenReturn(Optional.empty())
                .thenAnswer(inv -> {
                    InvoiceSequence s = InvoiceSequence.builder()
                            .seriesYear(year).prefix("FAC").lastValue(0L).build();
                    return Optional.of(s);
                });
        when(sequenceRepository.saveAndFlush(any())).thenAnswer(inv -> {
            InvoiceSequence s = inv.getArgument(0);
            s.setId(9L);
            return s;
        });
        when(sequenceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String num = generator.nextNumber("FAC");
        assertTrue(num.matches("FAC-" + year + "-000001"));
        verify(sequenceRepository, atLeastOnce()).saveAndFlush(any());
    }
}
