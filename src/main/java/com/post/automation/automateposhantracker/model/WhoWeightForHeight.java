package com.post.automation.automateposhantracker.model;

import java.math.BigDecimal;

/**
 * Holds WHO Weight-for-Height (or Weight-for-Length) reference data for a
 * specific height value and gender. Used to classify a child's nutrition
 * status (SAM / MAM / Normal / Overweight / Obese).
 *
 * <p>Values are expressed in <b>kilograms (kg)</b> for weight and
 * <b>centimeters (cm)</b> for height.</p>
 */
public class WhoWeightForHeight {

    private final double heightCm;
    private final Gender gender;
    private final double weightMinus3SD; // SAM threshold
    private final double weightMinus2SD; // MAM threshold
    private final double weightMinus1SD;
    private final double weightMedian;   // Normal median (0 SD)
    private final double weightPlus1SD;
    private final double weightPlus2SD;  // Overweight threshold
    private final double weightPlus3SD;  // Obese threshold

    public WhoWeightForHeight(double heightCm, Gender gender,
                              double weightMinus3SD, double weightMinus2SD, double weightMinus1SD,
                              double weightMedian,
                              double weightPlus1SD, double weightPlus2SD, double weightPlus3SD) {
        this.heightCm = heightCm;
        this.gender = gender;
        this.weightMinus3SD = weightMinus3SD;
        this.weightMinus2SD = weightMinus2SD;
        this.weightMinus1SD = weightMinus1SD;
        this.weightMedian = weightMedian;
        this.weightPlus1SD = weightPlus1SD;
        this.weightPlus2SD = weightPlus2SD;
        this.weightPlus3SD = weightPlus3SD;
    }

    /**
     * Classifies a child's nutrition status based on their weight relative
     * to the WHO Weight-for-Height reference for this height and gender.
     */
    public NutritionStatus classify(BigDecimal weight) {
        if (weight == null) {
            return NutritionStatus.NORMAL;
        }
        double w = weight.doubleValue();

        if (w < weightMinus3SD) {
            return NutritionStatus.SAM;
        }
        if (w < weightMinus2SD) {
            return NutritionStatus.MAM;
        }
        if (w > weightPlus3SD) {
            return NutritionStatus.OBESE;
        }
        if (w > weightPlus2SD) {
            return NutritionStatus.OVERWEIGHT;
        }
        return NutritionStatus.NORMAL;
    }

    /**
     * Returns the minimum weight (in kg) that keeps the child in the NORMAL
     * range for this height, i.e. exactly at -2 SD + a small safety margin.
     */
    public BigDecimal getMinNormalWeight() {
        // Place just above -2 SD to ensure NORMAL classification
        return BigDecimal.valueOf(weightMinus2SD).add(BigDecimal.valueOf(0.1));
    }

    /**
     * Returns a "safe normal" target weight for this height.
     * This is halfway between -2 SD and Median — safely above MAM but
     * not unrealistically high.
     */
    public BigDecimal getSafeNormalWeight() {
        double safeWeight = (weightMinus2SD + weightMinus1SD) / 2.0;
        return BigDecimal.valueOf(Math.round(safeWeight * 100.0) / 100.0);
    }

    /**
     * Returns the maximum weight (in kg) that keeps the child in the NORMAL
     * range for this height, i.e. exactly at +2 SD - a small safety margin.
     */
    public BigDecimal getMaxNormalWeight() {
        return BigDecimal.valueOf(weightPlus2SD).subtract(BigDecimal.valueOf(0.1));
    }

    // --- Getters ---

    public double getHeightCm() {
        return heightCm;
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

    @Override
    public String toString() {
        return String.format("WFH @ %.1f cm (%s): SAM<%.2f | MAM<%.2f | NORMAL<%.2f | OW<%.2f | OB>%.2f",
                heightCm, gender, weightMinus3SD, weightMinus2SD, weightPlus2SD, weightPlus3SD, weightPlus3SD);
    }
}
