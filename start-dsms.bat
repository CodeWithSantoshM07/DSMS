@echo off
setlocal enabledelayedexpansion
title Digital Scholarship Management System Launcher

REM ------------------------------------------------------------------
REM Determine project root folder dynamically (works even if folder is moved)
REM ------------------------------------------------------------------
set "PROJECT_ROOT=%~dp0"
if "%PROJECT_ROOT:~-1%"=="\" set "PROJECT_ROOT=%PROJECT_ROOT:~0,-1%"

echo ==================================================================
echo   Digital Scholarship Management System (DSMS) - Local Launcher
echo ==================================================================
echo Project Directory: "%PROJECT_ROOT%"
echo.

REM ------------------------------------------------------------------
REM Step 1: Check Backend (Port 8080)
REM ------------------------------------------------------------------
echo [*] Checking Backend server status (port 8080)...
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [+] Backend is already running on port 8080.
) else (
    echo [*] Starting Backend server in a separate window...
    start "DSMS Backend Server" cmd /k "title DSMS Backend Server && cd /d "%PROJECT_ROOT%\backend" && (where mvn >nul 2>&1 && mvn spring-boot:run || powershell -ExecutionPolicy Bypass -File run.ps1)"
)

echo.

REM ------------------------------------------------------------------
REM Step 2: Check Frontend (Port 5500)
REM ------------------------------------------------------------------
echo [*] Checking Frontend server status (port 5500)...
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 5500 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [+] Frontend is already running on port 5500.
) else (
    echo [*] Starting Frontend server in a separate window...
    start "DSMS Frontend Server" cmd /k "title DSMS Frontend Server && cd /d "%PROJECT_ROOT%\frontend" && npx --yes http-server -p 5500 --cors"
)

echo.

REM ------------------------------------------------------------------
REM Step 3: Wait for Backend & Frontend to become available
REM ------------------------------------------------------------------
echo [*] Waiting for DSMS services to start...

set "BACKEND_READY=0"
set "FRONTEND_READY=0"
set /a MAX_ATTEMPTS=40
set /a ATTEMPT=0

:POLL_LOOP
set /a ATTEMPT+=1

if %BACKEND_READY% EQU 0 (
    powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }" >nul 2>&1
    if !ERRORLEVEL! EQU 0 (
        set "BACKEND_READY=1"
        echo [+] Backend is ready on http://localhost:8080
    )
)

if %FRONTEND_READY% EQU 0 (
    powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 5500 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }" >nul 2>&1
    if !ERRORLEVEL! EQU 0 (
        set "FRONTEND_READY=1"
        echo [+] Frontend is ready on http://localhost:5500
    )
)

if %BACKEND_READY% EQU 1 if %FRONTEND_READY% EQU 1 goto SERVERS_READY

if %ATTEMPT% GEQ %MAX_ATTEMPTS% goto TIMEOUT_ERROR

echo     Attempt %ATTEMPT%/%MAX_ATTEMPTS%: Waiting for servers...
powershell -NoProfile -Command "Start-Sleep -Seconds 1"
goto POLL_LOOP

:SERVERS_READY
echo.
echo ==================================================================
echo   SUCCESS: All DSMS servers are running!
echo   Opening website at http://localhost:5500 ...
echo ==================================================================
echo.

REM ------------------------------------------------------------------
REM Step 4: Launch Google Chrome (or default browser fallback)
REM ------------------------------------------------------------------
set "CHROME_PATH="
if exist "C:\Program Files\Google\Chrome\Application\chrome.exe" set "CHROME_PATH=C:\Program Files\Google\Chrome\Application\chrome.exe"
if exist "C:\Program Files (x86)\Google\Chrome\Application\chrome.exe" set "CHROME_PATH=C:\Program Files (x86)\Google\Chrome\Application\chrome.exe"
if exist "%LOCALAPPDATA%\Google\Chrome\Application\chrome.exe" set "CHROME_PATH=%LOCALAPPDATA%\Google\Chrome\Application\chrome.exe"

if defined CHROME_PATH (
    start "" "%CHROME_PATH%" "http://localhost:5500"
) else (
    start "" "http://localhost:5500"
)

echo Done. You can close this window.
powershell -NoProfile -Command "Start-Sleep -Seconds 2"
exit /b 0

:TIMEOUT_ERROR
echo.
echo ==================================================================
echo   [!] ERROR: Timed out waiting for servers to start.
echo ==================================================================
if %BACKEND_READY% EQU 0 (
    echo [!] Backend failed to start on port 8080.
    echo [!] Please check the "DSMS Backend Server" terminal window for details.
)
if %FRONTEND_READY% EQU 0 (
    echo [!] Frontend failed to start on port 5500.
    echo [!] Please check the "DSMS Frontend Server" terminal window for details.
)
echo.
pause
exit /b 1
