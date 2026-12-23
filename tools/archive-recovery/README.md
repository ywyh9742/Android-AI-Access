# Historical APK archive recovery

This branch prepares a one-time recovery of verified APKs into `insurance/`. It does not run Android compilation.

## Verified inputs

| Build | Verified SHA-256 | Source |
|---|---|---|
| #14 | Git blob `fac69d3db2e66b161bf3410583a8c01c778f0562`; 67,610,240 bytes | Exact historical commit in `APK-Test-Warning` |
| #679 | `8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669` | Buildkite artifact |
| #776 | `cbd0071aa6b78d9a7676227954ea08c88ad5cb76a36430f84add0acd47dc09e7` | Buildkite artifact |
| #790 | `cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5` | Buildkite artifact |

#21 is already archived and is intentionally not duplicated. #825 remains unassigned until its APK identity is inspected. #18 has a known SHA-256 but its artifact identifiers are not yet recovered.

## Artifact access requirements

The recovery script supports either:
- `BUILDKITE_API_TOKEN` with the Buildkite REST API `read_artifacts` scope; or
- the exact Build UUIDs in `BUILDKITE_BUILD_UUID_679`, `BUILDKITE_BUILD_UUID_776`, and `BUILDKITE_BUILD_UUID_790`.

Build numbers (679/776/790) are not Build UUIDs. Passing a build number to `buildkite-agent artifact download --build` returns 404. The script now fails clearly instead of attempting that invalid request. Do not trigger the recovery build until one supported access route is already available.

The GitHub write token is requested at runtime through Buildkite's workflow-authorized token endpoint. This requires the pipeline setting **Allow workflow-authorized GitHub access tokens** to be enabled and the repository's top-level workflow permission policy at `.github/workflows/archive-recovery.yml`. This mechanism is documented by Buildkite but has not yet been exercised in this pipeline.

The recovery pipeline branch condition skips Android validation, so it consumes no Android build step.
