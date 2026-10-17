package com.post.automation.automateposhantracker.service;

import com.post.automation.automateposhantracker.model.ChildProfile;
import com.post.automation.automateposhantracker.model.NutritionStatus;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GrowthRecordLoggerService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Path recordsDirectory;

    public GrowthRecordLoggerService() {
        this(Paths.get("records"));
    }

    public GrowthRecordLoggerService(Path recordsDirectory) {
        this.recordsDirectory = recordsDirectory;
    }

    /**
     * Appends a child's growth update record to a text file named with today's date (e.g. records/2026-10-17.txt).
     */
    public synchronized void logRecord(
            int childIndex,
            ChildProfile childProfile,
            BigDecimal prevHeight,
            BigDecimal prevWeight,
            BigDecimal newHeight,
            BigDecimal newWeight,
            NutritionStatus origStatus,
            NutritionStatus finalStatus,
            boolean wasAdjusted) {

        try {
            if (!Files.exists(recordsDirectory)) {
                Files.createDirectories(recordsDirectory);
            }

            LocalDate today = LocalDate.now();
            Path filePath = recordsDirectory.resolve(today.toString() + ".txt");
            boolean isNewFile = !Files.exists(filePath);

            try (BufferedWriter writer = Files.newBufferedWriter(
                    filePath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {

                if (isNewFile) {
                    writer.write("================================================================================");
                    writer.newLine();
                    writer.write("POSHAN TRACKER - GROWTH MONITORING DAILY AUDIT LOG");
                    writer.newLine();
                    writer.write("Date: " + today);
                    writer.newLine();
                    writer.write("================================================================================");
                    writer.newLine();
                    writer.newLine();
                }

                // Calculate exact additions
                BigDecimal heightDiff = (prevHeight != null && newHeight != null)
                        ? newHeight.subtract(prevHeight)
                        : BigDecimal.ZERO;
                BigDecimal weightDiff = (prevWeight != null && newWeight != null)
                        ? newWeight.subtract(prevWeight)
                        : BigDecimal.ZERO;

                String prevHStr = prevHeight != null ? prevHeight.toPlainString() + " cm" : "N/A";
                String prevWStr = prevWeight != null ? prevWeight.toPlainString() + " kg" : "N/A";

                String newHStr = newHeight != null ? newHeight.toPlainString() + " cm" : "N/A";
                String newWStr = newWeight != null ? newWeight.toPlainString() + " kg" : "N/A";

                String addHStr = String.format("+%.2f cm", heightDiff.doubleValue());
                String addWStr = String.format("+%.3f kg (+%.0f gm)", weightDiff.doubleValue(), weightDiff.doubleValue() * 1000);

                String statusInfo;
                if (wasAdjusted) {
                    statusInfo = String.format("%s -> %s (SAM/MAM Auto-Adjusted)", origStatus.getLabel(), finalStatus.getLabel());
                } else if (finalStatus != null) {
                    statusInfo = finalStatus.getLabel();
                } else {
                    statusInfo = "NORMAL";
                }

                writer.write(String.format("[%s] Child #%d: %s\n", LocalDateTime.now().format(TIME_FORMATTER), childIndex, childProfile.getName()));
                writer.write(String.format("  * Profile     : %s, %d months (%dY %dM)\n",
                        childProfile.getGender(),
                        childProfile.getAgeMonths(),
                        childProfile.getAgeMonths() / 12,
                        childProfile.getAgeMonths() % 12));
                writer.write(String.format("  * Previous    : Height = %-12s | Weight = %s\n", prevHStr, prevWStr));
                writer.write(String.format("  * Added/Inc   : Height = %-12s | Weight = %s\n", addHStr, addWStr));
                writer.write(String.format("  * Updated     : Height = %-12s | Weight = %s\n", newHStr, newWStr));
                writer.write(String.format("  * Status      : %s\n", statusInfo));
                writer.write(String.format("  * Submission  : SUCCESS\n"));
                writer.write("--------------------------------------------------------------------------------\n");
                writer.flush();

                System.out.println("  [Record Logged] Saved to file: " + filePath.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Failed to write record to file: " + e.getMessage());
        }
    }
}
