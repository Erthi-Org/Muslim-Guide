#!/usr/bin/env bash
set -euo pipefail

package=org.erthi.guide
runner="$package.test/androidx.test.runner.AndroidJUnitRunner"
adb shell dumpsys meminfo "$package" > app/build/emulator-app-memory.txt
wc -c < app/build/outputs/apk/debug/app-debug.apk > app/build/debug-apk-bytes.txt
adb shell am force-stop "$package"

result=$(adb shell am instrument -w -e class "$package.SearchPerformanceTest" "$runner")
printf '%s\n' "$result"
grep -Eq 'OK \(1 test\)' <<< "$result"
adb exec-out run-as "$package" cat cache/guide-performance.tsv > app/build/emulator-search.tsv
test -s app/build/emulator-search.tsv
