#!/usr/bin/env bash
# Run against a disposable emulator with the Debug and instrumentation APKs installed.
set -euo pipefail

package=org.erthi.guide
runner="$package.test/androidx.test.runner.AndroidJUnitRunner"
review_test="$package.AssessmentSessionDeviceTest#multiQuestionRoundSurvivesActiveProcessDeath"
marker=cache/multi-question-session-staged
adb shell run-as "$package" rm -f "$marker"
marker_exists() {
  adb shell "run-as $package sh -c 'test -f $marker'"
}
adb shell am instrument -w -e class "$review_test" -e reviewSessionPhase seed "$runner" \
  > app/build/interrupted-review-session.txt 2>&1 &
active_review=$!
for attempt in {1..60}; do
  if marker_exists; then break; fi
  if ! kill -0 "$active_review" 2>/dev/null; then break; fi
  sleep 1
done
marker_exists
active_pid=$(adb shell pidof "$package" | tr -d '\r')
test -n "$active_pid"
printf 'Stopping the active review process (PID %s) after its draft was committed\n' "$active_pid"
adb shell am force-stop "$package"
wait "$active_review" || true
test -z "$(adb shell pidof "$package" || true)"
echo "Confirmed the active review process is absent after force-stop"
result=$(adb shell am instrument -w -e class "$review_test" -e reviewSessionPhase verify "$runner")
printf '%s\n' "$result"
grep -Eq 'OK \(1 test\)' <<< "$result"
echo "The multi-question session resumed in a new process and preserved its answers and review history"
