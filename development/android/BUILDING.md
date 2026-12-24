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

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs the bridge suite by entering `tools/android-analysis/androguard-mcp-bridge` and invoking `python3 -m unittest -v test_server`, followed by `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`. The hosted agent queue is ARM64, but Android Gradle Plugin 8.10.1 resolves the Linux x86_64 AAPT2 executable. The pipeline installs QEMU/binfmt AMD64 emulation, then uses the configured Buildx builder to build the `linux/amd64` image with an explicit Docker archive exporter (`--output type=docker,dest=...`). The TAR is written back to the agent, imported with `docker load`, and checked with `docker image inspect`. The Docker daemon is remote from the Buildkite agent: a bind mount of the agent's `$PWD` is therefore not visible inside the container (Buildkite #1242 and #1243). The source trees are copied into the image at build time, so `docker run` must not bind-mount the agent checkout; use the image's `/work` directory directly. The Dockerfile copies only `development/android/` and `tools/android-analysis/androguard-mcp-bridge/` from the build context into `/work`, then checks both required entry files before the image can finish building. Start it with `docker run --platform linux/amd64 --workdir /work` and **do not add a host bind mount**; this explicitly selects the AMD64 image so QEMU handles x86_64 AAPT2. Do not use `--load` here: Buildkite #1228 and #1239 showed that the remote Buildx builder did not make its image tag available in the agent Docker daemon. This keeps the hosted agent on ARM64 rather than requesting a separate AMD64 hosted agent.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.


## APK archive workflow

Every Buildkite run archives the generated Debug APK directly as a Buildkite artifact. No GitHub Release, version publication, release tag, or GitHub release token is required.

When an APK exists, the EXIT handler creates and uploads the APK, `SHA256SUMS`, and `BUILD-INFO.txt` from that same build. Each upload is retried up to three times. A failed APK or metadata upload makes the step fail and is reported explicitly; test reports are uploaded separately and cannot turn a failed APK archive into a success. If the build fails after producing an APK, the EXIT handler still attempts to archive it, while the overall Buildkite result remains failed.

After a build, verify all three artifacts under that exact Buildkite build's **Artifacts** tab. Recompute the APK SHA-256 after download and compare it with `SHA256SUMS`; confirm the source commit and branch in `BUILD-INFO.txt`. A green build alone is not proof that the APK artifact is present and complete.

The Buildkite artifact is the build output archive, not a public app release. Version classification, canonical APK selection, and repository release indexes are maintained separately when explicitly required.
