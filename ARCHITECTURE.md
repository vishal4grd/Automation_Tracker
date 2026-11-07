# Architecture & Sequence Guide — AutoMate Poshan Tracker

This document provides a comprehensive overview of the **System Architecture**, **End-to-End Sequence Flow**, and **Component Interactions** for the AutoMate Poshan Tracker bot.

---

## 🏗️ 1. High-Level System Architecture

![System Architecture](architecture-diagram.svg)

The application adopts a **Layered Hybrid Automation Architecture** combining Appium (WebDriver / UiAutomator2) with low-level ADB controls to deliver reliable, high-speed mobile automation for the Poshan Tracker Android app.

```mermaid
flowchart TD
    subgraph LauncherLayer["1. Launcher Layer"]
        BatFile["run-automation.bat / run-automation.ps1"]
        EnvCheck["Environment Validator\n(JDK 21, ADB, Appium, Emulator)"]
    end

    subgraph CoreLayer["2. Application Core & Config Layer"]
        MainApp["AutoMatePoshanTrackerApplication"]
        ConfigLoader["AutomationPropertiesLoader"]
        AppYaml["application.yaml"]
    end

    subgraph ServiceLayer["3. Automation & Orchestration Layer"]
        AutoService["PoshanTrackerAutomationService\n(Main UI State Machine & Navigation)"]
        LocParser["LocatorParser\n(XPath, ID, AccessibilityID)"]
    end

    subgraph IntelligenceLayer["4. WHO Nutrition & Intelligence Layer"]
        WhoService["WhoGrowthValidationService"]
        WhoAgeData["WhoGrowthStandardsData\n(Weight-for-Age Standards)"]
        WhoHeightData["WhoWeightForHeightData\n(Weight-for-Height Z-scores)"]
    end

    subgraph DriverLayer["5. Device & Driver Layer"]
        DriverFactory["AndroidDriverFactory\n(Appium UiAutomator2 Driver)"]
        AdbService["AdbDeviceService\n(ADB Shell, Tap, Swipe, Keyevent)"]
    end

    subgraph AuditLayer["6. Audit & Persistence Layer"]
        LoggerService["GrowthRecordLoggerService"]
        AuditFile["records/YYYY-MM-DD.txt"]
    end

    subgraph TargetEnvironment["7. Execution Target (Mobile / Emulator)"]
        AppiumServer["Appium Server (Port 4723)"]
        AdbServer["ADB Daemon (127.0.0.1:7555)"]
        MuMuEmulator["MuMu Android Emulator"]
        PoshanApp["Poshan Tracker Android App"]
    end

    BatFile --> EnvCheck --> MainApp
    MainApp --> ConfigLoader
    ConfigLoader --> AppYaml
    MainApp --> AutoService
    AutoService --> LocParser
    AutoService --> WhoService
    WhoService --> WhoAgeData
    WhoService --> WhoHeightData
    AutoService --> DriverFactory
    AutoService --> AdbService
    AutoService --> LoggerService
    LoggerService --> AuditFile

    DriverFactory --> AppiumServer
    AdbService --> AdbServer
    AppiumServer --> MuMuEmulator
    AdbServer --> MuMuEmulator
    MuMuEmulator --> PoshanApp
```

---

## 🔄 2. End-to-End Sequence Diagram

![Sequence Diagram](sequence-diagram.svg)

The following sequence diagram outlines the entire lifecycle: from environment bootstrap and application startup, through navigation, card discovery, WHO SAM/MAM validation, UI form filling, submission confirmation, and daily audit logging.

```mermaid
sequenceDiagram
    autonumber
    actor User as User / Operator
    participant Script as run-automation.ps1
    participant Main as AutoMateApplication
    participant AutoService as PoshanTrackerAutomationService
    participant ADB as AdbDeviceService
    participant Driver as AndroidDriver (Appium)
    participant WHO as WhoGrowthValidationService
    participant Logger as GrowthRecordLoggerService
    participant App as Poshan Tracker App (Emulator)

    %% Phase 1: Bootstrap & Launch
    Note over User, App: PHASE 1: Bootstrap & Environment Initialization
    User->>Script: Run run-automation.bat / ps1
    Script->>Script: Verify JDK 21, Android SDK & ADB paths
    Script->>App: adb connect 127.0.0.1:7555
    Script->>Script: Check Appium (Port 4723) -> Start if offline
    Script->>Main: mvnw compile & exec:java

    Main->>Main: AutomationPropertiesLoader.load(application.yaml)
    Main->>AutoService: new PoshanTrackerAutomationService(...)
    Main->>AutoService: run(properties)

    %% Phase 2: App Launch & Navigation
    Note over AutoService, App: PHASE 2: App Launch & Screen Navigation
    AutoService->>ADB: launchApp() -> am start com.poshantracker.MainActivity
    ADB->>App: Launch App via ADB
    AutoService->>Driver: AndroidDriverFactory.createDriver()
    Driver->>App: Establish UiAutomator2 Session

    AutoService->>AutoService: navigateToPendingBeneficiaries()
    AutoService->>ADB: swipeDown() on Home screen
    AutoService->>ADB: tap(350, 980) -> Click Dashboard
    AutoService->>ADB: tap(725, 1420) -> Click Growth Monitoring Pending
    AutoService->>App: Open Pending Beneficiaries List Screen

    %% Phase 3: Beneficiary Processing Loop
    Note over AutoService, App: PHASE 3: Beneficiary Processing Loop (Repeats per Child)
    loop For each Pending Beneficiary (until empty or max limit)
        AutoService->>Driver: ensurePendingTabActive()
        AutoService->>Driver: Locate Beneficiary Card
        
        Note over AutoService, Driver: 1. Extract Demographics
        AutoService->>Driver: Extract Name, Gender, Age in Months from Card
        Driver-->>AutoService: ChildProfile (Name, Gender, AgeMonths)

        AutoService->>Driver: Click Beneficiary Card
        Driver->>App: Open Child Detail / Growth Form Screen

        Note over AutoService, Driver: 2. Read Previous Measurements
        AutoService->>Driver: Read previous Height & Weight
        Driver-->>AutoService: previousHeight, previousWeight

        Note over AutoService, WHO: 3. Calculation & WHO SAM/MAM Validation
        AutoService->>AutoService: Calculate Proposed (+1 inch / 2.54cm, +25g / 0.025kg)
        AutoService->>WHO: validateAndAdjust(ChildProfile, ProposedHeight, ProposedWeight)
        WHO->>WHO: Check Weight-for-Age Standards
        WHO->>WHO: Check Weight-for-Height Z-score (-2SD, -3SD)
        
        alt Weight falls into SAM or MAM (Malnourished)
            WHO->>WHO: Auto-Adjust weight upwards to safe NORMAL zone
        else Weight is normal
            WHO->>WHO: Retain proposed values
        end
        WHO-->>AutoService: ValidationResult (TargetHeight, TargetWeight, NutritionStatus)

        Note over AutoService, App: 4. Data Entry & Form Submission
        AutoService->>Driver: Type TargetHeight into Height EditText
        opt If Appium sendKeys fails
            AutoService->>ADB: clearFocusedField() & typeIntoFocusedField()
        end
        AutoService->>Driver: Type TargetWeight into Weight EditText

        AutoService->>Driver: Click PROCEED (AccessibilityID: PROCEED)
        AutoService->>Driver: Click SUBMIT on Confirmation Dialog
        Driver->>App: Submit Growth Data
        AutoService->>Driver: waitForSuccess() -> Click CONTINUE on Hurray Screen

        Note over AutoService, Logger: 5. Audit Logging
        AutoService->>Logger: logRecord(ChildIndex, Profile, PrevValues, NewValues, Status)
        Logger->>Logger: Append to records/YYYY-MM-DD.txt

        Note over AutoService, App: 6. Return for Next Child
        AutoService->>Driver: navigateBack() to Pending List
    end

    %% Phase 4: Teardown
    Note over AutoService, App: PHASE 4: Teardown & Session Closure
    AutoService->>Driver: driver.quit()
    AutoService-->>Main: Execution Finished
    Main-->>Script: Process Completed
    Script-->>User: Done!
```

---

## 🧩 3. Key Component Breakdown

### 1. Launcher Layer
- **`run-automation.bat` & `run-automation.ps1`**:
  - Validates JDK 21 and Android SDK existence.
  - Checks if Appium server on `127.0.0.1:4723` is listening; if not, automatically launches `appium` in a background window.
  - Connects to MuMu emulator (`adb connect 127.0.0.1:7555`).
  - Launches Poshan Tracker main activity and initiates Maven execution (`mvnw compile exec:java`).

### 2. Configuration & Core
- **`AutomationPropertiesLoader.java` & `application.yaml`**:
  - Parses YAML configuration cleanly into strongly-typed `AutomationProperties`.
  - Configures target locators, increment deltas (inches/grams), WHO validation thresholds, and iteration limits.

### 3. Orchestration Engine
- **`PoshanTrackerAutomationService.java`**:
  - Manages the main execution state machine.
  - Navigates through Home -> Dashboard -> Growth Monitoring Pending.
  - Performs dynamic child discovery and loops until all pending records are processed or `max-beneficiaries` threshold is reached.
  - Incorporates fallback back-navigation and retry loops for list refresh.

### 4. WHO Child Growth Intelligence Engine
- **`WhoGrowthValidationService.java`**:
  - Integrates official WHO Child Growth Standards (0 to 60+ months).
  - Evaluates both **Weight-for-Age** and **Weight-for-Height (WFH)** Z-scores:
    - **SAM (Severe Acute Malnutrition)**: WFH < -3 SD
    - **MAM (Moderate Acute Malnutrition)**: -3 SD <= WFH < -2 SD
    - **Normal**: -2 SD <= WFH <= +2 SD
  - In `AUTO_ADJUST` mode, automatically calculates safe normal weight to ensure children never fall into malnourished classifications.

### 5. Resilient Device Driver & ADB Services
- **`AndroidDriverFactory.java`**: Configures Appium UiAutomator2 driver with timeouts, package/activity bindings, and emulator UDID.
- **`AdbDeviceService.java`**: Provides fallback low-level ADB controls:
  - Coordinate-based taps (`adb shell input tap x y`) and swipes for responsive UI transitions.
  - Hardware key events (`input keyevent 67` for DEL, `7-16` for digits 0-9) to guarantee reliable form input even when virtual keyboards or Flutter/React Native overlays block Appium's `sendKeys`.

### 6. Audit & Persistence Layer
- **`GrowthRecordLoggerService.java`**:
  - Automatically records every processed beneficiary into `records/YYYY-MM-DD.txt`.
  - Captures timestamp, name, age, gender, previous height/weight, added increments, validated new values, and nutritional classification.
