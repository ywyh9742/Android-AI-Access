# Release archive

This directory separates release installables from immutable source snapshots.

## Install packages
- Build #21 original APK artifact lookup: `initial-version/Build-021-app-debug.apk.link.json`
- Mirrored Build #21 APK: `../insurance/Build-021-app-debug.apk`
- Build #21 integrity manifest: `../insurance/Build-021-manifest.json`
- Build #14 repair package records: `repair-version/`

## Historical build / usage record
- Buildkite #18 experiment record: Passed in 3m23s; associated commit `62d92e4` has the message “Buildkite #14 APK unable to open” (a documentation commit recording the #14 issue, not proof of the #18 APK source revision). CI ran `androguard-mcp-bridge` unittest, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`. Debug APK approx. 64.5 MB; SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`; included `BUILD-INFO.txt` and `SHA256SUMS`. Recovered evidence confirms automated CI/build checks only; no manual APK install/open/device-operation result was found.

## Source archives
- Source archive index: `source-code/README.md`
- Build #21 original source: `source-code/initial-version/build-021/` — exact source commit is still unverified; no guessed snapshot is stored.
- Build #14 repair source: `source-code/repair-version/build-014/` — 100 Android project files archived from commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.

See `INDEX.md` for navigation and `manifest.json` for machine-readable provenance.
