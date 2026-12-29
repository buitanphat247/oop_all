@echo off
setlocal
set ROOT=%~dp0
set TARGET=%1
if "%TARGET%"=="" set TARGET=sport

if /I "%TARGET%"=="sport" (
  cd /d "%ROOT%MIS_SanTheThao"
  set JAR=%ROOT%MIS_SanTheThao\java\swing-desktop\target\sport-court-swing-1.0.0.jar
  set POM=%ROOT%MIS_SanTheThao\java\swing-desktop\pom.xml
) else (
  cd /d "%ROOT%MIS_NhaTro"
  set JAR=%ROOT%MIS_NhaTro\java\swing-desktop\target\rental-mis-swing-1.0.0.jar
  set POM=%ROOT%MIS_NhaTro\java\swing-desktop\pom.xml
)

if not exist "%JAR%" call mvn -B -f "%POM%" package
java -jar "%JAR%"
