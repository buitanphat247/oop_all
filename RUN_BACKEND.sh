#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
PROJECT="${1:-}"

if [[ "$PROJECT" != "sport" && "$PROJECT" != "rental" ]]; then
  echo "Usage: ./RUN_BACKEND.sh [sport|rental]"
  echo "  sport  -> MIS San The Thao Backend (port 8080)"
  echo "  rental -> MIS Nha Tro Backend (port 8081)"
  exit 1
fi

if [[ "$PROJECT" == "sport" ]]; then
  cd "$ROOT/MIS_SanTheThao/java"
  mvn -B spring-boot:run
else
  cd "$ROOT/MIS_NhaTro/java"
  mvn -B spring-boot:run
fi
