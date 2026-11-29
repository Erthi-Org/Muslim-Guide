#!/usr/bin/env bash
set -euo pipefail

baseline=a461ffbeccf40747375adc385dd613322ca9cd02
app=org.erthi.guide
runner="$app.test/androidx.test.runner.AndroidJUnitRunner"
test_class="$app.ProcessRestartTest"
root=$(git rev-parse --show-toplevel)
previous=$(mktemp -d)
trap 'git worktree remove --force "$previous" 2>/dev/null || true' EXIT

if ! git cat-file -e "$baseline^{commit}" 2>/dev/null; then
  git fetch --depth=1 origin "$baseline"
fi
git worktree add --detach "$previous" "$baseline"
gradle -p "$previous" :app:assembleDebug :app:assembleDebugAndroidTest --no-daemon --stacktrace

run_phase() {
  local phase="$1" result
  result=$(adb shell am instrument -w -e class "$test_class" -e restartPhase "$phase" "$runner")
  printf '%s\n' "$result"
  grep -Eq 'OK \(1 test\)' <<< "$result"
}

adb uninstall "$app.test"
adb uninstall "$app"
adb install "$previous/app/build/outputs/apk/debug/app-debug.apk"
adb install -t "$previous/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
printf 'Prior Debug revision: %s\n' "$baseline"
grep -q 'versionCode=1 ' <<< "$(adb shell dumpsys package "$app")"
sha256sum "$previous/app/build/outputs/apk/debug/app-debug.apk"
run_phase seed
adb shell am force-stop "$app"
adb shell "run-as $app sh -c 'cat > shared_prefs/appearance.xml'" <<'SETTINGS'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map><string name="mode">dark</string><boolean name="contrast" value="true" /></map>
SETTINGS

adb uninstall "$app.test"
adb install -r "$root/app/build/outputs/apk/debug/app-debug.apk"
adb install -t "$root/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
printf 'Upgraded Debug revision: %s\n' "$(git rev-parse HEAD)"
grep -q 'versionCode=2 ' <<< "$(adb shell dumpsys package "$app")"
sha256sum "$root/app/build/outputs/apk/debug/app-debug.apk"
run_phase upgrade
adb shell am force-stop "$app"
run_phase verify
