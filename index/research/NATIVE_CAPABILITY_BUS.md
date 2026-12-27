# FAAR Native Capability Bus

## Product direction

FAAR is an Android-native capability runtime, not another screen-clicking wrapper and not an LLM product. Its core value is to expose Android's real capabilities through one stable, permission-aware runtime contract that can be used by different AI models and optional external clients.

The differentiator is **capability composition across Android subsystems**. A caller should not need a different integration protocol for documents, app-to-app handoff, notifications, device state, accessibility, screen capture, vendor APIs or optional privileged extensions.

## Architecture

```text
AI providers / optional local clients / third-party tools
                         |
                 Stable invocation API
                         |
                 Native Capability Bus
       discovery | live inspection | permission state
       approval binding | dispatch | result evidence
                         |
             Adapter contract / extension boundary
          /              |               \
 Android framework   Existing FAAR       Optional extensions
 and system services screen control      Shizuku / vendor /
 (SAF, Intent, etc.)  and accessibility   verified plugins
          \              |               /
                   Android device
```

### Adapter granularity

Adapters are grouped around **integration surfaces and lifecycle boundaries**, not one adapter per Android method or one feature per screen:

- **Framework adapter**: ordinary public Android APIs and system services.
- **Content adapter**: ContentResolver, SAF, URI grants and provider-backed data.
- **App handoff adapter**: Intent, deep links, chooser/share contracts and activity results.
- **Interaction adapter**: existing accessibility and screen-capture runtime.
- **Device context adapter**: sensor, battery, network and other device-state APIs.
- **Privileged/vendor adapter**: optional Shizuku or manufacturer-specific extensions.
- **External connector adapter**: third-party tools and agent runtimes connect through a documented, permission-scoped protocol. A disclaimer is required; FAAR does not certify publishers or maintain an official plugin catalogue. Executable in-process extensions remain disabled until a real isolation boundary exists.

An adapter may publish multiple related capabilities. The bus owns discovery, identity, dispatch policy and result shape; adapters own platform-specific API details. Adding an adapter must not require changing the bus or existing working screen-control code.

## Runtime invariants

1. **No implicit privilege escalation.** Root, ADB, Shizuku and vendor permissions are optional extension paths, never hidden prerequisites for the baseline runtime.
2. **Live availability, not static assumptions.** Adapter inspection re-checks availability and permission/session state immediately before invocation.
3. **Explicit ownership.** Duplicate adapter IDs and duplicate capability IDs are rejected; replacement must be explicit.
4. **Approval is invocation-bound.** A receipt is bound to the exact capability, operation, target, input, outbound data and registry generation. It is single-use and becomes stale after registry changes.
5. **Sensitive actions require approval.** Writes, control operations, high-risk reads and external data egress are gated.
6. **Failures are typed.** Missing capability, missing permission, stale approval, platform denial and adapter failure are distinguishable.
7. **Results do not overclaim.** An adapter reports what it observed; launching an app is not proof that the requested action inside that app succeeded.

## Built-in adapters currently registered

`NativeCapabilityRuntime` currently registers three concrete adapter bundles:

- `AndroidInteractionAdapter`
  - `android.accessibility.control`: wraps the existing tap/swipe gesture methods and reports the AccessibilityService's live enabled state.
  - `android.screen.capture.session.status`: reports whether the existing MediaProjection service is running. It does not start capture or expose screen pixels through the capability bus.
- `AndroidDeviceAdapter`
  - `faar.android.device`: provides a read-only device snapshot including battery, thermal state, memory/storage, network transport and display rotation.
- `BluetoothCapabilityAdapter`
  - `android.bluetooth.ble.explore`: exposes the current user-collected BLE exploration snapshot. Scanning, connection, GATT reads and notification subscriptions are initiated in the BLE explorer UI; the initial adapter does not write characteristics.

The adapters call existing Android services and APIs; the standalone app does not depend on an external bridge. In-app AI accessibility control is a CONTROL capability and requires a fresh invocation-bound approval through the bus. The optional external BridgeServer exposes a separate tap/swipe path that does not mint bus approval receipts; it is guarded by the runtime master switch, high-privilege mode, Android AccessibilityService state and the dedicated paired-automation consent switch. That external consent is persistent and session-wide, not per-gesture. The UI and protocol documentation must never describe paired-client gestures as individually confirmed. Device-state and BLE snapshot operations are read-only.

## Current implementation and gaps

- `CapabilityHub.kt` contains capability categories, descriptor models, a registry, action preview and execution-report models. Its `androidDefaults()` entries are descriptors only; they are not proof that corresponding adapters or UI flows are registered.
- `NativeCapabilityBus.kt` implements adapter discovery, duplicate ownership checks, live inspection, permission gating, invocation-bound single-use approval and typed dispatch results.
- `NativeCapabilityRuntime.kt` registers only the three built-in adapters listed above.
- The Android AI chat has a fixed tool-calling layer (`AiToolRuntime`) for device snapshot, BLE session snapshot, screen-session/accessibility status, bounded UI-tree read, allowlisted app launch/Settings navigation, and gated tap/swipe. It supports OpenAI-compatible Chat Completions, Anthropic Messages and native Gemini generateContent tool schemas where the endpoint implements them; unsupported endpoints fall back to ordinary chat. This executor is not a generic dynamic adapter loader and does not execute model-provided code.
- App launch and supported Settings navigation are implemented through `AndroidDeviceAdapter`, but arbitrary Intent dispatch is deliberately not exposed.
- BLE scanning, connection, GATT enumeration, characteristic reads and notification subscriptions remain user-initiated in `BleExplorerActivity`. AI only receives the already-collected bounded session snapshot; AI-orchestrated BLE actions are not implemented.
- The AI chat already supports bounded SAF multi-select and Android Share Intent receive for text, PDF and images, with local preview and one-message provider-specific egress approval. Those intake flows are not yet generalized as reusable ContentResolver/document or outbound share adapters on the native capability bus. Notification access and a full sensor adapter remain unimplemented. Optional privileged/vendor adapters and isolated executable-extension hosting remain future work. No official publisher certification, official signer hierarchy or curated plugin catalogue is planned.
- The Android app is independently usable without an external agent client. Its local bridge is an optional integration surface; disabling or omitting it does not disable the in-app AI provider connection or native Android capability runtime. The H.264 capture path is treated as primary; JPEG frame snapshots, command bridge and TTS are reported as independent optional services so failure in an auxiliary service does not tear down video capture.

The bus is an architectural foundation, not evidence that every Android subsystem is available. The fixed AI tool layer is a consumer of existing capabilities, not proof of a complete general-purpose action planner. A cloud build and emulator smoke test do not establish hardware verification.

## Competitive positioning

Projects such as Droidline demonstrate a strong unified automation protocol and no-ADB device connectivity. RPAuto demonstrates a shared controller for screen hosting, REST/MCP and video. Argus demonstrates the value of compiling intent into deterministic execution. FAAR should not copy those primitives independently.

FAAR's target is the layer between them: a common runtime for heterogeneous Android capabilities, with adapter-level composition, truthful permission/lifecycle reporting, approval bound to the exact invocation, and verifiable result evidence.

## Implementation sequence

1. Stabilize the bus contract and test registry, discovery, permission, approval and failure invariants.
2. Wrap existing screen/accessibility functionality as an adapter without changing its working internals.
3. Add framework/content/app-handoff adapters as grouped integration surfaces rather than isolated one-off features.
4. Add optional privileged/vendor adapters behind explicit trust and availability declarations.
5. Publish the adapter contract and compatibility rules for external developers.

Preserve working FAAR runtime paths. Legacy SkyPilot/game-specific assets are outside the FAAR product scope; their removal does not grant permission for unrelated cleanup. Any further deletion of project files, features, releases or tags requires explicit user approval.


## Bounded task orchestration

`CapabilityTaskEngine` sits above `NativeCapabilityBus`; it does not alter the bus contract. It executes an explicit ordered list of typed invocations with unique step IDs, a configurable bounded step count, a maximum five-minute deadline, cooperative cancellation, invocation-specific approval callbacks and optional postcondition verification. It stops on the first denied approval, failed invocation or unverified required outcome. It never retries an operation automatically. The process-wide runtime exposes it through `NativeCapabilityRuntime.taskEngine()`.

This is an execution primitive, not yet a durable DAG scheduler, dry-run engine, rollback system or model-facing task planner. Callers must supply a verifier that independently checks the real postcondition; a successful dispatch alone is not verification.

## AI data egress boundary

A local read does not itself authorize transmission to a remote model. Device-state and BLE-session tool results are held until the user confirms the exact data categories/samples being shared with the configured AI provider. Denials return an empty result and are recorded in the local audit log. Screen-tree reads already use their own per-read confirmation and redact editable/password values.


## Model context and data egress

`AiRuntimeContext` sends only the product purpose, data policy and registered capability catalogue with permission/availability metadata. It does not embed device diagnostics, BLE samples, screen content or personal content. Device-state and BLE tools each show a separate confirmation before their results are returned to the model provider; screen-tree reads have their own per-read confirmation and redact editable/password fields. This boundary is covered by Android instrumentation tests so a future context expansion cannot silently reintroduce device/BLE payloads.
