package com.post.automation.automateposhantracker.model;

/**
 * WHO-based Nutrition Status classification using Weight-for-Height Z-scores.
 *
 * <ul>
 *   <li><b>SAM</b>  (Severe Acute Malnutrition) : WFH Z-score &lt; -3 SD</li>
 *   <li><b>MAM</b>  (Moderate Acute Malnutrition): WFH Z-score &ge; -3 SD and &lt; -2 SD</li>
 *   <li><b>NORMAL</b>                            : WFH Z-score &ge; -2 SD and &le; +2 SD</li>
 *   <li><b>OVERWEIGHT</b>                        : WFH Z-score &gt; +2 SD and &le; +3 SD</li>
 *   <li><b>OBESE</b>                             : WFH Z-score &gt; +3 SD</li>
 * </ul>
 */
public enum NutritionStatus {

    SAM("Severe Acute Malnutrition (SAM)", "Weight-for-Height < -3 SD"),
    MAM("Moderate Acute Malnutrition (MAM)", "Weight-for-Height >= -3 SD and < -2 SD"),
    NORMAL("Normal", "Weight-for-Height >= -2 SD and <= +2 SD"),
    OVERWEIGHT("Overweight", "Weight-for-Height > +2 SD and <= +3 SD"),
    OBESE("Obese", "Weight-for-Height > +3 SD");

    private final String label;
    private final String description;

    NutritionStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public boolean isMalnourished() {
        return this == SAM || this == MAM;
    }

    @Override
    public String toString() {
        return label;
    }
}
