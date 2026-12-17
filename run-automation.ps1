$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path

# 1. Locate Java JDK
$javaHomeCandidates = @(
    $env:JAVA_HOME,
    "C:\Program Files\Amazon Corretto\jdk21.0.13_0",
    "C:\Java\jdk-21",
    "C:\Program Files\Java\jdk-21"
)
$javaHome = $javaHomeCandidates | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
if (-not $javaHome) {
    throw "JDK not found. Please install JDK 21 or set JAVA_HOME."
}

# 2. Locate ADB (MuMu Player or Android SDK)
$mumuAdbCandidates = @(
    "C:\Program Files\Netease\MuMuPlayer\nx_main",
    "C:\Program Files\Netease\MuMuPlayerGlobal\nx_main",
    "C:\MuMuPlayerGlobal\nx_main",
    "$env:LOCALAPPDATA\Android\Sdk\platform-tools",
    "C:\Android\platform-tools"
)
$mumuAdbDir = $mumuAdbCandidates | Where-Object { $_ -and (Test-Path (Join-Path $_ "adb.exe")) } | Select-Object -First 1
if (-not $mumuAdbDir) {
    throw "adb.exe not found in MuMu Player or Android SDK. Checked: $($mumuAdbCandidates -join ', ')"
}

# 3. Locate Android SDK (optional if MuMu Player has adb)
$androidSdkCandidates = @(
    $env:ANDROID_HOME,
    "$env:LOCALAPPDATA\Android\Sdk",
    "C:\Android"
)
$androidSdk = $androidSdkCandidates | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
if (-not $androidSdk) {
    # Fallback to MuMu directory so Appium has a working ADB path
    $androidSdk = $mumuAdbDir
}

# 4. Locate Node.js & Appium
$nodeDirCandidates = @(
    "C:\Program Files\nodejs",
    "C:\nodejs"
)
$nodeDir = $nodeDirCandidates | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
if (-not $nodeDir -and (Get-Command node.exe -ErrorAction SilentlyContinue)) {
    $nodeDir = Split-Path (Get-Command node.exe).Source -Parent
}
$appiumShim = Join-Path $env:APPDATA "npm"

# Setup environment variables
$env:JAVA_HOME = $javaHome
$env:ANDROID_HOME = $androidSdk
$env:ANDROID_SDK_ROOT = $androidSdk
$env:Path = "$javaHome\bin;$mumuAdbDir;$nodeDir;$appiumShim;$env:Path"

# 5. Check Appium Server (Port 4723)
Write-Host "Checking Appium Server on port 4723..."
$appiumPortOpen = $false
try {
    $tcp = Test-NetConnection -ComputerName 127.0.0.1 -Port 4723 -WarningAction SilentlyContinue
    $appiumPortOpen = $tcp.TcpTestSucceeded
} catch {
    $appiumPortOpen = $false
}

if (-not $appiumPortOpen) {
    Write-Host "Appium not running. Launching start-appium.bat in a separate window..." -ForegroundColor Yellow
    Start-Process cmd.exe -ArgumentList "/c `"$projectRoot\start-appium.bat`""
    Write-Host "Waiting 10 seconds for Appium to initialize..."
    Start-Sleep -Seconds 10
}

# 6. Pair with MuMu Emulator
Write-Host "Connecting to MuMu Emulator via ADB..."
& "$mumuAdbDir\adb.exe" start-server | Out-Null
& "$mumuAdbDir\adb.exe" connect 127.0.0.1:7555 | Out-Null
& "$mumuAdbDir\adb.exe" connect 127.0.0.1:16384 | Out-Null

$deviceLine = (& "$mumuAdbDir\adb.exe" devices) | Where-Object { $_ -match "^\s*(\S+)\s+device\b" } | Select-Object -First 1
$deviceUdid = "127.0.0.1:7555"
if ($deviceLine -match "^\s*(\S+)\s+device\b") {
    $deviceUdid = $matches[1]
}

Write-Host "Target Emulator UDID: $deviceUdid" -ForegroundColor Green
Write-Host "Launching Poshan Tracker App..."
& "$mumuAdbDir\adb.exe" -s $deviceUdid shell am start -n com.poshantracker/com.poshantracker.MainActivity | Out-Null

# 7. Build and Run Automation
Set-Location $projectRoot
Write-Host "Compiling Maven project..."
cmd /c "mvnw.cmd compile"
Write-Host "Starting Automation..."
cmd /c "mvnw.cmd exec:java -Dexec.cleanupDaemonThreads=false"
