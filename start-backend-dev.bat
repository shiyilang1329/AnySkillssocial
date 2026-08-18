@echo off
setlocal

set "ROOT=%~dp0"
set "BACKEND_DIR=%ROOT%anyskills-backend"
set "BACKEND_PORT=8080"
set "LAN_HOST=192.168.0.37"

title AnySkills Backend :8080

echo ========================================
echo AnySkills backend
echo ========================================
echo Local URL  : http://localhost:%BACKEND_PORT%
echo LAN URL    : http://%LAN_HOST%:%BACKEND_PORT%
echo API docs   : http://%LAN_HOST%:%BACKEND_PORT%/doc.html
echo.
echo For real-device mini program debugging, open this on your phone first:
echo http://%LAN_HOST%:%BACKEND_PORT%/doc.html
echo If it cannot open, run allow-backend-firewall.bat once as administrator.
echo.

cd /d "%BACKEND_DIR%"
if errorlevel 1 (
  echo [ERROR] Cannot enter backend directory: %BACKEND_DIR%
  pause
  exit /b 1
)

echo Building backend modules...
call mvn.cmd -pl anyskills-api -am -DskipTests install
if errorlevel 1 (
  echo.
  echo [ERROR] Backend build failed.
  pause
  exit /b 1
)

echo.
echo Starting Spring Boot...
call mvn.cmd -pl anyskills-api org.springframework.boot:spring-boot-maven-plugin:3.2.0:run

echo.
echo Backend process exited.
pause
