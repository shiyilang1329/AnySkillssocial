@echo off
setlocal

set "RULE_NAME=AnySkills Backend 8080"
set "BACKEND_PORT=8080"

net session >nul 2>nul
if not errorlevel 1 goto run_rule

echo Requesting administrator permission to allow TCP %BACKEND_PORT%...
powershell -NoProfile -ExecutionPolicy Bypass -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
exit /b

:run_rule
echo ========================================
echo AnySkills Windows Firewall setup
echo ========================================
echo Rule name : %RULE_NAME%
echo Port      : TCP %BACKEND_PORT%
echo.

netsh advfirewall firewall delete rule name="%RULE_NAME%" >nul 2>nul
netsh advfirewall firewall add rule name="%RULE_NAME%" dir=in action=allow protocol=TCP localport=%BACKEND_PORT% profile=private,domain

echo.
echo Done. Now test on your phone:
echo http://192.168.0.37:%BACKEND_PORT%/doc.html
echo.
pause
