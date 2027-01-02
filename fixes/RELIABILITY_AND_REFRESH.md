# FAAR Reliability, Recovery and Refresh Plan

This document defines the operational contract for failure handling, refresh and safe updates. A failed refresh must never erase a previously working registry or configuration.

## 1. Reliability invariants

- Preserve the last known-good state when a network request, adapter discovery, update download or migration fails.
- Distinguish not checked, available, unavailable, stale and failed. A missing response is not proof that a capability or model does not exist.
- Every long-running operation has a bounded timeout, cancellation path and visible outcome.
- Retry only idempotent reads automatically. For writes and other side effects, query execution state first; if the outcome is unknown, stop and ask rather than replay.
- Keep credentials out of logs, crash reports, exported diagnostics and update metadata.
- Recovery must not silently grant permissions, install software, accept legal agreements or execute device commands.

## 2. Refresh contract

### Native capability registry

- Refresh on application/activity resume and after returning from Android Settings or a permission grant.
- Provide an explicit refresh action in the control center.
- Discovery is performed as a complete candidate snapshot. Publish the new snapshot only after every adapter has completed discovery and inspection.
- If any adapter throws, retain the previous snapshot, record the failure and allow another attempt. Never replace a working registry with an empty list because one scan failed.
- Show last successful refresh time, current registry generation and a short non-sensitive error reason.
- Refresh calls are serialized. Repeated taps while refresh is running should join the current operation or be disabled, not start overlapping BLE scans.
- Permission changes, Bluetooth state changes, adapter registration changes and service restarts invalidate the relevant cache and trigger a refresh.
- Refresh must not initiate a Bluetooth connection, write a characteristic, start screen capture or request a permission.

### AI model catalog

- Refresh when a provider is connected, when the user opens its model picker, and on an explicit refresh action. A low-frequency background check may be added later.
- Use the provider's official model-list endpoint where available; otherwise retain the user-selected model and mark catalog discovery as unsupported.
- Cache the last successful catalog per provider. Network errors, 401/403, rate limits, malformed payloads or unexpected empty responses must not erase it.
- Revalidate a selected model before first use or after a provider reports model-not-found. Do not silently switch to a model with different capabilities.
- Apply bounded response sizes, connect/read timeouts, HTTPS-only transport (except explicitly configured loopback endpoints), and no redirects carrying credentials to another host.

### Plugins, rules and application updates

- Automatically check for updates; do not silently install or expand permissions.
- Use signed release metadata and verify APK/package identity, signing certificate, version monotonicity and SHA-256 before offering installation.
- Keep update downloads resumable and write to a temporary file. Promote the file only after full verification.
- Stage dependency/plugin/rule changes; validate compatibility and permissions before activation.
- Preserve the last known-good plugin/rule bundle. On failed activation, roll back the bundle and mark the candidate version unhealthy.
- Android APK installation remains user-confirmed unless the device is managed with an explicitly authorized installation channel.
- Use staged rollout and CI gates. Stop rollout automatically when signature checks fail, required tests fail, or health telemetry exceeds a defined threshold.

## 3. Recovery matrix

| Failure | Automatic response | User-visible recovery |
| --- | --- | --- |
| Provider timeout / offline | Bounded retry with exponential backoff for safe reads; keep cached model list | Retry, change network, or choose a previously verified model |
| 401 / 403 | No retry loop; preserve configuration | Re-authenticate or replace expired/revoked credential |
| 429 / 5xx | Respect Retry-After where present; bounded backoff | Show provider status and retry time |
| Model removed | Refresh catalog once; do not silently substitute | Select a compatible replacement |
| Adapter discovery exception | Keep previous capability snapshot; record diagnostic | Retry refresh; isolate the failing adapter if repeated |
| Permission revoked | Mark only affected capability unavailable | Open the exact Android permission/settings page |
| Bluetooth disconnect | Stop pending operation; reconnect only for safe reads | Re-select device; require confirmation for writes |
| Screen projection revoked | Stop encoder/socket cleanly | Ask user to start screen sharing again |
| Plugin crash/timeout | Quarantine that plugin instance | Disable or update plugin; core remains usable |
| Database/migration failure | Keep backup and do not overwrite source | Offer restore/export; do not auto-delete data |
| Update hash/signature mismatch | Reject untrusted temporary download; keep installed version | Report verification failure |
| New app version startup failure | Preserve crash report and user data; stop further rollout | Offer diagnostics and a verified repair/reinstall path |

## 4. Login and provider connection

- API mode: user obtains an API key from the provider's official developer platform and enters it into FAAR. Store it encrypted with Android Keystore; never log or export it.
- OAuth/account mode: only enable when the provider documents a supported third-party OAuth/device authorization flow and permits this client type. Store short-lived access tokens and refresh tokens securely; handle revocation and expiry.
- Website session mode: do not scrape web sessions, copy browser cookies, automate private web endpoints or treat a consumer chat subscription as API entitlement.
- Keep provider authentication separate from model selection and FAAR's own account/device permissions.
- DeepSeek direct API access currently follows the official API-key model. A normal login to the consumer chat website does not by itself authorize FAAR API requests.

## 5. Refresh after repair or maintenance

A repair can replace an adapter, restore permissions, restart a system service or update the app while the UI still holds stale state. Therefore:

1. Reinitialize the process-level runtime if the process was recreated; otherwise refresh the existing registry.
2. Re-query Android permission and service state rather than trusting cached booleans.
3. Re-discover adapters into a candidate snapshot and publish atomically.
4. Keep the previous snapshot on failure and expose a manual retry.
5. Update the UI from the returned snapshot and refresh status; never require a full app reinstall merely to refresh.
6. If refresh is stuck, enforce a timeout and allow cancellation/retry without leaving a permanent loading indicator.

## 6. Current implementation status

- Native capability bus already builds a candidate registry before publishing it.
- NativeCapabilityRuntime.refresh() now catches adapter discovery exceptions, preserves and returns the last good snapshot, and exposes last attempt/success/error/generation metadata.
- Main activity already requests a refresh on resume. A dedicated control-center refresh action and provider-catalog cache/refresh UI remain follow-up implementation work.
- Dependency automation is configured separately through Dependabot. Dependency updates arrive as reviewable pull requests; they are not auto-merged into the app.
- APK self-update, signed update metadata, staged rollout and rollback UI are planned safeguards, not yet claimed as implemented.
