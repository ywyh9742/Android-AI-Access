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

The runner executes the Python bridge unit tests, Android JVM unit tests, Android instrumentation-test APK compilation, Android Lint, and debug APK assembly.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs bridge tests, `:app:testDebugUnitTest`, `:app:assembleDebugAndroidTest` (compile/package instrumentation tests without running them), `:app:lintDebug`, and `:app:assembleDebug`.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## Buildkite shell troubleshooting

The pipeline uses a YAML literal block for its shell command. Shell line continuations in that block must end with **one** backslash; two backslashes escape each other and leave a literal `\\` argument, causing Buildx to treat it as a build-context path. Build #1428 stopped at `docker buildx build` with `unable to prepare context: path "\\" not found`; Docker image creation and all Android validation tasks were therefore never reached. The pipeline continuation syntax was corrected in commit `06044fb79817d6bacd9d0f7f3d9fa3e2604f8a48`. No Android source failure can be inferred from that run.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.


## APK archive workflow

Every Buildkite run archives the generated Debug APK directly as a Buildkite artifact. No GitHub Release, version publication, release tag, or GitHub release token is required.

When an APK exists, the EXIT handler creates and uploads the APK, `SHA256SUMS`, and `BUILD-INFO.txt` from that same build. Each upload is retried up to three times. A failed APK or metadata upload makes the step fail and is reported explicitly; test reports are uploaded separately and cannot turn a failed APK archive into a success. If the build fails after producing an APK, the EXIT handler still attempts to archive it, while the overall Buildkite result remains failed.

After a build, verify all three artifacts under that exact Buildkite build's **Artifacts** tab. Recompute the APK SHA-256 after download and compare it with `SHA256SUMS`; confirm the source commit and branch in `BUILD-INFO.txt`. A green build alone is not proof that the APK artifact is present and complete.

The Buildkite artifact is the build output archive, not a public app release. Version classification, canonical APK selection, and repository release indexes are maintained separately when explicitly required.


### Buildx image handoff troubleshooting

Build #1436 successfully completed the Buildx image build, but the subsequent `docker run` could not find the tagged image. The log showed an OCI image export/import handoff rather than a usable local image tag. The pipeline now requests an explicit Docker archive with `--output type=docker,dest=...`, loads it into the agent daemon using `docker load`, and verifies the exact tag with `docker image inspect` before starting tests. The temporary image archive is removed by the EXIT handler. Build #1436 did not start the container, so no Python bridge, Gradle, JVM, androidTest compilation, Lint, or APK task ran.


### Build #1441: local image tag resolution

Build #1441 loaded the exported Docker archive successfully, but `docker run` still attempted to resolve the tag through the daemon and failed with `Unable to find image ... locally`. The pipeline now captures the loaded image's immutable Docker image ID with `docker image inspect`, logs that ID and the matching image listing, and starts the test container by image ID with `--pull=never`. The EXIT handler also uses Buildkite-escaped shell variables when removing the image and temporary archive. #1441 did not start the test container; no Android validation task ran.


### Build #1452: container platform mismatch

Build #1452 successfully loaded and inspected the linux/amd64 image on the linux-arm64-small agent, but Docker selected the host platform (linux/arm64) when starting the container and rejected the image because it did not provide linux/arm64. No container process started; Python bridge, Gradle/JVM tests, androidTest compilation, Lint, and APK assembly did not run. The pipeline now passes --platform linux/amd64 explicitly to docker run, matching the image built for the Android SDK toolchain. This requires the agent Docker runtime to support amd64 emulation; the next run must verify that before Android tasks can proceed.
