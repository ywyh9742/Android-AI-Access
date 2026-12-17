# FAAR Engineering Audit — 2026-12-17

Scope: static review of the Android app, native capability runtime, AI/provider path, BLE path, loopback bridge/video services, DSH connector, and Androguard/rardex bridge on `feature/faar-android-runtime-apk`.

This is a source review, not a successful build or device test. GitHub Actions currently fails before exposing any job steps; job logs return `BlobNotFound`. Do not treat the APK as verified.

## Fixed during this audit

1. **Control-center lifecycle refresh could run before the native runtime existed.** The default home page does not initialize `NativeCapabilityRuntime`; initialization previously happened when opening the native panel. Calling `refresh()` from `onResume()` could therefore throw `IllegalStateException`. It also performed adapter discovery on the UI thread. The lifecycle path now initializes and refreshes on a worker thread, shares the refresh guard, records failures, and renders on the main thread. Commit: `09f5326190378d764a3060ba7ce7bf236a31fadb` (the preceding async-only change is `b410d53e6b993c874d3fdeb2e6f0851f0a975e78`).
2. **Projection encoder failure could leave a stale running state.** If `MediaCodec.dequeueOutputBuffer()` threw, the encoder loop exited without stopping the service; status could continue reporting capture as running despite no more frames. The failure path now audits the error, clears the running flag, and asks the main thread to stop the service so normal teardown resets the projection, codec, and sockets. Commit: `ff85c5b1913b1f4537d81cd51066db50a3dedf43`.

## Findings still requiring work

### High priority

- **Native capability bus lock scope is too broad.** `NativeCapabilityBus` calls adapter `discover()`, `inspect()`, and `invoke()` while holding its registry read/write lock. A slow Android framework call or adapter can block refresh and registry changes; refresh itself blocks all invocations while every adapter is rediscovered. Next architectural step: snapshot adapter registrations under lock, perform platform work outside the registry lock, then publish a generation atomically after validating that the registration set did not change.
- **Task timeouts are cooperative, not hard cancellation.** `CapabilityTaskEngine` uses `FutureTask.cancel(true)`; an adapter that ignores interruption may continue executing after the caller has received TIMED_OUT. Its worker permit is retained until the operation actually returns. For side-effecting operations, the UI and AI must treat this as an unknown outcome, never blindly retry, and provide reconciliation/status checks before another attempt. Longer term, isolate potentially blocking adapters behind cancellable, bounded executors and operation IDs.
- **Large runtime/UI classes concentrate too much responsibility.** Current source sizes include `AiToolRuntime.kt` (~55 KB), `AiChatActivity.kt` (~55 KB), `FaarHomeActivity.kt` (~48 KB), `FaarControlCenterActivity.kt` (~38 KB), `CollaborationActivity.kt` (~29 KB), and `BleExplorerActivity.kt` (~29 KB). Tool schemas, policy, orchestration, transport, UI state, and Android side effects are difficult to review independently. Split by stable boundaries (domain/policy, provider transport, tool execution, persistence, Android adapters, UI) without rewriting working code in one pass.
- **Video pipeline has limited lifecycle coverage.** Encoder failure is now handled, but the projection start/stop/revocation path, socket disconnect/reconnect, thermal bitrate change, and repeated service start/stop still need automated tests and device verification. The service owns several raw threads and sockets; lifecycle ownership should eventually move to a bounded executor/supervisor with explicit terminal states.

### Medium priority / incomplete product behavior

- **Model catalog discovery is bounded but not a complete catalog subsystem.** `ProviderModelCatalog` caps responses and model count, but has no per-provider last-known-good cache, refresh timestamp/status, pagination, or stale-cache fallback. A provider that returns a paginated catalog can appear incomplete. Preserve the selected model when refresh fails or the provider returns an empty list.
- **Native runtime refresh needs dedicated regression tests.** Existing tests cover the capability bus and several engines, but there is no focused test for `NativeCapabilityRuntime.refresh()` preserving the last good snapshot, updating generation/status on success, and recording an error without clearing capabilities on failure.
- **Android integration tests are narrower than the actual risk surface.** Add focused tests for loopback bridge authentication/limits, projection service failure/teardown, accessibility permission revocation and gesture timeout, provider secret persistence/decryption failure, and file-share URI handling. Keep hardware-dependent tests separated from deterministic unit tests.
- **Extension trust policy and executable extension support are not the same thing.** Third-party native adapters are correctly rejected until there is a genuine isolated execution boundary. Do not enable plugin-provided native code merely because a manifest hash/signature validates; runtime isolation, capability scoping, permission-delta consent, revocation, and rollback are still required.
- **Update delivery is not complete.** Dependabot and regression workflows are maintenance mechanisms, not an in-app plugin/APK updater. A safe updater still needs signed release metadata, package/certificate identity checks, SHA-256 verification, monotonic version checks, staged download, explicit Android installer confirmation, and rollback/recovery behavior.
- **BLE analysis must remain distinct from device control.** Current native BLE adapter exports a bounded, user-collected read-only snapshot; this is a good safety boundary. Continue to keep protocol inference separate from validated commands and never turn inferred characteristic writes into automatic actions.

## Architecture assessment

The current layering is directionally sound:

- Android-specific APIs sit behind native adapters.
- `NativeCapabilityBus` centralizes discovery, live permission inspection, approval receipts, serialized adapter execution, and result status.
- Task and plan engines provide bounded orchestration and dependency handling.
- Provider-specific API transport is separate from the UI-facing AI tool runtime.
- BLE session ownership is centralized; the DSH bridge uses loopback-only sockets and pairing-token authentication.
- API keys use Android Keystore-backed AES-GCM storage; the app disables Android backup.

The main architectural weakness is not a missing top-level layer; it is **too much work and policy inside a few large classes, plus synchronous adapter calls inside global locks and lifecycle-owned raw threads**. Prefer incremental extraction and stronger lifecycle contracts over a large rewrite.

## Verification status

- Source tree and key implementation paths reviewed.
- Two concrete lifecycle/failure-path defects fixed in the feature branch (commits above).
- No verified APK, compile result, lint result, emulator smoke result, or on-device result yet.
- The latest Android Actions run for `ff85c5b` failed with no job steps exposed; logs are unavailable from GitHub's artifact endpoint. This is an infrastructure/CI observability blocker until a run executes steps and publishes logs/artifacts.

## Recommended order

1. Restore a usable CI signal and obtain a real Gradle compile/test/lint/APK result.
2. Add the refresh and projection lifecycle regression tests.
3. Narrow the capability bus lock scope and define unknown-outcome semantics for timed-out side effects.
4. Add provider catalog cache/pagination/last-good fallback.
5. Extract AI tool execution and provider transport from the large Activity/runtime classes.
6. Only then implement signed plugin/APK update delivery and isolated third-party extension execution.
