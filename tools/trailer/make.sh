#!/usr/bin/env sh
# Renders the intro/trailer preview video (not part of the game build).
# Usage: tools/trailer/make.sh <built-classes-dir> [out-dir]
#   built-classes-dir: the classes folder ./build.sh made, e.g. build/classes
set -e
cd "$(dirname "$0")/../.."
CLASSES="$1"; OUT="${2:-preview}"
TMP="$OUT/.trailer"
mkdir -p "$TMP/classes"
javac --release 21 -encoding UTF-8 -cp "$CLASSES" -d "$TMP/classes" $(find tools/trailer/src -name '*.java')
java ${TRAILER_JAVA_OPTS} -Djava.awt.headless=true -cp "$TMP/classes:$CLASSES" io.github.lucasstml.towerrogue.ui.TrailerMaker "$TMP"
ffmpeg -loglevel error -y -i "$TMP/video.mp4" -i "$TMP/audio.wav" -c:v copy -c:a aac -b:a 192k -shortest "$OUT/intro-trailer.mp4"
ffmpeg -loglevel error -y -ss 1 -i "$OUT/intro-trailer.mp4" -vf "fps=1/3,scale=320:-1,tile=4x5:padding=4:color=black" -frames:v 1 "$OUT/intro-trailer-contact.png"
echo "wrote $OUT/intro-trailer.mp4 and $OUT/intro-trailer-contact.png"
