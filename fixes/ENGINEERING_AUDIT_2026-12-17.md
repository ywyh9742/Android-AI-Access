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


---

## Follow-up implementation — 2026-12-17

The following audit findings now have code changes and regression coverage on the same feature branch:

1. **Global registry lock scope reduced.** Adapter discovery, live inspection, and invocation no longer execute while holding the global registry read/write lock. A separate mutation lock serializes registration/refresh/unregistration; per-adapter locks serialize that adapter's inspection and execution. Refresh builds a complete candidate and publishes one generation atomically. Unregistration waits for the adapter's in-flight operation without holding the global registry lock.
2. **Refresh and approval concurrency covered.** Tests now assert that snapshots remain readable during slow adapter refresh, failed refresh preserves the last good snapshot and generation, and refresh invalidates stale approval receipts.
3. **Unknown task outcomes are explicit.** A timed-out operation result includes `outcomeUnknown=true`, `outcome=unknown`, and `retrySafe=false`; the summary instructs callers not to retry until state reconciliation. A batch stops dispatching later items after an unknown side-effect outcome. Task and approval worker startup failures release their bounded worker permits.
4. **Provider catalogs are more resilient.** Model discovery now supports bounded cursor pagination for OpenAI-compatible, Anthropic and Gemini catalogs; repeated cursors or more than five pages fail closed instead of returning a silently incomplete list. A last-known-good in-memory catalog is keyed by provider, endpoint and a one-way API-key fingerprint; secrets themselves are not stored. The provider setup UI shows stale cached models when refresh fails and does not replace the selected model automatically.
5. **AI schema and execution boundaries are clearer.** JSON tool schema generation has been extracted from `AiToolRuntime` into `AiToolSchemas`, with tests ensuring strict argument schemas and permission-dependent action enumeration.

### New verification tests

- `NativeCapabilityBusTest`: slow refresh does not block snapshots; failed refresh retains previous state; refresh invalidates old approval.
- `CapabilityTaskEngineTest`: timeout marks unknown outcome and batch stops before later dispatch.
- `ProviderModelCatalogTest`: stale catalog fallback is scoped to the same endpoint/provider/credential identity.
- `AiToolSchemasTest`: generated schemas reject unexpected properties and only advertise allowed action classes.

### Remaining architectural work / hard blockers

- **Not all large classes have been split yet.** `AiToolRuntime` now delegates schema construction, but its execution/policy paths and `AiChatActivity` request lifecycle still need staged extraction into tool dispatch, control-plan execution, provider transport, and UI state owners. This should be done in small compile-verified moves, not a bulk rewrite.
- **Catalog persistence across process death remains future work.** The last-known-good catalog is in-memory only. Persisting model IDs in app-private preferences is safe, but should be added with schema/versioning and explicit invalidation.
- **Plugin/APK updater remains blocked on release trust material.** A production updater must verify a pinned signing identity and signed metadata. No release signing key/public-key pin has been provisioned in this branch; do not substitute the CI debug keystore or accept unsigned APKs.
- **Hardware lifecycle tests remain pending.** BLE reconnect races, MediaProjection revocation, repeated encoder teardown, and Android 16 OEM-specific behavior still require emulator/device tests.
- **CI is still not providing a usable result.** The latest runs return a completed failed job with no step summaries or logs. Until GitHub Actions runs actual steps, source changes remain unverified for compilation and APK generation.



6. **Control-center initialization moved off the UI thread.** Opening the native panel before the process-wide runtime was initialized could previously register adapters synchronously from the Activity. The panel now renders an initialization state and initializes/refreshes on a worker; manual refresh worker-start failure also restores the UI guard.
7. **AI tool schema catalog extracted.** `AiToolSchemas.kt` now owns provider-neutral JSON schema generation; `AiToolRuntime` focuses more narrowly on capability policy and execution. `AiToolSchemasTest` verifies strict extra-property rejection and permission-dependent control actions.



8. **Unknown outcome now halts dependency-plan execution too.** The dependency planner no longer continues unrelated branches after a timed-out side effect with an unknown outcome; remaining nodes are marked blocked. The result is explicitly surfaced to the AI tool caller as `outcomeUnknown: true`, alongside `retrySafe: false`. Plan definitions and nested task invocations are snapshotted before validation/execution to prevent caller-side mutation while a plan is running.
9. **Bounded worker startup and lock waits improved.** Task and approval worker thread-start failures release their permits; refresh/unregister waits for adapter execution locks are bounded, and a busy adapter causes refresh to retain the last good snapshot rather than waiting indefinitely.



10. **Provider transport extracted from the chat Activity.** `AiProviderHttpClient.kt` now owns request headers, redirect rejection, bounded response reads, provider error classification, and connection teardown. `AiChatActivity` retains presentation, approval dialogs, history, and lifecycle cancellation; the active connection remains visible to Activity teardown.


11. **Native panel no longer performs first-time adapter registration on the main thread.** The control center checks runtime initialization state, shows a loading/error state, and initializes adapters in the background even when launched directly into the native tab. Worker-start failures restore the guard and are visible to the user.
12. **Plan inputs are snapshotted before execution.** The plan engine now uses the task engine's defensive snapshot and copies dependency sets before validation, preventing later caller mutation from changing an in-flight dependency graph.



## Follow-up verification work — 2026-12-17 (continued)

1. **Provider HTTP lifecycle coverage added.** `AiProviderHttpClient` now checks Activity cancellation during bounded response reads, and connection registration is inside the protected cleanup scope so callback failures still disconnect the socket. Regression tests cover request headers/body, redirect rejection, the 1 MiB response ceiling, pre-cancelled requests, and connection cleanup.
2. **Model pagination transport coverage added.** Local loopback HTTP tests exercise two-page OpenAI-compatible discovery, cursor URL encoding, credential headers, and repeated-cursor fail-closed behavior.
3. **Independent local validation path added.** `android-runtime/ci/run-local-validation.sh` runs Python bridge tests, JVM unit tests, lint, and debug APK packaging, with JDK/SDK preflight checks. `android-runtime/BUILDING.md` documents prerequisites and invocation.
4. **Pinned Gradle bootstrap added.** `android-runtime/gradlew` downloads the official Gradle 8.11.1 binary distribution only over HTTPS and verifies its published SHA-256 before execution. This is a minimal FAAR bootstrap launcher, not the standard Gradle Wrapper JAR; GitHub Actions continues to use the same pinned Gradle version via setup-gradle.
5. **CI execution diagnosis remains external.** The latest PR-triggered Android and DSH packaging runs still completed within seconds with no job steps or runner assignment. This is not evidence of a Kotlin/Gradle failure. The new tests and launcher are committed but remain uncompiled until a runner or local Android SDK environment actually executes them.


6. **Lifecycle refresh startup recovery fixed.** If the Activity cannot start its background refresh thread, it now safely records the failure, clears the in-progress guard, and rerenders the panel instead of leaving stale loading state.
7. **Bootstrap scripts syntax-checked.** The shell launcher and local validation runner passed `sh -n` / `bash -n` checks in the available shell environment. This is script syntax validation only, not an Android build.
8. **Latest CI retry reconfirmed the runner blocker.** Android APK run `49962392943` and PR run `49962398808` both failed before any job step; the job record has no steps and no logs URL. A retry of the prior push run also returned to failure without steps. The current evidence points to Actions job provisioning/account configuration, not a source-level Gradle diagnostic.
