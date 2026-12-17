package com.post.automation.automateposhantracker.service.who;

import com.post.automation.automateposhantracker.config.AutomationProperties;
import com.post.automation.automateposhantracker.model.ChildProfile;
import com.post.automation.automateposhantracker.model.NutritionStatus;
import com.post.automation.automateposhantracker.model.ValidationResult;
import com.post.automation.automateposhantracker.model.WhoGrowthStandard;
import com.post.automation.automateposhantracker.model.WhoWeightForHeight;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

/**
 * Validates and intelligently adjusts proposed height/weight values against
 * WHO Child Growth Standards to ensure <b>no child falls into SAM or MAM</b>.
 *
 * <h3>SAM / MAM Classification (Weight-for-Height Z-score)</h3>
 * <ul>
 *   <li><b>SAM</b> (Severe Acute Malnutrition): WFH &lt; -3 SD</li>
 *   <li><b>MAM</b> (Moderate Acute Malnutrition): WFH &ge; -3 SD and &lt; -2 SD</li>
 *   <li><b>Normal</b>: WFH &ge; -2 SD and &le; +2 SD</li>
 *   <li><b>Overweight</b>: WFH &gt; +2 SD</li>
 * </ul>
 *
 * <h3>Adjustment Strategy</h3>
 * <ol>
 *   <li>First, validate proposed height against Weight-for-Age standards (existing logic).</li>
 *   <li>Then, classify the child using <b>Weight-for-Height</b> (WFH) Z-scores.</li>
 *   <li>If the child would fall into SAM or MAM:
 *     <ul>
 *       <li>Increase weight to the "safe normal" zone (midpoint between -2 SD and -1 SD
 *           for that height) — this ensures the child is clearly above the MAM threshold
 *           without being unrealistically heavy.</li>
 *     </ul>
 *   </li>
 *   <li>If the child would fall into Overweight/Obese:
 *     <ul>
 *       <li>Decrease weight to just below +2 SD to keep in normal range.</li>
 *     </ul>
 *   </li>
 *   <li>Final cross-check: verify the adjusted weight still falls within Weight-for-Age
 *       normal bounds. If not, clamp accordingly.</li>
 * </ol>
 */
public class WhoGrowthValidationService {

    /**
     * Validates proposed height and weight against WHO standards for this child,
     * ensuring the child does not fall into SAM or MAM categories.
     *
     * @param profile        The child's demographic profile (name, gender, age)
     * @param proposedHeight Proposed height in cm
     * @param proposedWeight Proposed weight in kg
     * @param properties     Configuration properties
     * @return A ValidationResult with the (possibly adjusted) target values
     */
    public ValidationResult validateAndAdjust(ChildProfile profile, BigDecimal proposedHeight,
                                              BigDecimal proposedWeight, AutomationProperties properties) {

        // --- Step 1: Get Weight-for-Age and Height-for-Age standards ---
        WhoGrowthStandard ageStandard = fetchStandard(profile, properties);

        boolean isHeightOk = ageStandard.isHeightNormal(proposedHeight);
        boolean isWeightOk = ageStandard.isWeightNormal(proposedWeight);

        BigDecimal targetHeight = proposedHeight;
        BigDecimal targetWeight = proposedWeight;
        boolean adjusted = false;

        String mode = properties.getWhoValidation() != null && properties.getWhoValidation().getMode() != null
                ? properties.getWhoValidation().getMode().trim().toUpperCase()
                : "AUTO_ADJUST";

        // --- Step 2: Height-for-Age validation (Stunting Prevention) ---
        if ("AUTO_ADJUST".equals(mode) || "STRICT".equals(mode)) {
            BigDecimal minNormalHeight = BigDecimal.valueOf(ageStandard.getHeightMinus2SD());
            BigDecimal safeNormalHeight = BigDecimal.valueOf(ageStandard.getHeightMinus1SD());
            BigDecimal maxNormalHeight = BigDecimal.valueOf(ageStandard.getHeightPlus2SD());

            // Check if height would cause Stunting (< -2 SD)
            if (targetHeight.compareTo(minNormalHeight) < 0) {
                targetHeight = safeNormalHeight;
                adjusted = true;
                System.out.println(String.format(
                        "  !! STUNTING PREVENTION: Height %.2f cm at age %dm is Stunted (< -2 SD: %.2f cm). Adjusted to safe normal %.2f cm",
                        proposedHeight.doubleValue(), profile.getAgeMonths(), minNormalHeight.doubleValue(), targetHeight.doubleValue()));
            }

            // Ensure height never decreases below previous recorded height
            if (profile.getPreviousHeight() != null && profile.getPreviousHeight().compareTo(BigDecimal.ZERO) > 0) {
                if (targetHeight.compareTo(profile.getPreviousHeight()) < 0) {
                    targetHeight = profile.getPreviousHeight().add(BigDecimal.valueOf(0.5));
                    adjusted = true;
                }
            }
        }

        // --- Step 3: SAM/MAM check using Weight-for-Height ---
        WhoWeightForHeight wfhStandard = WhoWeightForHeightData.getStandard(
                profile.getGender(), targetHeight.doubleValue());

        NutritionStatus originalStatus = wfhStandard.classify(targetWeight);
        NutritionStatus finalStatus = originalStatus;

        if ("AUTO_ADJUST".equals(mode)) {
            if (originalStatus.isMalnourished() || wfhStandard.isNearMalnourished(targetWeight)) {
                // Child would fall into SAM or MAM OR is dangerously near -2 SD boundary — MUST ensure safe normal weight
                BigDecimal safeWeight = wfhStandard.getSafeNormalWeight();

                // If previous weight is already higher than safe weight, maintain growth with a healthy monthly increment
                if (profile.getPreviousWeight() != null
                        && profile.getPreviousWeight().compareTo(BigDecimal.ZERO) > 0
                        && safeWeight.compareTo(profile.getPreviousWeight()) <= 0) {
                    safeWeight = profile.getPreviousWeight().add(BigDecimal.valueOf(0.150));
                }

                // Cross-check: make sure the safe weight doesn't exceed age-based +2SD
                BigDecimal ageMaxWeight = BigDecimal.valueOf(ageStandard.getWeightPlus2SD());
                if (safeWeight.compareTo(ageMaxWeight) > 0) {
                    safeWeight = ageMaxWeight.subtract(BigDecimal.valueOf(0.1));
                }

                // Absolute safety floor: safeWeight must NEVER fall below -1 SD (MAM threshold is -2 SD)
                BigDecimal minSafeFloor = BigDecimal.valueOf(wfhStandard.getWeightMinus1SD());
                if (safeWeight.compareTo(minSafeFloor) < 0) {
                    safeWeight = minSafeFloor;
                }

                System.out.println(String.format(
                        "  !! SAM/MAM PREVENTION: Weight %.2f kg at %.1f cm would classify as %s (or at-risk near boundary).",
                        targetWeight.doubleValue(), targetHeight.doubleValue(), originalStatus.getLabel()));
                System.out.println(String.format(
                        "     -> Adjusting weight from %.2f kg to %.2f kg (solid safe normal zone for %.1f cm)",
                        targetWeight.doubleValue(), safeWeight.doubleValue(), targetHeight.doubleValue()));

                targetWeight = safeWeight;
                adjusted = true;
                finalStatus = wfhStandard.classify(targetWeight);

            } else if (originalStatus == NutritionStatus.OVERWEIGHT || originalStatus == NutritionStatus.OBESE) {
                // Child would be overweight — reduce weight to upper normal bound
                // Child would be overweight — safely clamp weight to upper normal bound to keep status GREEN
                BigDecimal maxNormalWeight = wfhStandard.getMaxNormalWeight();

                // Don't go below previous weight
                if (profile.getPreviousWeight() != null
                        && profile.getPreviousWeight().compareTo(BigDecimal.ZERO) > 0
                        && maxNormalWeight.compareTo(profile.getPreviousWeight()) < 0) {
                    maxNormalWeight = profile.getPreviousWeight().add(BigDecimal.valueOf(0.025));
                }

                System.out.println(String.format(
                        "  !! OVERWEIGHT PREVENTION: Weight %.2f kg at %.1f cm would classify as %s.",
                        targetWeight.doubleValue(), targetHeight.doubleValue(), originalStatus.getLabel()));
                System.out.println(String.format(
                        "     -> Adjusting weight from %.2f kg to %.2f kg (upper normal zone for %.1f cm)",
                        "     -> Clamping weight from %.2f kg to %.2f kg (safely inside normal green zone for %.1f cm)",
                        targetWeight.doubleValue(), maxNormalWeight.doubleValue(), targetHeight.doubleValue()));

                targetWeight = maxNormalWeight;
                adjusted = true;
                finalStatus = wfhStandard.classify(targetWeight);
            }

            // Cross-check: Underweight Prevention for Age (Weight-for-Age must not fall below -2 SD)
            BigDecimal ageMinWeight = BigDecimal.valueOf(ageStandard.getWeightMinus2SD());
            BigDecimal ageSafeWeight = BigDecimal.valueOf(ageStandard.getWeightMinus1SD());
            if (targetWeight.compareTo(ageMinWeight) < 0) {
                targetWeight = ageSafeWeight;
                adjusted = true;
                finalStatus = wfhStandard.classify(targetWeight);
                System.out.println(String.format(
                        "  !! UNDERWEIGHT PREVENTION: Weight adjusted to safe age normal %.2f kg (age %dm)",
                        targetWeight.doubleValue(), profile.getAgeMonths()));
            }
        }

        // Re-evaluate Weight-for-Age after WFH adjustment
        isWeightOk = ageStandard.isWeightNormal(targetWeight);
        isHeightOk = ageStandard.isHeightNormal(targetHeight);

        // --- Step 4: Build detailed log message ---
        StringBuilder msg = new StringBuilder();
        msg.append(String.format("[WHO Validation] %s (%s, %dm / %dY %dM)\n",
                profile.getName(),
                profile.getGender(),
                profile.getAgeMonths(),
                profile.getAgeMonths() / 12,
                profile.getAgeMonths() % 12));

        msg.append(String.format("  -> Height: %s cm (WHO Age-Normal: [%.2f - %.2f cm], Median: %.2f cm) -> %s\n",
                targetHeight.toPlainString(),
                ageStandard.getHeightMinus2SD(),
                ageStandard.getHeightPlus2SD(),
                ageStandard.getHeightMedian(),
                isHeightOk ? "PASS" : (adjusted ? "ADJUSTED" : "OUT OF BOUNDS")));

        msg.append(String.format("  -> Weight: %s kg (WHO Age-Normal: [%.2f - %.2f kg], Median: %.2f kg) -> %s\n",
                targetWeight.toPlainString(),
                ageStandard.getWeightMinus2SD(),
                ageStandard.getWeightPlus2SD(),
                ageStandard.getWeightMedian(),
                isWeightOk ? "PASS" : (adjusted ? "ADJUSTED" : "OUT OF BOUNDS")));

        // WFH classification detail
        msg.append(String.format("  -> WFH Check @ %.1f cm: SAM<%.2f kg | MAM<%.2f kg | NORMAL | OW>%.2f kg\n",
                wfhStandard.getHeightCm(),
                wfhStandard.getWeightMinus3SD(),
                wfhStandard.getWeightMinus2SD(),
                wfhStandard.getWeightPlus2SD()));

        if (originalStatus.isMalnourished() && !finalStatus.isMalnourished()) {
            msg.append(String.format("  -> NUTRITION STATUS: %s -> %s (ADJUSTED to prevent malnutrition)\n",
                    originalStatus.getLabel(), finalStatus.getLabel()));
        } else if (originalStatus == NutritionStatus.OVERWEIGHT && finalStatus == NutritionStatus.NORMAL) {
            msg.append(String.format("  -> NUTRITION STATUS: %s -> %s (ADJUSTED to normal range)\n",
                    originalStatus.getLabel(), finalStatus.getLabel()));
        } else {
            msg.append(String.format("  -> NUTRITION STATUS: %s %s\n",
                    finalStatus.getLabel(),
                    finalStatus == NutritionStatus.NORMAL ? "✓" : "⚠"));
        }

        return new ValidationResult(
                proposedHeight,
                proposedWeight,
                targetHeight.setScale(2, RoundingMode.HALF_UP),
                targetWeight.setScale(2, RoundingMode.HALF_UP),
                isHeightOk,
                isWeightOk,
                adjusted,
                ageStandard,
                finalStatus,
                originalStatus,
                msg.toString()
        );
    }

    private WhoGrowthStandard fetchStandard(ChildProfile profile, AutomationProperties properties) {
        String apiUrl = properties.getWhoValidation() != null ? properties.getWhoValidation().getApiUrl() : null;
        if (apiUrl != null && !apiUrl.isBlank()) {
            try {
                WhoGrowthStandard apiStandard = queryExternalApi(apiUrl, profile);
                if (apiStandard != null) {
                    return apiStandard;
                }
            } catch (Exception e) {
                System.out.println("[WHO API Warning] Failed to query external API (" + e.getMessage() + "). Falling back to embedded WHO dataset.");
            }
        }

        // Use built-in WHO dataset
        return WhoGrowthStandardsData.getStandard(profile.getGender(), profile.getAgeMonths());
    }

    private WhoGrowthStandard queryExternalApi(String baseUrl, ChildProfile profile) throws Exception {
        String urlString = String.format("%s?gender=%s&ageMonths=%d",
                baseUrl.contains("?") ? baseUrl : baseUrl + "?",
                profile.getGender().name().toLowerCase(),
                profile.getAgeMonths());
        
        URL url = URI.create(urlString).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(2000);
        conn.setReadTimeout(2000);
        
        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                // Optional parse if custom endpoint is used, otherwise return null to fallback
            }
        }
        return null;
    }

    /**
     * Clamps a value to the age-based normal range [-2SD, +2SD].
     * If below -2SD, returns -2SD + margin. If above +2SD, returns +2SD - margin.
     */
    private BigDecimal clampToAge(BigDecimal value, BigDecimal min, BigDecimal max, BigDecimal median) {
        if (value == null) {
            return median;
        }
        if (value.compareTo(min) < 0) {
            return min.add(BigDecimal.valueOf(0.1));
        }
        if (value.compareTo(max) > 0) {
            return max.subtract(BigDecimal.valueOf(0.1));
        }
        return value;
    }
}
