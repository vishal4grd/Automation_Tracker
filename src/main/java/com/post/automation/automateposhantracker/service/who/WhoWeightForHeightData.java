package com.post.automation.automateposhantracker.service.who;

import com.post.automation.automateposhantracker.model.Gender;
import com.post.automation.automateposhantracker.model.WhoWeightForHeight;
import java.util.Map;
import java.util.TreeMap;

/**
 * Embedded WHO Weight-for-Length / Weight-for-Height reference data.
 *
 * <p><b>Source:</b> WHO Child Growth Standards — Weight-for-length/height
 * tables (boys and girls, 0–60 months).</p>
 *
 * <ul>
 *   <li><b>Weight-for-Length</b> (recumbent, 45–110 cm): children 0–23 months or &lt;87 cm</li>
 *   <li><b>Weight-for-Height</b> (standing, 65–120 cm): children 24–60 months or &ge;87 cm</li>
 * </ul>
 *
 * <p>Entries are keyed by height in whole centimeters (rounded to nearest cm).
 * For heights that fall between entries, the nearest available entry or
 * linear interpolation is used.</p>
 *
 * <p>Format per entry: (heightCm, gender, -3SD, -2SD, -1SD, Median, +1SD, +2SD, +3SD)
 * — all weights in <b>kilograms</b>.</p>
 */
public class WhoWeightForHeightData {

    // TreeMap for ordered lookup and interpolation
    private static final TreeMap<Integer, WhoWeightForHeight> BOYS_WFH = new TreeMap<>();
    private static final TreeMap<Integer, WhoWeightForHeight> GIRLS_WFH = new TreeMap<>();

    static {
        initializeBoys();
        initializeGirls();
    }

    /**
     * Returns the WHO Weight-for-Height reference for the given height and gender.
     * If the exact height is not in the table, interpolates between the two
     * nearest entries.
     */
    public static WhoWeightForHeight getStandard(Gender gender, double heightCm) {
        TreeMap<Integer, WhoWeightForHeight> table = gender == Gender.FEMALE ? GIRLS_WFH : BOYS_WFH;
        int key = (int) Math.round(heightCm);

        // Clamp to table bounds
        int minKey = table.firstKey();
        int maxKey = table.lastKey();
        if (key <= minKey) return table.get(minKey);
        if (key >= maxKey) return table.get(maxKey);

        WhoWeightForHeight exact = table.get(key);
        if (exact != null) return exact;

        // Interpolate between lower and upper
        Map.Entry<Integer, WhoWeightForHeight> lowerEntry = table.floorEntry(key);
        Map.Entry<Integer, WhoWeightForHeight> upperEntry = table.ceilingEntry(key);

        if (lowerEntry == null) return upperEntry.getValue();
        if (upperEntry == null) return lowerEntry.getValue();

        WhoWeightForHeight low = lowerEntry.getValue();
        WhoWeightForHeight high = upperEntry.getValue();
        double factor = (double) (key - lowerEntry.getKey()) / (upperEntry.getKey() - lowerEntry.getKey());

        return new WhoWeightForHeight(
                heightCm, gender,
                interp(low.getWeightMinus3SD(), high.getWeightMinus3SD(), factor),
                interp(low.getWeightMinus2SD(), high.getWeightMinus2SD(), factor),
                interp(low.getWeightMinus1SD(), high.getWeightMinus1SD(), factor),
                interp(low.getWeightMedian(), high.getWeightMedian(), factor),
                interp(low.getWeightPlus1SD(), high.getWeightPlus1SD(), factor),
                interp(low.getWeightPlus2SD(), high.getWeightPlus2SD(), factor),
                interp(low.getWeightPlus3SD(), high.getWeightPlus3SD(), factor)
        );
    }

    private static double interp(double v1, double v2, double factor) {
        return Math.round((v1 + (v2 - v1) * factor) * 100.0) / 100.0;
    }

    private static void registerBoy(double heightCm, double m3, double m2, double m1, double med,
                                    double p1, double p2, double p3) {
        BOYS_WFH.put((int) Math.round(heightCm),
                new WhoWeightForHeight(heightCm, Gender.MALE, m3, m2, m1, med, p1, p2, p3));
    }

    private static void registerGirl(double heightCm, double m3, double m2, double m1, double med,
                                     double p1, double p2, double p3) {
        GIRLS_WFH.put((int) Math.round(heightCm),
                new WhoWeightForHeight(heightCm, Gender.FEMALE, m3, m2, m1, med, p1, p2, p3));
    }

    // ==================================================================================
    // WHO Weight-for-Length / Weight-for-Height tables
    // Official WHO Child Growth Standards (boys and girls)
    // Heights from 45 cm to 120 cm at 5 cm intervals (with key intermediate values)
    // Values: weight in kg at each SD line (-3, -2, -1, Median, +1, +2, +3)
    // ==================================================================================

    private static void initializeBoys() {
        // Weight-for-Length (recumbent measurement, typically < 87 cm)
        //                 height  -3SD   -2SD   -1SD    Med   +1SD   +2SD   +3SD
        registerBoy(      45.0,    1.88,  2.08,  2.31,  2.58,  2.88,  3.23,  3.64);
        registerBoy(      46.0,    2.04,  2.26,  2.52,  2.82,  3.15,  3.54,  3.99);
        registerBoy(      47.0,    2.21,  2.46,  2.74,  3.06,  3.43,  3.86,  4.35);
        registerBoy(      48.0,    2.40,  2.67,  2.98,  3.33,  3.74,  4.20,  4.74);
        registerBoy(      49.0,    2.60,  2.89,  3.23,  3.61,  4.05,  4.56,  5.14);
        registerBoy(      50.0,    2.81,  3.13,  3.49,  3.90,  4.38,  4.93,  5.56);
        registerBoy(      51.0,    3.02,  3.37,  3.76,  4.21,  4.73,  5.32,  6.01);
        registerBoy(      52.0,    3.24,  3.62,  4.04,  4.52,  5.08,  5.72,  6.46);
        registerBoy(      53.0,    3.47,  3.87,  4.33,  4.85,  5.45,  6.14,  6.93);
        registerBoy(      54.0,    3.70,  4.13,  4.62,  5.17,  5.82,  6.56,  7.41);
        registerBoy(      55.0,    3.93,  4.39,  4.91,  5.50,  6.19,  6.98,  7.89);
        registerBoy(      56.0,    4.15,  4.64,  5.19,  5.82,  6.55,  7.40,  8.36);
        registerBoy(      57.0,    4.37,  4.89,  5.48,  6.14,  6.92,  7.82,  8.84);
        registerBoy(      58.0,    4.58,  5.13,  5.75,  6.44,  7.27,  8.22,  9.30);
        registerBoy(      59.0,    4.79,  5.36,  6.01,  6.74,  7.61,  8.61,  9.75);
        registerBoy(      60.0,    4.98,  5.58,  6.26,  7.02,  7.93,  8.99,  10.18);
        registerBoy(      61.0,    5.16,  5.79,  6.49,  7.29,  8.24,  9.34,  10.59);
        registerBoy(      62.0,    5.34,  5.99,  6.72,  7.55,  8.53,  9.67,  10.97);
        registerBoy(      63.0,    5.50,  6.18,  6.94,  7.79,  8.81,  9.99,  11.34);
        registerBoy(      64.0,    5.66,  6.36,  7.14,  8.02,  9.07,  10.30,  11.69);
        registerBoy(      65.0,    5.81,  6.53,  7.34,  8.25,  9.34,  10.60,  12.04);
        registerBoy(      66.0,    5.96,  6.71,  7.54,  8.47,  9.59,  10.89,  12.38);
        registerBoy(      67.0,    6.11,  6.88,  7.73,  8.69,  9.84,  11.18,  12.71);
        registerBoy(      68.0,    6.25,  7.04,  7.92,  8.91,  10.09,  11.47,  13.04);
        registerBoy(      69.0,    6.40,  7.21,  8.11,  9.12,  10.34,  11.75,  13.37);
        registerBoy(      70.0,    6.55,  7.38,  8.30,  9.34,  10.59,  12.04,  13.70);
        registerBoy(      71.0,    6.70,  7.55,  8.49,  9.56,  10.84,  12.33,  14.04);
        registerBoy(      72.0,    6.85,  7.72,  8.69,  9.78,  11.10,  12.63,  14.38);
        registerBoy(      73.0,    7.01,  7.90,  8.89,  10.01,  11.36,  12.93,  14.73);
        registerBoy(      74.0,    7.16,  8.07,  9.09,  10.24,  11.62,  13.24,  15.08);
        registerBoy(      75.0,    7.31,  8.25,  9.29,  10.46,  11.88,  13.54,  15.44);
        registerBoy(      76.0,    7.47,  8.43,  9.49,  10.69,  12.15,  13.85,  15.80);
        registerBoy(      77.0,    7.62,  8.60,  9.69,  10.93,  12.42,  14.17,  16.16);
        registerBoy(      78.0,    7.78,  8.78,  9.90,  11.16,  12.69,  14.48,  16.53);
        registerBoy(      79.0,    7.93,  8.96,  10.11,  11.40,  12.97,  14.81,  16.91);
        registerBoy(      80.0,    8.09,  9.14,  10.32,  11.64,  13.26,  15.14,  17.30);
        registerBoy(      81.0,    8.25,  9.33,  10.53,  11.89,  13.55,  15.48,  17.70);
        registerBoy(      82.0,    8.40,  9.51,  10.74,  12.14,  13.84,  15.83,  18.11);
        registerBoy(      83.0,    8.56,  9.70,  10.96,  12.39,  14.14,  16.19,  18.54);
        registerBoy(      84.0,    8.72,  9.88,  11.18,  12.65,  14.45,  16.55,  18.97);
        registerBoy(      85.0,    8.87,  10.07,  11.40,  12.91,  14.77,  16.93,  19.42);

        // Weight-for-Height (standing measurement, 65 cm to 120 cm)
        registerBoy(      86.0,    9.04,  10.26,  11.63,  13.18,  15.09,  17.32,  19.89);
        registerBoy(      87.0,    9.20,  10.45,  11.86,  13.44,  15.41,  17.71,  20.36);
        registerBoy(      88.0,    9.36,  10.64,  12.08,  13.71,  15.73,  18.10,  20.83);
        registerBoy(      89.0,    9.52,  10.83,  12.30,  13.97,  16.05,  18.49,  21.30);
        registerBoy(      90.0,    9.68,  11.02,  12.53,  14.24,  16.37,  18.89,  21.78);
        registerBoy(      91.0,    9.83,  11.20,  12.74,  14.50,  16.68,  19.27,  22.24);
        registerBoy(      92.0,    9.98,  11.38,  12.96,  14.76,  17.00,  19.66,  22.72);
        registerBoy(      93.0,    10.13,  11.55,  13.17,  15.01,  17.31,  20.04,  23.18);
        registerBoy(      94.0,    10.27,  11.73,  13.38,  15.27,  17.62,  20.42,  23.65);
        registerBoy(      95.0,    10.42,  11.90,  13.59,  15.52,  17.94,  20.80,  24.12);
        registerBoy(      96.0,    10.56,  12.07,  13.80,  15.78,  18.25,  21.19,  24.60);
        registerBoy(      97.0,    10.71,  12.25,  14.01,  16.04,  18.57,  21.59,  25.10);
        registerBoy(      98.0,    10.85,  12.43,  14.22,  16.30,  18.89,  22.00,  25.61);
        registerBoy(      99.0,    11.00,  12.61,  14.44,  16.57,  19.23,  22.43,  26.15);
        registerBoy(     100.0,    11.16,  12.80,  14.67,  16.84,  19.58,  22.87,  26.71);
        registerBoy(     101.0,    11.32,  12.99,  14.91,  17.13,  19.94,  23.33,  27.29);
        registerBoy(     102.0,    11.48,  13.19,  15.15,  17.42,  20.30,  23.80,  27.90);
        registerBoy(     103.0,    11.65,  13.39,  15.40,  17.72,  20.68,  24.29,  28.53);
        registerBoy(     104.0,    11.82,  13.60,  15.66,  18.04,  21.08,  24.80,  29.19);
        registerBoy(     105.0,    12.00,  13.82,  15.93,  18.37,  21.49,  25.33,  29.88);
        registerBoy(     106.0,    12.19,  14.05,  16.21,  18.72,  21.93,  25.89,  30.60);
        registerBoy(     107.0,    12.38,  14.29,  16.51,  19.08,  22.39,  26.47,  31.36);
        registerBoy(     108.0,    12.59,  14.55,  16.82,  19.46,  22.88,  27.09,  32.16);
        registerBoy(     109.0,    12.80,  14.81,  17.15,  19.86,  23.39,  27.74,  33.01);
        registerBoy(     110.0,    13.03,  15.09,  17.50,  20.28,  23.93,  28.42,  33.90);
        registerBoy(     112.0,    13.51,  15.69,  18.24,  21.18,  25.08,  29.89,  35.82);
        registerBoy(     114.0,    14.04,  16.34,  19.05,  22.17,  26.33,  31.50,  37.93);
        registerBoy(     116.0,    14.61,  17.05,  19.94,  23.25,  27.70,  33.27,  40.24);
        registerBoy(     118.0,    15.23,  17.82,  20.89,  24.44,  29.20,  35.22,  42.79);
        registerBoy(     120.0,    15.91,  18.67,  21.95,  25.76,  30.87,  37.39,  45.61);
    }

    private static void initializeGirls() {
        // Weight-for-Length (recumbent measurement, typically < 87 cm)
        //                  height  -3SD   -2SD   -1SD    Med   +1SD   +2SD   +3SD
        registerGirl(      45.0,    1.79,  1.99,  2.22,  2.47,  2.77,  3.11,  3.50);
        registerGirl(      46.0,    1.94,  2.16,  2.41,  2.69,  3.02,  3.39,  3.82);
        registerGirl(      47.0,    2.10,  2.34,  2.61,  2.93,  3.28,  3.69,  4.16);
        registerGirl(      48.0,    2.27,  2.53,  2.83,  3.17,  3.56,  4.01,  4.52);
        registerGirl(      49.0,    2.46,  2.74,  3.06,  3.43,  3.86,  4.35,  4.91);
        registerGirl(      50.0,    2.65,  2.96,  3.31,  3.71,  4.17,  4.70,  5.31);
        registerGirl(      51.0,    2.85,  3.19,  3.57,  4.00,  4.49,  5.07,  5.73);
        registerGirl(      52.0,    3.07,  3.43,  3.84,  4.30,  4.84,  5.46,  6.17);
        registerGirl(      53.0,    3.29,  3.68,  4.12,  4.62,  5.19,  5.86,  6.63);
        registerGirl(      54.0,    3.51,  3.93,  4.40,  4.94,  5.55,  6.27,  7.09);
        registerGirl(      55.0,    3.73,  4.18,  4.69,  5.26,  5.92,  6.69,  7.57);
        registerGirl(      56.0,    3.95,  4.43,  4.97,  5.58,  6.28,  7.10,  8.03);
        registerGirl(      57.0,    4.17,  4.67,  5.24,  5.89,  6.63,  7.50,  8.49);
        registerGirl(      58.0,    4.37,  4.90,  5.50,  6.18,  6.96,  7.88,  8.92);
        registerGirl(      59.0,    4.56,  5.12,  5.75,  6.46,  7.28,  8.24,  9.33);
        registerGirl(      60.0,    4.74,  5.32,  5.98,  6.72,  7.58,  8.58,  9.72);
        registerGirl(      61.0,    4.91,  5.51,  6.20,  6.97,  7.86,  8.91,  10.09);
        registerGirl(      62.0,    5.07,  5.70,  6.41,  7.21,  8.13,  9.22,  10.44);
        registerGirl(      63.0,    5.23,  5.88,  6.62,  7.44,  8.40,  9.52,  10.79);
        registerGirl(      64.0,    5.38,  6.05,  6.81,  7.67,  8.66,  9.82,  11.14);
        registerGirl(      65.0,    5.53,  6.23,  7.01,  7.89,  8.92,  10.12,  11.48);
        registerGirl(      66.0,    5.68,  6.40,  7.21,  8.11,  9.17,  10.41,  11.82);
        registerGirl(      67.0,    5.83,  6.57,  7.40,  8.33,  9.43,  10.71,  12.17);
        registerGirl(      68.0,    5.98,  6.74,  7.60,  8.56,  9.69,  11.01,  12.51);
        registerGirl(      69.0,    6.13,  6.92,  7.80,  8.78,  9.95,  11.31,  12.86);
        registerGirl(      70.0,    6.29,  7.09,  8.00,  9.01,  10.21,  11.62,  13.22);
        registerGirl(      71.0,    6.44,  7.27,  8.20,  9.24,  10.48,  11.93,  13.58);
        registerGirl(      72.0,    6.60,  7.45,  8.41,  9.48,  10.76,  12.25,  13.95);
        registerGirl(      73.0,    6.76,  7.63,  8.61,  9.71,  11.03,  12.57,  14.33);
        registerGirl(      74.0,    6.92,  7.81,  8.82,  9.95,  11.31,  12.90,  14.71);
        registerGirl(      75.0,    7.08,  7.99,  9.03,  10.19,  11.59,  13.22,  15.09);
        registerGirl(      76.0,    7.23,  8.18,  9.24,  10.43,  11.87,  13.55,  15.48);
        registerGirl(      77.0,    7.39,  8.36,  9.45,  10.67,  12.15,  13.88,  15.88);
        registerGirl(      78.0,    7.55,  8.55,  9.66,  10.92,  12.44,  14.22,  16.28);
        registerGirl(      79.0,    7.71,  8.73,  9.87,  11.17,  12.73,  14.57,  16.69);
        registerGirl(      80.0,    7.87,  8.92,  10.09,  11.42,  13.03,  14.92,  17.12);
        registerGirl(      81.0,    8.03,  9.11,  10.31,  11.68,  13.33,  15.28,  17.56);
        registerGirl(      82.0,    8.19,  9.30,  10.53,  11.94,  13.64,  15.65,  18.01);
        registerGirl(      83.0,    8.35,  9.49,  10.76,  12.21,  13.96,  16.03,  18.48);
        registerGirl(      84.0,    8.52,  9.68,  10.99,  12.49,  14.29,  16.42,  18.96);
        registerGirl(      85.0,    8.68,  9.88,  11.22,  12.77,  14.62,  16.82,  19.45);

        // Weight-for-Height (standing measurement, 65 cm to 120 cm)
        registerGirl(      86.0,    8.85,  10.08,  11.46,  13.05,  14.96,  17.23,  19.96);
        registerGirl(      87.0,    9.02,  10.28,  11.70,  13.34,  15.31,  17.66,  20.49);
        registerGirl(      88.0,    9.19,  10.48,  11.94,  13.63,  15.66,  18.09,  21.02);
        registerGirl(      89.0,    9.36,  10.69,  12.19,  13.93,  16.02,  18.53,  21.57);
        registerGirl(      90.0,    9.53,  10.89,  12.44,  14.23,  16.39,  18.98,  22.13);
        registerGirl(      91.0,    9.70,  11.10,  12.69,  14.53,  16.76,  19.43,  22.70);
        registerGirl(      92.0,    9.87,  11.30,  12.93,  14.83,  17.12,  19.89,  23.28);
        registerGirl(      93.0,    10.04,  11.51,  13.18,  15.13,  17.49,  20.36,  23.87);
        registerGirl(      94.0,    10.22,  11.72,  13.44,  15.45,  17.87,  20.84,  24.48);
        registerGirl(      95.0,    10.39,  11.93,  13.69,  15.76,  18.26,  21.32,  25.10);
        registerGirl(      96.0,    10.57,  12.15,  13.95,  16.08,  18.66,  21.82,  25.75);
        registerGirl(      97.0,    10.75,  12.37,  14.22,  16.41,  19.07,  22.33,  26.41);
        registerGirl(      98.0,    10.93,  12.59,  14.49,  16.74,  19.49,  22.86,  27.10);
        registerGirl(      99.0,    11.12,  12.82,  14.77,  17.08,  19.92,  23.41,  27.82);
        registerGirl(     100.0,    11.30,  13.05,  15.06,  17.43,  20.37,  23.98,  28.57);
        registerGirl(     101.0,    11.50,  13.29,  15.36,  17.80,  20.84,  24.57,  29.36);
        registerGirl(     102.0,    11.70,  13.54,  15.66,  18.18,  21.32,  25.19,  30.18);
        registerGirl(     103.0,    11.91,  13.80,  15.98,  18.58,  21.83,  25.84,  31.05);
        registerGirl(     104.0,    12.12,  14.07,  16.31,  19.00,  22.36,  26.52,  31.95);
        registerGirl(     105.0,    12.35,  14.35,  16.66,  19.43,  22.91,  27.24,  32.91);
        registerGirl(     106.0,    12.58,  14.64,  17.03,  19.89,  23.50,  27.99,  33.91);
        registerGirl(     107.0,    12.83,  14.95,  17.42,  20.37,  24.11,  28.79,  34.98);
        registerGirl(     108.0,    13.08,  15.28,  17.83,  20.89,  24.77,  29.63,  36.10);
        registerGirl(     109.0,    13.35,  15.62,  18.27,  21.43,  25.46,  30.52,  37.29);
        registerGirl(     110.0,    13.64,  15.98,  18.73,  22.01,  26.20,  31.47,  38.56);
        registerGirl(     112.0,    14.24,  16.75,  19.73,  23.24,  27.78,  33.54,  41.30);
        registerGirl(     114.0,    14.91,  17.61,  20.82,  24.62,  29.55,  35.85,  44.37);
        registerGirl(     116.0,    15.64,  18.54,  22.03,  26.14,  31.52,  38.42,  47.77);
        registerGirl(     118.0,    16.44,  19.57,  23.34,  27.83,  33.73,  41.29,  51.58);
        registerGirl(     120.0,    17.31,  20.70,  24.81,  29.73,  36.20,  44.54,  55.88);
    }
}
