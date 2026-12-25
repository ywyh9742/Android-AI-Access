# Historical APK recovery

This recovery job mirrors the retained historical and current test APKs into the Git tree of this repository. Buildkite and old Release URLs are source locations only; after the job succeeds, the repository's `insurance/` directory is the single retrieval location.

## Run

Start the `android-ai-access` Buildkite pipeline on branch `main` with:

```text
RECOVER_HISTORICAL_APKS=1
```

The job uses the existing Buildkite secrets `ARTIFACTS_READ_TOKEN` and `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`. It does not create credentials or change token scopes.

## Scope and verification

- Downloads the historical candidate for 0.2.1, Buildkite artifacts for 0.2.2, 0.0.11 (#1363), and 0.0.12 (#1497), plus retained GitHub Release assets for 0.2.3–0.2.8 through the GitHub Release Asset API.
- Checks #1497 state, branch, commit, exact artifact/job IDs, SHA-256, and embedded APK versionName/versionCode; re-checks recorded SHA-256 values for 0.2.2–0.2.8; verifies the 0.2.1 candidate's recorded Git blob SHA-1 and byte size, then calculates its SHA-256.
- Confirms the already archived 0.2.9 and 0.2.10 APKs against their repository sidecars.
- Writes one APK and one SHA-256 sidecar per software version under `insurance/`, then commits them to `main`.
- Stops on any missing asset, checksum mismatch, unexpected pipeline/branch, or missing secret. It never substitutes a different build.

0.2.1 remains labelled as a historical candidate until the APK's internal version metadata is independently read. The archive script does not change test outcomes or promote any version.
