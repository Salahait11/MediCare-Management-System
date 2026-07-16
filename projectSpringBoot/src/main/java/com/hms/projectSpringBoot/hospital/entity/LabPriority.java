package com.hms.projectSpringBoot.hospital.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LabPriority {
    NORMAL("NORMAL"),
    URGENT("URGENT"),
    CRITICAL("CRITICAL");

    private final String value;

    LabPriority(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static LabPriority fromValue(String value) {
        if (value == null) {
            return NORMAL;
        }
        for (LabPriority p : values()) {
            if (p.value.equalsIgnoreCase(value)) {
                return p;
            }
        }
        return NORMAL;
    }

    public int getSortOrder() {
        return switch (this) {
            case CRITICAL -> 0;
            case URGENT -> 1;
            case NORMAL -> 2;
        };
    }
}