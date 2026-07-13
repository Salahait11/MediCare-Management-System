package com.hms.projectSpringBoot.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {

    private String message;
    private Map<String, Object> data;
    private boolean successful = false;

    public ApiResponse(boolean successful) {
        this.successful = successful;
    }

    public ApiResponse(boolean isSuccessful, String message) {
        this.successful = isSuccessful;
        this.message = message;
    }

    public void setData(String key, Object value) {
        if (data == null) {
            data = new HashMap<>();
        }
        data.put(key, value);
    }

    public void success(String message) {
        this.successful = true;
        this.message = message;
    }

    public ApiResponse error(String message) {
        this.successful = false;
        setMessage(message);
        return this;
    }

    public void setMessage(String message) {
        this.message = sanitize(message);
    }

    private String sanitize(String message) {
        if (message == null || message.isBlank()) {
            return "Une erreur est survenue.";
        }
        String normalized = message.trim();
        String lower = normalized.toLowerCase(Locale.ROOT);
        boolean technical = normalized.contains("\n")
                || lower.contains("exception")
                || lower.contains("stack trace")
                || lower.contains("caused by")
                || lower.contains("org.")
                || lower.contains("java.")
                || lower.contains("jakarta.")
                || lower.contains("hibernate")
                || lower.contains("springframework")
                || lower.contains("sqlstate")
                || lower.contains("sql syntax")
                || lower.contains("error fetching")
                || lower.contains("failed to")
                || lower.contains("could not")
                || lower.contains("constraint violation");
        if (technical) {
            return "Une erreur est survenue. Veuillez réessayer.";
        }
        return normalized;
    }

}

