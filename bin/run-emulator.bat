@echo off
setlocal EnableExtensions EnableDelayedExpansion
rem Start emulator (if needed), install debug APK, launch welcome activity.
rem Usage:
rem   bin\run-emulator.bat
rem   bin\run-emulator.bat Medium_Phone_API_37.0
rem   bin\run-emulator.bat --list

set "ROOT=%~dp0.."
set "DEFAULT_AVD=Medium_Phone_API_37.0"
set "BOOT_TIMEOUT_SECONDS=180"
set "APP_ID=com.atharva.rama.sriramakoti"
set "LAUNCHER=%APP_ID%/.SriRamaJayamWelcomeActivity"

set "SDK=%ANDROID_SDK_ROOT%"
if not defined SDK set "SDK=%ANDROID_HOME%"
if not defined SDK call :read_sdk
if not defined SDK if exist "%LOCALAPPDATA%\Android\Sdk\emulator\emulator.exe" set "SDK=%LOCALAPPDATA%\Android\Sdk"

if not exist "%SDK%\emulator\emulator.exe" (
  echo Android SDK emulator not found.
  echo Set sdk.dir in local.properties, or set ANDROID_SDK_ROOT.
  echo Expected: %%SDK%%\emulator\emulator.exe
  exit /b 1
)
if not exist "%SDK%\platform-tools\adb.exe" (
  echo adb not found under %SDK%\platform-tools
  exit /b 1
)

set "EMULATOR=%SDK%\emulator\emulator.exe"
set "ADB=%SDK%\platform-tools\adb.exe"

if /i "%~1"=="--list" goto :list
if /i "%~1"=="-l" goto :list

set "AVD=%~1"
if not defined AVD set "AVD=%DEFAULT_AVD%"

set "FOUND="
for /f "usebackq delims=" %%A in (`"%EMULATOR%" -list-avds`) do (
  if /i "%%A"=="%AVD%" set "FOUND=1"
)
if not defined FOUND (
  echo AVD '%AVD%' is not installed. Available:
  "%EMULATOR%" -list-avds
  exit /b 1
)

"%ADB%" start-server >nul

for /f "skip=1 tokens=1,2" %%A in ('"%ADB%" devices') do (
  echo %%A | findstr /b "emulator-" >nul
  if not errorlevel 1 if /i "%%B"=="device" (
    echo Emulator already running: %%A
    call :install_and_launch
    exit /b !ERRORLEVEL!
  )
)

if not exist "%ROOT%\build" mkdir "%ROOT%\build"
echo Starting %AVD%
echo Log: %ROOT%\build\emulator.log
start "Android Emulator" /min "%EMULATOR%" -avd %AVD%

echo Waiting for the emulator to boot...
"%ADB%" wait-for-device

set /a TRIES=%BOOT_TIMEOUT_SECONDS% / 2
:boot_loop
if !TRIES! LEQ 0 goto :boot_timeout
set "BOOTED="
for /f "delims=" %%P in ('"%ADB%" shell getprop sys.boot_completed 2^>nul') do set "BOOTED=%%P"
set "BOOTED=!BOOTED: =!"
if "!BOOTED!"=="1" (
  echo Emulator ready: %AVD%
  call :install_and_launch
  exit /b !ERRORLEVEL!
)
set /a TRIES-=1
timeout /t 2 /nobreak >nul
goto :boot_loop

:boot_timeout
echo Emulator process started, but boot did not finish within %BOOT_TIMEOUT_SECONDS%s.
echo See %ROOT%\build\emulator.log
exit /b 1

:install_and_launch
echo Building and installing debug APK...
if exist "%ROOT%\build-local.bat" (
  call "%ROOT%\build-local.bat" installDebug
) else (
  call "%ROOT%\gradlew.bat" installDebug
)
if errorlevel 1 (
  echo installDebug failed.
  exit /b 1
)
echo Launching %APP_ID%...
"%ADB%" shell am start -n %LAUNCHER%
if errorlevel 1 (
  echo Failed to start activity %LAUNCHER%
  exit /b 1
)
echo App started.
exit /b 0

:list
"%EMULATOR%" -list-avds
exit /b 0

:read_sdk
if not exist "%ROOT%\local.properties" exit /b 0
for /f "usebackq tokens=1,* delims==" %%A in ("%ROOT%\local.properties") do (
  if /i "%%A"=="sdk.dir" set "SDK=%%B"
)
if not defined SDK exit /b 0
set "SDK=%SDK:\:=:%"
set "SDK=%SDK:\\=\%"
exit /b 0