# Repository Working Guide

> This guide is the context-reset entry point for people and AI agents. It explains what the repository does, how its parts fit together, where to start for common tasks, and how to validate changes. It is written to be usable without prior chat history.

## 1. What this repository is

**Android AI Access** is an Android application and runtime that exposes selected Android-native capabilities to AI through explicit, permission-aware interfaces.

The central product is the Android app in `development/android/`. AI providers supply reasoning; Android AI Access supplies bounded device capabilities and enforces Android permissions, app-level authorization, confirmation rules, and local pairing controls. The product is not an unrestricted remote-control system and is not dependent on DSH or another specific agent platform.

The repository also contains independent developer tools, research notes, CI configuration, audits, and historical build provenance. Those supporting materials are not automatically part of the APK.

## 2. The system in one picture

```text
Android OS / device APIs
        |
        v
Native adapters (screen, accessibility, device state, BLE, voice, ...)
        |
        v
Capability bus + runtime policies
        |
        +------> In-app AI chat / model tool calls
        |
        +------> Authenticated local client bridge (loopback only)
        |
        v
User-visible permissions, consent, confirmation and audit boundaries

Model providers: OpenAI-compatible / Anthropic / Gemini
External clients: optional consumers; they do not own Android permissions
Offline analysis tools: inspect user-supplied APK/DEX/capture files; separate from app runtime
```

The native capability bus is the in-app authority for capability registration, availability, permission checks, invocation and observed results. The local paired-client bridge is a separate, limited interface with its own pairing token and authorization gates. A model connection does not grant device permissions; a permission grant does not mean a capability is running.

## 3. Repository map

| Path | What belongs here | Start here |
|---|---|---|
| `development/android/` | Complete Android Gradle application: Kotlin, resources, manifest, tests, wrapper and app-specific CI scripts | [Android README](../development/android/README.md), [STRUCTURE](../development/android/STRUCTURE.md) |
| `config/` | Repository-level CI/build environment and reference configuration copies | [Buildkite pipeline](../config/.buildkite/pipeline.yml) |
| `tools/` | Standalone developer, analysis and client tools; not bundled into the APK | [Tools index](../tools/README.md) |
| `experiments/` | Research, design exploration and proposals not necessarily implemented | [Experiments index](../experiments/README.md) |
| `fixes/` | Engineering audits, defects and repair records | [File catalog](FILE-CATALOG.md) |
| `index/` | Project map, implementation status, onboarding and file/relationship indexes | [Index home](README.md) |
| `insurance/` | Important archived binaries and integrity evidence | [Build #21 archive](../insurance/) |
| `release/` | Historical build provenance, manifests and artifact lookup records | [Release index](../release/INDEX.md) |
| `trash/` | Retained staging area; not an instruction to delete | [File catalog](FILE-CATALOG.md) |

**Classification rule:** an Android project is a complete development project, not merely a configuration folder. Its Gradle files and app-specific scripts stay with the project. Only independently runnable tools belong in repository-level `tools/`.

## 4. How the app works

### 4.1 Main execution path

1. Android platform APIs provide device functions, subject to Android version, hardware and OS permissions.
2. Android AI Access adapters wrap selected functions.
3. The capability bus registers capabilities and reports their availability, permission requirements and risk.
4. The AI runtime builds a bounded context and exposes a fixed tool schema to supported model APIs.
5. The user authorizes data sharing and higher-impact operations through the app's permission/consent controls.
6. Android AI Access validates the request, invokes the relevant adapter and returns the observed result.

Read [system map](ANDROID_AI_ACCESS_SYSTEM_MAP.md) for screen/domain ownership and integration boundaries, and [implementation status](IMPLEMENTATION_STATUS.md) for the current per-feature truth. Never infer implementation from a product plan or class name.

### 4.2 Important code landmarks

All production Kotlin code is under `development/android/app/src/main/java/dev/feiyu/faar/`.

| Concern | Likely starting files |
|---|---|
| App entry and lifecycle | `MainActivity.kt`, `FaarApplication.kt`, `FaarHomeActivity.kt` |
| AI chat and model tools | `AiChatActivity.kt`, `AiToolRuntime.kt`, `AiToolSchemas.kt`, `AiRuntimeContext.kt` |
| Provider configuration and transport | `AiProviderStore.kt`, `AiProviderPolicy.kt`, `AiProviderHttpClient.kt`, `ProviderModelCatalog.kt`, `GeminiApi.kt` |
| Native capability registration and execution | `NativeCapabilityBus.kt`, `NativeCapabilityRuntime.kt`, `CapabilityHub.kt`, `CapabilityTaskEngine.kt`, `CapabilityPlanEngine.kt` |
| Screen capture and frames | `ProjectionService.kt`, `FrameSnapshotBridge.kt` |
| Accessibility and gestures | `FaarAccessibilityService.kt`, `AndroidInteractionAdapter.kt`, `GestureRequestPolicy.kt` |
| Local paired-client server and credentials | `BridgeServer.kt`, `PairingStore.kt`, `PairedAutomationPolicy.kt` |
| BLE | `BleExplorerActivity.kt`, `BleSessionController.kt`, `BluetoothCapabilityAdapter.kt`, `BleProtocolAnalyzer.kt` |
| Voice | `VoiceOutputAdapter.kt`, `VoiceOutputEngine.kt` |
| Audit | `AuditLog.kt` |
| Collaboration workspace | `CollaborationActivity.kt`, `CollaborationSessionStore.kt`, `CollaborationEvidence.kt` |

These are navigation hints, not a substitute for reading call sites and tests. For exact per-file paths and cross-references use [FILE-CATALOG](FILE-CATALOG.md) and [FILE-RELATION-INDEX](FILE-RELATION-INDEX.md).

### 4.3 Local client protocol

The app's optional local bridge binds to loopback addresses only. The current documented endpoints are:
- TCP `127.0.0.1:18765`: authenticated H.264 stream.
- TCP `127.0.0.1:18767`: authenticated latest decoded JPEG frame.
- TCP `127.0.0.1:18766`: authenticated JSON-lines command bridge.

The per-install pairing token is a secret. Do not put it in source control, logs, issue reports or chat; do not expose these ports through a proxy or LAN binding. Capture requires MediaProjection consent. Accessibility gestures require the separate app and Android authorization gates. Read [PROTOCOL.md](../development/android/PROTOCOL.md) before changing either side of this contract.

## 5. Start work by task

| If the task is… | First read | Then inspect |
|---|---|---|
| Add or fix an Android feature | [Implementation status](IMPLEMENTATION_STATUS.md), [System map](ANDROID_AI_ACCESS_SYSTEM_MAP.md) | Relevant Kotlin implementation, call sites, JVM/instrumentation tests |
| Change a screen or UI flow | [System map](ANDROID_AI_ACCESS_SYSTEM_MAP.md) | Owning Activity/Composable, navigation entry, UI tests |
| Add a native capability | [System map](ANDROID_AI_ACCESS_SYSTEM_MAP.md), [Product vision](PRODUCT_VISION.md) | Adapter, bus registration, schema/runtime, permission policy, tests |
| Change AI provider behavior | [Android README](../development/android/README.md) | Provider store/policy/client, model catalog, request failure handling, tests |
| Change screen/video/client protocol | [Protocol](../development/android/PROTOCOL.md) | BridgeServer, ProjectionService, FrameSnapshotBridge and client implementation |
| Change BLE behavior | [Android README](../development/android/README.md) BLE section | BLE UI/controller/adapter, permission flow, tests; retain user-initiated boundaries |
| Change build or CI | [Building](../development/android/BUILDING.md) | `development/android/ci/`, `config/.buildkite/`, Gradle files |
| Change standalone analysis/client tools | [Tools index](../tools/README.md) | The tool's own README, dependencies and tests |
| Research a future capability | [Experiments index](../experiments/README.md) | Research documents; do not label a proposal as implemented |
| Trace a file or its history | [File catalog](FILE-CATALOG.md), [Relationship index](FILE-RELATION-INDEX.md) | File content, related implementation/test/docs and commit history |
| Trace an APK/build | [Release index](../release/INDEX.md) | Build provenance JSON, artifact metadata and archived integrity manifest |

## 6. Local development and validation

### Requirements

- JDK 17 or newer.
- Android SDK with `platforms;android-36` and `build-tools;36.0.0`.
- Python 3 for the standalone APK-analysis bridge tests.
- Linux, macOS or Termux-compatible shell environment.

### Main validation command

Run from the repository root:

```sh
./development/android/ci/run-local-validation.sh
```

The script runs the Python bridge unit tests, Android JVM unit tests, Android Lint and debug APK assembly. Expected APK:

```text
development/android/app/build/outputs/apk/debug/app-debug.apk
```

For focused Android Gradle checks, run from `development/android/`:

```sh
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

The repository also contains `development/android/ci/run-emulator-smoke.sh`; inspect its prerequisites before using it.

### CI behavior

The pipeline definition is `config/.buildkite/pipeline.yml`; its container is `config/.buildkite/Dockerfile.android`. It runs Python bridge tests, `:app:testDebugUnitTest`, `:app:lintDebug` and `:app:assembleDebug`, then uploads APK and metadata when available.

The presence of this YAML file does **not** prove the Buildkite web pipeline is configured to use that path. Confirm the configured YAML path in Buildkite before diagnosing a missing automatic build.

### What passing checks mean

- Python tests validate the standalone Python bridge, not Android app features.
- JVM tests validate local non-instrumented app logic.
- Lint checks Android static issues.
- APK assembly proves packaging in that environment.
- None of these alone proves physical-device behavior, OEM compatibility, Bluetooth peripheral behavior, MediaProjection, accessibility gestures, audio routing or end-to-end AI control. Instrumentation tests and real-device tests are separate evidence.

## 7. Security and product boundaries

- Never bypass Android permissions, app sandboxing, Bluetooth pairing/encryption or manufacturer restrictions.
- Never treat model connectivity as permission to access device data.
- Screen capture and data egress require explicit user authorization.
- Never expose pairing tokens or local bridge ports outside the intended trusted loopback client path.
- Paired tap/swipe is a persistent opt-in gate, not per-gesture confirmation; describe this accurately and preserve revocation behavior.
- Unknown or timed-out outcomes must not be blindly replayed where duplicate charges or repeated device actions are possible.
- Do not claim a capability is implemented because it is described in a design document. Use implementation status, source, tests and device evidence.
- Preserve working runtime paths. Prefer minimal, targeted changes over unrelated refactors.

## 8. Context-reset procedure for a new contributor or AI agent

Before editing, do this in order:

1. Read this guide and [AI work rules](AGENTS.md).
2. Read [project index](README.md), [system map](ANDROID_AI_ACCESS_SYSTEM_MAP.md) and [implementation status](IMPLEMENTATION_STATUS.md).
3. Check the current `main` tree and the exact file contents; do not rely on an old conversation, stale path or remembered tree SHA.
4. Search [FILE-CATALOG](FILE-CATALOG.md) by filename or task keyword, then [FILE-RELATION-INDEX](FILE-RELATION-INDEX.md) for related source, tests, docs, audit/build records and commit history.
5. Trace the actual call path and the owning screen/domain before changing code. Read the corresponding tests and protocol/config contracts.
6. State the smallest intended change and its validation command. Avoid touching unrelated modules.
7. After editing, run the narrowest relevant tests, then the main validation script when feasible. Report exactly what ran and what did not.
8. Update documentation and both file indexes whenever files are added, moved or renamed. Verify all links and current paths against the Git tree.

## 9. Non-negotiable repository rules

- Keep the Android Gradle project intact under `development/android/`.
- Do not rename package `dev.feiyu.faar`, application identifiers, Kotlin symbols or internal resource IDs merely to match the public repository name.
- Do not move app source sets or app tests into repository-level `tools/`.
- Do not delete files, directories, branches, releases or historical records without explicit maintainer approval.
- Do not change working runtime code for cosmetic organization.
- Keep current paths and history traceable; mark unknown provenance as unknown instead of guessing.

## 10. Source-of-truth order

When documents disagree, use this order:
1. Current `main` Git tree and actual source/configuration.
2. Tests and reproducible build/CI output.
3. `IMPLEMENTATION_STATUS.md` for the documented feature-status summary.
4. `ANDROID_AI_ACCESS_SYSTEM_MAP.md` and protocol/build docs for ownership and contracts.
5. Product vision, experiments and historical notes for intent/background only.

A document or index is a navigation aid, not proof that a feature works.
