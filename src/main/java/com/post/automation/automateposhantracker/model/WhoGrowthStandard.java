package com.post.automation.automateposhantracker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class WhoGrowthStandard {

    private final int ageMonths;
    private final Gender gender;
    
    // Weight-for-age in Kilograms (kg)
    private final double weightMinus3SD;
    private final double weightMinus2SD; // Underweight threshold
    private final double weightMinus1SD;
    private final double weightMedian;   // Normal median
    private final double weightPlus1SD;
    private final double weightPlus2SD;  // Overweight threshold
    private final double weightPlus3SD;

    // Height/Length-for-age in Centimeters (cm)
    private final double heightMinus3SD;
    private final double heightMinus2SD; // Stunted threshold
    private final double heightMinus1SD;
    private final double heightMedian;   // Normal median
    private final double heightPlus1SD;
    private final double heightPlus2SD;  // Tall threshold
    private final double heightPlus3SD;

    public WhoGrowthStandard(int ageMonths, Gender gender,
                             double weightMinus3SD, double weightMinus2SD, double weightMinus1SD,
                             double weightMedian, double weightPlus1SD, double weightPlus2SD, double weightPlus3SD,
                             double heightMinus3SD, double heightMinus2SD, double heightMinus1SD,
                             double heightMedian, double heightPlus1SD, double heightPlus2SD, double heightPlus3SD) {
        this.ageMonths = ageMonths;
        this.gender = gender;
        this.weightMinus3SD = weightMinus3SD;
        this.weightMinus2SD = weightMinus2SD;
        this.weightMinus1SD = weightMinus1SD;
        this.weightMedian = weightMedian;
        this.weightPlus1SD = weightPlus1SD;
        this.weightPlus2SD = weightPlus2SD;
        this.weightPlus3SD = weightPlus3SD;
        this.heightMinus3SD = heightMinus3SD;
        this.heightMinus2SD = heightMinus2SD;
        this.heightMinus1SD = heightMinus1SD;
        this.heightMedian = heightMedian;
        this.heightPlus1SD = heightPlus1SD;
        this.heightPlus2SD = heightPlus2SD;
        this.heightPlus3SD = heightPlus3SD;
    }

    public int getAgeMonths() {
        return ageMonths;
    }

    public Gender getGender() {
        return gender;
    }

    public double getWeightMinus3SD() {
        return weightMinus3SD;
    }

    public double getWeightMinus2SD() {
        return weightMinus2SD;
    }

    public double getWeightMinus1SD() {
        return weightMinus1SD;
    }

    public double getWeightMedian() {
        return weightMedian;
    }

    public double getWeightPlus1SD() {
        return weightPlus1SD;
    }

    public double getWeightPlus2SD() {
        return weightPlus2SD;
    }

    public double getWeightPlus3SD() {
        return weightPlus3SD;
    }

    public double getHeightMinus3SD() {
        return heightMinus3SD;
    }

    public double getHeightMinus2SD() {
        return heightMinus2SD;
    }

    public double getHeightMinus1SD() {
        return heightMinus1SD;
    }

    public double getHeightMedian() {
        return heightMedian;
    }

    public double getHeightPlus1SD() {
        return heightPlus1SD;
    }

    public double getHeightPlus2SD() {
        return heightPlus2SD;
    }

    public double getHeightPlus3SD() {
        return heightPlus3SD;
    }

    public boolean isHeightNormal(BigDecimal height) {
        if (height == null) return false;
        double val = height.doubleValue();
        return val >= weightHeightFloor(heightMinus2SD) && val <= weightHeightCeil(heightPlus2SD);
    }

    public boolean isWeightNormal(BigDecimal weight) {
        if (weight == null) return false;
        double val = weight.doubleValue();
        return val >= weightHeightFloor(weightMinus2SD) && val <= weightHeightCeil(weightPlus2SD);
    }

    private double weightHeightFloor(double val) {
        return val - 0.05;
    }

    private double weightHeightCeil(double val) {
        return val + 0.05;
    }

    @Override
    public String toString() {
        return "WHO Standards for Age " + ageMonths + "m (" + gender + "): " +
                "Height Normal [-2SD..+2SD]: [" + heightMinus2SD + " - " + heightPlus2SD + " cm] (Median: " + heightMedian + " cm), " +
                "Weight Normal [-2SD..+2SD]: [" + weightMinus2SD + " - " + weightPlus2SD + " kg] (Median: " + weightMedian + " kg)";
    }
}
