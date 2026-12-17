#!/usr/bin/env sh
# Tiling window managers (Hyprland, sway, i3...) show Java windows blank without this.
export _JAVA_AWT_WM_NONREPARENTING=1
exec "$(dirname "$(readlink -f "$0")")/bin/TwiceCursed" "$@"
