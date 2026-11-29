#!/usr/bin/env bash
set -euo pipefail

remote_screenshots=/data/local/tmp/erthi-screenshots
api=$(adb shell getprop ro.build.version.sdk | tr -d '\r')
adb shell mkdir -p "$remote_screenshots"
mkdir -p screenshots
git rev-parse HEAD > screenshots/TESTED_COMMIT
printf '%s\n' "$api" > screenshots/ANDROID_API
collect_screenshots() {
  local marker capture_api locale width height scale
  adb pull "$remote_screenshots/." screenshots || return
  for marker in screenshots/*.screen-meta.*; do
    [[ -f "$marker" ]] || continue
    IFS=_ read -r capture_api locale width height scale <<< "${marker##*.screen-meta.}"
    printf '%s\t%s\t%s\t%s\t%s\n' "$capture_api" "$locale" "$width" "$height" "$scale" > "${marker%.screen-meta.*}.tsv"
    rm -- "$marker"
  done
}
trap collect_screenshots EXIT

gradle :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.notClass=org.erthi.guide.ProcessRestartTest,org.erthi.guide.VisualEvidenceTest,org.erthi.guide.SearchPerformanceTest \
  --no-daemon --stacktrace
bash tools/check_process_restart.sh
bash tools/measure_emulator_startup.sh
bash tools/measure_emulator_search.sh
if [[ "$api" == "35" ]]; then
  bash tools/check_accessibility_scale.sh | tee app/build/font-scale-report.txt
fi
bash tools/check_debug_upgrade.sh | tee app/build/upgrade-report.txt

if [[ "$api" == "35" ]]; then
  bash tools/compare_emulator_startup.sh
fi
