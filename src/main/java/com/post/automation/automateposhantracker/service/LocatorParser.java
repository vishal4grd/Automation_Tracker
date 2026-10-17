package com.post.automation.automateposhantracker.service;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
public class LocatorParser {

    public By parse(String locator) {
        if (locator == null || locator.isBlank()) {
            throw new IllegalArgumentException("Locator is blank.");
        }

        int separatorIndex = locator.indexOf('=');
        if (separatorIndex <= 0 || separatorIndex == locator.length() - 1) {
            throw new IllegalArgumentException("Locator must use the format strategy=value.");
        }

        String strategy = locator.substring(0, separatorIndex).trim();
        String value = locator.substring(separatorIndex + 1).trim();

        return switch (strategy) {
            case "id" -> By.id(value);
            case "xpath" -> By.xpath(value);
            case "accessibilityId" -> AppiumBy.accessibilityId(value);
            case "uiautomator" -> AppiumBy.androidUIAutomator(value);
            default -> throw new IllegalArgumentException("Unsupported locator strategy: " + strategy);
        };
    }
}
