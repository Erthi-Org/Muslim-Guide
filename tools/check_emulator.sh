#!/usr/bin/env bash
set -euo pipefail

remote_screenshots=/data/local/tmp/erthi-screenshots
api=$(adb shell getprop ro.build.version.sdk | tr -d '\r')
adb shell mkdir -p "$remote_screenshots"
mkdir -p screenshots
git rev-parse HEAD > screenshots/TESTED_COMMIT
printf '%s\n' "$api" > screenshots/ANDROID_API
collect_screenshots() {
  adb pull "$remote_screenshots/." screenshots || return
  python3 - <<'PY'
from pathlib import Path
from struct import unpack

directory = Path("screenshots")
for marker in sorted(directory.glob("*.screen-meta.*")):
    scenario, raw = marker.name.split(".screen-meta.", 1)
    fields = raw.split("_")
    if len(fields) != 6:
        raise ValueError(f"Invalid capture marker: {marker.name}")
    with (directory / f"{scenario}.png").open("rb") as png:
        header = png.read(24)
    if not header.startswith(b"\x89PNG\r\n\x1a\n\x00\x00\x00\x0dIHDR"):
        raise ValueError(f"Invalid capture PNG: {scenario}")
    width, height = unpack(">II", header[16:24])
    (directory / f"{scenario}.tsv").write_text("\t".join(fields + [str(width), str(height), scenario]) + "\n")
    marker.unlink()
PY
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
