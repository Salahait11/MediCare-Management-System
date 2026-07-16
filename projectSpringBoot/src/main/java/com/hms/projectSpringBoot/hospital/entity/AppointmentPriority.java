package com.hms.projectSpringBoot.hospital.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum AppointmentPriority {
    NORMAL("NORMAL"),
    URGENT("URGENT"),
    VERY_URGENT("VERY_URGENT");

    private final String value;

    AppointmentPriority(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static AppointmentPriority fromValue(String value) {
        if (value == null) {
            return NORMAL;
        }
        for (AppointmentPriority priority : values()) {
            if (priority.value.equalsIgnoreCase(value)) {
                return priority;
            }
        }
        return NORMAL;
    }

    public int getSortOrder() {
        return switch (this) {
            case VERY_URGENT -> 0;
            case URGENT -> 1;
            case NORMAL -> 2;
        };
    }

    public String getDisplayColor() {
        return switch (this) {
            case VERY_URGENT -> "#dc2626"; // red-600
            case URGENT -> "#f97316";      // orange-500
            case NORMAL -> "#3b82f6";      // blue-500
        };
    }

    public String getDisplayIcon() {
        return switch (this) {
            case VERY_URGENT -> "pi pi-exclamation-triangle";
            case URGENT -> "pi pi-exclamation-circle";
            case NORMAL -> "pi pi-calendar";
        };
    }
}