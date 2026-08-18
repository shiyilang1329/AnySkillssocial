@echo off
setlocal

set "ROOT=%~dp0"
set "ADMIN_DIR=%ROOT%anyskills-admin"
set "ADMIN_PORT=5173"
set "PY_CMD="

title AnySkills Admin :5173

where py >nul 2>nul
if not errorlevel 1 (
  set "PY_CMD=py -3"
) else (
  where python >nul 2>nul
  if not errorlevel 1 (
    set "PY_CMD=python"
  )
)

echo ========================================
echo AnySkills admin web
echo ========================================
echo Admin URL: http://localhost:%ADMIN_PORT%
echo.

if not defined PY_CMD (
  echo [ERROR] Python was not found. Admin static server was not started.
  echo Open this file manually if needed: %ADMIN_DIR%\index.html
  pause
  exit /b 1
)

cd /d "%ADMIN_DIR%"
if errorlevel 1 (
  echo [ERROR] Cannot enter admin directory: %ADMIN_DIR%
  pause
  exit /b 1
)

%PY_CMD% -m http.server %ADMIN_PORT% --bind 127.0.0.1

echo.
echo Admin server exited.
pause
