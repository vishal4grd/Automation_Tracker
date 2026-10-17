# AutoMatePoshanTracker

This project runs a plain Maven Java Appium automation flow against the Poshan Tracker app on the MuMu emulator.

## Current flow

1. Connect to the emulator through Appium.
2. Open the configured app package and activity.
3. Tap `Beneficiary`.
4. Select a beneficiary.
5. Update height and weight.
6. Tap `Save`.

## Prerequisites

- MuMu emulator running.
- ADB device visible, typically `127.0.0.1:7555`.
- Appium server running on `http://127.0.0.1:4723`.
- Appium UiAutomator2 driver installed.
- Correct app package, app activity, and screen locators in `src/main/resources/application.yaml`.

## Configure

Update the values in `src/main/resources/application.yaml`:

- `automation.app-package`
- `automation.app-activity`
- `automation.beneficiary-name`
- `automation.height`
- `automation.weight`
- locator entries under `automation.locators`

Locator format is `strategy=value`.

Supported strategies:

- `id`
- `xpath`
- `accessibilityId`
- `uiautomator`

Example:

```yaml
automation:
  locators:
    beneficiary-menu: "id=com.example:id/beneficiary"
    height-field: "id=com.example:id/height"
    weight-field: "id=com.example:id/weight"
    save-button: "id=com.example:id/save"
```

If `automation.locators.beneficiary-item` is left blank, the script will scroll and search using `automation.beneficiary-name`.

## Run

```powershell
.\mvnw.cmd exec:java
```

For a one-click local run on this machine, use:

```powershell
.\run-automation.ps1
```

This script:

- sets `JAVA_HOME` to the installed JDK 21
- adds MuMu `adb.exe` and the Appium npm shim to `PATH`
- starts Appium if port `4723` is not already open
- launches Poshan Tracker on MuMu
- runs the Maven Java automation

## Next step

Once you confirm the app package, activity, and real locators, this can be extended to:

- handle login
- pick the nth beneficiary
- read data from Excel or CSV
- retry failed updates
- capture screenshots and logs
