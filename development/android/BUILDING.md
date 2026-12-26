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

The runner executes the Python bridge unit tests, Android JVM unit tests, Android instrumentation-test compilation, Android Lint, and debug APK assembly. JVM tests use Robolectric 4.18.1; this is the version already validated by the retained 0.0.12 ARM64 build, whereas the mainline's older 4.14.1 produced native-runtime initialization failures on the ARM64 runner.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs bridge tests, `:app:testDebugUnitTest`, `:app:assembleDebugAndroidTest` (instrumentation-test compilation), `:app:lintDebug`, and `:app:assembleDebug`. On the ARM64 hosted queue it targets `linux/arm64`. Google’s Linux SDK Build Tools package contains x86-64 native executables, so the Docker image replaces `aapt2`, `aidl`, `zipalign`, and `split-select` with pinned AOSP-derived ARM64 builds from `Commit451/android-arm-build-tools` release `platform-tools-36.0.0`; each downloaded binary is SHA-256 checked and its ELF header is required to report `AArch64`. The Gradle command passes `-Pandroid.aapt2FromMavenOverride=/opt/android-sdk/build-tools/36.0.0/aapt2` so AGP uses that verified native binary instead of its x86-64 Maven AAPT2.

Android library dependencies resolve through Google's Maven Central mirror before the canonical Maven Central endpoint. This keeps Maven Central as a fallback while avoiding transient HTTP 429 throttling on the hosted runner. Plugin resolution remains unchanged.

The Docker image also runs `aapt2 version` during image construction; a wrong-architecture or checksum-mismatched tool fails before Gradle starts. The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.


## APK archive workflow

Every Buildkite run archives the generated Debug APK directly as a Buildkite artifact. No GitHub Release, version publication, release tag, or GitHub release token is required.

When an APK exists, the EXIT handler creates and uploads the APK, `SHA256SUMS`, and `BUILD-INFO.txt` from that same build. Each upload is retried up to three times. A failed APK or metadata upload makes the step fail and is reported explicitly; test reports are uploaded separately and cannot turn a failed APK archive into a success. If the build fails after producing an APK, the EXIT handler still attempts to archive it, while the overall Buildkite result remains failed.

After a build, verify all three artifacts under that exact Buildkite build's **Artifacts** tab. Recompute the APK SHA-256 after download and compare it with `SHA256SUMS`; confirm the source commit and branch in `BUILD-INFO.txt`. A green build alone is not proof that the APK artifact is present and complete.

The Buildkite artifact is the build output archive, not a public app release. Version classification, canonical APK selection, and repository release indexes are maintained separately when explicitly required.
