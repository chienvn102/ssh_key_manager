@echo off
echo ========================================
echo    SSH Key Manager - Build EXE
echo ========================================
echo.

REM Check requirements
where mvn >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven is not installed!
    pause
    exit /b 1
)

where java >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java JDK is not installed!
    pause
    exit /b 1
)

echo [Step 1/3] Cleaning and compiling...
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo.
echo [Step 2/3] Creating runtime image with jlink...
call mvn javafx:jlink
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] jlink failed!
    pause
    exit /b 1
)

echo.
echo [Step 3/3] Creating EXE installer with jpackage...
call mvn jpackage:jpackage
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] jpackage failed!
    echo.
    echo Make sure you have:
    echo   - JDK 17+ with jpackage
    echo   - WiX Toolset 3.x installed (https://wixtoolset.org/)
    pause
    exit /b 1
)

echo.
echo ========================================
echo    BUILD SUCCESSFUL!
echo ========================================
echo.
echo EXE installer created at: target\dist\
echo.
pause
