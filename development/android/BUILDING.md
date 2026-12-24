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

The runner executes the Python bridge unit tests from inside the bridge directory (the directory name contains hyphens and is not a valid Python package path), Android JVM unit tests, Android Lint, and debug APK assembly.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs the bridge suite by entering `tools/android-analysis/androguard-mcp-bridge` and invoking `python3 -m unittest -v test_server`, followed by `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`. The hosted agent and Android build container are ARM64, so Python, the JDK, Gradle, and Android build tasks run natively. Google Maven's Linux AAPT2 is x86_64 and cannot be used directly on this ARM64 host. The Docker image installs the pinned ARM64 AAPT2 from `lzhiyong/android-sdk-tools` release `36.0.0` (AOSP Android 16.0.0_r1), verifies the published SHA-256, checks that the executable starts, and sets the CI image's copied `development/android/gradle.properties` to `android.aapt2FromMavenOverride=/usr/local/bin/aapt2`. This removes the failed QEMU/binfmt dependency seen in #1246 and avoids emulating the entire Android container, which caused the excessive runtime in #1244. The image is exported as a Docker archive, imported with `docker load`, and checked with `docker image inspect`. The Docker daemon is remote from the Buildkite agent: a bind mount of the agent checkout is not visible inside the container (Buildkite #1242 and #1243). The source trees are copied into the image at build time, so `docker run` must not bind-mount the agent checkout; use the image's `/work` directory directly. Gradle's user cache is stored in a named Docker volume so wrapper distributions and dependencies can be reused when the hosted daemon retains volumes. The CI step has a 30-minute timeout; all existing test tasks remain enabled.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.


## APK archive workflow

Every Buildkite run archives the generated Debug APK directly as a Buildkite artifact. No GitHub Release, version publication, release tag, or GitHub release token is required.

When an APK exists, the EXIT handler creates and uploads the APK, `SHA256SUMS`, and `BUILD-INFO.txt` from that same build. Each upload is retried up to three times. A failed APK or metadata upload makes the step fail and is reported explicitly; test reports are uploaded separately and cannot turn a failed APK archive into a success. If the build fails after producing an APK, the EXIT handler still attempts to archive it, while the overall Buildkite result remains failed.

After a build, verify all three artifacts under that exact Buildkite build's **Artifacts** tab. Recompute the APK SHA-256 after download and compare it with `SHA256SUMS`; confirm the source commit and branch in `BUILD-INFO.txt`. A green build alone is not proof that the APK artifact is present and complete.

The Buildkite artifact is the build output archive, not a public app release. Version classification, canonical APK selection, and repository release indexes are maintained separately when explicitly required.


## BuildConfig generation

The app module explicitly enables `android.buildFeatures.buildConfig` because application code reads `BuildConfig.VERSION_NAME`. Android Gradle Plugin 8 does not generate the class by default when this feature is disabled; keep this setting enabled unless all `BuildConfig` references are removed deliberately.
