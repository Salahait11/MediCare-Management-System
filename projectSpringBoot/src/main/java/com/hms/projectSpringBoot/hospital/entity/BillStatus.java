package com.hms.projectSpringBoot.hospital.entity;

import java.util.Locale;

public enum BillStatus {
    DRAFT,
    PENDING,
    PARTIALLY_PAID,
    PAID,
    REFUNDED,
    ISSUED;

    public static BillStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "DRAFT" -> DRAFT;
            case "PENDING" -> PENDING;
            case "PARTIALLY_PAID" -> PARTIALLY_PAID;
            case "PAID" -> PAID;
            case "REFUNDED" -> REFUNDED;
            case "ISSUED" -> ISSUED;
            default -> throw new IllegalArgumentException("Unsupported bill status: " + value);
        };
    }

    public boolean isPaidOrPartial() {
        return this == PAID || this == PARTIALLY_PAID;
    }

    public boolean isTerminal() {
        return this == PAID || this == REFUNDED;
    }
}