## 0.0.11 unified redesign — implementation in progress (2026-12-25)

- Implemented on `design/0.0.11-unified-experience` and squash-merged through PR #17 into the active test branch `test/0.0.11-test-build-001` (merge commit `3cf24b4a02b784196bd0cdd82f3cc5d6e72a7d88`).
- Primary navigation is unified to 大厅、原生、接入、聊天、设置, using compact glyph/label/underline selection. 大厅 restores the inline AI chat composer with one-shot draft handoff into `AiChatActivity`; when no model is ready the draft is retained without network egress. Existing child workspaces remain under one owner; live screen session, BLE Explorer and Accessibility are reachable from 原生; permission center, MCP and audit log are reachable from 设置.
- The feature-route matrix records source owner, state source, authorization boundary and existing test coverage. No Manifest permission, runtime service, persistence key, bridge protocol or capability implementation was removed or changed.
- Regression tests were added for the five destinations, existing chat Activity launch, native workspace routes, settings management routes and AI capability catalogue reachability.
- Buildkite automatically triggered the final integrated ARM64 validation as build #1358 after the squash merge. Its current status is pending; no additional build was manually triggered. JUnit/Lint results, APK and Artifacts are not yet verified. This is not yet a verified release candidate. Old 0.2.6 APK screen inspection is also still pending; only its source structure has been reviewed.

- **2026-12-25｜修复 #1287 暴露的自定义渐变背景识别缺口** — #1287 的 122 项 JVM 测试中 121 项通过，唯一失败是 glass-retro 浅色模式文字对比度。根因不是卡片颜色本身，而是对比度扫描器只识别系统 Drawable 类型；自定义渐变 Drawable 未提供其实际绘制色，因此扫描器错误回退到外层背景。为自绘 Drawable 增加一个最小颜色提供接口，返回底色与所有渐变 stops；统一扫描器优先读取该接口，保留原有渐变绘制、圆角、描边及 4.5:1 WCAG 阈值。新增回归测试验证自定义渐变的底色/stops 全部进入对比度判断。同步专项诊断、构建指南、实现状态与工作日志；未改 UI 布局或弱化断言。

## 0.0.11 Robolectric gradient pixel-test correction (2026-12-25)

- The latest diagnostics contain two failures. One is an implementation-class assertion that accepts only GradientDrawable/LayerDrawable, although the production factory intentionally returns a custom subclass of Android Drawable for gradient surfaces. The test now checks the actual user-facing text-contrast behavior instead of constraining the implementation class.
- The rounded-gradient test reads Bitmap pixels after custom Canvas drawing. It now runs in Robolectric NATIVE graphics mode so the assertion exercises actual rasterization rather than the legacy graphics shadow path.
- The corner-alpha = 0 and center-alpha = 255 assertions are unchanged. Production rendering code is untouched. Static edits only; ARM64 CI has not yet validated the native graphics runtime or pixel output.

## 0.0.11 #1284 gradient raster follow-up (2026-12-25)

- #1284 repeated the same single failure among 122 JVM tests: glass light-mode center alpha remained 0. The LayerDrawable solid-under-gradient approach did not render its base as expected on this Robolectric path.
- Gradient surfaces now use a GradientDrawable subclass that first draws a solid opaque rounded base and border, then paints the decorative LinearGradient within an inset rounded clip. The center fill no longer depends on gradient shader output.
- Existing corner-opacity and center-opacity assertions are unchanged. Awaiting one ARM64 CI run; no pass is claimed.

## 0.0.11 #1283 gradient center-opacity follow-up (2026-12-25)

- #1283 compiled successfully and ran 122 JVM tests; 121 passed and one failed because the glass light-mode gradient center rendered alpha 0. The rounded-corner alpha assertion passed.
- Gradient surfaces now use an opaque rounded solid base under the gradient/stroke layer. Both layers use the same corner radius, preserving transparent outer corners and a guaranteed opaque center.
- Test assertions are unchanged. Awaiting one new ARM64 CI run; no pass is claimed.

## 0.0.11 #1282 Kotlin compile repair (2026-12-25)

- #1282 Python bridge tests passed; Kotlin compilation stopped at `FaarAppearance.kt:323` because a block-bodied function ended with an expression but no explicit return.
- Added `return surfaceDrawable`. Also improved CI diagnostics so absent JUnit/Lint reports are marked unavailable/not-run when upstream compilation prevents those stages, not reported as zero findings.
- No test assertions or runtime behavior were changed. Awaiting one ARM64 CI validation.

## 0.0.11 gradient drawable rendering repair (2026-12-25)

- Buildkite #1276 consolidated diagnostics found 1 failure among 122 JVM tests: the gradient card's center pixel was fully transparent after the custom off-screen DST_IN mask.
- Removed the custom rounded-mask Drawable wrapper and returned the native GradientDrawable, which already applies cornerRadius to gradient fill and stroke. The corner-alpha and center-alpha assertions remain intact.
- Repair is committed but not yet validated by Gradle, lint, APK packaging or Buildkite. No pass is claimed.

## Android CI build coverage (2026-12-25)

- Buildkite and local validation now include `:app:assembleDebugAndroidTest` in addition to JVM tests, lint and application Debug APK assembly.
- This catches instrumentation-test source compilation errors; the current ARM64 CI job does not launch an emulator or execute instrumentation tests.
- Static change prepared; CI validation pending.

## Buildkite CI artifact-collection reliability (2026-12-25)

- Required Docker output-copy failures now propagate to the Buildkite step result.
- Gradle HTML test reports and JUnit XML uploads use bounded retries; missing test evidence or failed uploads fail the step instead of being ignored.
- This is a CI diagnostics/evidence fix only. No app source, UI, functional behavior or test assertions changed.
- Static review only; the next single ARM64 CI run is required to validate the updated exit handler and artifact behavior.

## Android CI dependency and memory hardening (2026-12-25)

- Maven Central's hosted endpoint returned HTTP 429 for Robolectric's ARM64 native-runtime compatibility artifact in Buildkite #1274, blocking JVM test runtime resolution and the related lint model.
- Added Google's Maven Central mirror ahead of the canonical endpoint, retaining Maven Central as fallback.
- Increased Gradle Metaspace from 384 MiB to 512 MiB; kept the 1 GiB heap, one worker and in-process Kotlin compilation for the 4 GB ARM64 runner.
- #1274 did compile the instrumentation-test APK and assemble the application Debug APK. JVM test execution and lint model resolution were blocked by dependency download throttling; no new CI run has yet verified the mirror.

# FAAR implementation status

## Buildkite 自动验证策略（2026-12-25）

- `test/0.0.11-test-build-001` 每次 push 自动运行完整 ARM64 Android CI：Python bridge tests、JVM unit tests、Lint 和 Debug APK assembly。
- 不再要求手动打开 Buildkite New Build 页面或设置 `RUN_ANDROID_CI=1`。其他分支不触发此自动 Android step；每轮只推送一次，等待结果后再继续。


Last reviewed: 2026-12-23 (MediaProjection default-display flow and centralized AI provider catalog)  
Branch: main

This file separates working code from partial integrations and product proposals. A capability is only **implemented** when there is a concrete runtime path, permission handling, failure behavior and a relevant test. A descriptor, roadmap item or UI label alone is not implementation evidence.

## Buildkite #1266 pipeline failure and repair (2026-12-25, test/0.0.11-test-build-001)

- #1266 started the ARM64 container and completed main Kotlin compilation, then exited with status 2 during the unit-test compilation phase.
- The rendered nested shell command showed local status variables replaced with empty strings (`[ "" -ne 0 ]`), which explains the shell status 2. This is a pipeline interpolation defect, not evidence that Android tests failed.
- Validation logic has been moved to `config/.buildkite/run-android-validation.sh` and copied into the CI image. The repaired pipeline has not yet been run; Android tests, lint and APK packaging remain unverified after this change.

## Buildkite #1251 validation and follow-up (2026-12-24, test/0.0.11-test-build-001)

- The native ARM64 Robolectric runtime now initializes correctly: all 122 JVM tests ran. 3 assertions failed; the other 119 completed without failure.
- `lintDebug` and `assembleDebug` both completed, and the Buildkite run exposed 58 artifacts. This is a failed test run, not a fully passing validation.
- Follow-up fixes target the CONTROL approval test's 20 ms timing assumption, the redundant rounded-gradient base layer, and the collaboration UI test's missing legal-agreement setup.
- The source/test corrections are prepared for the next single ARM64 run. No follow-up CI, emulator, or physical-device validation has yet been executed.


## 0.0.11 gradient surface clipping follow-up (2026-12-25)

- Glass, nature and clay card art now uses an outer rounded-path clip around the complete native gradient and stroke, keeping rendered pixels within the intended card silhouette.
- The rounded-corner Robolectric assertion now includes theme ID, light/dark mode and observed corner alpha in its failure message, so the next CI log can identify the exact failing case without manually extracting XML.
- Source/test change is committed as `c17f91e4fec06a12bdfe32ae468df5a792576e47` but not yet validated by Gradle, lint, APK packaging, Buildkite, emulator or physical-device testing. Buildkite #1253 remains the last executed Android validation and failed only this assertion.

## UI consolidation update (2026-12-24, test/0.0.11-test-build-001)

- The single app launcher is `FaarHomeActivity`, which owns the current home/workspace UI.
- The duplicate legacy `FaarControlCenterActivity` has been removed from the 0.0.11 application source and Manifest. The live screen-session `MainActivity` remains because it owns MediaProjection/session controls; it is not a second home/control-center launcher.
- Settings opened from the live-session activity now return to `FaarHomeActivity`.
- A Robolectric assertion now checks that the package's launcher resolves to `FaarHomeActivity`.
- This is a source-level consolidation only. Buildkite, emulator rendering/navigation, and physical-device UI have not yet been revalidated.

## Permission-center usability update (2026-12-24, test/0.0.11-test-build-001)

- The unified permission center now reports Bluetooth scan/connect runtime permission state (Android 12+: SCAN + CONNECT; Android 6–11: fine location) and Android 13+ notification permission state.
- Added direct in-context runtime permission requests for Bluetooth and notifications, with explicit granted/denied feedback and page refresh. BLE Explorer retains its own feature-entry permission check; this does not bypass Android permission prompts.
- Accessibility, MediaProjection, battery optimization and app-details remain separate Android-managed authorization/settings flows. FAAR internal paired-agent automation and voice grants remain independent gates.
- Added a Robolectric UI assertion for the permission-center entries. This is source/test coverage only; Gradle, CI, emulator and device execution are not yet verified.

## Verification update (2026-12-23)

- API 34+ screen-capture requests now use MediaProjectionConfig.createConfigForDefaultDisplay(); older Android versions retain the legacy intent. Both in-app entry points share the same master-switch and authorization path.
- The 2026-12-23 review of APK-Test-Warning Run #27 found a false positive: the first system Start button led to Android's second single-app selector; dumpsys media_projection was null and ActivityManager had no ProjectionService. The old test's broad grep matched the word "projection" in "Media Projection: null". See [the full fault timeline and repair record](../fixes/MEDIA_PROJECTION_AND_PROVIDER_CATALOG_2026-12-23.md).
- AI provider IDs, labels, endpoints and protocol notes now come from AiProviderCatalog. Home, control-center and chat status use that shared registry; the Baidu Qianfan provider is no longer omitted from readiness status.
- Added AiProviderCatalogTest and tightened the public emulator script to require a non-null session owned by dev.feiyu.faar plus a running ProjectionService. The test script change is in the separate APK-Test-Warning repository.
- Buildkite compilation/unit tests/Lint/APK output and the corrected API 35 emulator session test are pending; Redmi K80 / Android 16 physical-device validation is also pending. No pass is claimed until those runs produce evidence.

## Implemented in the Android app

**AI data-egress invariant:** the model context contains only the capability catalogue and permission/availability metadata. Device-state, BLE samples and screen-tree content are not included in the prompt context; the corresponding tool must obtain explicit per-invocation confirmation before releasing those data to the selected provider.

| Area | Current verified scope | Boundary |
|---|---|---|
| First launch | Versioned legal agreement and explicit acceptance gate | Engineering/debug audience |
| AI providers | Central provider registry for setup labels, protocol metadata and readiness status; stored profiles and Android Keystore-backed API key storage | Endpoint compatibility varies; provider model discovery is not proof of vision/tool support |
| AI chat | OpenAI-compatible Chat Completions, Anthropic Messages and native Gemini generateContent; 180s overall request deadline; one-time file-content egress approval | Tool calling only when provider supports the matching protocol |
| AI tool runtime | Fixed tools for device snapshot, BLE snapshot, screen-session/accessibility status, bounded UI-tree read, allowlisted app launch/Settings, gated tap/swipe; provider tool batches run sequentially and model-authored 1–6-step Android DAGs run through the dependency-aware planner | Device/BLE payloads require one-time outbound-data consent; no arbitrary code, shell or unrestricted Intent; model-authored DAG is limited to the fixed 1–6-step Android action schema |
| Device state | Battery, thermal, memory, app storage, network transport/validation and display rotation | No full sensor catalogue |
| Accessibility | User-enabled service; bounded visible UI-tree snapshot; editable/password values redacted | Not a pixel screenshot; per-read confirmation required |
| Gestures | Tap/swipe through AccessibilityService with FAAR gates | Local AI requires per-operation confirmation and user-supplied exact coordinates; paired external clients use a persistent session-wide consent switch, not per-gesture prompts |
| Screen video | User-authorized MediaProjection + H.264 loopback stream; decoded latest JPEG frame endpoint; API 34+ explicitly requests the default display | the optional local bridge can consume the video/frame endpoint; AI chat itself does not receive continuous video |
| BLE explorer | User-driven scan, connect, GATT catalogue, READ characteristic and standard notification/indication observation; bounded to 100 discovered devices, 128 characteristics and 128 bytes per observation; 15s connect and 12s discovery/read/subscribe deadlines; one GATT operation in flight | Timeouts are audited locally and reset the connection; AI can open the native BLE explorer only after per-action confirmation; scan/connect/read/subscribe remain user-initiated in the Android-native UI; AI analyzes collected samples only after explicit data-sharing consent; no characteristic writes |
| Voice | Android TextToSpeech through authenticated local bridge | Depends on installed Chinese TTS voice; no voice cloning or third-party TTS integration |
| Local bridge | Loopback-only H.264, JPEG and JSON-lines command endpoints with per-install pairing token encrypted by Android Keystore; legacy plaintext tokens migrate in place | Not a LAN service; external-client gestures use explicit session-wide consent |
| Audit | Bounded local records for model requests and paired bridge actions | Not yet full coverage for collaboration and all internal paths |

## Optional external bridge integration (not required by the standalone app)

- Authenticated command bridge client.
- H.264 frame parsing and latest JPEG snapshot retrieval.
- Model-callable faar_status, faar_look, faar_tap and faar_swipe.
- Reconnect loop and disposal cleanup.
- Bluetooth specialist tools: `faar_bt_toolchain_status`, `faar_bt_analyze_capture`, `faar_bt_gatt_inventory`, `faar_bt_compare_gatt`, `faar_bt_payload_diff`, `faar_bt_observation_plan`, and `faar_bt_native_snapshot`. The capture analyzer runs rardex first, optional tshark second, redacts Bluetooth MAC addresses and only reads files from a dedicated capture directory.
- Node transport/plugin tests and package workflow; command connection setup has a 5-second bound and at most 32 in-flight commands. The JPEG snapshot client has a 2.5-second default wall-clock deadline and a 4 MiB frame cap; oversized declarations are rejected before payload buffering.

The optional external bridge client is separate from the Android APK and is not required to install, configure or use FAAR. rardex is a separate Python CLI dependency and is detected, not silently installed; until the user installs it and supplies an Android HCI btsnoop capture, the external client toolchain reports that specialist analysis is unavailable rather than inventing results.

## Follow-up implementation — 2026-12-18

- The primary control center now separates AI provider connection from AI chat. Provider configuration remains in the AI connection page; chat history and chat entry remain in the dedicated chat page. Device permissions and paired-agent authorization remain in settings/native capability areas. Existing collaboration implementation was retained and is exposed through a separate home-dashboard workspace card, not as provider configuration or ordinary chat history.
- Duplicate native-page shortcuts were removed after their status rows became the authoritative entry points. Screen-capture, accessibility, BLE and battery-setting destinations remain available; only duplicate shortcuts were removed. Native TTS now has a local-only test action and a separate engine-readiness status.
- Home/live-session status distinguishes configured AI providers from confirmed network connectivity, Android AccessibilityService enablement from paired-agent touch authorization, and active screen capture from an available status capability.
- Paired-Agent tap/swipe authorization is explicitly documented as a persistent session-wide grant. It does not display a confirmation dialog for every gesture, and FAAR cannot infer the semantic risk of a screen coordinate. The control center now distinguishes Android AccessibilityService enablement from the complete FAAR paired-agent touch authorization state.
- The per-install pairing token now uses Android Keystore AES-GCM at rest. Existing plaintext tokens are migrated in place on first access, and imported tokens are encrypted before persistence. Android instrumentation tests cover migration, import and plaintext absence.
- AI provider chat transport now rejects remote HTTP endpoints and URLs containing embedded credentials, query strings or fragments before opening a connection. HTTPS and local loopback HTTP remain supported; unit tests cover the policy.
- Device capability refresh in the main activity and legacy native workspace runs off the UI thread. The control center's AI provider page no longer mixes chat history, collaboration, device permissions or screen capture controls.
- Documentation was corrected to match the actual Buildkite pipeline and current navigation/authorization behavior.

## Historical validation gate (2026-12-18)

- .buildkite/pipeline.yml defines Python bridge tests, :app:testDebugUnitTest, :app:lintDebug and :app:assembleDebug.
- No Android emulator smoke phase is defined in the current Buildkite pipeline.
- The repository branch contains no GitHub Actions workflow file for the Android APK. A CircleCI status previously reported that no project configuration was found; this is not a source-code test result.
- A green Buildkite result for the latest branch head has not been independently confirmed. The current source must therefore remain marked unverified for compilation, lint and APK packaging until that run is available.
## Implemented orchestration foundation (2026-12-16)

- `CapabilityTaskEngine` adds a deterministic execution loop above the native bus: bounded plans (default 20 steps), unique step IDs, an immutable snapshot of caller-owned plan collections before approval, a task deadline (maximum 5 minutes), a per-step deadline (default 15 seconds, configurable up to 2 minutes), cooperative cancellation, exact per-invocation approval requests, stop-on-failure behavior and optional caller-supplied postcondition verification.
- Step execution runs on a bounded two-worker pool. A timed-out step is returned as `STEP_TIMEOUT`, surfaced as `TIMED_OUT` in AI control results, and included in the existing local audit trail. The worker is interrupted; adapters that ignore interruption may still finish, so the engine stops dependent steps in that task and bounds further worker creation. The user-approval wait itself runs under the same step deadline and is interrupted/dismissed when the deadline expires; a delayed confirmation cannot authorize an operation after timeout.
- `executeBatch` runs up to 20 independent tasks and records each task result. A timeout/failure in one independent task does not prevent the next task from being considered. Dependent operations must remain in the same task, where failure stops subsequent steps.
- The process-wide `NativeCapabilityRuntime.taskEngine()` and `planEngine()` expose the orchestration layer without changing adapter implementations.
- JVM tests cover ordered execution, unverified outcomes, cancellation, duplicate IDs, oversized plans, per-step execution timeout, approval-wait timeout and continuation to the next independent task after timeout.
- The AI control path now compiles the provider's ordered tool-call batch into a linear dependency graph and executes it through `CapabilityPlanEngine`. This preserves the existing whole-plan preview, exact per-step approval and stop-on-failure semantics; it does not invent parallel execution because the current provider tool protocol does not carry explicit dependency IDs. A future model-authored DAG format remains separate work.

## Implemented extension trust primitive (2026-12-16)

- `ExtensionTrustPolicy` validates extension IDs and semantic versions, checks FAAR API compatibility, bounds artifact size and permission declarations, verifies SHA-256 artifact integrity, and verifies an RSA/SHA-256 detached signature against an explicitly supplied trusted-signer key set.
- Canonical signed payloads bind the extension identity, version range, artifact digest, signer ID and sorted requested capabilities. Tampering or unknown capability requests are rejected.
- JVM tests cover valid signatures, artifact tampering, untrusted signers, unsupported permissions, API incompatibility and signature binding.
- This does **not** yet provide a live official catalogue, pinned production signing keys, package download/install, sandboxed execution, runtime revocation or a user-facing extension manager. No downloaded code is loaded or executed by this change.

## Partially implemented / next work

### 1. BLE native workflow
Bluetooth remains an Android-native capability. The Android-native BLE explorer owns radio operations; the in-app AI may open that panel after a per-action confirmation, but it cannot silently scan, connect, discover, read or subscribe. The user performs those actions in the native UI, then AI can interpret the privacy-filtered snapshot after a separate data-egress confirmation. Optional host-side capture-analysis utilities are outside the standalone Android app and are not required for native BLE exploration or model-provider access. This is the current design boundary; do not add a second GATT owner. Nordic BLE Library remains declared but is not wired into the active GATT lifecycle. Arbitrary GATT writes, spoofing, MITM and bypassing pairing/encryption remain out of scope. Physical accessories and real capture samples still need validation when available.

### 2. Android content intake
Share Intent receive and SAF picker support bounded text, PDF and image intake. Text is strict UTF-8 (256 KiB/12,000 characters); PDF extraction uses PdfBox-Android (8 MiB/30 pages/12,000 characters) and image OCR uses the bundled Chinese ML Kit model (8 MiB/20 MP/2,048-pixel edge/15-second deadline). Content is processed locally, previewed, and requires a separate one-message provider-specific approval before remote egress. Staged content expires after 10 minutes and is cleared after successful send. Multi-file staging now supports up to 5 files, 16 MiB aggregate input and 20,000 aggregate extracted characters; aggregate bounds are checked incrementally. ACTION_SEND_MULTIPLE, ClipData and SAF multi-select are supported. The confirmation dialog lists every filename, MIME type and byte size plus the destination provider; one approval authorizes only that message. Images are also compressed locally into bounded JPEG payloads for OpenAI-compatible, Anthropic and Gemini vision formats; the same one-message consent gates both OCR text and image bytes. Dedicated Android instrumentation tests cover the batch policy boundaries.

### 3. Capability execution and outcome verification
The bounded task engine and dependency-aware `CapabilityPlanEngine` are wired into AI tool execution. The model can submit an explicit, bounded 1–6-step Android DAG with IDs and dependency edges; FAAR validates the entire graph, previews it, obtains per-operation approval, executes topological waves and blocks only dependent branches after a failure. Existing provider tool batches retain sequential dependency behavior. Durable task persistence beyond collaboration checkpoints, generic dry-run simulation, compensating rollback and universal postcondition verification remain unimplemented. Do not claim that a dispatched gesture means the task succeeded.

### 4. Collaboration and audit
The collaboration room now bounds each phase to 120 seconds. If first-round providers do not return by the deadline, their entries are marked `TIMED_OUT`, recorded locally and skipped before cross-review; the same applies to second-round reviews. Active HTTP connections are disconnected at the phase deadline, and the executor can run all six permitted participants concurrently so queued peers are not starved. OpenAI-compatible Chat Completions and Anthropic Messages are now supported by the collaboration room, including provider-specific authentication, request body and response parsing. Native Gemini generateContent is supported with provider-specific authentication, system instruction, candidate parsing and bounded response handling. Collaboration now has encrypted interruption/resume checkpoints that exclude API keys. Full audit coverage remains incomplete. A versioned `CollaborationEvidence` schema standardizes summary, claims/evidence/confidence, risks, unknowns and recommendation across first-round and review prompts. Responses are normalized before atomic publication to prevent a race where the review phase could consume an unnormalized result; malformed or plain-text provider responses safely fall back to bounded raw text. Android instrumentation tests cover valid/fenced/malformed/unknown-version and bounded-output cases.

### 5. Extension ecosystem
Product direction (updated 2026-12-17): FAAR will not operate an official-plugin certification program, official signer hierarchy or curated catalogue. Users may choose third-party extensions at their own discretion and must see a clear responsibility/security disclaimer before installation or activation. The existing manifest/hash/signature code is only a reusable integrity primitive; it is not a product requirement to recognize an 'official' plugin. This does not authorize arbitrary in-process code execution: any future executable extension still needs a constrained host API, explicit Android/FAAR permission grants, revocation and process isolation. Until that execution boundary exists, third-party adapter registration remains fail-closed and no downloaded code is loaded.

## Validation currently available

- JVM unit tests for capability registration, permission changes, invocation-bound approvals, concurrency serialization and registry immutability.
- Android instrumentation tests for AI tool permission policy, explicit device/BLE data-egress denial, BLE snapshot limits and AI chat UI rendering.
- Current Buildkite pipeline (.buildkite/pipeline.yml): Python bridge tests, Android JVM unit tests, lint and debug APK assembly. It does not run an Android emulator smoke test. The latest branch changes do not yet have a confirmed green Buildkite result or verified APK artifact.
- Optional bridge-client tests are separate from the standalone Android app build.

Per the delivery instruction, no physical-device test is required or planned. CI emulator/unit checks do not validate physical BLE accessories, MIUI/HyperOS background behavior, MediaProjection on the target handset, audio routing, or optional external-client inter-process connectivity; these remain explicitly unverified rather than blocking delivery.

## Delivery order

1. Keep the current runtime stable; repair concrete lifecycle, memory, permission and transport defects first.
2. Obtain a confirmed green Buildkite run for the latest branch commit, then verify its APK, BUILD-INFO.txt and SHA256SUMS before delivery.
3. Validate the standalone Android APK and its in-app provider connection.
4. Keep BLE native-only: specialist rardex capture analysis first, then AI interpretation; user manually operates scan/connect/read/notify.
5. Continue only the remaining audit-coverage and task-state observability gaps. Do not add automatic replay/rollback of device actions.
6. Defer third-party executable plugin loading; the product requires the responsibility disclaimer, not an official catalogue or signer hierarchy.

No project files or features are removed as part of this work without separate explicit approval.


## New dependency-aware planning foundation (2026-12-17)

- Added `CapabilityPlanEngine` above the existing `CapabilityTaskEngine`. A plan contains up to 20 already-compiled native tasks and explicit task dependencies.
- The engine validates unique IDs, missing/self dependencies and dependency cycles before dispatching any operation.
- Eligible tasks execute in topological waves. A failed prerequisite blocks only its dependent tasks; unrelated branches continue. Every actual invocation still passes through the existing capability bus, live permission checks, exact-invocation approval and task deadlines.
- Added JVM tests for dependency ordering, independent-branch continuation, cycle rejection and unknown-dependency rejection.
- Exposed the engine through `NativeCapabilityRuntime.planEngine()`.
- Boundary: the native planner is now wired to the `android_execute_dag` model tool (1–6 fixed Android actions) with complete graph preflight, whole-plan preview, per-step approval and topological execution. Dynamic capability discovery, durable task-state recovery, pause/resume for in-flight device actions and compensating rollback remain pending; in-flight control actions are deliberately not auto-replayed after process death.


## Reuse of maintained Android libraries (2026-12-17)

The Android app module now declares these upstream dependencies so Gradle can resolve and package them:

- Nordic Android BLE Library `no.nordicsemi.android:ble:2.11.0` (BSD-3-Clause): use its serialized GATT operation queue, connection lifecycle and coroutine/Flow APIs when extracting the current BLE screen into a session controller. The existing native BLE code remains in place until that adapter is implemented and verified.
- ML Kit Chinese Text Recognition `com.google.mlkit:text-recognition-chinese:16.0.1`: bundled on-device OCR model, avoiding a runtime dependency on Google Play Services model downloads. Local OCR is integrated with bounded decode size and deadline; provider-native vision payloads are separately size-bounded.
- PdfBox-Android `com.tom-roush:pdfbox-android:2.0.27.0` (Apache-2.0): local PDF text extraction. Initialization and bounded parsing are integrated; latest Android CI validates compilation and regression tests.

Reuse decisions:
- Google ADK for Kotlin is a viable framework, but it would introduce a second agent runtime and Google/Gemini-oriented integration into an existing provider-agnostic FAAR runtime. Do not replace the current runtime wholesale; selectively borrow patterns or add an adapter only if a concrete gap remains.
- DroidAgent/Aether are complete applications, not drop-in libraries. Their MIT-licensed architecture and UX can be studied, but copying entire app layers would create duplicate chat, permissions and tool execution systems.
- No general Android plugin framework is being added as a security shortcut. APK pluginization frameworks commonly rely on framework hooks and broad compatibility assumptions; they do not provide the isolated, permissioned execution boundary FAAR requires. Keep the extension sandbox as a separately designed security workstream.
- Dependency declarations alone do not mean a feature is integrated. ML Kit OCR and PdfBox parsing are wired; Nordic BLE Library remains unused by the active native GATT implementation and is not required for the current single-owner design.


## Local PDF and image OCR intake (2026-12-17)

- The chat attachment pipeline now routes supported documents through `FileIntakeReader.readDocument`.
- PDF text extraction is local via PdfBox-Android, capped at 8 MiB and 30 pages; encrypted, empty/scanned-only, and overlong documents are rejected with a user-visible explanation.
- JPEG/PNG/WebP/BMP images are locally decoded and passed to the bundled Chinese ML Kit recognizer. Input is capped at 8 MiB and 20 megapixels, downscaled to a maximum 2048-pixel edge, and OCR waits at most 15 seconds. Bitmap and recognizer resources are released in `finally` blocks.
- Extracted content remains local until the existing per-message provider-specific egress consent is accepted. Audit events continue to record only MIME type and byte count, not extracted content.
- Multi-file batching is now supported with a maximum of 5 files, 16 MiB aggregate input and 20,000 aggregate extracted characters. Images additionally produce bounded JPEG vision payloads for OpenAI-compatible, Anthropic and Gemini endpoints after local OCR; payload builders and aggregate image limits have unit coverage. OCR and PDF dependencies are integrated; the current Android CI run is the validation gate for the latest changes.

- Chat attachment staging is in-memory and expires after 10 minutes; the staged text and one-message consent are cleared on expiry or successful send. No persistent file cache is created.


## BLE session controller extraction (2026-12-17)

- Extracted the process-scoped BLE session state from `BleExplorerActivity` into `BleSessionController`.
- BLE callbacks are bound to the generation that created their connection; callbacks from replaced or invalidated sessions are ignored. Terminal GATT failures, operation deadlines and Activity teardown invalidate the generation while retaining the last collected snapshot for AI analysis.
- Instrumentation tests cover stale-session invalidation and ensure an old Activity/session cannot invalidate a newer connection.
- The explorer and `BluetoothCapabilityAdapter` now share the same controller entry point; session generation increments when a new device connection begins or the session is cleared.
- The capability bus still exposes only a privacy-filtered snapshot of user-collected GATT metadata and observations. Raw Bluetooth addresses remain local.
- Important boundary: scanning, connection, service discovery, reads and notifications are still initiated/owned by the BLE explorer UI. This extraction does not yet make radio operations AI-dispatchable, and the Nordic BLE library dependency is not yet wired into the active GATT lifecycle.


## Bluetooth native transport + specialist-first analysis (2026-12-17)

- Bluetooth remains an Android-native capability (BluetoothManager, BluetoothLeScanner, BluetoothGatt) and is registered under the native capability bus. It is not moved into a downloaded Android plugin.
- The native BLE snapshot now includes a bounded local BleProtocolAnalyzer result: common SIG service/characteristic recognition, READ/WRITE/NOTIFY/INDICATE property interpretation, standard-profile hints, and explicit unknown/custom UUID counts. It never treats UUID matching as proof of semantics and never performs writes.
- Added a passive ChimeraBLE JSONL import parser for discovery/GATT/read/notify events. It ignores active write, clone, spoof and MITM events. This parser is a compatibility path for exported evidence; ChimeraBLE itself is ESP32 firmware, not an Android APK library or installable Android plugin.
- Native GATT path: FAAR's Android-native protocol analyzer runs first. A dedicated setting ("允许配对 Agent 读取蓝牙观察数据") gates an authenticated loopback action that exports only the user's existing GATT inventory and up to 20 recent read/notify observations. the optional external client normalizes and structures that result before returning it to the model. No Bluetooth radio action is exposed through this bridge.
- Added Kotlin and Node tests for protocol recognition, ChimeraBLE JSONL import, property flags, bounded capture analysis, parser order, safe write handling, and the authenticated native snapshot bridge.
- rardex and tshark are detected only; the plugin does not install them. No reverse-engineering tool is allowed to bypass pairing, encryption, vendor authentication or device authorization.


## Native image-to-vision payloads (2026-12-17)

- Image attachments are still decoded locally first. FAAR performs bounded local OCR, then produces a JPEG vision payload (max 1536 px longest edge, 1 MiB per image, 3 MiB compressed-image aggregate) before any network request.
- The existing one-message egress confirmation now states that compressed image content and OCR text will be sent to the selected provider. No image bytes are placed in conversation history; only the text/OCR attachment summary is retained. Staged image bytes retain the existing 10-minute in-memory TTL and are cleared after successful send.
- OpenAI-compatible chat completions receive data-URI image_url content parts; Anthropic Messages receives base64 image blocks; Gemini generateContent receives inlineData parts. Vision support still depends on the selected provider/model; non-vision endpoints may reject the request.
- Added provider payload-builder tests and independent compressed-image batch bounds. Earlier image-path CI attempts were superseded/cancelled while later work landed; final Android validation remains pending.
- Local OCR failure no longer discards an otherwise valid image; the compressed image can still be sent after explicit consent.


## Legal gate consistency fix (2026-12-17)

- Aligned the control-center agreement gate with the current FaarLegalActivity agreement version 4.2.0. Previously, the legal page wrote 4.2.0 while the control center still checked 4.1.0, causing an unnecessary re-acceptance loop.


## Native Gemini parity + model-authored control DAG (2026-12-17)

- Added native Google Gemini generateContent support to the in-app AI chat and multi-AI collaboration flow: provider-specific endpoint, x-goog-api-key authentication, systemInstruction/contents payloads, candidate text parsing, inlineData images, and functionDeclarations/functionResponse round-trips.
- Gemini function schemas are normalized to the API's uppercase schema types and a conservative supported-key subset. Unsupported tool schemas fall back to ordinary text chat when the endpoint explicitly rejects function calling.
- Added a bounded android_execute_dag tool for model-authored control plans (1–6 steps). Every step has a unique ID, fixed allowlisted Android action, exact arguments and optional dependsOn IDs. FAAR rejects unknown fields/actions, duplicate operations, missing dependencies and cycles before dispatch.
- The whole dependency graph is previewed, every operation is individually approved, and the existing CapabilityPlanEngine executes topological waves. A failed prerequisite blocks only its dependants; independent branches continue. Existing simple Android tool batches retain their sequential dependency behavior.
- Added Gemini helper unit tests. Existing CapabilityPlanEngine tests cover independent-branch continuation, prerequisite ordering, cycle rejection, unknown dependencies and whole-plan preflight.
- The authenticated FAAR command bridge now starts independently of screen projection, so optional external clients can access explicitly authorized native capabilities without requiring screen recording. Screen video remains a separate user-authorized session.
- A consolidated Android 16 CI run is now checking the Gemini, DAG, BLE explorer, encrypted collaboration checkpoint and image payload paths. No APK is claimed until unit tests, lint and assemble all pass and the APK artifact is uploaded.


- Reverse-engineering report output redacts raw Bluetooth MAC addresses before any AI handoff. Capture inputs are limited to rardex-supported btsnoop/log/snoop formats; generic pcap/pcapng files are rejected rather than being falsely treated as parsed.


## Encrypted collaboration resume (2026-12-17)

- Added an Android Keystore AES-GCM encrypted checkpoint for multi-AI collaboration. It stores only the prompt, selected provider IDs, normalized first/second-round outputs, stage and timestamp; API keys are never included.
- The collaboration room now exposes "恢复上次协作". It resumes only missing first-round or second-round model calls, preserving already completed outputs and avoiding repeated charges for completed participants.
- Checkpoints are size-bounded to 1 MiB, prompt-bounded to 20,000 characters and output-bounded per provider. Writes use AtomicFile; corrupted/unavailable checkpoints are treated as unavailable without crashing or deleting the source file.
- Instrumentation tests verify round-trip recovery, plaintext absence and explicit checkpoint clearing.


- The in-app AI now has a confirmed `bluetooth_open_native_explorer` tool. It opens the Android-native BLE panel only after a per-action confirmation; it never starts scanning or connecting. The user performs radio operations in the native UI, after which the AI may analyze the collected snapshot. This closes the AI-to-native BLE workflow without introducing a second GATT owner.



## Encrypted chat recovery (2026-12-17)

- The in-app AI chat now restores the latest bounded conversation after Activity/process recreation. User and assistant role/content are encrypted with a dedicated Android Keystore AES-GCM key; API keys and staged attachments are excluded.
- Persistence follows the existing 24-message / 60,000-character conversation window and has a separate 64 KiB encrypted payload ceiling. Save failure does not crash chat; unreadable/corrupt ciphertext safely starts with an empty history.
- Failed model calls remove the unsent user turn from model context and persist the corrected history; staged attachments remain transient and retain their existing 10-minute expiry.
- Added Android instrumentation coverage for encrypted round-trip, plaintext absence, clear operation, size rejection and preservation of the previous checkpoint.
- CI must complete unit tests, lint, APK assembly and Android 16 smoke before this change is treated as delivery-ready. No automatic retry/replay of native device actions is introduced.

## BlueShark evidence interoperability (2026-12-17)

- Verified BlueShark (`nphil/BlueShark`) repository license from its current LICENSE file: MIT, including commercial use and redistribution with required copyright/license notice. The app is a separate full Android product, not a reusable Android library; embedding its full app would create a second BLE radio/UI owner, so FAAR does not bundle or copy its app layer.
- FAAR now recognizes BlueShark Evidence Bundle schema v1 JSON and runs a bounded deterministic local summary before any AI handoff: GATT UUID inventory, event operation/source/direction counts, user markers, and only non-synthetic `DEVICE_TESTED` command candidates. Unknown fields and unverified hypotheses remain non-actionable; cipher key material and raw Bluetooth address are excluded from the AI summary.
- JSON import is capped at 2 MiB; the local report is capped at 16,000 characters. Generic JSON remains under the existing 12,000-character intake ceiling. This adds a documented interoperability path while retaining FAAR's native BLE session as the single radio owner.
- Added JVM tests for schema recognition, deterministic inventory/count extraction, excluding observed/synthetic command records, address/key redaction, and malformed/unknown-schema rejection. Latest CI validation still required.

## Standalone provider and BLE companion closure (2026-12-17)

- Confirmed in-app model requests and multi-model collaboration call providers directly from the Android runtime; DeepSeek uses its OpenAI-compatible endpoint. The standalone app connects directly to configured model providers; external bridge packages are not part of the product build.
- DeepSeek `deepseek-flash` remains the correct current model alias according to the official API model/pricing documentation. Hosted API inference is metered, not free. Commercial use of open model weights and a hosted API subscription are separate licensing/billing questions; local inference still requires compute resources.
- Added an explicit BlueShark companion handoff in FAAR's BLE Explorer. If installed, FAAR closes its current BLE scan/GATT session before launching BlueShark; if absent, it opens the upstream project page. Added Android package visibility declaration for the companion package.
- Verified BlueShark's MIT license and Evidence Bundle v1 contract. FAAR does not bundle/copy the separate app; it implements a bounded local JSON reader and a manual app handoff. The reader now includes advertisement/RSSI, GATT properties, connection facts, event direction/source/operation counts, marker/control labels, tested command evidence, notification specifications, protocol hypotheses, capture environment summaries, probe verdict counts and command-map evidence. Sensitive device/peer addresses, cipher keys, vendor package identity and build fingerprint are excluded.
- BLE control ownership remains single-owner: FAAR native GATT and BlueShark do not run concurrently through this handoff. AI sees only the local summary after explicit user-approved attachment/file egress; no GATT write or command replay is exposed by this parser.
- CI runs for earlier commits were cancelled by subsequent branch pushes under the workflow's `cancel-in-progress` concurrency policy. The latest branch state still needs a complete green unit-test + lint + APK build run; no APK is being declared deliverable until that passes.
## Local inference and vendor APK static triage (2026-12-17)

- Added a narrow keyless local inference policy: only the `custom` OpenAI-compatible provider at HTTP `localhost`/`127.0.0.1` may omit an API key. Remote endpoints still require HTTPS and credentials. Both AI chat and multi-model collaboration use the same rule.
- This permits an on-device Ollama-compatible endpoint such as `http://127.0.0.1:11434/v1` without hosted token billing. The server and selected model still have separate licensing/compute requirements; model licenses vary.
- Added bounded Android APK/Dex string-pool analysis before model handoff. It inspects only ZIP-contained `classes*.dex` string tables, extracts BLE API symbols and UUID literals, and never loads, installs or executes target APK code. Limits: 32 MiB APK, 64 MiB expanded archive, 8 DEX files, 16 MiB aggregate DEX, 150,000 strings and 2,048 bytes per string.
- File intake now accepts APKs and decompiled Java/Kotlin/Smali source MIME types. Extracted report text remains local until the existing per-message egress confirmation. Full Java/resource decompilation remains an external JADX workflow; JADX is Apache-2.0 but is not bundled into the Android runtime.
- BlueShark Evidence Bundle analysis now includes the last 30 event payload samples and up to five notification samples per notification spec, with peer addresses still excluded. This gives AI actual bounded protocol observations rather than only event counts.
- Added JVM tests for local-only keyless endpoint policy and synthetic APK/DEX parsing/redaction. Latest CI must validate the complete branch before delivery.

## CI runner startup incident (2026-12-17)


- Independent local Kotlin/JVM checks (outside Android Gradle) compiled `ApkStaticAnalyzer.kt` and passed a synthetic APK/DEX extraction + redaction smoke test; `AiProviderPolicy.kt` compiled and passed loopback-only/no-credential policy smoke tests. These checks do not replace Android module compilation, lint, instrumentation or APK packaging.

## Model catalog, MCP connectors and machine-first BLE decoding (2026-12-17)

- OpenAI-compatible provider setup now has a background connection test and bounded `GET /models` discovery. The response is capped at 256 KiB, model IDs are deduplicated and bounded, and the user chooses a returned model ID. Anthropic/Gemini retain their native protocol paths.
- The home dashboard now counts an allowed keyless loopback custom provider as configured, matching AI chat and multi-model collaboration. Keyless HTTP remains restricted to localhost/127.0.0.1/IPv6 loopback; remote model endpoints require HTTPS and credentials.
- Added an MCP Streamable HTTP connector using the current stateless `2026-07-28` protocol. It sends `Mcp-Method`/`Mcp-Name` headers and client metadata, accepts JSON or request-scoped SSE responses, supports up to five connectors, caches up to 50 tools per server and exposes at most 40 tools per model request.
- MCP bearer tokens use the existing Android Keystore AES-GCM secret store. Every external tool call shows its server, tool name and bounded arguments and requires an explicit user approval. Tool descriptions, schemas and results are treated as untrusted data; external calls share the existing tool-call limit and audit log. No third-party code is loaded into the FAAR process.
- MCP limitations are explicit: no OAuth flow, stdio transport, legacy HTTP+SSE compatibility, server-initiated sampling/elicitation or resource subscriptions yet. Only current stateless Streamable HTTP is implemented.
- BLE analysis now decodes standard GATT Battery Level, Temperature, Humidity, Heart Rate, Body Sensor Location and common Device Information text locally. Unknown characteristic values remain raw evidence; truncated samples are marked. The same decoder is used for passive ChimeraBLE JSONL and BlueShark Evidence Bundle packet samples.
- File intake now accepts `.jsonl`/NDJSON ChimeraBLE exports and routes them through a bounded local parser (256 KiB, 512 event lines). No ChimeraBLE source or GPL code is included; this is independent parsing of its published event format.
- Reviewed Androguard 4.1.4 and JADX as Apache-2.0 optional external decompilers; neither is bundled. BlueShark remains an optional separate MIT companion. GPL-3.0-or-later ChimeraBLE firmware is deliberately not bundled. Full license review is in `THIRD_PARTY_NOTICES.md`.
- Nordic BLE 2.11.0 remains declared in Gradle but current active BLE sessions use Android's native BluetoothGatt path; no direct Nordic API imports were found in the current audit. Do not claim Nordic session management is integrated until it is actually wired and tested.


## Local full decompilation bridge (2026-12-17)

- Added `tools/androguard-mcp-bridge`, a first-party MIT-licensed companion service that exposes a fixed, read-only APK-analysis toolset over the same stateless MCP `2026-07-28` protocol used by FAAR.
- The companion uses Androguard 4.1.4 (Apache-2.0) for manifest/DEX metadata and official JADX CLI (Apache-2.0) for Java/XML decompilation. Neither upstream codebase is copied into FAAR or bundled into the Android APK.
- The server binds only to `127.0.0.1:18768`, requires a bearer token, confines APK reads to a configured Download root and source reads to generated decompile folders, accepts no shell commands, and never installs or executes target APKs.
- Exposed tools: list APKs, inspect manifest/DEX, decompile to a new non-overwriting project, list projects, search/read BLE-related source, list Android btsnoop captures, run rardex offline info/GATT/timeline/features analysis, and infer frame/checksum/command structure from a selected handle/direction. Decompilation timeout/nonzero partial output returns `UNKNOWN_OUTCOME`; FAAR warns the model not to blindly retry. MCP tool arguments and returned excerpts are shown as external data flow; excerpts are sent to the configured model, so a local connector does not make inference local.
- Added Python standard-library tests for APK path confinement, project/source path confinement, literal source search, MCP header name decoding and the fixed tool registry. These tests are checked in but have not yet been executed by a working hosted runner.
- FAAR's MCP transport now allows up to 150 seconds for tool calls (other MCP requests remain 8 seconds) and propagates `UNKNOWN_OUTCOME` from structured tool results. The existing 6-call model-tool cap still applies.


## Native voice collaboration (2026-12-17)

- Registered `VoiceOutputAdapter` in `NativeCapabilityRuntime` with explicit `AUDIO_OUTPUT` capability descriptors for status and speech output.
- AI chat now exposes `voice_get_status`, `android_speak` and `android_speak_stop` across OpenAI-compatible, Anthropic and Gemini tool schemas. Speech text is bounded to 2,000 characters; audible playback requires a per-call confirmation and goes through the shared Android TextToSpeech engine and native capability approval receipt.
- Stop playback also goes through the capability bus and explicit approval. Paired external client voice access remains governed separately by the existing `allow_paired_voice` gate; local AI tool access does not silently grant paired-client access.
- TTS is lazy-initialized on demand; the app does not eagerly allocate the voice engine at process startup. Speech content is not written to the audit log.

## Provider catalog expansion (2026-12-17)

- Model discovery now supports OpenAI-compatible `/models` (including direct DeepSeek and local Ollama), Anthropic `/v1/models` with `x-api-key` + `anthropic-version`, and Gemini `/v1beta/models` with `x-goog-api-key`.
- Gemini discovery filters to models advertising `generateContent` and normalizes `models/` prefixes. Catalog responses remain capped at 256 KiB / 200 IDs; API keys are sent only in headers and are never added to endpoint URLs.
- Added parser and endpoint tests for Anthropic and Gemini. Live discovery still requires the user's provider API keys and a successful Android runtime build.

## Generic native capability AI bridge (2026-12-17)

- AI tools now expose `native_capability_catalog` for the refreshed registry and `native_capability_invoke` for registered READ-only capabilities.
- The generic invocation rejects CONTROL capabilities, limits inputs to 20 scalar fields / 2,048 characters each, requires a one-time confirmation, obtains a NativeCapabilityBus approval receipt, and records only operation/status metadata. CONTROL remains on dedicated approval-aware tools or the bounded DAG executor.
- This gives future built-in adapters a consistent AI discovery/read path without adding ad-hoc provider-specific tools for every native data source.


- Follow-up validation after adding Python bridge tests and native TTS/MCP/provider changes: Android Actions run 844 (`49936867958`) and PR run 845 (`49936873589`) also completed as `failure` with a job object but `steps: null` and `logs_url: null`. No source command ran; this remains an external runner-startup block.

- BlueShark v1 import now emits bounded service→characteristic/property mapping, advertisement UUID/manufacturer/service-data samples, connection PHY/write-type/reconnect facts, notification decoding hypotheses, family fingerprint evidence, and cipher scheme structure. It deliberately omits keyHex/keySalt/keyConstant and literal constant nonce/AAD/tag bytes; peer MACs are redacted across the final summary. Tests cover these redaction boundaries.

## Provider failure recovery (2026-12-17)

- Added a shared provider failure classifier for 400/401/403/408/413/429/5xx responses, numeric Retry-After guidance and API-key redaction.
- AI chat and multi-model collaboration now distinguish authentication, quota/rate limits, malformed requests, provider/server failures and network failures. DNS/connect failures are identified separately from socket read timeouts.
- Requests that may have reached the provider are never automatically replayed; the UI warns that they may already have been processed/billed and recommends checking usage before manual resubmission.
- Added unit tests for status mapping, credential redaction and DNS-vs-timeout behavior.

- Shared Android TTS is now application-owned rather than optional-bridge-owned. Stopping or failing the optional paired bridge no longer shuts down the engine used by local AI voice tools; TTS initialization remains lazy and failure-safe.

## Collaboration crash-safe per-provider checkpoints (2026-12-17)

- Before dispatching each first-round or review model request, FAAR persists an encrypted per-provider `IN_FLIGHT` sentinel. A successful/failed response replaces that exact sentinel; the 120-second deadline converts it to `UNKNOWN_OUTCOME`.
- On process recovery, leftover in-flight sentinels become unknown outcomes and are never automatically reissued. Unknown/failed providers are excluded from cross-review inputs, and the session is marked PARTIAL with explicit billing/retry guidance.
- This closes the previous crash window where a request could have reached a provider before a process death but was absent from the checkpoint, causing a potentially billable duplicate on resume.
- Added instrumentation coverage for encrypted persistence of unknown provider outcomes.

- In-flight markers now include the originating session ID; late workers and timeout callbacks from an older session cannot overwrite a newer session's provider result or disconnect its active connections. Destroyed activities also stop persisting late results, leaving a conservative unknown-outcome marker for the next recovery.

- The native-center preview and AI-capability preview now use the same app-owned TTS engine as local AI and the paired agent; duplicate Activity-owned TTS instances were removed. Initialization callbacks are bounded to eight waiters and a 12-second timeout, with failure surfaced to the UI rather than hanging indefinitely.

- TTS initialization failures and the 12-second timeout are written to the local audit trail. The shared engine's initialization callbacks are generation-guarded so late callbacks after timeout/shutdown cannot resurrect a stale engine.

- Native TTS control now initializes on demand only after the existing per-action confirmation. The adapter waits at most 13 seconds, cancels pending speech if its task is interrupted/times out, and reports a specific timeout code. Speech is queued rather than silently flushing concurrent output; explicit stop clears playback.

## Native control action crash recovery (2026-12-17)

- Every approved Android control step in an AI dependency plan now writes a synchronous, durable `IN_FLIGHT` audit marker immediately before obtaining its execution approval and dispatching through `NativeCapabilityBus`. If the durable write fails, FAAR blocks the control operation rather than dispatching without a recovery marker.
- On the next app process start, unresolved plan markers are converted to `UNKNOWN_OUTCOME`. The app does not replay them; the user must verify the device state before deciding what to do next. Completed/failed markers are left unchanged.
- Added Robolectric tests for interrupted-action reconciliation, idempotent recovery, and preserving completed results.
- This closes the missing crash-observation window for native control actions. It does **not** add automatic task resumption, compensating rollback, or universal postcondition verification; those remain intentionally separate work.

## Validation status after native action recovery changes (2026-12-17)

- The last pre-change Android workflow run (`49941673449`) failed before any workflow step appeared. Its job had no step records and its log download returned `BlobNotFound`; rerunning the job produced the same runner-startup failure. This is an external Actions runner/dispatch failure, not a reported Kotlin or test failure.
- The recovery implementation and Robolectric tests are committed on `feature/faar-android-runtime-apk`, but no CI run has yet executed against these new commits. Do not treat them as build-verified or release-ready until a runner executes the tests, lint and APK build.

 
## 0.0.11 navigation consistency audit (2026-12-24)

- The unified home now renders a stable collaboration landing page; returning from `CollaborationActivity` no longer re-enters the activity automatically.
- The live screen session is a focused workspace with an explicit return action to the existing unified-home back stack. Duplicate AI configuration and settings cards were removed from that dashboard; dedicated AI configuration and unified settings routes remain.
- Added Robolectric UI coverage for the collaboration landing route and the live-session return/duplicate-panel contract. Tests, lint, APK build, CI, simulator navigation and device MediaProjection flows have not yet been run for these commits.
- Audit record: `fixes/0.0.11_NAVIGATION-CONSISTENCY.md`.

## Buildkite #1256 failure analysis and follow-up (2026-12-25)

- #1256 executed commit 32306a902f067417b011fa250a1b39c9ebe2aab0 and ran all 122 JVM tests; 2 failed: rounded-corner alpha leakage and native Drawable type contract. The type failure was already addressed afterward by changing RoundedClipDrawable to extend LayerDrawable (commit fac1c658b7044fa5e02e1e9d0fdd2547ea63011f).
- The corner fix now uses an isolated drawing layer and anti-aliased DST_IN rounded-rectangle mask instead of relying on Canvas.clipPath.
- #1256 also ended with the Gradle daemon disappearing during dex/package work on the 4 GB ARM64 agent. Gradle memory is reduced and Kotlin compilation moved in-process to avoid a separate Kotlin daemon.
- These follow-ups are source/configuration changes only; a fresh ARM64 CI run is required. No pass is claimed.


## Consolidated Android CI diagnostics (2026-12-25)

- The ARM64 validation script captures Python and Gradle output and generates one `CI-DIAGNOSTICS.txt` file.
- The summary enumerates failures/errors from every JUnit XML suite, Android Lint XML issues, Python failure markers, Gradle dependency/compiler diagnostics and task outcomes.
- Buildkite copies and uploads the summary even when validation fails; original XML/HTML reports and APK artifacts remain available.
- CI diagnostics only: app code, UI, test assertions and test selection are unchanged. Static review only; the next single ARM64 run must verify generation and upload.

## 0.0.11 rounded gradient rendering follow-up

- Buildkite #1285 confirms the GradientDrawable subclass still leaves the glass light-mode center pixel transparent (alpha 0 instead of 255); 121/122 JVM tests pass and Python bridge exits 0.
- Replace the framework drawable inheritance path with a plain Drawable that paints the opaque base, inset gradient and border using Canvas.drawRoundRect. Preserve the existing corner-alpha and center-alpha assertions. Verification is pending one new ARM64 run.
- Detailed record: fixes/0.0.11_ANDROID-CI-DIAGNOSTICS.md.
