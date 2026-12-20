#!/usr/bin/env bash
set -euo pipefail

package=com.zhiliaoapp.musically
apk=${1:-tiktok-rv-original.apk}
abis=$(adb shell getprop ro.product.cpu.abilist)
echo "Emulator ABIs: $abis"
[[ "$abis" == *arm64-v8a* ]]
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb install -r "$apk"
adb logcat -c

diagnostics() {
  adb shell dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' || true
  adb logcat -b crash -d | tail -120 || true
  adb logcat -d -s ActivityTaskManager ActivityManager | tail -45 || true
}
trap diagnostics ERR

component=$(adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN \
  -c android.intent.category.LAUNCHER "$package" | tr -d '\r' | tail -1)
[[ "$component" == "$package/"* ]]
launch=$(adb shell am start -W -n "$component")
printf '%s\n' "$launch"
grep -Eq '^Status: ok' <<< "$launch"
pid=$(adb shell pidof -s "$package" | tr -d '\r')
[[ "$pid" =~ ^[0-9]+$ ]]
foreground() {
  adb shell dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' || true
}

for i in {1..6}; do
  sleep 5
  # A first-run Android permission prompt can cover the activity. Dismiss only
  # that prompt and require the app itself to regain focus.
  if [[ "$(foreground)" == *permissioncontroller*GrantPermissionsActivity* ]]; then
    echo "Dismissing the system permission prompt"
    adb shell input keyevent KEYCODE_BACK
    sleep 2
  fi
  current=$(adb shell pidof -s "$package" | tr -d '\r')
  [[ "$current" == "$pid" ]]
done
resumed=$(foreground)
printf '%s\n' "$resumed"
grep -Fq "$package/" <<< "$resumed"
if adb logcat -b crash -d | grep -F -e "Process: $package," -e ">>> $package <<<"; then
  diagnostics
  exit 1
fi
echo "TikTok kept the same process for 30 seconds and is in the foreground."
