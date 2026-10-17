package com.post.automation.automateposhantracker.model;

public enum Gender {
    MALE,
    FEMALE;

    public static Gender fromString(String text) {
        if (text == null || text.isBlank()) {
            return MALE; // Default fallback
        }
        String clean = text.trim().toUpperCase();
        if (clean.startsWith("F") || clean.contains("GIRL") || clean.contains("FEMALE")) {
            return FEMALE;
        }
        return MALE;
    }
}
