@echo off
chcp 65001 >nul
setlocal

rem ============================================================
rem  Start backend. Requires JDK 17.
rem  Change JAVA_HOME below if your JDK 17 lives elsewhere.
rem ============================================================
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-17.0.7.7-hotspot"

if not exist "%JAVA_HOME%\bin\java.exe" (
  echo [ERROR] JDK 17 not found at %JAVA_HOME%
  echo Please edit start-backend.bat and set JAVA_HOME to your JDK 17 directory.
  pause
  exit /b 1
)

cd /d "%~dp0"
echo JAVA_HOME=%JAVA_HOME%
call mvn -B -DskipTests spring-boot:run -Dspring-boot.run.arguments=--server.port=8080

pause
