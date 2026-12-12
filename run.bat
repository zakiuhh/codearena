
@echo off
setlocal

cd /d "%~dp0"

echo.
echo ==========================================
echo          CodeArena - Maven Launcher
echo ==========================================
echo.

:: Check Maven installation
where mvn >nul 2>&1

if errorlevel 1 (
    echo [ERROR] Maven is not installed or not in PATH.
    pause
    exit /b 1
)

:: Compile only
if /I "%~1"=="--compile-only" goto compile

:: Clean project
if /I "%~1"=="--clean" goto clean

:: Package project
if /I "%~1"=="--package" goto package

:: Default: Launch CodeArena
echo [CodeArena] Launching through Maven...
echo.

mvn javafx:run

if errorlevel 1 (
    echo.
    echo [ERROR] CodeArena failed to launch.
    pause
    exit /b 1
)

exit /b 0

:compile
echo [CodeArena] Compiling project...
mvn compile
exit /b %ERRORLEVEL%

:clean
echo [CodeArena] Cleaning project...
mvn clean
exit /b %ERRORLEVEL%

:package
echo [CodeArena] Packaging project...
mvn clean package
exit /b %ERRORLEVEL%
