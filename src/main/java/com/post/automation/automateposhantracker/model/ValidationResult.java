package com.post.automation.automateposhantracker.model;

import java.math.BigDecimal;

public class ValidationResult {

    private final BigDecimal originalHeight;
    private final BigDecimal originalWeight;
    private final BigDecimal targetHeight;
    private final BigDecimal targetWeight;
    private final boolean heightWithinNormal;
    private final boolean weightWithinNormal;
    private final boolean adjusted;
    private final WhoGrowthStandard standard;
    private final NutritionStatus nutritionStatus;
    private final NutritionStatus originalNutritionStatus;
    private final String message;

    public ValidationResult(BigDecimal originalHeight, BigDecimal originalWeight,
                            BigDecimal targetHeight, BigDecimal targetWeight,
                            boolean heightWithinNormal, boolean weightWithinNormal,
                            boolean adjusted, WhoGrowthStandard standard, String message) {
        this(originalHeight, originalWeight, targetHeight, targetWeight,
             heightWithinNormal, weightWithinNormal, adjusted, standard,
             NutritionStatus.NORMAL, NutritionStatus.NORMAL, message);
    }

    public ValidationResult(BigDecimal originalHeight, BigDecimal originalWeight,
                            BigDecimal targetHeight, BigDecimal targetWeight,
                            boolean heightWithinNormal, boolean weightWithinNormal,
                            boolean adjusted, WhoGrowthStandard standard,
                            NutritionStatus nutritionStatus, NutritionStatus originalNutritionStatus,
                            String message) {
        this.originalHeight = originalHeight;
        this.originalWeight = originalWeight;
        this.targetHeight = targetHeight;
        this.targetWeight = targetWeight;
        this.heightWithinNormal = heightWithinNormal;
        this.weightWithinNormal = weightWithinNormal;
        this.adjusted = adjusted;
        this.standard = standard;
        this.nutritionStatus = nutritionStatus;
        this.originalNutritionStatus = originalNutritionStatus;
        this.message = message;
    }

    public BigDecimal getOriginalHeight() {
        return originalHeight;
    }

    public BigDecimal getOriginalWeight() {
        return originalWeight;
    }

    public BigDecimal getTargetHeight() {
        return targetHeight;
    }

    public BigDecimal getTargetWeight() {
        return targetWeight;
    }

    public boolean isHeightWithinNormal() {
        return heightWithinNormal;
    }

    public boolean isWeightWithinNormal() {
        return weightWithinNormal;
    }

    public boolean isAdjusted() {
        return adjusted;
    }

    public WhoGrowthStandard getStandard() {
        return standard;
    }

    /**
     * The final nutrition status after any adjustments.
     */
    public NutritionStatus getNutritionStatus() {
        return nutritionStatus;
    }

    public NutritionStatus getFinalNutritionStatus() {
        return nutritionStatus;
    }

    /**
     * The nutrition status before any adjustments (what SAM/MAM/NORMAL
     * category the child would have fallen into with the original proposed weight).
     */
    public NutritionStatus getOriginalNutritionStatus() {
        return originalNutritionStatus;
    }

    public String getMessage() {
        return message;
    }

    public boolean isValid() {
        return heightWithinNormal && weightWithinNormal && !nutritionStatus.isMalnourished();
    }

    @Override
    public String toString() {
        return message;
    }
}
