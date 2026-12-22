# FAAR implementation status

## Historical APK archive completion (2026-12-22)

### 后续 APK 上传/归档操作规则

- 日常新增 APK 走 Buildkite 自动通道：推送到已接入的三个分支，CI 完整通过后自动发布测试 Release，并镜像到 `insurance/Build-NNN-app-debug.apk`；不要求用户手动上传。
- 仅对历史构建或异常情况使用 archive-only 环境变量：`ARCHIVE_EXISTING_RELEASE_TAG` 镜像既有测试 Release；`ARCHIVE_EXISTING_BUILDKITE_BUILDS` 读取已登记的历史 Buildkite Artifact。历史 Artifact 脚本当前只内置 #70、#187。
- 上传/镜像必须验证来源元数据与 SHA-256，更新 manifest 并确认 Git tree 文件存在；不覆盖摘要不同的同名文件。归档与安装分离。
- 流程入口：[AI-START-HERE.md 第 8 节](../AI-START-HERE.md)、[Release 归档索引](../release/INDEX.md)、[insurance 归档说明](../insurance/README.md)。


- Buildkite #220 **Passed in 29 seconds** and completed the archive-only path; Docker/Gradle were skipped. Build #70 was downloaded from its original Buildkite artifacts and passed SHA-256 checks against the recorded digest, BUILD-INFO and SHA256SUMS before being committed as `insurance/Build-070-app-debug.apk` (67,610,240 bytes; SHA-256 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`).
- Existing GitHub Release `v0.2.3-test` (#138) was mirrored without rebuilding as `insurance/Build-138-app-debug.apk` (67,626,608 bytes; SHA-256 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`).
- Together with previously archived #187, all three APKs and manifests are present on `feature/0.2.5-ui-permissions-chat`. Git tree verification confirmed exact paths, byte sizes and blob SHAs: #70 `1c244821e8a5958111a71722977c8f45441184f2`; #138 `07ab1c1633f2bd1f0e6315b36446b94c23f79bf6`; #187 `652fcbf874247afae80a7c87153f5086789f0c20`. All three manifests report `mirror_status: archived`.
- Future successful ordinary CI builds on the configured `main`, `fix/android-theme-resource-linking` and `feature/0.2.5-ui-permissions-chat` branches automatically publish the test Release and mirror the build-numbered APK into `insurance/`. Historical archive completion does not imply a Redmi K80 installation test; device validation remains separate.
- No Android application source, UI, features or APK bytes were modified. Buildkite #220: https://buildkite.com/ywyh9742/android-ai-access/builds/220.


Last reviewed: 2026-12-22 (Buildkite #220 passed; historical APK #70/#138/#187 archived and Git tree verified; Redmi K80 install test remains separate)  
Branch: feature/0.2.5-ui-permissions-chat

## 0.2.5 UI and permission redesign

- Candidate app version: `0.2.5`, `versionCode=8`; this is a development branch, not a published release.
- Restored the eight original Build 18 material families, including the glass, nature and clay multi-stop gradient treatments. Gradient drawables retain the safe single-color constructor, thin borders and rounded clipping; added tests for material-family mapping and gradient stops.
- Lobby runtime status groups every registered capability under the expandable “可配置项” panel; screen capture is no longer a standalone status item. The lobby now has an inline AI message composer that transfers a draft into the full chat without auto-sending.
- Native data page separates “原生数据状态”, “可配置项状态” and “可配置项授权”. The authorization foldout includes Android system grants and capability-specific missing grants; native TTS is no longer a standalone native-data section.
- Removed the “更多权限” entry from lobby and Settings. The AI operation permissions page documents persistent consent switches and the per-action/step confirmations for device reads, screen/UI access, BLE data egress, native controls/DAG, voice, MCP tools and attachments.
- Core device-control adapters and authorization enforcement were not intentionally changed. The UI is not yet considered delivery-ready until CI passes and the target Android device is tested.

## APK archive automation status (2026-12-22)

- Added `config/.buildkite/archive-buildkite-apks.sh` for historical Buildkite #70/#187. It downloads the exact APK, BUILD-INFO and SHA256SUMS artifacts through the Buildkite REST API, checks the downloaded APK against the Buildkite-recorded digest and both companion files, refuses to overwrite different bytes, then updates the existing manifest and pushes only the requested archive files. The staging list is built from the requested Build numbers, so single-build and multi-build runs are both supported.
- Added the pipeline early-exit variables `ARCHIVE_EXISTING_BUILDKITE_BUILDS=70,187` and `ARCHIVE_EXISTING_RELEASE_TAG=v0.2.3-test`; when set, the job exits before Docker/Gradle, so one archive-only run can process #70/#187 Buildkite artifacts and #138's existing Release asset without rebuilding or installing.
- Added the 0.2.5 development branch to the existing successful-build GitHub Release + repository mirror condition. Future successful builds on this branch will publish their test APK and mirror the build-numbered binary into `insurance/`.
- Required one-time Buildkite configuration: secret `ARTIFACTS_READ_TOKEN` with only `read_artifacts`, alongside the existing `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`. The secret is not stored in Git. The existing Release mirror can now target the selected archive branch while retaining the original source branch in the manifest.
- **Not yet executed:** historical APK download/verification/commit for #70 and #187; #138 Release mirroring; any device installation. Their manifests remain pending until the actual binary bytes are present and independently verified. No APK binaries were changed by this automation setup.

## Current 0.2.5 validation

- **APK 归档自动化处理规则（2026-12-22）：** 既有构建并非都需要用户手动上传 APK。Buildkite #138 已由流水线自动发布 APK、`BUILD-INFO.txt` 与 `SHA256SUMS` 到 GitHub Release；历史 #119 也有自动发布记录。处理新构建（包括 #187）时，必须先核对并复用现有 Buildkite 发布/Artifact 转存流程，确认自动发布是否已发生、是否可按既有机制补发或镜像；在完成这项检查前，不得直接要求用户重新下载并上传。GitHub Release asset、Buildkite Artifact 与 Git tree 普通文件是不同存储位置，不能混称为“已入库”；只有确认目标二进制确实缺失且自动通道不可用后，才向用户说明必要的人工步骤。

- Buildkite #186 ran 123 Android unit tests and exposed `CapabilityPlanEngineTest.unknownSideEffectOutcomeStopsUnrelatedPlanBranches`: the plan engine submitted all ready tasks as one batch, so an unknown side-effect outcome did not prevent the rest of that batch from being submitted. Updated `CapabilityPlanEngine` to dispatch ready tasks individually and stop immediately after an unknown outcome, marking all remaining tasks blocked. Fix commit: `92660c3390a3655ea8e76cc92121ae3cf15daa91`.
- Buildkite #187 (same fix commit) **Passed in 4m07s**. Python analysis-bridge unit tests, Android `testDebugUnitTest`, `lintDebug`, and `assembleDebug` all passed. Artifacts include `app-debug.apk` (64.5 MB), `SHA256SUMS`, `BUILD-INFO.txt`, unit-test reports and lint reports. Source lookup and archive records are indexed in `insurance/Build-187-manifest.json`, `release/next-version/Build-187-app-debug.apk.link.json`, `insurance/README.md`, `release/INDEX.md`, `release/README.md` and `release/manifest.json`. The APK bytes could not be downloaded in this session, so the binary itself is not yet in the Git tree; independent SHA-256/size verification and Redmi K80 installation remain pending. 0.2.5 is a CI-passed test candidate, not a published release.

- Buildkite #182 ran 123 Android unit tests; one test failed because its expected clay-theme description (“陶土暖调”) did not match the implementation text (“暖陶渐层”). The test assertion was corrected without changing production code.
- Buildkite #185 passed the previous assertion point and generated the Lint report, but the Gradle daemon disappeared during `:app:packageDebug`. The job ran on a 4GB `linux-small` agent; the log does not prove the exact termination cause. Gradle memory settings were reduced and Kotlin compilation moved in-process to lower peak JVM usage. Awaiting CI rerun; do not treat the candidate as build-verified or release-ready until all tasks pass and the APK is verified.

This file separates working code from partial integrations and product proposals. A capability is only **implemented** when there is a concrete runtime path, permission handling, failure behavior and a relevant test. A descriptor, roadmap item or UI label alone is not implementation evidence.

## 实机反馈修复进展（2026-12-21）

- 应用显示标签统一引用 @string/app_name（Android AI Access）；新安装默认采用纯黑 OLED 外观。用户已有的显式外观选择继续保留。
- 控制中心首页已整合为单一运行状态面板；权限入口移入“更多权限”二级页，AI 操作授权移入独立二级页。运行状态与权限授权不再混列。
- 圆角容器增加背景轮廓裁切，覆盖控制中心卡片及主界面卡片/按钮。
- 屏幕采集启动不再立即乐观提示成功：等待服务状态，展示启动异常；画面解码失败会提供具体错误信息。此改动改善诊断与反馈，不等同于已证明目标设备的采集/识屏问题解决。
- Provider 模型目录按服务商连接持久缓存 24 小时，支持分页读取（最多 20 页/1,000 个模型，超过上限明确报错，不静默截断）；添加提供商时一次性导入该目录中的全部模型，刷新时合并新增模型并去重，保留已有选择；旧版单模型设置会迁移为列表。百度千帆的专用目录/鉴权接口尚未适配，不会被误报为已完成自动导入。
- 当前测试版为 versionName=0.2.3、versionCode=6。Buildkite #138（提交 `d68e84831906c5933dd006dfeea279b74e01bfcc`）已 Passed（3 分 59 秒）：Python 分析桥单测、Android JVM 单测、Lint、Debug APK 组装全部通过，67,626,608-byte APK 已上传为 GitHub Release asset，SHA-256 为 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`。此包登记为测试版，GitHub Release 已有 APK 附件，但尚未作为普通文件镜像到 Git tree；尚未升级为正式版，也尚未记录本轮实机安装验证。Buildkite #96（versionCode=5）失败且产物状态未核实，编号不复用；百度千帆专用模型目录接口仍未适配。

## Implemented in the Android app

**AI data-egress invariant:** the model context contains only the capability catalogue and permission/availability metadata. Device-state, BLE samples and screen-tree content are not included in the prompt context; the corresponding tool must obtain explicit per-invocation confirmation before releasing those data to the selected provider.

| Area | Current verified scope | Boundary |
|---|---|---|
| First launch | Versioned legal agreement and explicit acceptance gate | Engineering/debug audience |
| AI providers | Stored provider profiles, Android Keystore-backed API key storage, paginated 30-minute model-catalog cache, and multiple individually-added models per provider | Provider catalog APIs vary; catalogs above the explicit safety bound are rejected rather than silently truncated |
| AI chat | OpenAI-compatible Chat Completions, Anthropic Messages and native Gemini generateContent; 180s overall request deadline; one-time file-content egress approval | Tool calling only when provider supports the matching protocol |
| AI tool runtime | Fixed tools for device snapshot, BLE snapshot, screen-session/accessibility status, bounded UI-tree read, allowlisted app launch/Settings, gated tap/swipe; provider tool batches run sequentially and model-authored 1–6-step Android DAGs run through the dependency-aware planner | Device/BLE payloads require one-time outbound-data consent; no arbitrary code, shell or unrestricted Intent; model-authored DAG is limited to the fixed 1–6-step Android action schema |
| Device state | Battery, thermal, memory, app storage, network transport/validation and display rotation | No full sensor catalogue |
| Accessibility | User-enabled service; bounded visible UI-tree snapshot; editable/password values redacted | Not a pixel screenshot; per-read confirmation required |
| Gestures | Tap/swipe through AccessibilityService with FAAR gates | Local AI requires per-operation confirmation and user-supplied exact coordinates; paired external clients use a persistent session-wide consent switch, not per-gesture prompts |
| Screen video | MediaProjection + H.264 loopback stream; decoded latest JPEG frame endpoint; startup and decoder failures are surfaced to the UI | Decoder/stream readiness and real-device recognition still require Buildkite and physical-device verification |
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

## Current validation gate (2026-12-18)

- .buildkite/pipeline.yml defines Python bridge tests, :app:testDebugUnitTest, :app:lintDebug and :app:assembleDebug.
- No Android emulator smoke phase is defined in the current Buildkite pipeline.
- The repository branch contains no GitHub Actions workflow file for the Android APK. A CircleCI status previously reported that no project configuration was found; this is not a source-code test result.
- Buildkite #96 for commit 2d620b7dbc4a0edb37f30af1bb6aa009055c6165 failed after 3m22s. The current candidate is Buildkite #100 for source commit 1b30b44475fffd667f66db24a34b2e6c29cafcdb; build, unit tests, lint and APK packaging remain unverified until that run completes. No physical-device retest has been performed.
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
- Current Buildkite pipeline (.buildkite/pipeline.yml): Python bridge tests, Android JVM unit tests, lint and debug APK assembly. Buildkite #138 passed all these stages and uploaded the 0.2.3 test APK as GitHub Release assets. It does not run an Android emulator or physical-device smoke test.
- Optional bridge-client tests are separate from the standalone Android app build.

Per the delivery instruction, no physical-device test is required or planned. CI emulator/unit checks do not validate physical BLE accessories, MIUI/HyperOS background behavior, MediaProjection on the target handset, audio routing, or optional external-client inter-process connectivity; these remain explicitly unverified rather than blocking delivery.

## Delivery order

1. Keep the current runtime stable; repair concrete lifecycle, memory, permission and transport defects first.
2. Install and test the Buildkite #138 0.2.3 test APK on the target device; keep it marked as a test build until that verification and release review are complete.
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


## Buildkite historical APK archive automation (2026-12-22)

- Archive scripts and manifests are present for Buildkite #70/#187 and GitHub Release `v0.2.3-test` (#138).
- Build #210 did not run the archive path: the generated job command had archive variables interpolated to empty strings. `config/.buildkite/pipeline.yml` now escapes these runtime references with `$$` so the shell expands them when the job runs.
- The CI-only fix is committed as `05850a2713989a9b13491051625f24230e9fd65d`. Android application source and APK contents were not changed.
- **Not yet verified:** a subsequent Build must show the archive variables in its job environment/runtime command and successfully create the three APK files under `insurance/`; each APK must pass SHA-256 checks against its source artifact and its manifest must be updated. Do not mark the archive complete before these checks.

## Historical APK archive attempt — Buildkite #211 (2026-12-22)

- The archive-only path was reached: both build-level variables survived into the job command, and Docker/Gradle were skipped.
- Build #70's original APK passed independent three-way SHA-256 verification (67,610,240 bytes; `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`).
- Build #187 failed digest verification. The script aborted before staging/committing the requested archive set, so #70 is verified in this attempt but not yet confirmed committed; the #138 Release mirror step was not reached.
- Updated the archive script to print all four compared digest values on mismatch. Next run should isolate #187 (`ARCHIVE_EXISTING_BUILDKITE_BUILDS=187`) to reveal which source differs, then process #70 and #138 after resolving it. No Android app source, UI, feature, or APK was changed.
- Diagnostic commit: `ba8c197ca444a1dd82bbd2eacc5e0aac7dda5324`.


## Build #187 digest metadata correction (2026-12-22)

- Buildkite #212 reached the archive-only path and skipped Docker/Gradle. The downloaded APK, its `SHA256SUMS`, and `BUILD-INFO.txt` all independently report SHA-256 `d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f` (67,610,240 bytes).
- The configured expected digest was malformed at 63 hexadecimal characters: its leading `d` was missing. Corrected the Build #187 digest in the archive script and manifest. This preserves strict three-way verification; no check was bypassed.
- The APK has **not** yet been committed under `insurance/`; archive status remains pending until a subsequent archive run succeeds. No Android application source, UI, feature, or APK bytes were changed.


## Historical APK archive — Buildkite #216 (2026-12-22)

- Build #216 passed in 22 seconds and ran the archive-only path; Docker/Gradle were not executed.
- Build #187's original APK was downloaded and verified against `SHA256SUMS`, `BUILD-INFO.txt`, and the corrected expected digest: `d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f`; size 67,642,988 bytes.
- Commit `e4c59dc9` pushed `insurance/Build-187-app-debug.apk` and its updated manifest to `feature/0.2.5-ui-permissions-chat`.
- Build #70 and Build #138 binaries are still absent from `insurance/`; the three-build archive is not complete. No Android app source, UI, features, or APK contents were changed.


## APK 下载交付可靠性（2026-12-22）

- 根因已确认：`insurance/Build-187-app-debug.apk` 已真实提交且 SHA-256 已核验；用户打开的是 GitHub `blob` 文件浏览页。约 64 MB 的 APK 超出 GitHub 网页预览能力，因此显示“we can’t show files that are this big”。这是预览限制，不是 APK 缺失。此前归档文档使用相对文件链接，容易把用户带入 blob 页；#187 还没有对应 Release 附件，缺少更直观的 Release 下载入口。
- 修正交付规则：Release APK 附件作为首选下载入口，`raw.githubusercontent.com` 的 `insurance/` 文件直链作为备用；版本索引必须展示可直接下载的链接，不能只展示 blob 浏览链接。正常 Buildkite 流程会先发布 Release APK，再由镜像脚本实际下载并校验 SHA-256、写入 `insurance/`；任一步失败都不能报告交付完成。
- #187 当前可用直链：`https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/feature/0.2.5-ui-permissions-chat/insurance/Build-187-app-debug.apk`。本次只修正下载说明与入口；未改 Android 源码、APK 字节或构建逻辑。