package com.hms.projectSpringBoot.hospital.fiscal;

import java.util.Set;

/**
 * VAT (TVA) helpers for Morocco — amounts in whole MAD (dirhams).
 * Common rates: 0 %, 7 %, 10 %, 14 %, 20 %.
 */
public final class MoroccanVatCalculator {

    public static final Set<Integer> ALLOWED_RATES = Set.of(0, 7, 10, 14, 20);

    private MoroccanVatCalculator() {
    }

    public static int normalizeRate(Integer rate, int defaultRate) {
        int r = rate != null ? rate : defaultRate;
        if (!ALLOWED_RATES.contains(r)) {
            throw new IllegalArgumentException(
                    "TVA rate must be one of " + ALLOWED_RATES + " (got " + r + ")");
        }
        return r;
    }

    /**
     * Given TTC (all taxes included) and rate, split HT / TVA / TTC.
     * HT = round(TTC * 100 / (100+rate)), TVA = TTC - HT.
     */
    public static VatBreakdown fromTtc(int ttcMad, int tvaRatePercent) {
        if (ttcMad < 0) {
            throw new IllegalArgumentException("TTC must be >= 0");
        }
        int rate = normalizeRate(tvaRatePercent, 20);
        if (rate == 0) {
            return new VatBreakdown(ttcMad, ttcMad, 0, 0);
        }
        int ht = (int) Math.round(ttcMad * 100.0 / (100.0 + rate));
        int tva = ttcMad - ht;
        return new VatBreakdown(ttcMad, ht, tva, rate);
    }

    /**
     * Given HT and rate, compute TVA and TTC.
     * TVA = round(HT * rate / 100), TTC = HT + TVA.
     */
    public static VatBreakdown fromHt(int htMad, int tvaRatePercent) {
        if (htMad < 0) {
            throw new IllegalArgumentException("HT must be >= 0");
        }
        int rate = normalizeRate(tvaRatePercent, 20);
        int tva = (int) Math.round(htMad * rate / 100.0);
        int ttc = htMad + tva;
        return new VatBreakdown(ttc, htMad, tva, rate);
    }

    public record VatBreakdown(int ttc, int ht, int tva, int ratePercent) {
    }
}
