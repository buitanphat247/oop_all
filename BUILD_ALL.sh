#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
TARGET="${1:-all}"

echo "=== BUILD ALL — PROJECT OOP 2812 ==="
if [[ "$TARGET" == "all" || "$TARGET" == "sport" ]]; then
  echo "[1/4] Building Sport Backend..."
  mvn -B -f "$ROOT/MIS_SanTheThao/java/pom.xml" compile
  echo "[2/4] Building & Testing Sport Java Swing..."
  mvn -B -f "$ROOT/MIS_SanTheThao/java/swing-desktop/pom.xml" package
fi

if [[ "$TARGET" == "all" || "$TARGET" == "rental" ]]; then
  echo "[3/4] Building Rental Backend..."
  mvn -B -f "$ROOT/MIS_NhaTro/java/pom.xml" compile
  echo "[4/4] Building & Testing Rental Java Swing..."
  mvn -B -f "$ROOT/MIS_NhaTro/java/swing-desktop/pom.xml" package
fi

echo "Done! Note: C# WinForms solutions (.sln) target Windows (.NET 8 Windows Desktop)."
