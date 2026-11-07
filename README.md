# AutoMate Poshan Tracker

Automated Growth Monitoring data-entry bot for the **Poshan Tracker** Android application running on the MuMu Emulator. It automates beneficiary height & weight updates with intelligent **WHO Child Growth Standards validation** to prevent children from falling into **SAM (Severe Acute Malnutrition)** or **MAM (Moderate Acute Malnutrition)**.

---

## Key Features

- **Automated Workflow:** Navigates from Dashboard to Growth Monitoring Pending list, opens each child's profile, fills updated height/weight, confirms submission, and handles the success screen.
- **Child-Specific Demographics:** Extracts individual Name, Gender, and Age (in months) dynamically from each beneficiary card.
- **Intelligent WHO & SAM/MAM Prevention:**
  - Validates proposed measurements against official **WHO Child Growth Standards (Weight-for-Age and Weight-for-Height)**.
  - Automatically checks **Weight-for-Height Z-scores (-2SD / -3SD)**.
  - If a child's weight would fall into SAM or MAM, the algorithm **intelligently auto-adjusts weight upwards** into the safe **NORMAL zone**.
- **Daily Audit Logging:** Records every child's previous measurements, added increments (+inch, +grams), updated submitted values, and nutritional classification into a date-stamped text file: `records/YYYY-MM-DD.txt`.
- **One-Click Execution:** Provided with `run-automation.bat` and `run-automation.ps1` for zero-friction launch.

---

## Architecture & Sequence Diagram
For detailed architecture layers, complete sequence flow diagrams, and component breakdowns, see:
👉 **[ARCHITECTURE.md](ARCHITECTURE.md)**

---

## Quick Start

### 1. Check Prerequisites
For full installation details, environment variables, and emulator configuration, see:
👉 **[PREREQUISITES.md](PREREQUISITES.md)**

### 2. Pre-flight Setup
1. Launch **MuMu Player** and ensure Poshan Tracker app is open.
2. Ensure **Appium Server** is running on port `4723`.
3. Verify emulator connectivity:
   ```powershell
   adb connect 127.0.0.1:7555
   adb devices
   ```

### 3. Run Automation
- **Option 1 (One-Click):** Double click `run-automation.bat`
- **Option 2 (PowerShell):**
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\run-automation.ps1
  ```
- **Option 3 (Maven):**
  ```powershell
  .\mvnw.cmd exec:java
  ```

---

## Configuration (`application.yaml`)

Edit `src/main/resources/application.yaml` to adjust behavior:

| Property | Default | Description |
| :--- | :--- | :--- |
| `max-beneficiaries` | `-1` | Number of children to process (`-1` = all, `1` = test run) |
| `height-increment-inches` | `"1"` | Height added per update (1 inch = 2.54 cm) |
| `weight-increment-grams` | `"25"` | Weight added per update (25 gm = 0.025 kg) |
| `who-validation.enabled` | `true` | Enable WHO growth validation |
| `who-validation.mode` | `AUTO_ADJUST` | Prevents SAM/MAM by auto-correcting weight |
| `confirm-submission` | `true` | Automatically clicks final SUBMIT confirmation |

---

## Daily Audit Log Output (`records/YYYY-MM-DD.txt`)

Example entry:
```text
================================================================================
POSHAN TRACKER - GROWTH MONITORING DAILY AUDIT LOG
Date: 2026-10-17
================================================================================

[2026-10-17 14:40:22] Child #1: Kartik Kumar Singh
  * Profile     : MALE, 70 months (5Y 10M)
  * Previous    : Height = 128.62 cm    | Weight = 22.09 kg
  * Added/Inc   : Height = +2.54 cm     | Weight = +0.025 kg (+25 gm)
  * Updated     : Height = 131.16 cm    | Weight = 22.12 kg
  * Status      : NORMAL
  * Submission  : SUCCESS
--------------------------------------------------------------------------------
```

---

## Project Structure

```
AutoMatePoshanTracker/
├── PREREQUISITES.md                  # Comprehensive setup & troubleshooting guide
├── README.md                         # Project documentation
├── pom.xml                           # Maven dependencies
├── run-automation.bat                # 1-click Windows batch launcher
├── run-automation.ps1                # Automated environment setup & launch script
├── records/                          # Auto-generated daily audit logs (YYYY-MM-DD.txt)
└── src/main/java/com/post/automation/automateposhantracker/
    ├── AutoMatePoshanTrackerApplication.java  # Main runner entry point
    ├── config/                       # Configuration loader & properties
    ├── driver/                       # Appium AndroidDriver factory
    ├── model/                        # ChildProfile, NutritionStatus, ValidationResult
    └── service/                      # Core automation & WHO services
        ├── PoshanTrackerAutomationService.java # Main UI interaction loop
        ├── GrowthRecordLoggerService.java     # Daily date-stamped audit file logger
        └── who/                               # WHO Standards data & SAM/MAM prevention
```
