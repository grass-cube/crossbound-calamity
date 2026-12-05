@echo off
setlocal enabledelayedexpansion
set FOUND=
for /d %%D in ("D:\.minecraft\versions\*") do (
  if exist "%%D\mods\crossbound-1.0.0-forge-1.20.1.jar.pending" set FOUND=%%D\mods
)
if not defined FOUND goto NOPEND
set PEND=%FOUND%\crossbound-1.0.0-forge-1.20.1.jar.pending
set TARGET=%FOUND%\crossbound-1.0.0-forge-1.20.1.jar

tasklist | findstr /i "java.exe" >nul
if not errorlevel 1 goto RUNNING

copy /y "%TARGET%" "%TARGET%.bak_latest" >nul
move /y "%PEND%" "%TARGET%" >nul
echo INSTALLED: %TARGET%
dir "%TARGET%" | findstr crossbound
pause
exit /b 0

:RUNNING
echo Game still running (java.exe). Quit Minecraft first, then run this again.
pause
exit /b 1

:NOPEND
echo No pending jar found under D:\.minecraft\versions\*\mods
pause
exit /b 1
