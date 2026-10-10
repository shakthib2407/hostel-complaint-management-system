@echo off
cd /d "%~dp0"
echo ================================================================================
echo   STARTING SMART HOSTEL COMPLAINT MANAGEMENT SYSTEM
echo ================================================================================
echo.
echo Launching server on http://localhost:8080/ ...
echo.

:: Automatically open browser after 1 second in background
start "" cmd /c "timeout /t 2 /nobreak >nul & start http://localhost:8080/"

set JAVA_CMD="C:\Program Files\Java\jdk-21.0.10\bin\java.exe"
if not exist %JAVA_CMD% (
    set JAVA_CMD=java
)

%JAVA_CMD% -cp "target\classes;src\main\resources" com.hostel.complaint.AppServer
pause
