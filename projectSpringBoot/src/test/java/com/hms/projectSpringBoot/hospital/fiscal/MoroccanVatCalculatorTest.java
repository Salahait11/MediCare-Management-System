package com.hms.projectSpringBoot.hospital.fiscal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoroccanVatCalculatorTest {

    @Test
    void fromTtc_20_percent() {
        var b = MoroccanVatCalculator.fromTtc(120, 20);
        assertEquals(100, b.ht());
        assertEquals(20, b.tva());
        assertEquals(120, b.ttc());
        assertEquals(20, b.ratePercent());
    }

    @Test
    void fromHt_20_percent() {
        var b = MoroccanVatCalculator.fromHt(100, 20);
        assertEquals(100, b.ht());
        assertEquals(20, b.tva());
        assertEquals(120, b.ttc());
    }

    @Test
    void zeroRate() {
        var b = MoroccanVatCalculator.fromTtc(50, 0);
        assertEquals(50, b.ht());
        assertEquals(0, b.tva());
        assertEquals(50, b.ttc());
    }

    @Test
    void rejectsInvalidRate() {
        assertThrows(IllegalArgumentException.class, () -> MoroccanVatCalculator.fromHt(100, 15));
    }
}
