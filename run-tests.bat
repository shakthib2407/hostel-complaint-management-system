@echo off
echo ================================================================================
echo   SMART HOSTEL COMPLAINT MANAGEMENT SYSTEM - RUNNING AUTOMATED TEST SUITE
echo ================================================================================
echo.

set JAVA_CMD="C:\Program Files\Java\jdk-21.0.10\bin\java.exe"
if not exist %JAVA_CMD% (
    set JAVA_CMD=java
)

%JAVA_CMD% -cp "target\classes;src\main\resources" com.hostel.complaint.util.StandaloneTestRunner
pause
