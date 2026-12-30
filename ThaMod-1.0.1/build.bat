@echo off
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo Java was not found. Install JDK 25, then run this again.
  pause
  exit /b 1
)
if exist gradle\wrapper\gradle-wrapper.jar (
  call gradlew.bat build
) else (
  call gradle build
)
if errorlevel 1 (
  echo.
  echo The build failed. Copy the first error above.
  pause
  exit /b 1
)
echo.
echo Done: build\libs\ThaMod-1.0.1.jar
explorer build\libs
pause
