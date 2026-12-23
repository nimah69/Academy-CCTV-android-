#!/usr/bin/env bash
set +e

gradle --no-daemon --stacktrace --info :app:connectedDebugAndroidTest
test_status=$?

mkdir -p app/build/reports/androidTests/diagnostics
adb logcat -d -v threadtime > app/build/reports/androidTests/diagnostics/emulator-logcat.txt 2>&1 || true
adb shell dumpsys activity activities > app/build/reports/androidTests/diagnostics/activity-state.txt 2>&1 || true
adb shell dumpsys window windows > app/build/reports/androidTests/diagnostics/window-state.txt 2>&1 || true

printf 'Instrumentation Gradle exit code: %s\n' "$test_status"
find app/build/outputs/androidTest-results app/build/reports/androidTests -type f -print 2>/dev/null || true
exit "$test_status"
