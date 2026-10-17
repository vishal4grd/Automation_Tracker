package com.post.automation.automateposhantracker.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;

public final class AutomationPropertiesLoader {

    private AutomationPropertiesLoader() {
    }

    @SuppressWarnings("unchecked")
    public static AutomationProperties load(String path) {
        try (InputStream inputStream = Files.newInputStream(Path.of(path))) {
            Yaml yaml = new Yaml();
            Map<String, Object> root = yaml.load(inputStream);
            if (root == null) {
                throw new IllegalArgumentException("Configuration file is empty.");
            }

            Map<String, Object> automation = (Map<String, Object>) root.get("automation");
            if (automation == null) {
                throw new IllegalArgumentException("Missing 'automation' section in configuration.");
            }

            AutomationProperties properties = new AutomationProperties();
            properties.setEnabled(readBoolean(automation, "enabled", true));
            properties.setServerUrl(readString(automation, "server-url"));
            properties.setAdbPath(readString(automation, "adb-path"));
            properties.setDeviceName(readString(automation, "device-name"));
            properties.setUdid(readString(automation, "udid"));
            properties.setPlatformName(readString(automation, "platform-name"));
            properties.setAppPackage(readString(automation, "app-package"));
            properties.setAppActivity(readString(automation, "app-activity"));
            properties.setSubmitAfterFill(readBoolean(automation, "submit-after-fill", false));
            properties.setNewCommandTimeoutSeconds(readLong(automation, "new-command-timeout-seconds", 120L));
            properties.setBeneficiaryName(readString(automation, "beneficiary-name"));
            properties.setHeightIncrementInches(readString(automation, "height-increment-inches"));
            properties.setHeightIncrementCm(readString(automation, "height-increment-cm"));
            properties.setWeightIncrementGrams(readString(automation, "weight-increment-grams"));
            properties.setHeight(readString(automation, "height"));
            properties.setWeight(readString(automation, "weight"));
            properties.setConfirmSubmission(readBoolean(automation, "confirm-submission", false));
            properties.setMaxBeneficiaries((int) readLong(automation, "max-beneficiaries", -1L));

            Map<String, Object> whoValidation = (Map<String, Object>) automation.get("who-validation");
            if (whoValidation != null) {
                properties.getWhoValidation().setEnabled(readBoolean(whoValidation, "enabled", true));
                properties.getWhoValidation().setMode(readString(whoValidation, "mode"));
                properties.getWhoValidation().setMinSd(readDouble(whoValidation, "min-sd", -2.0));
                properties.getWhoValidation().setMaxSd(readDouble(whoValidation, "max-sd", 2.0));
                properties.getWhoValidation().setApiUrl(readString(whoValidation, "api-url"));
            }

            Map<String, Object> locators = (Map<String, Object>) automation.get("locators");
            if (locators != null) {
                properties.getLocators().setDashboardCard(readString(locators, "dashboard-card"));
                properties.getLocators().setGrowthMonitoringHeader(readString(locators, "growth-monitoring-header"));
                properties.getLocators().setGrowthMonitoringPending(readString(locators, "growth-monitoring-pending"));
                properties.getLocators().setBeneficiaryMenu(readString(locators, "beneficiary-menu"));
                properties.getLocators().setBeneficiaryItem(readString(locators, "beneficiary-item"));
                properties.getLocators().setPreviousHeightValue(readString(locators, "previous-height-value"));
                properties.getLocators().setPreviousWeightValue(readString(locators, "previous-weight-value"));
                properties.getLocators().setHeightField(readString(locators, "height-field"));
                properties.getLocators().setWeightField(readString(locators, "weight-field"));
                properties.getLocators().setSaveButton(readString(locators, "save-button"));
                properties.getLocators()
                        .setConfirmationSubmitButton(readString(locators, "confirmation-submit-button"));
                properties.getLocators().setContinueButton(readString(locators, "continue-button"));
                properties.getLocators().setPendingTab(readString(locators, "pending-tab"));
            }

            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load configuration from " + path, exception);
        }
    }

    private static double readDouble(Map<String, Object> values, String key, double defaultValue) {
        Object value = values.get(key);
        return value == null ? defaultValue : Double.parseDouble(String.valueOf(value));
    }

    private static String readString(Map<String, Object> values, String key) {
        Object value = values.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private static boolean readBoolean(Map<String, Object> values, String key, boolean defaultValue) {
        Object value = values.get(key);
        return value == null ? defaultValue : Boolean.parseBoolean(String.valueOf(value));
    }

    private static long readLong(Map<String, Object> values, String key, long defaultValue) {
        Object value = values.get(key);
        return value == null ? defaultValue : Long.parseLong(String.valueOf(value));
    }
}
