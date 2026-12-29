#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
PROJECT="${1:-sport}"

if [[ "$PROJECT" == "sport" ]]; then
  DIR="$ROOT/MIS_SanTheThao/java/swing-desktop"
  JAR="$DIR/target/sport-court-swing-1.0.0.jar"
  MAIN="vn.sport.desktop.app.SportCourtSwingApp"
  cd "$ROOT/MIS_SanTheThao"
elif [[ "$PROJECT" == "rental" ]]; then
  DIR="$ROOT/MIS_NhaTro/java/swing-desktop"
  JAR="$DIR/target/rental-mis-swing-1.0.0.jar"
  MAIN="vn.nhatro.desktop.app.RentalSwingApp"
  cd "$ROOT/MIS_NhaTro"
else
  echo "Usage: ./RUN_JAVA_SWING.sh [sport|rental]"
  exit 1
fi

if [[ ! -f "$JAR" ]]; then
  mvn -o -B -f "$DIR/pom.xml" package || mvn -B -f "$DIR/pom.xml" package
fi

# Tự động bật scale 2x trên màn hình HiDPI/4K Linux nếu chưa cấu hình GDK_SCALE
if [[ -z "${GDK_SCALE:-}" ]]; then
  export GDK_SCALE=2
fi

if [[ -f "$JAR" ]]; then
  exec java -jar "$JAR"
else
  CP="$DIR/target/classes:$(find "$HOME/.m2/repository" -name '*.jar' | tr '\n' ':')"
  exec java -cp "$CP" "$MAIN"
fi
