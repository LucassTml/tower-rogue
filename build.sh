#!/usr/bin/env sh
# Builds TwiceCursed.jar with nothing but a JDK (21 or newer).
# Usage: ./build.sh [output-dir]   (default: build)
set -e
cd "$(dirname "$0")"
OUT="${1:-build}"

rm -rf "$OUT/classes"
mkdir -p "$OUT/classes"
find src/main/java -name "*.java" > "$OUT/sources.txt"
javac --release 21 -encoding UTF-8 -d "$OUT/classes" @"$OUT/sources.txt"
cp -r src/main/resources/. "$OUT/classes/"
if ! command -v jar >/dev/null 2>&1; then
  echo "Compiled to $OUT/classes ('jar' tool not on PATH, skipping the jar)."
  echo "Play: java -cp $OUT/classes io.github.lucasstml.towerrogue.Main"
  exit 0
fi
jar --create --file "$OUT/TwiceCursed.jar" --main-class io.github.lucasstml.towerrogue.Main -C "$OUT/classes" .

echo "Built $OUT/TwiceCursed.jar"
echo "Play:                java -jar $OUT/TwiceCursed.jar"
echo "Determinism check:   java -jar $OUT/TwiceCursed.jar --verify-determinism"
echo "Balance report:      java -jar $OUT/TwiceCursed.jar --balance-report 20"
