$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaHomeCandidates = @($env:JAVA_HOME, "C:\Java\jdk-21", "C:\Program Files\Java\jdk-21")
$javaHome = $javaHomeCandidates | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
if (-not $javaHome) {
    throw "JDK not found. Checked: $($javaHomeCandidates -join ', ')"
}

$androidSdkCandidates = @($env:ANDROID_HOME, "C:\Android", "C:\Users\INSANE\AppData\Local\Android\Sdk")
$androidSdk = $androidSdkCandidates | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
if (-not $androidSdk) {
    throw "Android SDK not found. Checked: $($androidSdkCandidates -join ', ')"
}

$mumuAdbCandidates = @("C:\Program Files\Netease\MuMuPlayer\nx_main", "C:\MuMuPlayerGlobal\nx_main", "$androidSdk\platform-tools")
$mumuAdbDir = $mumuAdbCandidates | Where-Object { $_ -and (Test-Path "$_\adb.exe") } | Select-Object -First 1
if (-not $mumuAdbDir) {
    throw "adb.exe not found. Checked: $($mumuAdbCandidates -join ', ')"
}

$nodeDir = "C:\nodejs"
$appiumShim = Join-Path $env:APPDATA "npm"

$env:JAVA_HOME = $javaHome
$env:ANDROID_HOME = $androidSdk
$env:ANDROID_SDK_ROOT = $androidSdk
$env:Path = "$javaHome\bin;$mumuAdbDir;$nodeDir;$appiumShim;$androidSdk\platform-tools;$env:Path"

# Refresh environment for the current process
$appiumPortOpen = (Test-NetConnection 127.0.0.1 -Port 4723 -WarningAction SilentlyContinue).TcpTestSucceeded
if (-not $appiumPortOpen) {
    $env:ANDROID_HOME = $androidSdk
    $env:ANDROID_SDK_ROOT = $androidSdk
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "appium"
    Start-Sleep -Seconds 8
}

& "$mumuAdbDir\adb.exe" start-server | Out-Null
& "$mumuAdbDir\adb.exe" connect 127.0.0.1:7555 | Out-Null
& "$mumuAdbDir\adb.exe" connect 127.0.0.1:16384 | Out-Null

$deviceLine = (& "$mumuAdbDir\adb.exe" devices) | Where-Object { $_ -match "^\s*(\S+)\s+device" } | Select-Object -First 1
$deviceUdid = "127.0.0.1:7555"
if ($deviceLine -match "^\s*(\S+)\s+device") {
    $deviceUdid = $matches[1]
}

Write-Host "Target Emulator UDID: $deviceUdid"
& "$mumuAdbDir\adb.exe" -s $deviceUdid shell am start -n com.poshantracker/com.poshantracker.MainActivity | Out-Null

Set-Location $projectRoot
cmd /c "mvnw.cmd compile"
cmd /c "mvnw.cmd exec:java -Dexec.cleanupDaemonThreads=false"
