package com.post.automation.automateposhantracker;

import com.post.automation.automateposhantracker.config.AutomationProperties;
import com.post.automation.automateposhantracker.config.AutomationPropertiesLoader;
import com.post.automation.automateposhantracker.driver.AndroidDriverFactory;
import com.post.automation.automateposhantracker.service.AdbDeviceService;
import com.post.automation.automateposhantracker.service.LocatorParser;
import com.post.automation.automateposhantracker.service.PoshanTrackerAutomationService;

public class AutoMatePoshanTrackerApplication {

    public static void main(String[] args) {
        AutomationProperties properties = AutomationPropertiesLoader.load("src/main/resources/application.yaml");
        if (!properties.isEnabled()) {
            return;
        }

        PoshanTrackerAutomationService automationService = new PoshanTrackerAutomationService(
                new AdbDeviceService(),
                new AndroidDriverFactory(),
                new LocatorParser());
        automationService.run(properties);
    }

}
