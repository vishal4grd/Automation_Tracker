package com.post.automation.automateposhantracker.service;

import com.post.automation.automateposhantracker.config.AutomationProperties;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class AdbDeviceService {

    private static final int DEFAULT_CLEAR_KEYSTROKES = 12;

    public void launchApp(AutomationProperties properties) {
        if (properties.getAdbPath() == null || properties.getAdbPath().isBlank()) {
            return;
        }

        run(properties, "start-server");
        run(properties, "-s", properties.getUdid(), "shell", "am", "start", "-n",
                properties.getAppPackage() + "/" + properties.getAppActivity());
    }

    public void swipeDown(AutomationProperties properties) {
        ensureAdbConfigured(properties);
        run(properties, "-s", properties.getUdid(), "shell", "input", "swipe", "540", "1500", "540", "500", "300");
    }

    public void tap(AutomationProperties properties, int x, int y) {
        ensureAdbConfigured(properties);
        run(properties, "-s", properties.getUdid(), "shell", "input", "tap", String.valueOf(x), String.valueOf(y));
    }

    public void clearFocusedField(AutomationProperties properties) {
        ensureAdbConfigured(properties);
        for (int index = 0; index < DEFAULT_CLEAR_KEYSTROKES; index++) {
            run(properties, "-s", properties.getUdid(), "shell", "input", "keyevent", "67");
        }
    }

    public void typeIntoFocusedField(AutomationProperties properties, String value) {
        ensureAdbConfigured(properties);
        if (value == null || value.isBlank()) {
            return;
        }

        for (char character : value.trim().toCharArray()) {
            run(properties, "-s", properties.getUdid(), "shell", "input", "keyevent", mapCharacterToKeycode(character));
        }
    }

    private String mapCharacterToKeycode(char character) {
        if (character >= '0' && character <= '9') {
            return String.valueOf(7 + (character - '0'));
        }
        if (character == '.') {
            return "56";
        }
        throw new IllegalArgumentException("Unsupported character for adb input: " + character);
    }

    private void ensureAdbConfigured(AutomationProperties properties) {
        if (properties.getAdbPath() == null || properties.getAdbPath().isBlank()) {
            throw new IllegalStateException("automation.adb-path must be set for adb-based text input.");
        }
    }

    private void run(AutomationProperties properties, String... args) {
        List<String> command = new ArrayList<>();
        command.add(properties.getAdbPath());
        for (String arg : args) {
            command.add(arg);
        }

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);

        try {
            Process process = builder.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IllegalStateException("ADB command failed: " + String.join(" ", command));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to execute adb command.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("ADB command interrupted.", exception);
        }
    }
}
