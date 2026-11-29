#!/usr/bin/env bash
set -euo pipefail

package=org.erthi.guide
runner="$package.test/androidx.test.runner.AndroidJUnitRunner"
previous_font=$(adb shell settings get system font_scale | tr -d '\r')
previous_size=$(adb shell wm size | awk '/Override size:/ {print $3}' | tr -d '\r')
previous_density=$(adb shell wm density | awk '/Override density:/ {print $3}' | tr -d '\r')
restore_settings() {
  adb shell wm size "${previous_size:-reset}"
  adb shell wm density "${previous_density:-reset}"
  if [[ "$previous_font" == null ]]; then
    adb shell settings delete system font_scale
  else
    adb shell settings put system font_scale "$previous_font"
  fi
}
trap restore_settings EXIT
adb shell wm size 320x640
adb shell wm density 160
adb shell settings put system font_scale 2.0
adb shell am force-stop "$package"
result=$(adb shell am instrument -w -e class "$package.VisualEvidenceTest" "$runner")
printf '%s\n' "$result"
grep -Eq 'OK \(1 test\)' <<< "$result"
