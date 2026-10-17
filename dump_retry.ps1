for ($i=1; $i -le 5; $i++) {
    Write-Host "Attempt $i to dump XML..."
    adb shell uiautomator dump /sdcard/view.xml
    if ($LASTEXITCODE -eq 0) {
        adb pull /sdcard/view.xml growth_monitoring_new.xml
        Write-Host "Dump successful!"
        break
    }
    Start-Sleep -Seconds 2
}
