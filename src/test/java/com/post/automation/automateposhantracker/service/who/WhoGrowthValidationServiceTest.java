package com.post.automation.automateposhantracker.service.who;

import com.post.automation.automateposhantracker.config.AutomationProperties;
import com.post.automation.automateposhantracker.model.ChildProfile;
import com.post.automation.automateposhantracker.model.Gender;
import com.post.automation.automateposhantracker.model.ValidationResult;
import com.post.automation.automateposhantracker.model.WhoGrowthStandard;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WhoGrowthValidationServiceTest {

    private WhoGrowthValidationService validationService;
    private AutomationProperties properties;

    @BeforeEach
    void setUp() {
        validationService = new WhoGrowthValidationService();
        properties = new AutomationProperties();
        properties.getWhoValidation().setEnabled(true);
        properties.getWhoValidation().setMode("AUTO_ADJUST");
    }

    @Test
    void testParseChildProfileFromContentDesc() {
        String desc1 = "Vashnavi Kumari, Gender, Age, F, 4Y 8M";
        ChildProfile p1 = ChildProfile.parseFromCardContentDesc(desc1);
        assertEquals("Vashnavi Kumari", p1.getName());
        assertEquals(Gender.FEMALE, p1.getGender());
        assertEquals(56, p1.getAgeMonths());

        String desc2 = "Rudra Kumar, Gender, Age, M, 4Y 6M";
        ChildProfile p2 = ChildProfile.parseFromCardContentDesc(desc2);
        assertEquals("Rudra Kumar", p2.getName());
        assertEquals(Gender.MALE, p2.getGender());
        assertEquals(54, p2.getAgeMonths());

        String desc3 = "Sapna Kumari, Gender, Age, F, 2Y 11M";
        ChildProfile p3 = ChildProfile.parseFromCardContentDesc(desc3);
        assertEquals("Sapna Kumari", p3.getName());
        assertEquals(Gender.FEMALE, p3.getGender());
        assertEquals(35, p3.getAgeMonths());
    }

    @Test
    void testWhoGrowthStandardLookup() {
        WhoGrowthStandard boy36m = WhoGrowthStandardsData.getStandard(Gender.MALE, 36);
        assertNotNull(boy36m);
        assertEquals(14.3, boy36m.getWeightMedian(), 0.1);
        assertEquals(96.1, boy36m.getHeightMedian(), 0.1);
        assertEquals(11.3, boy36m.getWeightMinus2SD(), 0.1);
        assertEquals(18.3, boy36m.getWeightPlus2SD(), 0.1);

        WhoGrowthStandard girl56m = WhoGrowthStandardsData.getStandard(Gender.FEMALE, 56);
        assertNotNull(girl56m);
        assertTrue(girl56m.getHeightMedian() > 105.0 && girl56m.getHeightMedian() < 110.0);
    }

    @Test
    void testNormalMeasurementsPassWithoutAdjustment() {
        // 56 month old girl (around 4Y 8M)
        ChildProfile profile = new ChildProfile("Vashnavi Kumari", Gender.FEMALE, 56);
        BigDecimal height = new BigDecimal("108.08");
        BigDecimal weight = new BigDecimal("17.95");

        ValidationResult result = validationService.validateAndAdjust(profile, height, weight, properties);

        assertTrue(result.isHeightWithinNormal(), "Height should be within normal WHO bounds");
        assertTrue(result.isWeightWithinNormal(), "Weight should be within normal WHO bounds");
        assertFalse(result.isAdjusted(), "Values within normal bounds should not be adjusted");
        assertEquals(new BigDecimal("108.08"), result.getTargetHeight());
        assertEquals(new BigDecimal("17.95"), result.getTargetWeight());
    }

    @Test
    void testUnderweightMeasurementAutoAdjustedToSafeThreshold() {
        // 36 month old boy (3 years old) - normal weight is 11.3 to 18.3 kg
        ChildProfile profile = new ChildProfile("Test Boy", Gender.MALE, 36);
        BigDecimal normalHeight = new BigDecimal("96.50");
        BigDecimal severelyLowWeight = new BigDecimal("8.50"); // Severely underweight

        ValidationResult result = validationService.validateAndAdjust(profile, normalHeight, severelyLowWeight, properties);

        assertTrue(result.isHeightWithinNormal());
        assertFalse(result.isWeightWithinNormal());
        assertTrue(result.isAdjusted());
        // Target weight should be clamped into normal range
        assertTrue(result.getTargetWeight().doubleValue() >= 11.3);
    }

    @Test
    void testStuntedHeightAutoAdjustedToSafeThreshold() {
        // 48 month old girl (4 years old) - normal height is 95.4 to 111.3 cm
        ChildProfile profile = new ChildProfile("Test Girl", Gender.FEMALE, 48);
        BigDecimal severelyLowHeight = new BigDecimal("82.00");
        BigDecimal normalWeight = new BigDecimal("16.00");

        ValidationResult result = validationService.validateAndAdjust(profile, severelyLowHeight, normalWeight, properties);

        assertFalse(result.isHeightWithinNormal());
        assertTrue(result.isWeightWithinNormal());
        assertTrue(result.isAdjusted());
        assertTrue(result.getTargetHeight().doubleValue() >= 95.4);
    }

    @Test
    void testEachChildEvaluatedIndividuallyWithDifferentStandards() {
        // Child 1: Sapna Kumari (Female, 35 months) -> Expected Height ~94.7 cm, Weight ~12.7 kg
        ChildProfile child1 = new ChildProfile("Sapna Kumari", Gender.FEMALE, 35);
        ValidationResult res1 = validationService.validateAndAdjust(child1, new BigDecimal("93.50"), new BigDecimal("12.50"), properties);
        assertTrue(res1.isHeightWithinNormal());
        assertTrue(res1.isWeightWithinNormal());
        assertEquals("93.50", res1.getTargetHeight().toPlainString());
        assertEquals("12.50", res1.getTargetWeight().toPlainString());

        // Child 2: Rudra Kumar (Male, 54 months) -> Expected Height ~108.1 cm, Weight ~17.3 kg
        ChildProfile child2 = new ChildProfile("Rudra Kumar", Gender.MALE, 54);
        ValidationResult res2 = validationService.validateAndAdjust(child2, new BigDecimal("106.50"), new BigDecimal("16.80"), properties);
        assertTrue(res2.isHeightWithinNormal());
        assertTrue(res2.isWeightWithinNormal());
        assertEquals("106.50", res2.getTargetHeight().toPlainString());
        assertEquals("16.80", res2.getTargetWeight().toPlainString());

        // Confirm standards are different for the two different children
        assertNotEquals(res1.getStandard().getHeightMedian(), res2.getStandard().getHeightMedian());
        assertNotEquals(res1.getStandard().getWeightMedian(), res2.getStandard().getWeightMedian());
    }
}
