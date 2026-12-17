@echo off
title Appium Server (Port 4723)
echo ============================================================
echo   STARTING APPIUM SERVER (PORT 4723)
echo ============================================================
echo Appium server is starting on http://127.0.0.1:4723
echo Keep this window OPEN while running Poshan Tracker automation!
echo ============================================================
cmd /c "npx appium"
pause

