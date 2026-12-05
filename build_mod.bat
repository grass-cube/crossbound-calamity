@echo off
setlocal

REM ============================================================
REM  Crossbound standalone build (gradlew only)
REM  Double-click to compile + install.
REM  build\libs\modid-1.0.jar  ->  dist\crossbound-1.0.0-forge-1.20.1.jar
REM ============================================================

set "PROJ=%~dp0"
cd /d "%PROJ%"

REM  JDK 17 (self-contained)
set "JAVA_HOME=D:\jdk17-temurin"
if not exist "%JAVA_HOME%\bin\javac.exe" (
    echo [ERROR] JDK 17 not found at D:\jdk17-temurin . Set JAVA_HOME to any JDK 17.
    pause & exit /b 1
)

if not defined GRADLE_USER_HOME (
    if exist "%USERPROFILE%\.gradle-cb\caches" (set "GRADLE_USER_HOME=%USERPROFILE%\.gradle-cb") else (set "GRADLE_USER_HOME=%USERPROFILE%\.gradle")
)

echo [1/3] Compiling ...
call gradlew.bat build --console=plain --offline
if errorlevel 1 (
    echo.
    echo [FAILED] see the first "error:" line above.
    pause & exit /b 1
)

set "JAR=build\libs\modid-1.0.jar"
set "NAME=crossbound-1.0.0-forge-1.20.1.jar"
set "DEST="
for /d %%D in ("D:\.minecraft\versions\*") do (
    if exist "%%D\mods\crossbound-1.0.0-forge-1.20.1.jar" set "DEST=%%D\mods"
)

if not exist dist mkdir dist
copy /y "%JAR%" "dist\%NAME%" >nul
echo [2/3] dist\%NAME%

if "%DEST%"=="" (
    echo [3/3] Crossbound mods folder not found, skipped install.
    pause & exit /b 0
)
if not exist "%DEST%" (
    echo [3/3] mods folder not found, skipped install.
    pause & exit /b 0
)

tasklist /fi "imagename eq javaw.exe" | "%SystemRoot%\System32\find.exe" /i "javaw.exe" >nul
if not errorlevel 1 (
    copy /y "%JAR%" "%DEST%\%NAME%.pending" >nul
    echo [3/3] Game running - staged as .pending. Run install_pending.bat after quitting.
    pause & exit /b 0
)

if exist "%DEST%\%NAME%" copy /y "%DEST%\%NAME%" "%DEST%\%NAME%.bak_latest" >nul
copy /y "%JAR%" "%DEST%\%NAME%" >nul
echo [3/3] Installed to %DEST%\%NAME%
echo.
echo Done.
pause
