#!/bin/sh
# Installs a staged update once the game has closed (Linux, macOS). Started by the game:
#   swap.sh <pid of the game> <folder to update> [command that starts the game again]
# New files are in <folder>/.update/new; the old ones end up in <folder>/previous-version.

ended() {
  ! kill -0 "$pid" 2>/dev/null || grep -q '^State:[[:space:]]*Z' "/proc/$pid/status" 2>/dev/null
}

there() {
  [ -e "$1" ] || [ -L "$1" ]
}

swap() {
  rm -rf "$work/old" "$work/added"
  mkdir "$work/old" "$work/added" || return 1
  for item in "$work"/new/*; do
    name=${item##*/}
    if there "$target/$name"; then
      mv "$target/$name" "$work/old/$name" || return 1
    fi
    mv "$item" "$target/$name" || return 1
    : > "$work/added/$name"
  done
}

restore() {
  for item in "$work"/added/*; do
    there "$item" || continue
    name=${item##*/}
    mv "$target/$name" "$work/new/$name"
  done
  for item in "$work"/old/*; do
    there "$item" || continue
    mv "$item" "$target/${item##*/}"
  done
}

main() {
  trap '' HUP
  pid=$1
  target=$2
  shift 2
  work=$target/.update
  result=failed
  tries=0
  until ended || [ "$tries" -ge 300 ]; do
    tries=$((tries + 1))
    sleep 0.2
  done
  if ! ended; then
    echo "the game is still running"
  elif swap; then
    result=ok
    rm -rf "$target/previous-version"
    mv "$work/old" "$target/previous-version"
  else
    echo "putting the previous version back"
    restore
  fi
  echo "$result" > "$work/result"
  if [ $# -gt 0 ]; then exec "$@" > /dev/null 2>&1; fi
}

main "$@"
exit
