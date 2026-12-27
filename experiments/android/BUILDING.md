# Building Android AI Access

## Local validation (Linux / macOS / Termux)

Requirements:

- JDK 17 or newer.
- Android SDK with `platforms;android-36` and `build-tools;36.0.0`.
- Python 3 for the optional local analysis bridge tests.

From the repository root, run:

```sh
./experiments/android/ci/run-local-validation.sh
```

The runner executes the Python bridge unit tests, Android JVM unit tests, Android instrumentation-test compilation, Android Lint, and debug APK assembly. JVM tests use Robolectric 4.18.1. The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

Expected APK:

`experiments/android/app/build/outputs/apk/debug/app-debug.apk`

## Active CI

The active CI project is [Android-AI-Access on Bitrise](https://app.bitrise.io/app/27f62bf5-43b3-4eb0-990a-cea5a58f0001). Workflow configuration, trigger settings, environment variables and build steps are maintained in that project. Do not infer active workflow behavior from historical container files in this repository.

The retained 0.0.14 Bitrise run completed Android build, unit tests and Lint.

**Current trigger gate:** the existing `run_tests` trigger still points to `freeze/0.0.14-2026-12-26`, not the 0.0.15 development branch. A previous manual Start build attempt redirected to a Pro trial. Do not activate the trial, provide card verification, save workflow changes, or trigger a build until a no-trial workflow and the correct branch selection are verified. Once cleared, inspect the exact run's step list, test reports and artifact list; run one build at a time and wait for its result before deciding whether another run is needed.

## What CI does not prove

A successful CI run proves only the steps actually executed in that run. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior. In particular, screen capture and AccessibilityService must be verified on a real device.

## APK archive workflow

- A Bitrise artifact is a run-scoped build output, not a public app release or a canonical software-version archive.
- Verify the exact run's APK artifact is present and downloadable; do not infer artifact availability from a green status alone.
- When a software version is accepted for backup, retain only that version's single APK and matching SHA-256 sidecar, together with its source snapshot and version record.
- Do not create a public release, tag or additional archive entry merely because CI passed.
- Keep CI, emulator, physical-device and user acceptance results separate in the version record.
