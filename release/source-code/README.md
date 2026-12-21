# Source Code Archives

This directory stores immutable Android project source snapshots corresponding to released builds. It is separate from the installable APK and artifact records elsewhere under `release/`.

## Layout

- `initial-version/build-021/` — original Build #21 source. **Pending**: exact Buildkite source commit has not yet been verified; do not substitute the current development tree.
- `repair-version/build-014/` — Build #14 repair source. **Archived**: 100 Android project files copied blob-for-blob from source commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.
- `repair-version/build-015/` — FAAR 0.2.2 repair record for source commit `694713a39ff3d9a32af61928231248d897131955`. **Repair recorded; Buildkite execution, test results, APK artifacts, and immutable full-source snapshot are pending.** This is a repair-version label, not a confirmed Buildkite build number.

## Archive rules

1. Each build directory is immutable after verification.
2. Record the exact source commit, build number, artifact identity, and snapshot file count.
3. Never label a guessed or merely nearby commit as the build's source.
4. Continue development in `development/android/`; release snapshots remain independent.

See [release index](../INDEX.md) and [machine-readable manifest](../manifest.json).
