#!/usr/bin/env bash
# Install the minified release APK and confirm it starts and stays alive (R8 breakage shows up here).
set -euo pipefail
PKG=ir.cctvacademy.nativeapp
adb uninstall "$PKG" >/dev/null 2>&1 || true
adb install app/build/outputs/apk/release/app-release.apk
adb logcat -b crash -c
adb shell am start -W -n "$PKG/.MainActivity"
sleep 20
adb shell pidof "$PKG"
if adb logcat -b crash -d | grep -F "$PKG"; then
  echo "Release build crashed on start"
  exit 1
fi
echo "Release smoke test passed"
