# Build #14 repair APK

## Download

[Download app-debug.apk](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/14/jobs/01a295de-dcc5-458e-8241-69c9363b21c1/artifacts/01a295e1-eaff-4206-9645-454e77e0872e)

The link points to the exact Buildkite artifact for this repair build. Download availability follows the Buildkite artifact retention and account-access policy.

## Provenance

- Pipeline: `ywyh9742/android-ai-access`
- Build: **#14** (build number only; not the Android app version)
- Result: **Passed**, 3m 24s
- Branch: `fixes/screen-visual-regression-2026-12-21`
- Build commit: `91086cbaa0dbc66c9d3554119e405058fc47f35e`
- Manifest theme fix commit: `be80519289a410356e9ac6dd352107948d180728`
- Job ID: `01a295de-dcc5-458e-8241-69c9363b21c1`
- Artifact ID: `01a295e1-eaff-4206-9645-454e77e0872e`
- Displayed APK size: 64.5 MB (exact byte count not supplied)
- APK SHA-256: `af972e504b7da8f35d6f7cb914c7c0f9fdaf993f3932909a455599ceafa186a9`

## CI verification

The successful step ran the Python Android-analysis bridge unit tests and Gradle tasks:

- `:app:testDebugUnitTest`
- `:app:lintDebug`
- `:app:assembleDebug`

## Not yet verified

- Emulator installation and runtime behavior
- Redmi K80 / Android 16 installation and runtime behavior
- Continuous screen capture, preview frames, and end-to-end DSH client consumption

This is a repair-build artifact record, not a claim of final device acceptance or a new Android app version.
