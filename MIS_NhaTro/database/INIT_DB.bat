@echo off
setlocal
cd /d "%~dp0"

set DB_SERVER=localhost,1433
set DB_USER=sa
set DB_PASS=YourStrong!Passw0rd
set DB_NAME=QuanLyNhaTroMIS

echo === Khoi tao SQL Server Database: %DB_NAME% ===
sqlcmd -S %DB_SERVER% -U %DB_USER% -P "%DB_PASS%" -C -i 00_CreateDatabase.sql
if errorlevel 1 goto :err
sqlcmd -S %DB_SERVER% -U %DB_USER% -P "%DB_PASS%" -d %DB_NAME% -C -i Schema.sql
if errorlevel 1 goto :err
sqlcmd -S %DB_SERVER% -U %DB_USER% -P "%DB_PASS%" -d %DB_NAME% -C -i SeedData.sql
if errorlevel 1 goto :err
sqlcmd -S %DB_SERVER% -U %DB_USER% -P "%DB_PASS%" -d %DB_NAME% -C -i VerifyData.sql
if errorlevel 1 goto :err

echo === Hoan tat! Database %DB_NAME% da san sang ket noi. ===
pause
exit /b 0

:err
echo [LOI] Khong the chay sqlcmd. Kiem tra SQL Server dang chay hoac chay: docker compose up -d
pause
exit /b 1
