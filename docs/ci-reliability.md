# Android CI reliability policy

The Android validation pipeline is deliberately bounded. A stalled emulator or UI test must produce a failed, diagnosable run instead of consuming an open-ended CI window.

## Time budgets
- Emulator boot: 10 minutes.
- Each JUnit instrumentation test: 120 seconds.
- Entire Gradle instrumentation invocation: 12 minutes.
- Emulator action step: 18 minutes, including runner setup and teardown.
- Complete Android job: 45 minutes.

The shell watchdog is shorter than the GitHub Actions step timeout so diagnostics can be collected before the runner terminates the step.

## Failure evidence
The runner attempts to capture ADB device state, Logcat, Activity and Window state, app memory, process list, generated test report paths, and a termination reason. The workflow uploads reports with if: always(), including after timeout.

## Triage policy
1. Read instrumentation test results before changing code.
2. Identify the exact test and last completed stage.
3. For a test timeout, use its JUnit timeout failure and captured Logcat/state.
4. For dependency linkage errors, inspect resolved androidTestRuntimeClasspath before pinning or upgrading AndroidX artifacts. Do not guess versions.
5. Re-run the isolated failing test first; run the full suite only after the focused test passes.
6. Never silently skip or delete a failing acceptance test to make CI green.

A run that reaches a time budget is a failure with evidence, not an invitation to retry the same unbounded workload.