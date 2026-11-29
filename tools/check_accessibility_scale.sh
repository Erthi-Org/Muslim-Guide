#!/usr/bin/env bash
set -euo pipefail

package=org.erthi.guide
runner="$package.test/androidx.test.runner.AndroidJUnitRunner"
previous_font=$(adb shell settings get system font_scale | tr -d '\r')
restore_font() {
  if [[ "$previous_font" == null ]]; then
    adb shell settings delete system font_scale
  else
    adb shell settings put system font_scale "$previous_font"
  fi
}
trap restore_font EXIT
adb shell settings put system font_scale 2.0
adb shell am force-stop "$package"
result=$(adb shell am instrument -w -e class "$package.VisualEvidenceTest" "$runner")
printf '%s\n' "$result"
grep -Eq 'OK \(1 test\)' <<< "$result"
