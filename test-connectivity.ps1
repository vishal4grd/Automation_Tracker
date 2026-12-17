# ==============================================================================
# AutoMate Poshan Tracker — Pre-Flight & Connectivity Health Check
# ==============================================================================
Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "   POSHAN TRACKER AUTOMATION — CONNECTIVITY DIAGNOSTICS     " -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

$adbExe = "C:\Program Files\Netease\MuMuPlayer\nx_main\adb.exe"
if (-not (Test-Path $adbExe)) {
    $altPaths = @(
        "C:\Program Files\Netease\MuMuPlayerGlobal\nx_main\adb.exe",
        "C:\MuMuPlayerGlobal\nx_main\adb.exe",
        "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
    )
    foreach ($p in $altPaths) {
        if (Test-Path $p) {
            $adbExe = $p
            break
        }
    }
}

# 1. Check ADB Binary
Write-Host "[1/5] Checking ADB Executable..." -NoNewline
if (Test-Path $adbExe) {
    Write-Host " [PASS]" -ForegroundColor Green
    Write-Host "      Location: $adbExe" -ForegroundColor DarkGray
} else {
    Write-Host " [FAIL]" -ForegroundColor Red
    Write-Host "      Error: adb.exe not found at $adbExe" -ForegroundColor Red
    exit 1
}

# 2. Check MuMu Player Process
Write-Host "[2/5] Checking MuMu Emulator Process..." -NoNewline
$mumuProc = Get-Process | Where-Object { $_.ProcessName -match "MuMu|Nemu|player" } | Select-Object -First 1
if ($mumuProc) {
    Write-Host " [PASS]" -ForegroundColor Green
    Write-Host "      Detected Running Process: $($mumuProc.ProcessName) (PID: $($mumuProc.Id))" -ForegroundColor DarkGray
} else {
    Write-Host " [WARNING]" -ForegroundColor Yellow
    Write-Host "      MuMu Player does not appear to be running." -ForegroundColor Yellow
    Write-Host "      Please launch MuMu Player before proceeding." -ForegroundColor Yellow
}

# 3. Connect to ADB ports
Write-Host "[3/5] Connecting to Emulator via ADB..." -NoNewline
& $adbExe start-server | Out-Null
& $adbExe connect 127.0.0.1:7555 | Out-Null
& $adbExe connect 127.0.0.1:16384 | Out-Null

$rawDevices = & $adbExe devices
$connected = $rawDevices | Where-Object { $_ -match "^\s*(\S+)\s+device\b" }
if ($connected) {
    Write-Host " [PASS]" -ForegroundColor Green
    foreach ($dev in $connected) {
        Write-Host "      Active Device: $dev" -ForegroundColor Green
    }
} else {
    Write-Host " [FAIL]" -ForegroundColor Red
    Write-Host "      No active devices found in 'adb devices'." -ForegroundColor Red
    Write-Host "      Raw Output:" -ForegroundColor DarkGray
    $rawDevices | ForEach-Object { Write-Host "        $_" -ForegroundColor DarkGray }
    Write-Host "      Tip: Ensure MuMu Player is fully loaded on your screen." -ForegroundColor Yellow
}

# 4. Check Appium Server
Write-Host "[4/5] Checking Appium Server (Port 4723)..." -NoNewline
$appiumStatus = $false
try {
    $tcp = Test-NetConnection -ComputerName 127.0.0.1 -Port 4723 -WarningAction SilentlyContinue
    $appiumStatus = $tcp.TcpTestSucceeded
} catch {
    $appiumStatus = $false
}

if ($appiumStatus) {
    Write-Host " [PASS]" -ForegroundColor Green
    Write-Host "      Appium is active and listening on http://127.0.0.1:4723" -ForegroundColor DarkGray
} else {
    Write-Host " [FAIL]" -ForegroundColor Red
    Write-Host "      Port 4723 is not reachable." -ForegroundColor Red
    Write-Host "      Tip: Start Appium in a separate terminal: npx appium" -ForegroundColor Yellow
}

# 5. Check Poshan Tracker App on Emulator (if connected)
Write-Host "[5/5] Checking Poshan Tracker Package on Device..." -NoNewline
if ($connected) {
    $pkgCheck = & $adbExe -s 127.0.0.1:7555 shell pm list packages com.poshantracker
    if ($pkgCheck -match "com\.poshantracker") {
        Write-Host " [PASS]" -ForegroundColor Green
        Write-Host "      App Package 'com.poshantracker' is installed on device." -ForegroundColor DarkGray
    } else {
        Write-Host " [WARNING]" -ForegroundColor Yellow
        Write-Host "      App 'com.poshantracker' not found installed on device." -ForegroundColor Yellow
    }
} else {
    Write-Host " [SKIPPED] (No device connected)" -ForegroundColor DarkGray
}

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "                    SUMMARY AND NEXT STEPS                  " -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
if ($connected -and $appiumStatus) {
    Write-Host "All core connectivity checks PASSED! You are ready to run:" -ForegroundColor Green
    Write-Host "  .\run-automation.bat" -ForegroundColor White
} else {
    Write-Host "Action items before running full automation:" -ForegroundColor Yellow
    if (-not $mumuProc -or -not $connected) {
        Write-Host "  1. Launch MuMu Player and wait for Android home screen." -ForegroundColor White
    }
    if (-not $appiumStatus) {
        Write-Host "  2. Start Appium in a separate command window: npx appium" -ForegroundColor White
    }
}
Write-Host ""

