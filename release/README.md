# Release archive

Version classification and test/acceptance status are tracked separately. Build numbers are build identifiers, not application version numbers.

## Current classification

| Official | Test |
|---|---|
| Build #12 (official) | — |
| — | Build #14 (repair build) |
| — | Build #18 (automated CI test) |
| — | Build #21 (initial build; awaiting on-device acceptance) |

Build #21 remains a test candidate until installation, launch, and functional checks are completed. The user will decide whether to promote it afterward.

## Install packages and records
- Build #12 is classified as official, but its APK/Artifact file record is not currently present in the release archive index; no download entry is inferred.
- Build #21 APK: `../insurance/Build-021-app-debug.apk`
- Build #21 Artifact lookup: `initial-version/Build-021-app-debug.apk.link.json`
- Build #21 integrity manifest: `../insurance/Build-021-manifest.json`
- Build #14 repair source: `source-code/repair-version/build-014/`

## Build #18 automated test record
Buildkite #18 passed in 3m23s. Its triggering commit `62d92e4` documents the Build #14 APK-open failure; it is not verified as the APK source revision. CI ran `androguard-mcp-bridge` unittest, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`. Debug APK SHA-256: `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`. No manual install, launch, or device-operation evidence was found.

## Source archives
- Source archive index: `source-code/README.md`
- Build #21 test-candidate source: `source-code/initial-version/build-021/` — exact source commit remains unverified.
- Build #14 repair source: `source-code/repair-version/build-014/` — 100 Android project files from commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.

See `INDEX.md` for navigation and `manifest.json` for machine-readable provenance.


## Three independent version tracks

| Track | Numbering | Meaning |
|---|---|---|
| Test | 0.2.x | Frequent development, repair and verification builds. |
| Official | 0.3.x | Internally accepted stable versions; not necessarily public. |
| Actual public release | Starts independently at 1.0.0 | Only versions explicitly selected and approved for external distribution. |

Passing CI does not promote a test build to official status; official status does not publish it. The tracks are recorded separately.

## 0.2.10 test build

Branch: test/0.2.10-test-build-001; app version 0.2.10 / versionCode 6. This build corrects the launcher route that previously opened the legacy native control center instead of FaarHomeActivity. Buildkite #790 passed CI but failed the user's on-device UI acceptance; it is retained only as a historical test artifact. See ../fixes/0.2.10_UI_LAUNCHER_REGRESSION_2026-12-24.md.


## 0.2.11 test build

Branch: `test/0.2.11-test-build-001`; app version 0.2.11 / versionCode 7. Buildkite #819 passed CI, but this is not physical-device acceptance. A subsequent audit found duplicate legacy UI/legal entry points and a stale version label; 0.2.12 addresses these.

## 0.2.12 test build

Branch: `test/0.2.12-test-build-001`; app version 0.2.12 / versionCode 8. The branch centralizes legal versioning, removes the unreachable duplicate agreement UI and retired control-center Activity, routes settings/legal review to the current Home owner, and reads the installed versionName dynamically; the exported share-to-chat entry also enforces the same legal consent gate and preserves the incoming URI grant. The legal terms/privacy notice and local bridge protocol guide have been synchronized with the current MCP connector, permission and activity-log behavior; legal version is 4.5.0. Buildkite and local validation both run an APK identity and parent-version rollback gate. CI, APK identity inspection and device acceptance are pending. See `../fixes/0.2.12_LEGACY_UI_AND_LEGAL_CLEANUP_2026-12-24.md`.
