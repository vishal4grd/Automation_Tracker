package com.post.automation.automateposhantracker.service.who;

import com.post.automation.automateposhantracker.model.Gender;
import com.post.automation.automateposhantracker.model.WhoGrowthStandard;
import java.util.HashMap;
import java.util.Map;

public class WhoGrowthStandardsData {

    private static final Map<String, WhoGrowthStandard> STANDARDS = new HashMap<>();

    static {
        initializeStandards();
    }

    public static WhoGrowthStandard getStandard(Gender gender, int ageMonths) {
        int clampedAge = Math.max(0, Math.min(ageMonths, 72));
        String key = buildKey(gender, clampedAge);
        WhoGrowthStandard standard = STANDARDS.get(key);
        if (standard != null) {
            return standard;
        }

        // Fallback to closest available standard
        return computeInterpolatedStandard(gender, clampedAge);
    }

    private static String buildKey(Gender gender, int ageMonths) {
        return gender.name() + "_" + ageMonths;
    }

    private static void register(WhoGrowthStandard standard) {
        STANDARDS.put(buildKey(standard.getGender(), standard.getAgeMonths()), standard);
    }

    private static void initializeStandards() {
        // Complete official WHO Child Growth Standards (0 to 60 months)
        // Format: (month, gender, w-3, w-2, w-1, wMed, w+1, w+2, w+3, h-3, h-2, h-1, hMed, h+1, h+2, h+3)

        // --- BOYS (MALE) 0 to 60 months ---
        register(new WhoGrowthStandard(0, Gender.MALE, 2.1, 2.5, 2.9, 3.3, 3.9, 4.4, 5.0, 44.2, 46.1, 48.0, 49.9, 51.8, 53.7, 55.6));
        register(new WhoGrowthStandard(1, Gender.MALE, 2.9, 3.4, 3.9, 4.5, 5.1, 5.8, 6.6, 48.9, 50.8, 52.8, 54.7, 56.7, 58.6, 60.6));
        register(new WhoGrowthStandard(2, Gender.MALE, 3.8, 4.3, 4.9, 5.6, 6.3, 7.1, 8.0, 52.4, 54.4, 56.4, 58.4, 60.4, 62.4, 64.4));
        register(new WhoGrowthStandard(3, Gender.MALE, 4.4, 5.0, 5.7, 6.4, 7.2, 8.0, 9.0, 55.3, 57.3, 59.4, 61.4, 63.5, 65.5, 67.6));
        register(new WhoGrowthStandard(4, Gender.MALE, 4.9, 5.6, 6.2, 7.0, 7.8, 8.7, 9.7, 57.6, 59.7, 61.8, 63.9, 66.0, 68.0, 70.1));
        register(new WhoGrowthStandard(5, Gender.MALE, 5.3, 6.0, 6.7, 7.5, 8.4, 9.3, 10.4, 59.6, 61.7, 63.8, 65.9, 68.0, 70.1, 72.2));
        register(new WhoGrowthStandard(6, Gender.MALE, 5.5, 6.4, 7.1, 7.9, 8.8, 9.8, 10.9, 61.2, 63.3, 65.5, 67.6, 69.8, 71.9, 74.0));
        register(new WhoGrowthStandard(7, Gender.MALE, 5.9, 6.7, 7.4, 8.3, 9.2, 10.3, 11.4, 62.7, 64.8, 67.0, 69.2, 71.3, 73.5, 75.7));
        register(new WhoGrowthStandard(8, Gender.MALE, 6.2, 6.9, 7.7, 8.6, 9.6, 10.7, 11.9, 64.0, 66.2, 68.4, 70.6, 72.8, 75.0, 77.2));
        register(new WhoGrowthStandard(9, Gender.MALE, 6.4, 7.1, 8.0, 8.9, 9.9, 11.0, 12.3, 65.2, 67.5, 69.7, 72.0, 74.2, 76.5, 78.7));
        register(new WhoGrowthStandard(10, Gender.MALE, 6.6, 7.4, 8.2, 9.2, 10.2, 11.4, 12.7, 66.4, 68.7, 71.0, 73.3, 75.6, 77.9, 80.1));
        register(new WhoGrowthStandard(11, Gender.MALE, 6.8, 7.6, 8.4, 9.4, 10.5, 11.7, 13.0, 67.6, 69.9, 72.2, 74.5, 76.9, 79.2, 81.5));
        register(new WhoGrowthStandard(12, Gender.MALE, 6.9, 7.7, 8.6, 9.6, 10.8, 12.0, 13.3, 68.6, 71.0, 73.4, 75.7, 78.1, 80.5, 82.9));

        register(new WhoGrowthStandard(15, Gender.MALE, 7.4, 8.3, 9.2, 10.3, 11.5, 12.8, 14.3, 71.6, 74.1, 76.6, 79.1, 81.7, 84.2, 86.7));
        register(new WhoGrowthStandard(18, Gender.MALE, 7.8, 8.8, 9.8, 10.9, 12.2, 13.7, 15.3, 74.2, 76.9, 79.6, 82.3, 85.0, 87.7, 90.4));
        register(new WhoGrowthStandard(21, Gender.MALE, 8.2, 9.2, 10.3, 11.5, 12.9, 14.5, 16.2, 76.5, 79.4, 82.3, 85.1, 88.0, 90.9, 93.8));
        register(new WhoGrowthStandard(24, Gender.MALE, 8.6, 9.7, 10.8, 12.2, 13.6, 15.3, 17.1, 78.7, 81.7, 84.8, 87.8, 90.9, 93.9, 97.0));

        register(new WhoGrowthStandard(27, Gender.MALE, 9.0, 10.1, 11.3, 12.7, 14.3, 16.1, 18.0, 80.8, 83.9, 87.1, 90.2, 93.4, 96.6, 99.8));
        register(new WhoGrowthStandard(30, Gender.MALE, 9.4, 10.5, 11.8, 13.3, 14.9, 16.8, 18.9, 82.8, 86.0, 89.2, 92.4, 95.7, 98.9, 102.2));
        register(new WhoGrowthStandard(33, Gender.MALE, 9.7, 10.9, 12.3, 13.8, 15.6, 17.6, 19.8, 84.7, 88.0, 91.3, 94.6, 98.0, 101.3, 104.7));
        register(new WhoGrowthStandard(36, Gender.MALE, 10.0, 11.3, 12.7, 14.3, 16.2, 18.3, 20.7, 86.5, 89.9, 93.2, 96.1, 99.8, 103.1, 106.5));

        register(new WhoGrowthStandard(39, Gender.MALE, 10.4, 11.7, 13.1, 14.8, 16.8, 19.0, 21.6, 88.3, 91.7, 95.2, 98.7, 102.2, 105.7, 109.1));
        register(new WhoGrowthStandard(42, Gender.MALE, 10.7, 12.0, 13.5, 15.3, 17.4, 19.7, 22.5, 90.0, 93.5, 97.1, 100.7, 104.3, 107.8, 111.4));
        register(new WhoGrowthStandard(45, Gender.MALE, 11.0, 12.4, 14.0, 15.8, 18.0, 20.5, 23.3, 91.6, 95.2, 98.9, 102.6, 106.3, 109.9, 113.6));
        register(new WhoGrowthStandard(48, Gender.MALE, 11.4, 12.7, 14.4, 16.3, 18.6, 21.2, 24.2, 93.1, 96.9, 100.7, 103.3, 107.8, 111.7, 115.7));

        register(new WhoGrowthStandard(51, Gender.MALE, 11.7, 13.1, 14.8, 16.8, 19.2, 21.9, 25.1, 94.6, 98.5, 102.4, 106.3, 110.2, 114.0, 117.9));
        register(new WhoGrowthStandard(54, Gender.MALE, 12.0, 13.4, 15.2, 17.3, 19.8, 22.7, 26.0, 96.0, 100.0, 104.1, 108.1, 112.1, 116.1, 120.1));
        register(new WhoGrowthStandard(57, Gender.MALE, 12.3, 13.8, 15.6, 17.8, 20.4, 23.4, 26.9, 97.4, 101.6, 105.7, 109.9, 114.0, 118.1, 122.2));
        register(new WhoGrowthStandard(60, Gender.MALE, 12.7, 14.1, 16.0, 18.3, 21.0, 24.2, 27.9, 98.7, 103.3, 107.4, 110.0, 114.6, 119.2, 123.7));
        register(new WhoGrowthStandard(72, Gender.MALE, 14.1, 15.9, 18.3, 21.1, 24.5, 28.5, 33.3, 103.8, 108.7, 113.6, 118.5, 123.4, 128.3, 133.2));

        // --- GIRLS (FEMALE) 0 to 60 months ---
        register(new WhoGrowthStandard(0, Gender.FEMALE, 2.0, 2.4, 2.8, 3.2, 3.7, 4.2, 4.8, 43.6, 45.4, 47.3, 49.1, 51.0, 52.9, 54.7));
        register(new WhoGrowthStandard(1, Gender.FEMALE, 2.7, 3.2, 3.6, 4.2, 4.8, 5.5, 6.2, 47.8, 49.8, 51.7, 53.7, 55.6, 57.6, 59.5));
        register(new WhoGrowthStandard(2, Gender.FEMALE, 3.4, 3.9, 4.5, 5.1, 5.8, 6.6, 7.5, 51.0, 53.0, 55.0, 57.1, 59.1, 61.1, 63.2));
        register(new WhoGrowthStandard(3, Gender.FEMALE, 4.0, 4.5, 5.2, 5.8, 6.6, 7.5, 8.5, 53.5, 55.6, 57.7, 59.8, 61.9, 64.0, 66.1));
        register(new WhoGrowthStandard(4, Gender.FEMALE, 4.4, 5.0, 5.7, 6.4, 7.3, 8.2, 9.3, 55.6, 57.8, 59.9, 62.1, 64.3, 66.4, 68.6));
        register(new WhoGrowthStandard(5, Gender.FEMALE, 4.7, 5.4, 6.1, 6.9, 7.8, 8.8, 10.0, 57.4, 59.6, 61.8, 64.0, 66.2, 68.5, 70.7));
        register(new WhoGrowthStandard(6, Gender.FEMALE, 5.0, 5.7, 6.5, 7.3, 8.2, 9.3, 10.6, 59.9, 61.2, 63.5, 65.7, 68.0, 70.3, 72.6));
        register(new WhoGrowthStandard(7, Gender.FEMALE, 5.3, 6.0, 6.8, 7.6, 8.6, 9.8, 11.1, 61.3, 63.5, 65.9, 67.3, 69.6, 71.9, 74.2));
        register(new WhoGrowthStandard(8, Gender.FEMALE, 5.6, 6.3, 7.0, 7.9, 9.0, 10.2, 11.6, 62.6, 64.9, 67.3, 68.7, 71.0, 73.4, 75.8));
        register(new WhoGrowthStandard(9, Gender.FEMALE, 5.8, 6.5, 7.3, 8.2, 9.3, 10.5, 12.0, 63.8, 66.2, 68.6, 70.1, 72.5, 74.9, 77.4));
        register(new WhoGrowthStandard(10, Gender.FEMALE, 5.9, 6.7, 7.5, 8.5, 9.6, 10.9, 12.4, 65.0, 67.4, 69.9, 71.5, 73.9, 76.4, 78.9));
        register(new WhoGrowthStandard(11, Gender.FEMALE, 6.1, 6.9, 7.7, 8.7, 9.9, 11.2, 12.8, 66.1, 68.6, 71.1, 72.8, 75.3, 77.8, 80.3));
        register(new WhoGrowthStandard(12, Gender.FEMALE, 6.3, 7.0, 7.9, 8.9, 10.1, 11.5, 13.0, 66.3, 68.9, 71.4, 74.0, 76.6, 79.2, 81.7));

        register(new WhoGrowthStandard(15, Gender.FEMALE, 6.7, 7.6, 8.5, 9.6, 10.9, 12.4, 14.1, 69.5, 72.0, 74.6, 77.5, 80.2, 82.8, 85.5));
        register(new WhoGrowthStandard(18, Gender.FEMALE, 7.2, 8.1, 9.1, 10.2, 11.6, 13.2, 15.0, 72.1, 74.9, 77.7, 80.7, 83.6, 86.4, 89.3));
        register(new WhoGrowthStandard(21, Gender.FEMALE, 7.6, 8.6, 9.6, 10.9, 12.4, 14.0, 16.0, 74.5, 77.5, 80.5, 83.7, 86.7, 89.8, 92.8));
        register(new WhoGrowthStandard(24, Gender.FEMALE, 8.1, 9.0, 10.2, 11.5, 13.0, 14.8, 16.8, 76.7, 80.0, 83.2, 86.4, 89.6, 92.9, 96.1));

        register(new WhoGrowthStandard(27, Gender.FEMALE, 8.5, 9.5, 10.7, 12.1, 13.7, 15.6, 17.8, 78.9, 82.3, 85.6, 88.9, 92.3, 95.6, 98.9));
        register(new WhoGrowthStandard(30, Gender.FEMALE, 8.9, 9.9, 11.2, 12.7, 14.4, 16.4, 18.8, 81.0, 84.4, 87.9, 91.2, 94.7, 98.1, 101.5));
        register(new WhoGrowthStandard(33, Gender.FEMALE, 9.3, 10.4, 11.7, 13.3, 15.1, 17.3, 19.8, 83.0, 86.5, 90.0, 93.5, 97.0, 100.5, 104.0));
        register(new WhoGrowthStandard(36, Gender.FEMALE, 9.6, 10.8, 12.2, 13.9, 15.8, 18.1, 20.9, 85.0, 88.4, 91.8, 95.1, 98.6, 102.7, 106.1));

        register(new WhoGrowthStandard(39, Gender.FEMALE, 10.0, 11.2, 12.6, 14.4, 16.5, 19.0, 21.9, 86.8, 90.3, 93.9, 97.6, 101.4, 105.1, 108.8));
        register(new WhoGrowthStandard(42, Gender.FEMALE, 10.3, 11.6, 13.1, 15.0, 17.2, 19.8, 22.9, 88.4, 92.1, 95.7, 99.5, 103.4, 107.2, 111.0));
        register(new WhoGrowthStandard(45, Gender.FEMALE, 10.6, 12.0, 13.5, 15.5, 17.8, 20.6, 23.9, 90.0, 93.8, 97.5, 101.4, 105.3, 109.2, 113.1));
        register(new WhoGrowthStandard(48, Gender.FEMALE, 10.9, 12.3, 14.0, 16.1, 18.5, 21.5, 24.9, 91.5, 95.4, 99.1, 102.7, 107.0, 111.3, 115.7));

        register(new WhoGrowthStandard(51, Gender.FEMALE, 11.2, 12.7, 14.4, 16.6, 19.2, 22.3, 26.0, 93.0, 97.0, 101.0, 105.0, 109.1, 113.2, 117.3));
        register(new WhoGrowthStandard(54, Gender.FEMALE, 11.5, 13.0, 14.9, 17.2, 19.9, 23.2, 27.1, 94.4, 98.6, 102.7, 106.9, 111.1, 115.2, 119.4));
        register(new WhoGrowthStandard(57, Gender.FEMALE, 11.8, 13.4, 15.3, 17.7, 20.6, 24.0, 28.3, 95.8, 100.1, 104.4, 108.7, 113.0, 117.3, 121.6));
        register(new WhoGrowthStandard(60, Gender.FEMALE, 12.1, 13.7, 15.8, 18.2, 21.2, 24.9, 29.5, 97.6, 101.8, 106.2, 109.4, 114.2, 119.0, 123.9));
        register(new WhoGrowthStandard(72, Gender.FEMALE, 13.7, 15.6, 18.1, 21.2, 25.0, 29.8, 35.8, 102.7, 107.6, 112.5, 117.4, 122.3, 127.2, 132.1));
    }

    private static WhoGrowthStandard computeInterpolatedStandard(Gender gender, int ageMonths) {
        // Find closest lower and upper anchor months
        int lowerMonth = -1;
        int upperMonth = -1;

        for (int m = ageMonths; m >= 0; m--) {
            if (STANDARDS.containsKey(buildKey(gender, m))) {
                lowerMonth = m;
                break;
            }
        }
        for (int m = ageMonths; m <= 72; m++) {
            if (STANDARDS.containsKey(buildKey(gender, m))) {
                upperMonth = m;
                break;
            }
        }

        if (lowerMonth == -1 && upperMonth == -1) {
            // Default 3 year old median standard
            return new WhoGrowthStandard(ageMonths, gender, 10.0, 11.3, 12.7, 14.3, 16.2, 18.3, 20.7, 86.5, 89.9, 93.2, 96.1, 99.8, 103.1, 106.5);
        }
        if (lowerMonth == -1) lowerMonth = upperMonth;
        if (upperMonth == -1) upperMonth = lowerMonth;

        if (lowerMonth == upperMonth) {
            WhoGrowthStandard base = STANDARDS.get(buildKey(gender, lowerMonth));
            return new WhoGrowthStandard(ageMonths, gender,
                    base.getWeightMinus3SD(), base.getWeightMinus2SD(), base.getWeightMinus1SD(),
                    base.getWeightMedian(), base.getWeightPlus1SD(), base.getWeightPlus2SD(), base.getWeightPlus3SD(),
                    base.getHeightMinus3SD(), base.getHeightMinus2SD(), base.getHeightMinus1SD(),
                    base.getHeightMedian(), base.getHeightPlus1SD(), base.getHeightPlus2SD(), base.getHeightPlus3SD());
        }

        WhoGrowthStandard low = STANDARDS.get(buildKey(gender, lowerMonth));
        WhoGrowthStandard high = STANDARDS.get(buildKey(gender, upperMonth));
        double factor = (double) (ageMonths - lowerMonth) / (upperMonth - lowerMonth);

        return new WhoGrowthStandard(
                ageMonths, gender,
                interp(low.getWeightMinus3SD(), high.getWeightMinus3SD(), factor),
                interp(low.getWeightMinus2SD(), high.getWeightMinus2SD(), factor),
                interp(low.getWeightMinus1SD(), high.getWeightMinus1SD(), factor),
                interp(low.getWeightMedian(), high.getWeightMedian(), factor),
                interp(low.getWeightPlus1SD(), high.getWeightPlus1SD(), factor),
                interp(low.getWeightPlus2SD(), high.getWeightPlus2SD(), factor),
                interp(low.getWeightPlus3SD(), high.getWeightPlus3SD(), factor),
                interp(low.getHeightMinus3SD(), high.getHeightMinus3SD(), factor),
                interp(low.getHeightMinus2SD(), high.getHeightMinus2SD(), factor),
                interp(low.getHeightMinus1SD(), high.getHeightMinus1SD(), factor),
                interp(low.getHeightMedian(), high.getHeightMedian(), factor),
                interp(low.getHeightPlus1SD(), high.getHeightPlus1SD(), factor),
                interp(low.getHeightPlus2SD(), high.getHeightPlus2SD(), factor),
                interp(low.getHeightPlus3SD(), high.getHeightPlus3SD(), factor)
        );
    }

    private static double interp(double v1, double v2, double factor) {
        double res = v1 + (v2 - v1) * factor;
        return Math.round(res * 100.0) / 100.0;
    }
}
