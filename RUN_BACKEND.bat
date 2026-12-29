@echo off
setlocal
set ROOT=%~dp0
set TARGET=%1
if "%TARGET%"=="" set TARGET=sport

if /I "%TARGET%"=="sport" (
  cd /d "%ROOT%MIS_SanTheThao\java"
  mvn -B spring-boot:run
) else (
  cd /d "%ROOT%MIS_NhaTro\java"
  mvn -B spring-boot:run
)
