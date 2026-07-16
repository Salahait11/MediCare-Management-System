package com.hms.projectSpringBoot.hospital.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AppointmentStatus {

    PENDING("PENDING", "En attente", "Pending", 0),
    CONFIRMED("CONFIRMED", "Confirmé", "Confirmed", 10),
    ARRIVED("ARRIVED", "Arrivé", "Arrived", 20),
    WAITING("WAITING", "En salle d'attente", "Waiting", 30),
    IN_CONSULTATION("IN_CONSULTATION", "En consultation", "In Consultation", 40),
    COMPLETED("COMPLETED", "Terminé", "Completed", 50),
    LATE("LATE", "En retard", "Late", 60),
    NO_SHOW("NO_SHOW", "Absent", "No Show", 70),
    CANCELLED("CANCELLED", "Annulé", "Cancelled", 80);

    private final String value;
    private final String labelFr;
    private final String labelEn;
    private final int sortOrder;

    public static AppointmentStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        for (AppointmentStatus s : values()) {
            if (s.value.equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        return PENDING;
    }

    public static AppointmentStatus getDefault() {
        return PENDING;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED || this == NO_SHOW;
    }

    public boolean isActive() {
        return !isTerminal();
    }

    public boolean canTransitionTo(AppointmentStatus next) {
        if (this == next) return true;

        return switch (this) {
            case PENDING -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == ARRIVED || next == CANCELLED || next == LATE || next == NO_SHOW;
            case ARRIVED -> next == WAITING || next == CANCELLED;
            case WAITING -> next == IN_CONSULTATION || next == CANCELLED || next == LATE || next == NO_SHOW;
            case IN_CONSULTATION -> next == COMPLETED || next == CANCELLED;
            case LATE -> next == ARRIVED || next == NO_SHOW || next == CANCELLED;
            case NO_SHOW -> next == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    public String getLabelFr() {
        return labelFr;
    }

    public String getLabelEn() {
        return labelEn;
    }
}