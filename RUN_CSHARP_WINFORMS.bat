@echo off
setlocal
set ROOT=%~dp0
set TARGET=%1
if "%TARGET%"=="" set TARGET=sport

if /I "%TARGET%"=="sport" (
  dotnet run --project "%ROOT%MIS_SanTheThao\csharp\SportCourtMIS.WinForms\SportCourtMIS.WinForms.csproj" -c Release
) else (
  dotnet run --project "%ROOT%MIS_NhaTro\csharp\RentalMIS.WinForms\RentalMIS.WinForms.csproj" -c Release
)
