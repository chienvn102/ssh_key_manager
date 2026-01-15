@echo off
echo ========================================
echo    SSH Key Manager - Starting...
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven is not installed or not in PATH!
    echo.
    echo Please install Maven:
    echo   - Using Chocolatey: choco install maven
    echo   - Or download from: https://maven.apache.org/download.cgi
    echo.
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java is not installed or not in PATH!
    echo.
    echo Please install Java JDK 17+:
    echo   - https://adoptium.net/
    echo.
    pause
    exit /b 1
)

echo [INFO] Running SSH Key Manager...
echo.

mvn javafx:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Failed to run application!
    echo [INFO] Try running: mvn clean compile first
    pause
)
