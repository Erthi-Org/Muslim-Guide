#!/usr/bin/env bash
set -euo pipefail

package=org.erthi.guide
test_class="$package.ProcessRestartTest"
runner="$package.test/androidx.test.runner.AndroidJUnitRunner"
report=app/build/restart-report.txt

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk

run_phase() {
  local phase="$1" result
  result=$(adb shell am instrument -w -e class "$test_class" -e restartPhase "$phase" "$runner")
  printf '%s\n' "$result"
  grep -Eq 'OK \(1 test\)' <<< "$result"
}

{
  run_phase seed
  adb shell am start -W -n "$package/.MainActivity"
  test -n "$(adb shell pidof "$package")"
  adb shell am force-stop "$package"
  test -z "$(adb shell pidof "$package" || true)"
  echo "Confirmed app process is absent after force-stop"
  run_phase verify

  adb shell am instrument -w -e class "$test_class" -e restartPhase interrupt "$runner" > app/build/interrupted-write.txt 2>&1 &
  interrupted=$!
  for attempt in {1..20}; do
    if adb shell "run-as $package sh -c 'test -f files/progress-write-staged'"; then break; fi
    sleep 1
  done
  adb shell "run-as $package sh -c 'test -f files/progress-write-staged'"
  test -n "$(adb shell pidof "$package")"
  adb shell am force-stop "$package"
  wait "$interrupted" || true
  test -z "$(adb shell pidof "$package" || true)"
  run_phase verify
  adb shell "run-as $package sh -c 'test ! -e files/learning-progress-v1.json.new'"
  adb shell run-as "$package" rm files/progress-write-staged
  echo "Last committed progress and pack survived a process stop during staged writes"

  run_phase assessment-seed
  adb shell am force-stop "$package"
  test -z "$(adb shell pidof "$package" || true)"
  run_phase assessment-verify
  echo "Partial synthetic assessment answers and resume position survived process death"

  keyboard_test="$package.KeyboardAssessmentTest"
  result=$(adb shell am instrument -w -e class "$keyboard_test" -e keyboardAssessmentPhase seed "$runner")
  printf '%s\n' "$result"
  grep -Eq 'OK \(1 test\)' <<< "$result"
  adb shell am start -W -n "$package/.MainActivity"
  test -n "$(adb shell pidof "$package")"
  adb shell am force-stop "$package"
  test -z "$(adb shell pidof "$package" || true)"
  result=$(adb shell am instrument -w -e class "$keyboard_test" -e keyboardAssessmentPhase verify "$runner")
  printf '%s\n' "$result"
  grep -Eq 'OK \(1 test\)' <<< "$result"
  echo "The keyboard assessment resumed its previous selection after force-stop"

  bash tools/check_review_session_restart.sh
} 2>&1 | tee "$report"
