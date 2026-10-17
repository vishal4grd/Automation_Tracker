# Prerequisites & Setup Guide — AutoMate Poshan Tracker

This document contains everything required to configure, install, and run this automation project on any Windows system from scratch.

---

## 1. System Requirements

| Component | Minimum Specification | Recommended |
| :--- | :--- | :--- |
| **Operating System** | Windows 10 (64-bit) | Windows 11 (64-bit) |
| **RAM** | 8 GB | 16 GB+ (to comfortably run MuMu + Appium + IDE) |
| **Disk Space** | 10 GB free space | SSD with 20 GB+ free space |
| **Virtualization** | Intel VT-x / AMD-V enabled in BIOS | Enabled |

---

## 2. Required Software & Downloads

### A. Java Development Kit (JDK 17 or 21)
- **Version:** JDK 17 or JDK 21 (LTS)
- **Download:** [Eclipse Adoptium Temurin](https://adoptium.net/) or [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)
- **Default Installation Path Example:** `C:\Java\jdk-21` or `C:\Program Files\Java\jdk-21`
- **Verify Command:**
  ```powershell
  java -version
  ```

### B. Android Emulator (MuMu Player 12)
- **Version:** MuMu Player 12 (Android 12 64-bit recommended)
- **Download:** [https://www.mumuplayer.com/](https://www.mumuplayer.com/)
- **MuMu Settings Configuration:**
  1. Open MuMu Player Settings -> **General / Advanced**.
  2. Resolution: `1600x900` or `1280x720` (Tablet / Mobile mode).
  3. Root Permission: **Enable**.
  4. ADB Debugging: **Enable** (MuMu default ADB port is `127.0.0.1:7555`).

### C. Android SDK Platform Tools (adb)
- **Download:** [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools)
- **Default Path:** `C:\Android\platform-tools` or inside MuMu directory: `C:\Program Files\Netease\MuMuPlayer\nx_main\adb.exe`
- **Verify Command:**
  ```powershell
  adb version
  ```

### D. Node.js & Appium Server
1. **Install Node.js (v18 or v20+ LTS):**
   - Download from [https://nodejs.org/](https://nodejs.org/)
   - Verify: `node -v` and `npm -v`
2. **Install Appium 2.x globally:**
   ```powershell
   npm install -g appium
   ```
3. **Install UiAutomator2 Android Driver:**
   ```powershell
   appium driver install uiautomator2
   ```
4. **Verify Driver Installation:**
   ```powershell
   appium driver list
   ```
   *(Ensure `uiautomator2` is listed under Installed Drivers).*

### E. Poshan Tracker APK
- Download and install the official **Poshan Tracker** app on MuMu Player.
- Log in with your Anganwadi credentials.
- Ensure the app can access the **Dashboard -> Growth Monitoring -> Pending** section.

---

## 3. Environment Variables Setup

Ensure the following variables are configured under **System Environment Variables**:

| Variable | Recommended Value | Description |
| :--- | :--- | :--- |
| `JAVA_HOME` | `C:\Java\jdk-21` | Path to installed JDK |
| `ANDROID_HOME` | `C:\Android` *(or `%LOCALAPPDATA%\Android\Sdk`)* | Android SDK root |
| `ANDROID_SDK_ROOT` | `%ANDROID_HOME%` | SDK root alias |
| `PATH` | Append `%JAVA_HOME%\bin` | Java runtime binary |
| `PATH` | Append `%ANDROID_HOME%\platform-tools` | ADB tool |
| `PATH` | Append `%APPDATA%\npm` | Global npm packages (Appium) |

---

## 4. Port Configuration

| Service | Port | Host | Protocol |
| :--- | :--- | :--- | :--- |
| **Appium Server** | `4723` | `127.0.0.1` (localhost) | HTTP |
| **MuMu ADB Port** | `7555` | `127.0.0.1` (localhost) | TCP |
| **ADB Server Port**| `5037` | `127.0.0.1` (localhost) | TCP |

---

## 5. Configuration File (`application.yaml`)

Path: `src/main/resources/application.yaml`

```yaml
automation:
  enabled: true
  server-url: http://127.0.0.1:4723
  adb-path: C:/Program Files/Netease/MuMuPlayer/nx_main/adb.exe
  device-name: MuMu
  udid: 127.0.0.1:7555
  platform-name: Android
  app-package: com.poshantracker
  app-activity: com.poshantracker.MainActivity
  submit-after-fill: true
  confirm-submission: true
  max-beneficiaries: -1       # Set to 1 for single test, -1 for all pending children
  height-increment-inches: "1" # Default increment (+1 inch = 2.54 cm)
  weight-increment-grams: "25" # Default increment (+25 grams = 0.025 kg)
  who-validation:
    enabled: true
    mode: AUTO_ADJUST          # AUTO_ADJUST prevents any child from falling into SAM/MAM
```

---

## 6. Pre-Flight Checklist (Run Before Executing)

Before starting the automation, run this quick check in PowerShell:

```powershell
# 1. Check if MuMu emulator is connected via ADB
adb connect 127.0.0.1:7555
adb devices

# 2. Check if Appium is reachable on port 4723
Test-NetConnection 127.0.0.1 -Port 4723

# 3. Ensure Poshan Tracker is open in MuMu
adb -s 127.0.0.1:7555 shell am start -n com.poshantracker/com.poshantracker.MainActivity
```

---

## 7. How to Run the Automation

### Method A: One-Click Windows Batch (Simplest)
Double-click `run-automation.bat` located in the root directory.

### Method B: PowerShell Script
```powershell
powershell -ExecutionPolicy Bypass -File .\run-automation.ps1
```

### Method C: Maven Command
```powershell
.\mvnw.cmd exec:java
```

---

## 8. Output & Daily Audit Logs

- Every completed child's details are appended in real-time to:
  `records/YYYY-MM-DD.txt` (e.g., `records/2026-10-17.txt`)
- The file captures:
  - Child Name, Gender, Age
  - Previous Height & Weight
  - Increments Added (Height in inches/cm, Weight in grams/kg)
  - Updated Height & Weight submitted
  - Nutrition Status (Normal / SAM/MAM safe)
  - Submission Status (Success)

---

## 9. Troubleshooting & Common Issues

### Issue 1: `Connection refused: /127.0.0.1:4723`
- **Cause:** Appium server is not running.
- **Fix:** Open a terminal and run `appium`.

### Issue 2: `device offline` or `device '127.0.0.1:7555' not found`
- **Cause:** ADB lost connection to MuMu.
- **Fix:** Run:
  ```powershell
  adb kill-server
  adb start-server
  adb connect 127.0.0.1:7555
  ```

### Issue 3: Appium Driver missing
- **Cause:** UiAutomator2 driver not installed.
- **Fix:** Run `appium driver install uiautomator2`.

### Issue 4: Stop Automation Midway
- **Fix:** Press `Ctrl + C` in the running PowerShell/Command Prompt window. Any previously completed children remain saved in `records/`.
