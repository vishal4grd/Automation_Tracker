package com.post.automation.automateposhantracker.config;

public class AutomationProperties {

    private boolean enabled = true;
    private String serverUrl;
    private String adbPath;
    private String deviceName;
    private String udid;
    private String platformName;
    private String appPackage;
    private String appActivity;
    private boolean submitAfterFill;
    private boolean confirmSubmission;
    private long newCommandTimeoutSeconds = 120;
    private String beneficiaryName;
    private String heightIncrementInches;
    private String heightIncrementCm = "1";
    private String weightIncrementGrams = "25";
    private String height;
    private String weight;
    private int maxBeneficiaries = -1; // -1 = unlimited
    private final WhoValidationConfig whoValidation = new WhoValidationConfig();
    private final Locators locators = new Locators();

    public WhoValidationConfig getWhoValidation() {
        return whoValidation;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getAdbPath() {
        return adbPath;
    }

    public void setAdbPath(String adbPath) {
        this.adbPath = adbPath;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getUdid() {
        return udid;
    }

    public void setUdid(String udid) {
        this.udid = udid;
    }

    public String getPlatformName() {
        return platformName;
    }

    public void setPlatformName(String platformName) {
        this.platformName = platformName;
    }

    public String getAppPackage() {
        return appPackage;
    }

    public void setAppPackage(String appPackage) {
        this.appPackage = appPackage;
    }

    public String getAppActivity() {
        return appActivity;
    }

    public void setAppActivity(String appActivity) {
        this.appActivity = appActivity;
    }

    public long getNewCommandTimeoutSeconds() {
        return newCommandTimeoutSeconds;
    }

    public void setNewCommandTimeoutSeconds(long newCommandTimeoutSeconds) {
        this.newCommandTimeoutSeconds = newCommandTimeoutSeconds;
    }

    public boolean isSubmitAfterFill() {
        return submitAfterFill;
    }

    public void setSubmitAfterFill(boolean submitAfterFill) {
        this.submitAfterFill = submitAfterFill;
    }

    public boolean isConfirmSubmission() {
        return confirmSubmission;
    }

    public void setConfirmSubmission(boolean confirmSubmission) {
        this.confirmSubmission = confirmSubmission;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getHeightIncrementInches() {
        return heightIncrementInches;
    }

    public void setHeightIncrementInches(String heightIncrementInches) {
        this.heightIncrementInches = heightIncrementInches;
    }

    public String getHeightIncrementCm() {
        return heightIncrementCm;
    }

    public void setHeightIncrementCm(String heightIncrementCm) {
        this.heightIncrementCm = heightIncrementCm;
    }

    public String getWeightIncrementGrams() {
        return weightIncrementGrams;
    }

    public void setWeightIncrementGrams(String weightIncrementGrams) {
        this.weightIncrementGrams = weightIncrementGrams;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public int getMaxBeneficiaries() {
        return maxBeneficiaries;
    }

    public void setMaxBeneficiaries(int maxBeneficiaries) {
        this.maxBeneficiaries = maxBeneficiaries;
    }

    public Locators getLocators() {
        return locators;
    }

    public static class Locators {
        private String dashboardCard;
        private String growthMonitoringHeader;
        private String growthMonitoringPending;
        private String beneficiaryMenu;
        private String beneficiaryItem;
        private String previousHeightValue;
        private String previousWeightValue;
        private String heightField;
        private String weightField;
        private String saveButton;
        private String confirmationSubmitButton;
        private String continueButton;
        private String pendingTab;

        public String getDashboardCard() {
            return dashboardCard;
        }

        public void setDashboardCard(String dashboardCard) {
            this.dashboardCard = dashboardCard;
        }

        public String getGrowthMonitoringHeader() {
            return growthMonitoringHeader;
        }

        public void setGrowthMonitoringHeader(String growthMonitoringHeader) {
            this.growthMonitoringHeader = growthMonitoringHeader;
        }

        public String getGrowthMonitoringPending() {
            return growthMonitoringPending;
        }

        public void setGrowthMonitoringPending(String growthMonitoringPending) {
            this.growthMonitoringPending = growthMonitoringPending;
        }

        public String getBeneficiaryMenu() {
            return beneficiaryMenu;
        }

        public void setBeneficiaryMenu(String beneficiaryMenu) {
            this.beneficiaryMenu = beneficiaryMenu;
        }

        public String getBeneficiaryItem() {
            return beneficiaryItem;
        }

        public void setBeneficiaryItem(String beneficiaryItem) {
            this.beneficiaryItem = beneficiaryItem;
        }

        public String getHeightField() {
            return heightField;
        }

        public void setHeightField(String heightField) {
            this.heightField = heightField;
        }

        public String getPreviousHeightValue() {
            return previousHeightValue;
        }

        public void setPreviousHeightValue(String previousHeightValue) {
            this.previousHeightValue = previousHeightValue;
        }

        public String getPreviousWeightValue() {
            return previousWeightValue;
        }

        public void setPreviousWeightValue(String previousWeightValue) {
            this.previousWeightValue = previousWeightValue;
        }

        public String getWeightField() {
            return weightField;
        }

        public void setWeightField(String weightField) {
            this.weightField = weightField;
        }

        public String getSaveButton() {
            return saveButton;
        }

        public void setSaveButton(String saveButton) {
            this.saveButton = saveButton;
        }

        public String getConfirmationSubmitButton() {
            return confirmationSubmitButton;
        }

        public void setConfirmationSubmitButton(String confirmationSubmitButton) {
            this.confirmationSubmitButton = confirmationSubmitButton;
        }

        public void setContinueButton(String continueButton) {
            this.continueButton = continueButton;
        }

        public String getContinueButton() {
            return continueButton;
        }

        public void setPendingTab(String pendingTab) {
            this.pendingTab = pendingTab;
        }

        public String getPendingTab() {
            return pendingTab;
        }
    }

    public static class WhoValidationConfig {
        private boolean enabled = true;
        private String mode = "AUTO_ADJUST"; // AUTO_ADJUST, STRICT, WARN
        private double minSd = -2.0;
        private double maxSd = 2.0;
        private String apiUrl;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }

        public double getMinSd() {
            return minSd;
        }

        public void setMinSd(double minSd) {
            this.minSd = minSd;
        }

        public double getMaxSd() {
            return maxSd;
        }

        public void setMaxSd(double maxSd) {
            this.maxSd = maxSd;
        }

        public String getApiUrl() {
            return apiUrl;
        }

        public void setApiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
        }
    }
}
