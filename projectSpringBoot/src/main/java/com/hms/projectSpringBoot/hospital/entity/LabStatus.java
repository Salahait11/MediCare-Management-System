package com.hms.projectSpringBoot.hospital.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LabStatus {

    PENDING("PENDING", "En attente", "Pending", 0),
    COLLECTED("COLLECTED", "Prélevé", "Collected", 10),
    IN_PROGRESS("IN_PROGRESS", "En cours d'analyse", "In Progress", 20),
    COMPLETED("COMPLETED", "Terminé", "Completed", 30),
    VALIDATED("VALIDATED", "Validé", "Validated", 40),
    CANCELLED("CANCELLED", "Annulé", "Cancelled", 50);

    private final String value;
    private final String labelFr;
    private final String labelEn;
    private final int sortOrder;

    public static LabStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        for (LabStatus s : values()) {
            if (s.value.equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        return PENDING;
    }
}