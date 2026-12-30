# Building Android AI Access

## Local validation (Linux / macOS / Termux)

Requirements:

- JDK 17 or newer.
- Android SDK with `platforms;android-36` and `build-tools;36.0.0`.
- Python 3 for the optional local analysis bridge tests.

From the repository root, run:

```sh
./development/android/ci/run-local-validation.sh
```

The runner executes the Python bridge unit tests, Android JVM unit tests, Android instrumentation-test compilation, Android Lint, and debug APK assembly. JVM tests use Robolectric 4.18.1. The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

## Active CI

The active 0.0.22 validation and APK workflow is [GitHub Actions](../../.github/workflows/android-0.0.22-validation.yml). This version covers the native panel closed state, immersive toggle redesign, settings-panel resume recovery and direct Android app-details navigation. It runs only on the existing integration/repository-cleanup-2026-12-26 work branch. The sequence is bridge tests, Android JVM tests, Lint, instrumentation-test APK compilation and Debug APK build; after successful identity and checksum verification, the workflow archives the single 0.0.22 APK, SHA-256 sidecar and exact Android source snapshot, then updates the version manifest and records. CI results do not replace emulator or Redmi K80 / Android 16 physical-device acceptance.

## What CI does not prove

A successful CI run proves only the steps actually executed in that run. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior. In particular, screen capture and AccessibilityService must be verified on a real device.

## APK archive workflow

- A Bitrise artifact is a run-scoped build output, not a public app release or a canonical software-version archive.
- Verify the exact run's APK artifact is present and downloadable; do not infer artifact availability from a green status alone.
- When a software version is accepted for backup, retain only that version's single APK and matching SHA-256 sidecar, together with its source snapshot and version record.
- Do not create a public release, tag or additional archive entry merely because CI passed.
- Keep CI, emulator, physical-device and user acceptance results separate in the version record.
