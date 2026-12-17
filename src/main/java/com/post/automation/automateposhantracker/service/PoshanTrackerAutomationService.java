package com.post.automation.automateposhantracker.service;

import com.post.automation.automateposhantracker.config.AutomationProperties;
import com.post.automation.automateposhantracker.driver.AndroidDriverFactory;
import com.post.automation.automateposhantracker.model.ChildProfile;
import com.post.automation.automateposhantracker.model.Gender;
import com.post.automation.automateposhantracker.model.NutritionStatus;
import com.post.automation.automateposhantracker.model.ValidationResult;
import com.post.automation.automateposhantracker.model.WhoGrowthStandard;
import com.post.automation.automateposhantracker.service.who.WhoGrowthStandardsData;
import com.post.automation.automateposhantracker.service.who.WhoGrowthValidationService;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class PoshanTrackerAutomationService {

    private static final BigDecimal CENTIMETERS_PER_INCH = new BigDecimal("2.54");
    private static final BigDecimal GRAMS_PER_KILOGRAM = new BigDecimal("1000");

    private final AdbDeviceService adbDeviceService;
    private final AndroidDriverFactory driverFactory;
    private final LocatorParser locatorParser;
    private final WhoGrowthValidationService whoGrowthValidationService;
    private final GrowthRecordLoggerService recordLoggerService;

    public PoshanTrackerAutomationService(
            AdbDeviceService adbDeviceService,
            AndroidDriverFactory driverFactory,
            LocatorParser locatorParser) {
        this(adbDeviceService, driverFactory, locatorParser, new WhoGrowthValidationService(),
                new GrowthRecordLoggerService());
    }

    public PoshanTrackerAutomationService(
            AdbDeviceService adbDeviceService,
            AndroidDriverFactory driverFactory,
            LocatorParser locatorParser,
            WhoGrowthValidationService whoGrowthValidationService) {
        this(adbDeviceService, driverFactory, locatorParser, whoGrowthValidationService,
                new GrowthRecordLoggerService());
    }

    public PoshanTrackerAutomationService(
            AdbDeviceService adbDeviceService,
            AndroidDriverFactory driverFactory,
            LocatorParser locatorParser,
            WhoGrowthValidationService whoGrowthValidationService,
            GrowthRecordLoggerService recordLoggerService) {
        this.adbDeviceService = adbDeviceService;
        this.driverFactory = driverFactory;
        this.locatorParser = locatorParser;
        this.whoGrowthValidationService = whoGrowthValidationService;
        this.recordLoggerService = recordLoggerService;
    }

    public void run(AutomationProperties properties) {
        adbDeviceService.launchApp(properties);
        AndroidDriver driver = driverFactory.createDriver(properties);
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            System.out.println("Submit After Fill: " + properties.isSubmitAfterFill());
            System.out.println("Confirm Submission: " + properties.isConfirmSubmission());
            System.out.println("WHO Validation Enabled: "
                    + (properties.getWhoValidation() != null && properties.getWhoValidation().isEnabled()));
            System.out
                    .println("Confirmation Submit Locator: " + properties.getLocators().getConfirmationSubmitButton());

            System.out.println("Navigating to Pending Beneficiaries...");
            navigateToPendingBeneficiaries(driver, properties);

            String targetChild = System.getProperty("targetChild", "").trim();
            if (!targetChild.isEmpty()) {
                System.out.println("Target Child Filter Active: " + targetChild);
            }

            int processedCount = 0;
            while (true) {
                // Ensure PENDING tab is active before each beneficiary discovery
                ensurePendingTabActive(driver, wait, properties);
                try {
                    Thread.sleep(1500); // Give list a moment to refresh after tab click
                } catch (InterruptedException e) {
                }

                if (!targetChild.isEmpty()) {
                    try {
                        WebElement searchBox = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("android.widget.EditText")));
                        searchBox.click();
                        searchBox.clear();
                        searchBox.sendKeys(targetChild);
                        Thread.sleep(1500);
                    } catch (Exception e) {
                        System.out.println("Could not use search box: " + e.getMessage());
                    }
                }

                By beneficiaryLocator = resolveBeneficiaryLocator(driver, properties);
                if (!isElementPresent(driver, wait, beneficiaryLocator)) {
                    System.out.println(targetChild.isEmpty()
                            ? "No more beneficiaries found to process."
                            : "Target child not found: " + targetChild);
                    break;
                }

                System.out.println("\n============================================================");
                System.out.println(">>> Processing Child #" + (++processedCount));

                // 1. Extract child-specific demographics (Name, Gender, Age) from list card
                ChildProfile childProfile = extractChildProfileFromCard(driver, wait, beneficiaryLocator);
                System.out.println(String.format("Child Identified: %s | Gender: %s | Age: %d months (%dY %dM)",
                        childProfile.getName(),
                        childProfile.getGender(),
                        childProfile.getAgeMonths(),
                        childProfile.getAgeMonths() / 12,
                        childProfile.getAgeMonths() % 12));

                click(wait, beneficiaryLocator);

                // 2. Read previous height and weight specific to this child from the detail
                // screen
                BigDecimal previousHeight = parseDisplayedDecimalOptional(driver, wait,
                        properties.getLocators().getPreviousHeightValue());
                BigDecimal previousWeight = parseDisplayedDecimalOptional(driver, wait,
                        properties.getLocators().getPreviousWeightValue());
                childProfile.setPreviousHeight(previousHeight);
                childProfile.setPreviousWeight(previousWeight);

                if (previousHeight != null && previousWeight != null) {
                    System.out.println(String.format("Previous Recorded Values for %s: Height = %s cm, Weight = %s kg",
                            childProfile.getName(), previousHeight.toPlainString(), previousWeight.toPlainString()));
                } else {
                    System.out.println(
                            "No previous reading found on screen. Initializing from WHO median standards for age "
                                    + childProfile.getAgeMonths() + "m.");
                }

                // 3. Compute proposed individual height & weight for this child
                BigDecimal proposedHeight = resolveProposedHeight(previousHeight, childProfile, properties);
                BigDecimal proposedWeight = resolveProposedWeight(previousWeight, childProfile, properties);

                String heightValue;
                String weightValue;
                ValidationResult validationResult = null;

                // 4. Validate this child's measurements against WHO Child Growth Standards
                // and ensure NO child falls into SAM or MAM category
                if (properties.getWhoValidation() != null && properties.getWhoValidation().isEnabled()) {
                    validationResult = whoGrowthValidationService.validateAndAdjust(childProfile, proposedHeight,
                            proposedWeight, properties);
                    System.out.println(validationResult.getMessage());
                    heightValue = formatDecimal(validationResult.getTargetHeight());
                    weightValue = formatDecimal(validationResult.getTargetWeight());

                    // Explicit SAM/MAM safety log
                    if (validationResult.getOriginalNutritionStatus().isMalnourished()) {
                        System.out.println(String.format(
                                "  ** SAFETY: Child '%s' was heading towards %s. Weight adjusted from %s to %s kg to ensure NORMAL status. **",
                                childProfile.getName(),
                                validationResult.getOriginalNutritionStatus().getLabel(),
                                formatDecimal(proposedWeight),
                                weightValue));
                    }
                } else {
                    heightValue = formatDecimal(proposedHeight);
                    weightValue = formatDecimal(proposedWeight);
                    System.out.println("Calculated height (WHO disabled): " + heightValue);
                    System.out.println("Calculated weight (WHO disabled): " + weightValue);
                }

                // 5. Input values into the form
                type(wait, properties, properties.getLocators().getHeightField(), heightValue);
                type(wait, properties, properties.getLocators().getWeightField(), weightValue);

                // 6. Submit and confirm
                if (properties.isSubmitAfterFill() && hasLocator(properties.getLocators().getSaveButton())) {
                    System.out.println("Clicking PROCEED...");
                    click(wait, properties.getLocators().getSaveButton());

                    if (properties.isConfirmSubmission()
                            && hasLocator(properties.getLocators().getConfirmationSubmitButton())) {
                        System.out.println("Clicking final SUBMIT button on confirmation dialog...");
                        click(wait, properties.getLocators().getConfirmationSubmitButton());

                        // Wait for confirmation to disappear/success screen
                        waitForSuccess(wait, properties);
                    }
                }

                // 7. Save record into daily date-stamped text file (e.g.
                // records/YYYY-MM-DD.txt)
                recordLoggerService.logRecord(
                        processedCount,
                        childProfile,
                        previousHeight,
                        previousWeight,
                        new BigDecimal(heightValue),
                        new BigDecimal(weightValue),
                        validationResult != null ? validationResult.getOriginalNutritionStatus() : null,
                        validationResult != null ? validationResult.getFinalNutritionStatus() : null,
                        validationResult != null && validationResult.isAdjusted());

                if (hasText(properties.getBeneficiaryName())) {
                    // If a specific name was targeted, stop after one processing
                    System.out.println(
                            "Target beneficiary '" + properties.getBeneficiaryName() + "' processed. Stopping.");
                    break;
                }

                // Check max-beneficiaries limit
                if (properties.getMaxBeneficiaries() > 0 && processedCount >= properties.getMaxBeneficiaries()) {
                    System.out.println(
                            "Reached max-beneficiaries limit (" + properties.getMaxBeneficiaries() + "). Stopping.");
                    break;
                }

                // 7. Return to list for the next child
                navigateBack(driver, wait, properties);
            }
        } finally {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
        }
    }

    private ChildProfile extractChildProfileFromCard(AndroidDriver driver, WebDriverWait wait, By beneficiaryLocator) {
        try {
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(beneficiaryLocator));
            String desc = element.getAttribute("content-desc");
            if (desc == null || desc.isBlank()) {
                desc = element.getAttribute("contentDescription");
            }

            if (desc != null && !desc.isBlank()) {
                return ChildProfile.parseFromCardContentDesc(desc);
            }

            // Fallback: search child TextView elements inside the card
            List<WebElement> textViews = element.findElements(By.className("android.widget.TextView"));
            String name = "Child";
            Gender gender = Gender.MALE;
            int ageMonths = 36;

            for (int i = 0; i < textViews.size(); i++) {
                String text = textViews.get(i).getText();
                if (text == null || text.isBlank())
                    continue;

                if (i == 0 && !text.equalsIgnoreCase("Gender") && !text.equalsIgnoreCase("Age")) {
                    name = text.trim();
                }
                if (text.equalsIgnoreCase("F") || text.equalsIgnoreCase("Female")) {
                    gender = Gender.FEMALE;
                } else if (text.equalsIgnoreCase("M") || text.equalsIgnoreCase("Male")) {
                    gender = Gender.MALE;
                }

                int parsed = ChildProfile.parseAgeInMonths(text);
                if (parsed > 0) {
                    ageMonths = parsed;
                }
            }

            return new ChildProfile(name, gender, ageMonths);
        } catch (Exception e) {
            System.out.println(
                    "Note: Could not extract card description (" + e.getMessage() + "). Using standard profile.");
            return new ChildProfile("Unknown Child", Gender.MALE, 36);
        }
    }

    private boolean isElementPresent(AndroidDriver driver, WebDriverWait wait, By by) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(by));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void waitForSuccess(WebDriverWait wait, AutomationProperties properties) {
        System.out.println("Waiting for success screen (Hurray!)...");
        if (hasLocator(properties.getLocators().getContinueButton())) {
            try {
                WebElement continueBtn = wait.until(
                        ExpectedConditions.elementToBeClickable(
                                locatorParser.parse(properties.getLocators().getContinueButton())));
                System.out.println("Success screen detected. Clicking CONTINUE...");
                continueBtn.click();
            } catch (TimeoutException e) {
                System.out.println("Warning: Continue button not found within timeout. Attempting to proceed.");
            }
        } else {
            // Fallback to sleep if no locator provided
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void navigateBack(AndroidDriver driver, WebDriverWait wait, AutomationProperties properties) {
        System.out.println("Navigating back to beneficiary list...");
        if (isBeneficiaryListOpen(driver)) {
            return;
        }

        // Try clicking CONTINUE if visible
        try {
            List<WebElement> continueBtns = driver.findElements(By.xpath(
                    "//*[contains(@text,'CONTINUE') or contains(@text,'Continue') or @content-desc='CONTINUE']"));
            if (!continueBtns.isEmpty()) {
                continueBtns.get(0).click();
                Thread.sleep(1500);
            }
        } catch (Exception ignored) {
        }

        if (isBeneficiaryListOpen(driver)) {
            return;
        }

        // Try pressing Android Back
        try {
            driver.navigate().back();
            Thread.sleep(1500);
        } catch (Exception ignored) {
        }

        // If back placed us on Home or Dashboard, re-navigate to Pending
        if (!isBeneficiaryListOpen(driver)) {
            navigateToPendingBeneficiaries(driver, properties);
        }
    }

    private void navigateToPendingBeneficiaries(AndroidDriver driver, AutomationProperties properties) {
        if (isBeneficiaryListOpen(driver)) {
            System.out.println("Beneficiary List is already open.");
            return;
        }

        // Try pressing back in case we're inside a child profile or detail screen
        try {
            driver.navigate().back();
            Thread.sleep(1500);
            if (isBeneficiaryListOpen(driver)) {
                System.out.println("Returned to Beneficiary List via Back.");
                return;
            }
        } catch (Exception ignored) {
        }

        // Step 1: On 1st screen (Home) -> scroll down and click on Dashboard
        System.out.println("Step 1: Scrolling down and clicking Dashboard...");
        adbDeviceService.swipeDown(properties);
        try {
            Thread.sleep(1200);
        } catch (InterruptedException ignored) {
        }
        adbDeviceService.tap(properties, 350, 980);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {
        }

        // Step 2: On 2nd screen (Dashboard) -> click Pending inside Growth Monitoring
        System.out.println("Step 2: Clicking Pending inside Growth Monitoring...");
        adbDeviceService.tap(properties, 725, 1420);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {
        }

        // Step 3: Now on 3rd screen (Beneficiary List)
        System.out.println("Step 3: Growth Monitoring Pending Beneficiary List ready.");
    }

    private boolean isBeneficiaryListOpen(AndroidDriver driver) {
        List<WebElement> elements = driver.findElements(By.xpath(
                "//*[@content-desc='PENDING' or contains(@text,'PENDING') or contains(@content-desc,'Gender')]"));
        return !elements.isEmpty();
    }

    private void ensurePendingTabActive(AndroidDriver driver, WebDriverWait wait, AutomationProperties properties) {
        try {
            List<WebElement> pendingTabs = driver.findElements(By.xpath(
                    "//*[@content-desc='PENDING' or contains(@text,'PENDING') or contains(@text,'Pending')]/ancestor-or-self::*[@clickable='true'][1]"));
            if (!pendingTabs.isEmpty()) {
                WebElement tab = pendingTabs.get(0);
                try {
                    tab.click();
                    Thread.sleep(1500);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            System.out.println("Note: PENDING tab check: " + e.getMessage());
        }
    }

    private BigDecimal resolveProposedHeight(BigDecimal previousHeight, ChildProfile profile,
            AutomationProperties properties) {
        if (hasText(properties.getHeight())) {
            return parseDecimal(properties.getHeight(), null);
        }

        if (previousHeight == null || previousHeight.compareTo(BigDecimal.ZERO) <= 0) {
            WhoGrowthStandard std = WhoGrowthStandardsData.getStandard(profile.getGender(), profile.getAgeMonths());
            return BigDecimal.valueOf(std.getHeightMedian());
        }

        BigDecimal increment;
        if (hasText(properties.getHeightIncrementCm())) {
            increment = parseDecimal(properties.getHeightIncrementCm(), "1");
        } else if (hasText(properties.getHeightIncrementInches())) {
            increment = parseDecimal(properties.getHeightIncrementInches(), "1").multiply(CENTIMETERS_PER_INCH);
        } else {
            increment = BigDecimal.ONE;
        }
        return previousHeight.add(increment);
    }

    private BigDecimal resolveProposedWeight(BigDecimal previousWeight, ChildProfile profile,
            AutomationProperties properties) {
        if (hasText(properties.getWeight())) {
            return parseDecimal(properties.getWeight(), null);
        }

        if (previousWeight == null || previousWeight.compareTo(BigDecimal.ZERO) <= 0) {
            WhoGrowthStandard std = WhoGrowthStandardsData.getStandard(profile.getGender(), profile.getAgeMonths());
            return BigDecimal.valueOf(std.getWeightMedian());
        }

        BigDecimal increment = parseDecimal(properties.getWeightIncrementGrams(), "25")
                .divide(GRAMS_PER_KILOGRAM, 6, RoundingMode.HALF_UP);
        return previousWeight.add(increment);
    }

    private BigDecimal parseDisplayedDecimalOptional(AndroidDriver driver, WebDriverWait wait, String locator) {
        if (!hasLocator(locator)) {
            return null;
        }
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            WebElement element = shortWait
                    .until(ExpectedConditions.visibilityOfElementLocated(locatorParser.parse(locator)));
            String text = element.getText();
            if (hasText(text)) {
                return new BigDecimal(text.trim());
            }
        } catch (Exception e) {
            // No previous reading displayed for this child
        }
        return null;
    }

    private BigDecimal parseDecimal(String value, String fallback) {
        String rawValue = hasText(value) ? value : fallback;
        if (!hasText(rawValue)) {
            throw new IllegalArgumentException("Numeric value is missing.");
        }
        return new BigDecimal(rawValue.trim());
    }

    private String formatDecimal(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private By resolveBeneficiaryLocator(AndroidDriver driver, AutomationProperties properties) {
        if (hasLocator(properties.getLocators().getBeneficiaryItem())) {
            return locatorParser.parse(properties.getLocators().getBeneficiaryItem());
        }

        if (hasText(properties.getBeneficiaryName())) {
            String beneficiaryName = properties.getBeneficiaryName().replace("\"", "\\\"");
            return AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView("
                            + "new UiSelector().textContains(\"" + beneficiaryName + "\"))");
        }

        // Generic locator to pick the first clickable card on the pending list
        return By.xpath(
                "(//android.view.ViewGroup[@clickable='true' and contains(@content-desc, 'Gender')])[1]");
    }

    private void click(WebDriverWait wait, String locator) {
        click(wait, locatorParser.parse(locator));
    }

    private void click(WebDriverWait wait, By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    private void type(WebDriverWait wait, AutomationProperties properties, String locator, String value) {
        By by = locatorParser.parse(locator);
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        System.out.println("Typing '" + value + "' into " + locator);
        try {
            element.click();
            element.clear();
            element.sendKeys(value);
        } catch (Exception e) {
            adbDeviceService.clearFocusedField(properties);
            adbDeviceService.typeIntoFocusedField(properties, value);
        }
    }

    private String readFieldValue(WebElement element) {
        String text = element.getText();
        if (hasText(text) && !text.startsWith("Enter ")) {
            return text.trim();
        }

        String contentDescription = element.getAttribute("contentDescription");
        if (hasText(contentDescription) && !contentDescription.startsWith("Enter ")) {
            return contentDescription.trim();
        }

        String contentDesc = element.getAttribute("content-desc");
        if (hasText(contentDesc) && !contentDesc.startsWith("Enter ")) {
            return contentDesc.trim();
        }

        return text == null ? "" : text.trim();
    }

    private boolean hasLocator(String locator) {
        return hasText(locator);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
