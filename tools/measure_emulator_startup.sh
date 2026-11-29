#!/usr/bin/env bash
set -euo pipefail

package=org.erthi.guide
report=app/build/emulator-startup.tsv
printf 'api\tsample\ttotal_ms\n' > "$report"
api=$(adb shell getprop ro.build.version.sdk | tr -d '\r')
for sample in 1 2 3 4 5; do
  adb shell am force-stop "$package"
  result=$(adb shell am start -W -n "$package/.MainActivity" | tr -d '\r')
  elapsed=$(awk '$1 == "TotalTime:" {print $2}' <<< "$result")
  [[ "$elapsed" =~ ^[0-9]+$ ]]
  printf '%s\t%s\t%s\n' "$api" "$sample" "$elapsed" >> "$report"
done
cat "$report"
