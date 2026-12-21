# Source Code Archives

This directory stores immutable source snapshots corresponding to released Android builds.

The source archive is kept separate from the release-package records under `release/`. Each build directory must contain the complete Android project source used for that build, its exact Git commit SHA, and build provenance. Do not copy the current development tree and label it as a historical build unless the source revision has been verified.

## Layout

- `initial-version/build-021/` — original Build #21 source snapshot.
- `repair-version/build-014/` — repair Build #14 source snapshot.

The original Build #21 source commit is still being traced. Until verified, its directory contains only an archive note, not a claimed source snapshot.
