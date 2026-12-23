#!/usr/bin/env bash
# Bounded, diagnostic-first Android instrumentation runner for every CI invocation.
set -uo pipefail

readonly DIAG_DIR="app/build/reports/androidTests/diagnostics"
readonly TEST_BUDGET_SECONDS="${ANDROID_TEST_BUDGET_SECONDS:-720}"
mkdir -p "$DIAG_DIR"

collect_diagnostics() {
  local reason="$1"
  printf '%s\n' "$reason" > "$DIAG_DIR/termination-reason.txt"
  date -u '+%Y-%m-%dT%H:%M:%SZ' > "$DIAG_DIR/collected-at-utc.txt"
  adb devices -l > "$DIAG_DIR/adb-devices.txt" 2>&1 || true
  adb logcat -d -v threadtime > "$DIAG_DIR/emulator-logcat.txt" 2>&1 || true
  adb shell dumpsys activity activities > "$DIAG_DIR/activity-state.txt" 2>&1 || true
  adb shell dumpsys window windows > "$DIAG_DIR/window-state.txt" 2>&1 || true
  adb shell dumpsys meminfo ir.cctvacademy.nativeapp > "$DIAG_DIR/app-meminfo.txt" 2>&1 || true
  adb shell ps -A > "$DIAG_DIR/process-list.txt" 2>&1 || true
  find app/build/outputs/androidTest-results app/build/reports/androidTests -type f -print > "$DIAG_DIR/generated-files.txt" 2>&1 || true
}

on_signal() {
  collect_diagnostics "Instrumentation runner interrupted by $1"
  exit 130
}
trap 'on_signal INT' INT
trap 'on_signal TERM' TERM

echo "Instrumentation hard budget: ${TEST_BUDGET_SECONDS}s"
echo "Per-test JUnit timeout: 120s"
# Capture resolved AndroidX test/tracing versions before running instrumentation.
set +e
timeout --signal=TERM --kill-after=10s 90s gradle --no-daemon --console=plain :app:dependencies --configuration debugAndroidTestRuntimeClasspath > "$DIAG_DIR/androidTestRuntimeClasspath.txt" 2>&1
dependency_status=$?
echo "Dependency report exit code: $dependency_status"
# errexit stays off so a failing test run still reaches collect_diagnostics below.
timeout --signal=INT --kill-after=20s "${TEST_BUDGET_SECONDS}s" gradle --no-daemon --console=plain --stacktrace :app:connectedDebugAndroidTest
test_status=$?
set -e

if [ "$test_status" -eq 124 ] || [ "$test_status" -eq 137 ]; then
  reason="Instrumentation exceeded hard budget of ${TEST_BUDGET_SECONDS}s (exit $test_status)"
else
  reason="Instrumentation completed with Gradle exit code $test_status"
fi
collect_diagnostics "$reason"
printf 'Instrumentation Gradle exit code: %s\n' "$test_status"
exit "$test_status"
