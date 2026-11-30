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
run_visual_case() {
  local size="$1" scale="$2" method="$3" result
  adb shell wm size "$size"
  adb shell wm density 160
  adb shell settings put system font_scale "$scale"
  adb shell am force-stop "$package"
  result=$(adb shell am instrument -w -e class "$package.VisualEvidenceTest#$method" "$runner")
  printf '%s\n' "$result"
  grep -Eq 'OK \(1 test\)' <<< "$result"
}

run_visual_case 320x640 2.0 prayerAndSourcesRemainReachableAtDoubleFontScale
run_visual_case 800x1280 1.0 tabletLibraryOpensAllElevenUnits
run_visual_case 320x640 1.0 navigationTargetsInCompactAndLandscapeViewports
run_visual_case 320x640 1.5 navigationTargetsInCompactAndLandscapeViewports
run_visual_case 640x320 1.5 navigationTargetsInCompactAndLandscapeViewports
run_visual_case 320x640 2.0 navigationTargetsInCompactAndLandscapeViewports
