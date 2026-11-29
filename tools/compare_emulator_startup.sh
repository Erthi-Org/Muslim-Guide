#!/usr/bin/env bash
# Run against the disposable API 35 emulator after other stateful test phases.
set -euo pipefail

baseline=52a4dc355d3c494f02362b72895250bffd30cb48
package=org.erthi.guide
report=app/build/emulator-startup-comparison.tsv
root=$(git rev-parse --show-toplevel)
candidate=$(git rev-parse HEAD)
previous=$(mktemp -d)
trap 'git worktree remove --force "$previous" 2>/dev/null || true' EXIT

api=$(adb shell getprop ro.build.version.sdk | tr -d '\r')
[[ "$api" == 35 ]]
if ! git cat-file -e "$baseline^{commit}" 2>/dev/null; then
  git fetch --depth=1 origin "$baseline"
fi
git worktree add --detach "$previous" "$baseline"
gradle -p "$previous" :app:assembleDebug --no-daemon --stacktrace

measure() {
  local name="$1" revision="$2" apk="$3" position="$4" result elapsed
  adb install -r "$apk"
  [[ "$(adb shell pm clear "$package" | tr -d '\r')" == 'Success' ]]
  for sample in 0 1 2 3 4 5; do
    adb shell am force-stop "$package"
    result=$(adb shell am start -W -n "$package/.MainActivity" | tr -d '\r')
    elapsed=$(awk '$1 == "TotalTime:" {print $2}' <<< "$result")
    [[ "$elapsed" =~ ^[0-9]+$ ]]
    if [[ "$sample" != 0 ]]; then
      printf '%s\t%s\t%s\t%s\t%s\t%s\n' "$api" "$name" "$revision" "$position" "$sample" "$elapsed" >> "$report"
    fi
  done
}

printf 'api\tvariant\trevision\tbatch\tsample\ttotal_ms\n' > "$report"
old_apk="$previous/app/build/outputs/apk/debug/app-debug.apk"
new_apk="$root/app/build/outputs/apk/debug/app-debug.apk"
# ABBA order reduces the effect of a shared time trend. Discard one launch per batch.
measure baseline "$baseline" "$old_apk" 1
measure candidate "$candidate" "$new_apk" 2
measure candidate "$candidate" "$new_apk" 3
measure baseline "$baseline" "$old_apk" 4
adb install -r "$new_apk"
cat "$report"
