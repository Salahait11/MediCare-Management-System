package com.hms.projectSpringBoot.hospital.entity;

import java.util.Locale;

public enum BillStatus {
    DRAFT,
    PENDING,
    PAID,
    ISSUED;

    public static BillStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "DRAFT" -> DRAFT;
            case "PENDING" -> PENDING;
            case "PAID" -> PAID;
            case "ISSUED" -> ISSUED;
            default -> throw new IllegalArgumentException("Unsupported bill status: " + value);
        };
    }
}