@echo off
setlocal enabledelayedexpansion
set ROOT=%~dp0

echo === BUILD ALL (JAVA + C# WINFORMS) ===
call mvn -B -f "%ROOT%MIS_SanTheThao\java\pom.xml" compile || goto :err
call mvn -B -f "%ROOT%MIS_SanTheThao\java\swing-desktop\pom.xml" package || goto :err
call mvn -B -f "%ROOT%MIS_NhaTro\java\pom.xml" compile || goto :err
call mvn -B -f "%ROOT%MIS_NhaTro\java\swing-desktop\pom.xml" package || goto :err

where dotnet >nul 2>nul
if %ERRORLEVEL%==0 (
  dotnet build "%ROOT%MIS_SanTheThao\csharp\SportCourtMIS.sln" -c Release || goto :err
  dotnet build "%ROOT%MIS_NhaTro\csharp\RentalMIS.sln" -c Release || goto :err
) else (
  echo [WARN] .NET SDK chua duoc cai dat, bo qua buoc build C#.
)
echo === HOAN TAT BUILD ALL ===
exit /b 0
:err
echo [ERROR] Build that bai!
exit /b 1
