#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-1433}"
DB_USER="${DB_USER:-sa}"
DB_PASS="${DB_PASS:-YourStrong!Passw0rd}"
DB_NAME="QuanLyNhaTroMIS"

SQLCMD=""
if command -v sqlcmd >/dev/null 2>&1; then
  SQLCMD="sqlcmd"
elif [ -x /opt/mssql-tools18/bin/sqlcmd ]; then
  SQLCMD="/opt/mssql-tools18/bin/sqlcmd"
fi

if [ -n "$SQLCMD" ]; then
  echo ">>> Khởi tạo SQL Server ($DB_HOST,$DB_PORT) -> $DB_NAME ..."
  "$SQLCMD" -S "$DB_HOST,$DB_PORT" -U "$DB_USER" -P "$DB_PASS" -C -I -b -i 00_CreateDatabase.sql
  "$SQLCMD" -S "$DB_HOST,$DB_PORT" -U "$DB_USER" -P "$DB_PASS" -d "$DB_NAME" -C -I -b -i Schema.sql
  "$SQLCMD" -S "$DB_HOST,$DB_PORT" -U "$DB_USER" -P "$DB_PASS" -d "$DB_NAME" -C -I -b -i SeedData.sql
  "$SQLCMD" -S "$DB_HOST,$DB_PORT" -U "$DB_USER" -P "$DB_PASS" -d "$DB_NAME" -C -I -b -i VerifyData.sql
  echo ">>> Hoàn tất! Có thể kết nối tới $DB_NAME ngay."
else
  echo "Không tìm thấy sqlcmd. Đang khởi chạy bằng Docker Compose..."
  docker compose up -d
  docker compose logs -f db-init
fi
