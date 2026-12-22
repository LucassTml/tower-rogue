#!/usr/bin/env bash
# Plays a whole update against a server on this machine: the packaged game pretends to be 0.0.1 and
# updates itself to the zip that is about to be released. Used by the release workflow.
# Usage: test-update.sh <packaged game folder> <zip> <tag>
set -euo pipefail
app=$1 zip=$2 tag=$3
work=$(mktemp -d)
native() { if command -v cygpath > /dev/null; then cygpath -m "$1"; else echo "$1"; fi; }
python=$(command -v python3 || command -v python)

game="$work/meus jogos/TwiceCursed"
mkdir -p "$work/meus jogos" "$work/home"
cp -r "$app" "$game"
echo "my own file" > "$game/notes.txt"
echo '{"essence": 7}' > "$work/home/profile.json"
cp "$work/home/profile.json" "$work/profile.before"
if [ -f "$game/TwiceCursed.exe" ]; then run="$game/TwiceCursed.exe"; else run="$game/bin/TwiceCursed"; fi

api="$work/www/repos/LucassTml/tower-rogue/releases"
files="$work/www/LucassTml/tower-rogue/releases/download/$tag"
mkdir -p "$api" "$files"
cp "$zip" "$files/"
name=$(basename "$zip")
size=$(($(wc -c < "$zip")))
echo "{\"tag_name\": \"$tag\", \"assets\": [{\"name\": \"$name\", \"size\": $size}, {\"name\": \"SHA256SUMS.txt\", \"size\": 1}]}" > "$api/latest"

port=$("$python" -c 'import socket; s = socket.socket(); s.bind(("127.0.0.1", 0)); print(s.getsockname()[1])' | tr -d '\r')
"$python" -m http.server "$port" --bind 127.0.0.1 --directory "$(native "$work/www")" > "$work/server.log" 2>&1 &
trap 'kill $! 2> /dev/null || true; rm -rf "$work" || true' EXIT
for _ in $(seq 50); do curl -sf "http://127.0.0.1:$port/" > /dev/null && break; sleep 0.2; done

update() {
  JAVA_TOOL_OPTIONS="-Dtowerrogue.update.base=http://127.0.0.1:$port -Dtowerrogue.update.from=0.0.1 -Dtowerrogue.home=$(native "$work/home")" "$run" --update
}

echo "A wrong checksum must change nothing"
echo "$(printf '0%.0s' $(seq 64))  $name" > "$files/SHA256SUMS.txt"
if update; then echo "the damaged download was accepted"; exit 1; fi
test ! -e "$game/previous-version"
"$run" --check-version "$tag"

echo "The real update"
(cd "$files" && sha256sum "$name" > SHA256SUMS.txt)
update
for _ in $(seq 300); do [ -f "$game/.update/result" ] && break; sleep 0.2; done
cat "$game/.update/log.txt"
test "$(cat "$game/.update/result")" = ok
test -d "$game/previous-version"
test -f "$game/notes.txt"
"$run" --check-version "$tag"
# An old save in the top folder is moved into slot 1 before the backup; both must match it.
cmp "$work/profile.before" "$work/home/slot1/profile.json"
cmp "$work/profile.before" "$work"/home/backups/*/slot1/profile.json
echo "The update works"
