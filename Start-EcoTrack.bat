@echo off
title EcoTrack
rem Double-click to start EcoTrack (carbon footprint calculator), then open it in your browser.
rem EcoTrack runs on port 8081 here so it does not clash with CampusConnect (8080) or FitBite (8787).
cd /d "%~dp0"

set "PORT=8081"
set "URL=http://127.0.0.1:%PORT%/"

rem Find Java 21: JAVA_HOME first, then the Eclipse Adoptium JDK folder, then PATH.
set "JDK="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK=%JAVA_HOME%"
if not defined JDK for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-*") do set "JDK=%%~D"
if defined JDK (
  set "JAVA=%JDK%\bin\java.exe"
  set "JAVAC=%JDK%\bin\javac.exe"
) else (
  set "JAVA=java"
  set "JAVAC=javac"
  where javac >nul 2>&1 || (
    echo Java was not found. Install a JDK 21 from https://adoptium.net and try again.
    pause
    exit /b 1
  )
)

rem Add an EcoTrack shortcut to the Desktop the first time this runs.
powershell -NoProfile -ExecutionPolicy Bypass -Command "$d=[Environment]::GetFolderPath('Desktop'); $l=Join-Path $d 'EcoTrack.lnk'; if(-not (Test-Path $l)){ $s=(New-Object -ComObject WScript.Shell).CreateShortcut($l); $s.TargetPath='%~f0'; $s.WorkingDirectory='%~dp0'; $s.Description='Start EcoTrack'; $s.IconLocation='%SystemRoot%\System32\shell32.dll,13'; $s.Save(); Write-Host 'Added an EcoTrack shortcut to your Desktop.' }"

rem If EcoTrack is already running, just open it.
powershell -NoProfile -Command "try { Invoke-WebRequest -UseBasicParsing '%URL%' -TimeoutSec 2 | Out-Null; exit 0 } catch { exit 1 }"
if not errorlevel 1 (
  echo EcoTrack is already running. Opening %URL%
  start "" "%URL%"
  exit /b 0
)

echo Compiling EcoTrack...
if not exist out mkdir out
if not exist data mkdir data
"%JAVAC%" --add-modules jdk.httpserver -d out src\Main.java src\CarbonCalculator.java
if errorlevel 1 (
  echo.
  echo EcoTrack could not be compiled. See the errors above.
  pause
  exit /b 1
)

rem Open the browser once the server answers (waits up to 60 seconds).
start "" /b powershell -NoProfile -WindowStyle Hidden -Command "for($i=0;$i -lt 60;$i++){ try { Invoke-WebRequest -UseBasicParsing '%URL%' -TimeoutSec 2 | Out-Null; Start-Process '%URL%'; break } catch { Start-Sleep -Seconds 1 } }"

echo Starting EcoTrack at %URL% ... Keep this window open while you use the app. Close it to stop EcoTrack.
echo.
"%JAVA%" --add-modules jdk.httpserver -cp out Main
echo.
echo EcoTrack has stopped.
pause
