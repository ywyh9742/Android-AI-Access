# Building and validating FAAR Android Runtime

## Local validation (Linux / macOS / Termux)

Requirements:

- JDK 17 or newer.
- Android SDK with `platforms;android-36` and `build-tools;36.0.0`.
- `curl`, `unzip`, and a SHA-256 utility (`sha256sum` or `shasum`) for the first Gradle bootstrap.
- Python 3 for the Android reverse-engineering bridge tests.

Set `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) to the SDK directory, then run from the repository root:

```sh
./android-runtime/ci/run-local-validation.sh
```

The runner executes the Python bridge unit tests, Android JVM unit tests, Android Lint, and a debug APK build. The expected APK is:

`android-runtime/app/build/outputs/apk/debug/app-debug.apk`

The first invocation downloads the pinned Gradle 8.11.1 binary distribution from the official Gradle distribution host and verifies its published SHA-256 before executing it. The distribution is cached under `$GRADLE_USER_HOME/faar-bootstrap`.

## Gradle launcher note

`android-runtime/gradlew` is a small FAAR bootstrap launcher, not the standard Gradle Wrapper JAR distribution. It deliberately supports Linux, macOS, and Termux only; the pinned distribution URL and checksum live in `gradle/wrapper/gradle-wrapper.properties`. The current Buildkite container uses the same pinned Gradle launcher after installing JDK 17 and Android SDK 36. No GitHub Actions workflow file is present in this branch.

## What this local runner does not prove

A successful local run proves source compilation, JVM unit tests, lint, and debug APK packaging in that environment. It does not replace Android emulator or physical-device tests for BLE hardware, MediaProjection, accessibility service behavior, background execution, or OEM-specific Android 16 behavior.
