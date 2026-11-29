#!/usr/bin/env bash
set -euo pipefail

package=org.erthi.guide
report=app/build/emulator-startup.tsv
warm_report=app/build/emulator-warm-startup.tsv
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

printf 'api\tsample\ttotal_ms\tlaunch_state\n' > "$warm_report"
process=$(adb shell pidof "$package" | tr -d '\r')
[[ -n "$process" ]]
for sample in 1 2 3 4 5 6 7 8 9 10; do
  # FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK, including Android 8's shell.
  result=$(adb shell am start -W -f 0x10008000 -n "$package/.MainActivity" | tr -d '\r')
  [[ "$(adb shell pidof "$package" | tr -d '\r')" == "$process" ]]
  elapsed=$(awk '$1 == "TotalTime:" {print $2}' <<< "$result")
  [[ "$elapsed" =~ ^[1-9][0-9]*$ ]]
  state=$(awk '$1 == "LaunchState:" {print $2}' <<< "$result")
  printf '%s\t%s\t%s\t%s\n' "$api" "$sample" "$elapsed" "${state:-unreported}" >> "$warm_report"
done
cat "$warm_report"
