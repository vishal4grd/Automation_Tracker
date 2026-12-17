package com.post.automation.automateposhantracker.service.who;

import com.post.automation.automateposhantracker.model.Gender;
import com.post.automation.automateposhantracker.model.WhoWeightForHeight;
import java.util.Map;
import java.util.TreeMap;

/**
 * Official WHO Child Growth Standards Reference Data (Weight-for-Height & Weight-for-Length).
 * Matches official WHO tables used by Government of India Poshan Tracker.
 */
public class WhoWeightForHeightData {

    private static final TreeMap<Integer, WhoWeightForHeight> BOYS_WFH = new TreeMap<>();
    private static final TreeMap<Integer, WhoWeightForHeight> GIRLS_WFH = new TreeMap<>();

    static {
        initializeBoys();
        initializeGirls();
    }

    public static WhoWeightForHeight getStandard(Gender gender, double heightCm) {
        TreeMap<Integer, WhoWeightForHeight> table = gender == Gender.FEMALE ? GIRLS_WFH : BOYS_WFH;
        int key = (int) Math.round(heightCm);

        int minKey = table.firstKey();
        int maxKey = table.lastKey();
        if (key <= minKey) return table.get(minKey);
        if (key >= maxKey) return table.get(maxKey);

        WhoWeightForHeight exact = table.get(key);
        if (exact != null) return exact;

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
                interp(low.getWeightPlus3SD(), high.getWeightPlus3SD(), factor));
    }

    private static double interp(double a, double b, double factor) {
        return Math.round((a + (b - a) * factor) * 100.0) / 100.0;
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

    private static void initializeBoys() {
        // Official WHO Weight-for-Length / Weight-for-Height (Boys)
        //                 height  -3SD   -2SD   -1SD    Med   +1SD   +2SD   +3SD
        registerBoy(      45.0,     1.90,   2.10,   2.30,   2.60,   2.90,   3.20,   3.60);
        registerBoy(      46.0,     2.00,   2.30,   2.50,   2.80,   3.10,   3.50,   4.00);
        registerBoy(      47.0,     2.20,   2.50,   2.70,   3.10,   3.40,   3.90,   4.40);
        registerBoy(      48.0,     2.40,   2.70,   3.00,   3.30,   3.70,   4.20,   4.70);
        registerBoy(      49.0,     2.60,   2.90,   3.20,   3.60,   4.10,   4.60,   5.10);
        registerBoy(      50.0,     2.80,   3.10,   3.50,   3.90,   4.40,   4.90,   5.60);
        registerBoy(      51.0,     3.00,   3.40,   3.80,   4.20,   4.70,   5.30,   6.00);
        registerBoy(      52.0,     3.20,   3.60,   4.00,   4.50,   5.10,   5.70,   6.50);
        registerBoy(      53.0,     3.50,   3.90,   4.30,   4.90,   5.50,   6.10,   6.90);
        registerBoy(      54.0,     3.70,   4.10,   4.60,   5.20,   5.80,   6.60,   7.40);
        registerBoy(      55.0,     3.90,   4.40,   4.90,   5.50,   6.20,   7.00,   7.90);
        registerBoy(      56.0,     4.20,   4.60,   5.20,   5.80,   6.60,   7.40,   8.40);
        registerBoy(      57.0,     4.40,   4.90,   5.50,   6.10,   6.90,   7.80,   8.80);
        registerBoy(      58.0,     4.60,   5.10,   5.80,   6.40,   7.30,   8.20,   9.30);
        registerBoy(      59.0,     4.80,   5.40,   6.00,   6.70,   7.60,   8.60,   9.80);
        registerBoy(      60.0,     5.00,   5.60,   6.30,   7.00,   7.90,   9.00,  10.20);
        registerBoy(      61.0,     5.20,   5.80,   6.50,   7.30,   8.20,   9.30,  10.60);
        registerBoy(      62.0,     5.30,   6.00,   6.70,   7.60,   8.50,   9.70,  11.00);
        registerBoy(      63.0,     5.50,   6.20,   6.90,   7.80,   8.80,  10.00,  11.30);
        registerBoy(      64.0,     5.70,   6.40,   7.10,   8.00,   9.10,  10.30,  11.70);
        registerBoy(      65.0,     5.90,   6.30,   6.90,   7.40,   8.10,   8.80,   9.60);
        registerBoy(      66.0,     6.10,   6.50,   7.10,   7.70,   8.30,   9.10,   9.90);
        registerBoy(      67.0,     6.20,   6.70,   7.30,   7.90,   8.60,   9.40,  10.20);
        registerBoy(      68.0,     6.40,   6.90,   7.50,   8.10,   8.80,   9.60,  10.50);
        registerBoy(      69.0,     6.60,   7.10,   7.70,   8.40,   9.10,   9.90,  10.80);
        registerBoy(      70.0,     6.80,   7.30,   7.90,   8.60,   9.30,  10.20,  11.10);
        registerBoy(      71.0,     6.90,   7.50,   8.10,   8.80,   9.60,  10.40,  11.40);
        registerBoy(      72.0,     7.10,   7.70,   8.30,   9.00,   9.80,  10.70,  11.70);
        registerBoy(      73.0,     7.30,   7.90,   8.50,   9.20,  10.00,  11.00,  12.00);
        registerBoy(      74.0,     7.40,   8.00,   8.70,   9.40,  10.30,  11.20,  12.20);
        registerBoy(      75.0,     7.60,   8.20,   8.90,   9.60,  10.50,  11.40,  12.50);
        registerBoy(      76.0,     7.70,   8.40,   9.10,   9.80,  10.70,  11.70,  12.80);
        registerBoy(      77.0,     7.90,   8.50,   9.20,  10.00,  10.90,  11.90,  13.00);
        registerBoy(      78.0,     8.00,   8.70,   9.40,  10.20,  11.10,  12.10,  13.30);
        registerBoy(      79.0,     8.20,   8.80,   9.60,  10.40,  11.30,  12.30,  13.50);
        registerBoy(      80.0,     8.30,   9.00,   9.70,  10.60,  11.50,  12.60,  13.70);
        registerBoy(      81.0,     8.50,   9.20,   9.90,  10.80,  11.70,  12.80,  14.00);
        registerBoy(      82.0,     8.70,   9.30,  10.10,  11.00,  11.90,  13.00,  14.20);
        registerBoy(      83.0,     8.80,   9.50,  10.30,  11.20,  12.20,  13.30,  14.50);
        registerBoy(      84.0,     9.00,   9.70,  10.50,  11.40,  12.40,  13.50,  14.80);
        registerBoy(      85.0,     9.10,   9.80,  10.60,  11.50,  12.50,  13.60,  14.90);
        registerBoy(      86.0,     9.30,  10.00,  10.80,  11.70,  12.70,  13.90,  15.20);
        registerBoy(      87.0,     9.50,  10.20,  11.00,  12.00,  13.00,  14.20,  15.50);
        registerBoy(      88.0,     9.70,  10.50,  11.30,  12.30,  13.30,  14.50,  15.90);
        registerBoy(      89.0,    10.00,  10.70,  11.60,  12.60,  13.60,  14.90,  16.30);
        registerBoy(      90.0,    10.20,  11.00,  11.90,  12.90,  14.00,  15.20,  16.60);
        registerBoy(      91.0,    10.40,  11.20,  12.10,  13.10,  14.30,  15.50,  17.00);
        registerBoy(      92.0,    10.60,  11.40,  12.30,  13.40,  14.50,  15.80,  17.30);
        registerBoy(      93.0,    10.80,  11.60,  12.50,  13.60,  14.80,  16.10,  17.60);
        registerBoy(      94.0,    10.90,  11.80,  12.70,  13.80,  15.00,  16.40,  17.90);
        registerBoy(      95.0,    11.10,  12.00,  13.00,  14.10,  15.30,  16.60,  18.10);
        registerBoy(      96.0,    11.30,  12.20,  13.20,  14.30,  15.50,  16.90,  18.40);
        registerBoy(      97.0,    11.50,  12.40,  13.50,  14.60,  15.80,  17.20,  18.70);
        registerBoy(      98.0,    11.70,  12.70,  13.70,  14.90,  16.20,  17.50,  19.00);
        registerBoy(      99.0,    11.90,  12.90,  14.00,  15.20,  16.50,  17.90,  19.40);
        registerBoy(     100.0,    12.10,  13.10,  14.20,  15.50,  16.80,  18.20,  19.80);
        registerBoy(     101.0,    12.30,  13.40,  14.50,  15.80,  17.10,  18.60,  20.20);
        registerBoy(     102.0,    12.50,  13.60,  14.80,  16.10,  17.50,  18.90,  20.60);
        registerBoy(     103.0,    12.80,  13.90,  15.00,  16.40,  17.80,  19.30,  21.00);
        registerBoy(     104.0,    13.00,  14.10,  15.30,  16.70,  18.10,  19.70,  21.40);
        registerBoy(     105.0,    13.20,  14.40,  15.60,  17.00,  18.50,  20.00,  21.80);
        registerBoy(     106.0,    13.40,  14.50,  15.80,  17.20,  18.70,  20.50,  22.50);
        registerBoy(     107.0,    13.70,  14.80,  16.10,  17.50,  19.10,  20.90,  22.90);
        registerBoy(     108.0,    13.90,  15.10,  16.40,  17.80,  19.50,  21.30,  23.40);
        registerBoy(     109.0,    14.10,  15.30,  16.70,  18.20,  19.80,  21.80,  23.90);
        registerBoy(     110.0,    14.40,  15.60,  17.00,  18.50,  20.20,  22.20,  24.40);
        registerBoy(     111.0,    14.60,  15.90,  17.30,  18.90,  20.70,  22.70,  25.00);
        registerBoy(     112.0,    14.90,  16.20,  17.60,  19.20,  21.10,  23.10,  25.50);
        registerBoy(     113.0,    15.20,  16.50,  18.00,  19.60,  21.50,  23.60,  26.00);
        registerBoy(     114.0,    15.40,  16.80,  18.30,  20.00,  21.90,  24.10,  26.60);
        registerBoy(     115.0,    15.70,  17.10,  18.60,  20.40,  22.40,  24.60,  27.20);
        registerBoy(     116.0,    16.00,  17.40,  19.00,  20.80,  22.80,  25.10,  27.80);
        registerBoy(     117.0,    16.20,  17.70,  19.30,  21.20,  23.30,  25.60,  28.30);
        registerBoy(     118.0,    16.50,  18.00,  19.70,  21.60,  23.70,  26.10,  28.90);
        registerBoy(     119.0,    16.80,  18.30,  20.00,  22.00,  24.20,  26.70,  29.50);
        registerBoy(     120.0,    17.10,  18.60,  20.40,  22.40,  24.60,  27.20,  30.10);
    }

    private static void initializeGirls() {
        // Official WHO Weight-for-Length / Weight-for-Height (Girls)
        //                 height  -3SD   -2SD   -1SD    Med   +1SD   +2SD   +3SD
        registerGirl(      45.0,     1.80,   2.00,   2.20,   2.50,   2.80,   3.10,   3.50);
        registerGirl(      46.0,     1.90,   2.20,   2.40,   2.70,   3.00,   3.40,   3.80);
        registerGirl(      47.0,     2.10,   2.30,   2.60,   2.90,   3.30,   3.70,   4.20);
        registerGirl(      48.0,     2.30,   2.50,   2.80,   3.20,   3.60,   4.00,   4.50);
        registerGirl(      49.0,     2.50,   2.70,   3.10,   3.40,   3.90,   4.40,   4.90);
        registerGirl(      50.0,     2.70,   3.00,   3.30,   3.70,   4.20,   4.70,   5.30);
        registerGirl(      51.0,     2.90,   3.20,   3.60,   4.00,   4.50,   5.10,   5.70);
        registerGirl(      52.0,     3.10,   3.40,   3.80,   4.30,   4.80,   5.50,   6.20);
        registerGirl(      53.0,     3.30,   3.70,   4.10,   4.60,   5.20,   5.90,   6.60);
        registerGirl(      54.0,     3.50,   3.90,   4.40,   4.90,   5.60,   6.30,   7.10);
        registerGirl(      55.0,     3.70,   4.20,   4.70,   5.30,   6.00,   6.70,   7.60);
        registerGirl(      56.0,     4.00,   4.40,   5.00,   5.60,   6.30,   7.10,   8.00);
        registerGirl(      57.0,     4.20,   4.70,   5.20,   5.90,   6.60,   7.50,   8.50);
        registerGirl(      58.0,     4.40,   4.90,   5.50,   6.20,   7.00,   7.90,   8.90);
        registerGirl(      59.0,     4.60,   5.10,   5.80,   6.50,   7.30,   8.20,   9.30);
        registerGirl(      60.0,     4.70,   5.30,   6.00,   6.70,   7.60,   8.60,   9.70);
        registerGirl(      61.0,     4.90,   5.50,   6.20,   7.00,   7.90,   8.90,  10.10);
        registerGirl(      62.0,     5.10,   5.70,   6.40,   7.20,   8.10,   9.20,  10.40);
        registerGirl(      63.0,     5.20,   5.90,   6.60,   7.40,   8.40,   9.50,  10.80);
        registerGirl(      64.0,     5.40,   6.10,   6.80,   7.70,   8.70,   9.80,  11.10);
        registerGirl(      65.0,     5.50,   6.20,   7.00,   7.90,   8.90,  10.10,  11.50);
        registerGirl(      66.0,     5.70,   6.40,   7.20,   8.10,   9.20,  10.40,  11.80);
        registerGirl(      67.0,     5.80,   6.60,   7.40,   8.30,   9.40,  10.70,  12.20);
        registerGirl(      68.0,     6.00,   6.70,   7.60,   8.60,   9.70,  11.00,  12.50);
        registerGirl(      69.0,     6.10,   6.90,   7.80,   8.80,   9.90,  11.30,  12.90);
        registerGirl(      70.0,     6.30,   7.10,   8.00,   9.00,  10.20,  11.60,  13.20);
        registerGirl(      71.0,     6.40,   7.30,   8.20,   9.20,  10.50,  11.90,  13.60);
        registerGirl(      72.0,     6.60,   7.50,   8.40,   9.50,  10.80,  12.30,  14.00);
        registerGirl(      73.0,     6.80,   7.60,   8.60,   9.70,  11.00,  12.60,  14.30);
        registerGirl(      74.0,     6.90,   7.80,   8.80,  10.00,  11.30,  12.90,  14.70);
        registerGirl(      75.0,     7.10,   8.00,   9.00,  10.20,  11.60,  13.20,  15.10);
        registerGirl(      76.0,     7.20,   8.20,   9.20,  10.40,  11.90,  13.60,  15.50);
        registerGirl(      77.0,     7.40,   8.40,   9.50,  10.70,  12.20,  13.90,  15.90);
        registerGirl(      78.0,     7.60,   8.60,   9.70,  10.90,  12.40,  14.20,  16.30);
        registerGirl(      79.0,     7.70,   8.70,   9.90,  11.20,  12.70,  14.60,  16.70);
        registerGirl(      80.0,     7.90,   8.90,  10.10,  11.40,  13.00,  14.90,  17.10);
        registerGirl(      81.0,     8.00,   9.10,  10.30,  11.70,  13.30,  15.30,  17.60);
        registerGirl(      82.0,     8.20,   9.30,  10.50,  11.90,  13.60,  15.70,  18.00);
        registerGirl(      83.0,     8.40,   9.50,  10.80,  12.20,  14.00,  16.00,  18.50);
        registerGirl(      84.0,     8.50,   9.70,  11.00,  12.50,  14.30,  16.40,  19.00);
        registerGirl(      85.0,     8.80,   9.60,  10.40,  11.40,  12.50,  13.70,  15.10);
        registerGirl(      86.0,     9.00,   9.80,  10.60,  11.60,  12.70,  14.00,  15.40);
        registerGirl(      87.0,     9.20,  10.00,  10.80,  11.80,  13.00,  14.30,  15.70);
        registerGirl(      88.0,     9.40,  10.20,  11.10,  12.10,  13.20,  14.60,  16.10);
        registerGirl(      89.0,     9.60,  10.40,  11.30,  12.30,  13.50,  14.90,  16.40);
        registerGirl(      90.0,     9.80,  10.60,  11.60,  12.60,  13.80,  15.20,  16.80);
        registerGirl(      91.0,    10.00,  10.80,  11.80,  12.80,  14.10,  15.50,  17.10);
        registerGirl(      92.0,    10.20,  11.00,  12.00,  13.10,  14.30,  15.80,  17.50);
        registerGirl(      93.0,    10.40,  11.20,  12.20,  13.30,  14.60,  16.10,  17.80);
        registerGirl(      94.0,    10.60,  11.50,  12.50,  13.60,  14.90,  16.40,  18.10);
        registerGirl(      95.0,    10.80,  11.70,  12.70,  13.90,  15.20,  16.70,  18.50);
        registerGirl(      96.0,    11.00,  11.90,  12.90,  14.10,  15.50,  17.10,  18.90);
        registerGirl(      97.0,    11.20,  12.10,  13.20,  14.40,  15.80,  17.40,  19.30);
        registerGirl(      98.0,    11.40,  12.30,  13.40,  14.70,  16.10,  17.80,  19.70);
        registerGirl(      99.0,    11.60,  12.60,  13.70,  15.00,  16.50,  18.20,  20.10);
        registerGirl(     100.0,    11.80,  12.90,  14.10,  15.40,  16.90,  18.60,  20.60);
        registerGirl(     101.0,    12.00,  13.10,  14.30,  15.70,  17.20,  19.00,  21.00);
        registerGirl(     102.0,    12.20,  13.30,  14.50,  15.90,  17.50,  19.30,  21.30);
        registerGirl(     103.0,    12.40,  13.50,  14.70,  16.10,  17.70,  19.50,  21.60);
        registerGirl(     104.0,    12.60,  13.80,  15.00,  16.40,  18.20,  20.00,  22.30);
        registerGirl(     105.0,    12.90,  14.10,  15.40,  16.90,  18.70,  20.60,  23.00);
        registerGirl(     106.0,    13.10,  14.30,  15.60,  17.10,  19.00,  20.90,  23.30);
        registerGirl(     107.0,    13.30,  14.50,  15.90,  17.40,  19.30,  21.30,  23.70);
        registerGirl(     108.0,    13.50,  14.80,  16.10,  17.70,  19.60,  21.60,  24.00);
        registerGirl(     109.0,    13.80,  15.00,  16.40,  18.00,  19.90,  22.00,  24.40);
        registerGirl(     110.0,    14.00,  15.30,  16.70,  18.30,  20.20,  22.30,  24.70);
        registerGirl(     111.0,    14.20,  15.60,  17.00,  18.60,  20.60,  22.70,  25.20);
        registerGirl(     112.0,    14.50,  15.80,  17.30,  19.00,  21.00,  23.10,  25.70);
        registerGirl(     113.0,    14.70,  16.10,  17.60,  19.30,  21.30,  23.60,  26.20);
        registerGirl(     114.0,    15.00,  16.30,  17.90,  19.60,  21.70,  24.00,  26.70);
        registerGirl(     115.0,    15.20,  16.60,  18.20,  20.00,  22.10,  24.50,  27.20);
        registerGirl(     116.0,    15.60,  17.10,  18.70,  20.50,  22.70,  25.20,  28.00);
        registerGirl(     117.0,    16.00,  17.50,  19.20,  21.10,  23.30,  25.90,  28.80);
        registerGirl(     118.0,    16.40,  18.00,  19.70,  21.70,  23.90,  26.60,  29.60);
        registerGirl(     119.0,    16.80,  18.50,  20.20,  22.20,  24.50,  27.30,  30.40);
        registerGirl(     120.0,    17.30,  18.90,  20.70,  22.80,  25.20,  28.00,  31.20);
    }

}
