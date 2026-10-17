package com.post.automation.automateposhantracker.driver;

import com.post.automation.automateposhantracker.config.AutomationProperties;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

public class AndroidDriverFactory {

    public AndroidDriver createDriver(AutomationProperties properties) {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName(properties.getPlatformName());
        options.setDeviceName(properties.getDeviceName());
        options.setUdid(properties.getUdid());
        options.setAppPackage(properties.getAppPackage());
        options.setAppActivity(properties.getAppActivity());
        options.setAutomationName("UiAutomator2");
        options.setNoReset(true);
        options.setNewCommandTimeout(Duration.ofSeconds(properties.getNewCommandTimeoutSeconds()));
        options.setCapability("enforceXPath1", true);

        try {
            return new AndroidDriver(URI.create(properties.getServerUrl()).toURL(), options);
        } catch (MalformedURLException exception) {
            throw new IllegalArgumentException("Invalid Appium server URL: " + properties.getServerUrl(), exception);
        }
    }
}
