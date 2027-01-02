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

The runner executes the Python bridge unit tests, Android JVM unit tests, Android Lint, and debug APK assembly.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs bridge tests, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## App version numbering

- Android `versionName` is the user-facing semantic version (for example, `0.2.3`). Change it for a meaningful app release, not for every commit or CI retry.
- Android `versionCode` is the monotonically increasing install-package code. Never reuse a code once a candidate APK may have been emitted.
- Buildkite build numbers (for example, `#70`, `#96`, `#97`) identify CI runs only; they are not app versions and do not belong in `versionName` or `versionCode`.
- Current candidate: `versionName=0.2.3`, `versionCode=6`. Build #96 failed; because its artifact presence was not verified, code 5 is reserved and not reused. CI retries and source/documentation commits do not change `versionName`; increment `versionCode` only when preparing a new distributable APK candidate.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.
