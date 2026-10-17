@echo off
setlocal
cd /d "%~dp0"
echo ============================================================
echo   STARTING POSHAN TRACKER GROWTH AUTOMATION
echo ============================================================
powershell.exe -ExecutionPolicy Bypass -File "run-automation.ps1"
pause
