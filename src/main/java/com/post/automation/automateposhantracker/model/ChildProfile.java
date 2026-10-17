package com.post.automation.automateposhantracker.model;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChildProfile {

    private static final Pattern YEARS_MONTHS_PATTERN = Pattern.compile("(\\d+)\\s*[Yy](?:ears?)?(?:\\s*(\\d+)\\s*[Mm](?:onths?)?)?");
    private static final Pattern MONTHS_ONLY_PATTERN = Pattern.compile("(\\d+)\\s*[Mm](?:onths?)?");
    private static final Pattern NUMERIC_ONLY_PATTERN = Pattern.compile("^\\s*(\\d+)\\s*$");

    private String name;
    private Gender gender;
    private int ageMonths;
    private BigDecimal previousHeight;
    private BigDecimal previousWeight;

    public ChildProfile() {
    }

    public ChildProfile(String name, Gender gender, int ageMonths) {
        this.name = name;
        this.gender = gender;
        this.ageMonths = ageMonths;
    }

    public static ChildProfile parseFromCardContentDesc(String contentDesc) {
        if (contentDesc == null || contentDesc.isBlank()) {
            return new ChildProfile("Unknown", Gender.MALE, 36);
        }

        // Example: "Vashnavi Kumari, Gender, Age, F, 4Y 8M"
        // or "Rudra Kumar, Gender, Age, M, 4Y 6M"
        String[] parts = contentDesc.split(",");
        String name = parts.length > 0 ? parts[0].trim() : "Unknown";
        
        Gender gender = Gender.MALE;
        int ageMonths = 36; // Default to 3 years if not parsed

        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.equalsIgnoreCase("F") || part.equalsIgnoreCase("Female")) {
                gender = Gender.FEMALE;
            } else if (part.equalsIgnoreCase("M") || part.equalsIgnoreCase("Male")) {
                gender = Gender.MALE;
            }

            int parsedAge = parseAgeInMonths(part);
            if (parsedAge > 0) {
                ageMonths = parsedAge;
            }
        }

        ChildProfile profile = new ChildProfile(name, gender, ageMonths);
        return profile;
    }

    public static int parseAgeInMonths(String ageStr) {
        if (ageStr == null || ageStr.isBlank()) {
            return 0;
        }
        String trimmed = ageStr.trim();

        Matcher ymMatcher = YEARS_MONTHS_PATTERN.matcher(trimmed);
        if (ymMatcher.find()) {
            int years = Integer.parseInt(ymMatcher.group(1));
            int months = ymMatcher.group(2) != null ? Integer.parseInt(ymMatcher.group(2)) : 0;
            return (years * 12) + months;
        }

        Matcher mMatcher = MONTHS_ONLY_PATTERN.matcher(trimmed);
        if (mMatcher.find()) {
            return Integer.parseInt(mMatcher.group(1));
        }

        Matcher numMatcher = NUMERIC_ONLY_PATTERN.matcher(trimmed);
        if (numMatcher.find()) {
            return Integer.parseInt(numMatcher.group(1));
        }

        return 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public int getAgeMonths() {
        return ageMonths;
    }

    public void setAgeMonths(int ageMonths) {
        this.ageMonths = ageMonths;
    }

    public BigDecimal getPreviousHeight() {
        return previousHeight;
    }

    public void setPreviousHeight(BigDecimal previousHeight) {
        this.previousHeight = previousHeight;
    }

    public BigDecimal getPreviousWeight() {
        return previousWeight;
    }

    public void setPreviousWeight(BigDecimal previousWeight) {
        this.previousWeight = previousWeight;
    }

    @Override
    public String toString() {
        return "ChildProfile{" +
                "name='" + name + '\'' +
                ", gender=" + gender +
                ", ageMonths=" + ageMonths + " (" + (ageMonths / 12) + "Y " + (ageMonths % 12) + "M)" +
                ", previousHeight=" + previousHeight +
                ", previousWeight=" + previousWeight +
                '}';
    }
}
