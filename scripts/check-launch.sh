#!/usr/bin/env bash
set -euo pipefail

package=com.zhiliaoapp.musically
apk=${1:-tiktok-rv-original.apk}
abis=$(adb shell getprop ro.product.cpu.abilist)
echo "Emulator ABIs: $abis"
[[ "$abis" == *arm64-v8a* ]]
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
# Run this test only on the disposable emulator.
[[ "$(adb shell getprop ro.boot.qemu | tr -d '\r')" == 1 || "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]
adb install -r "$apk"
# Model a user who has already denied notifications. No permission is granted.
adb shell pm set-permission-flags "$package" android.permission.POST_NOTIFICATIONS user-fixed || echo "Using interactive prompt handling"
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
    echo "Checking for a system Deny button"
    if adb shell uiautomator dump /sdcard/rv-permissions.xml >/dev/null; then
      adb exec-out cat /sdcard/rv-permissions.xml > "$RUNNER_TEMP/rv-permissions.xml"
      python3 - "$RUNNER_TEMP/rv-permissions.xml" <<'UI'
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

for node in ET.parse(sys.argv[1]).iter('node'):
    if node.get('package') not in ('com.android.permissioncontroller', 'com.google.android.permissioncontroller'):
        continue
    if node.get('resource-id', '').split('/')[-1] not in ('permission_deny_button', 'permission_deny_and_dont_ask_again_button'):
        continue
    x1, y1, x2, y2 = map(int, re.findall(r'\d+', node.get('bounds')))
    subprocess.run(['adb', 'shell', 'input', 'tap', str((x1+x2)//2), str((y1+y2)//2)], check=True)
    break
UI
    fi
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

# Baseline for this emulator at first launch, before login or playback.
# Keep the full dump out of the log and do not gate releases on a noisy metric.
echo "First-launch memory, main process only (KiB)"
adb shell dumpsys meminfo "$pid" | grep -E 'Java Heap:|Native Heap:|Graphics:|TOTAL PSS:|TOTAL RSS:|TOTAL SWAP PSS:' || echo "Memory sample unavailable"
