# Source Code Archives

This directory stores immutable Android project source snapshots corresponding to builds. It is separate from installable APK and artifact records elsewhere under `release/`.

## Layout

- `initial-version/build-021/` — Build #21 initial-build test candidate. **Pending**: exact Buildkite source commit has not been verified; do not substitute the current development tree. Build #21 remains in the test track until the user completes on-device acceptance.
- `repair-version/build-014/` — Build #14 repair source. **Archived**: 100 Android project files copied blob-for-blob from source commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.

## Version classification

- Build #12 — official version (user-confirmed; APK/Artifact record is not currently present in the release index).
- Build #14 — test track, repair build.
- Build #18 — test track, automated CI build; no manual device acceptance evidence found.
- Build #21 — test track, initial build; awaiting user acceptance.

## Archive rules

1. Each build directory is immutable after verification.
2. Record the exact source commit, build number, artifact identity, and snapshot file count.
3. Never label a guessed or merely nearby commit as the build's source.
4. Continue development in `development/android/`; release snapshots remain independent.

See [release index](../INDEX.md) and [machine-readable manifest](../manifest.json).


## Recovered version snapshots

- **0.2.7 / Build #627** — [Android source snapshot](test-version/build-627/development/android/); exact source/release commit `9e8e40501d20230282923ca13cebfdb81384ee46`; Android tree `9802a136a0b7727f6aa4aa11be3f71cacb2795ba`. Immutable Git tree reference, not current development code.
- **0.2.8 / Build #644** — [Android source snapshot](test-version/build-644/development/android/); exact release target commit `df23224c6a822a9848be04273beef8354f6faa00`; Android tree `cfee1275f0477e72f855e205c63728dd0fca9c72`. Build #639 has the identical Android tree; one snapshot is shared.
- **0.2.3 / Build #138** — historical source-path reference exists in earlier archive notes, but the current main branch copy and exact source commit remain unverified.

The single canonical APK download per app version is listed in [release index](../INDEX.md). Historical builds are evidence, not additional canonical downloads.
