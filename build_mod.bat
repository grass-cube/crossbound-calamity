@echo off
setlocal

REM ============================================================
REM  Crossbound: Calamity - standalone build (gradlew only)
REM  Compile, then copy the jar to dist\ and (if found) into the
REM  Minecraft instance's mods folder.
REM
REM  Requirements:
REM    - JDK 17 (set JAVA_HOME, or edit DEFAULT_JAVA_HOME below)
REM    - libs\*.jar  (see README.md: they are NOT shipped in the repo)
REM ============================================================

set "PROJ=%~dp0"
cd /d "%PROJ%"

REM  --- JDK 17 ---
if not defined JAVA_HOME set "JAVA_HOME=D:\jdk17-temurin"
if not exist "%JAVA_HOME%\bin\javac.exe" (
    echo [ERROR] No JDK 17 found. Set JAVA_HOME to a JDK 17 installation.
    pause & exit /b 1
)

REM  --- Gradle cache (optional override) ---
if not defined GRADLE_USER_HOME (
    if exist "%USERPROFILE%\.gradle-cb\caches" (set "GRADLE_USER_HOME=%USERPROFILE%\.gradle-cb") else (set "GRADLE_USER_HOME=%USERPROFILE%\.gradle")
)

REM  --- libs check ---
if not exist "libs\confluence.jar" (
    echo [ERROR] libs\confluence.jar missing. See README.md "Prepare dependencies".
    pause & exit /b 1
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
if not exist dist mkdir dist
copy /y "%JAR%" "dist\%NAME%" >nul
echo [2/3] dist\%NAME%

REM  --- optional: install into an existing instance ---
REM  Set MC_MODS_DIR to your mods folder to enable this, e.g.
REM    set MC_MODS_DIR=D:\Minecraft\instances\confluence\mods
set "DEST=%MC_MODS_DIR%"
if "%DEST%"=="" (
    echo [3/3] MC_MODS_DIR not set, skipped install.
    pause & exit /b 0
)
if not exist "%DEST%" (
    echo [3/3] MC_MODS_DIR does not exist, skipped install.
    pause & exit /b 0
)

tasklist /fi "imagename eq javaw.exe" | "%SystemRoot%\System32\find.exe" /i "javaw.exe" >nul
if not errorlevel 1 (
    copy /y "%JAR%" "%DEST%\%NAME%.pending" >nul
    echo [3/3] Game running - staged as .pending. Copy it over after quitting.
    pause & exit /b 0
)

if exist "%DEST%\%NAME%" copy /y "%DEST%\%NAME%" "%DEST%\%NAME%.bak_latest" >nul
copy /y "%JAR%" "%DEST%\%NAME%" >nul
echo [3/3] Installed to %DEST%\%NAME%
