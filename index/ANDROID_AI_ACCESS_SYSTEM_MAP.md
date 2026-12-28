# Android AI Access System Map

This document defines the ownership boundaries for the Android runtime UI and capability system.

## Primary UI ownership

| Page / domain | Owns | Must not own |
|---|---|---|
| 原生能力中心 | Android framework adapters, device state, screen capture, accessibility, BLE and native audio capability status | AI provider credentials or chat history |
| 权限与授权 | Android permission state, Android AI Access consent switches, paired-agent scope and revocation guidance | Model configuration or capability implementation |
| AI 接入 | Provider selection, API endpoint, model ID, encrypted API key and connection/model discovery | Chat history, screen capture, device permissions or automation |
| AI 聊天 | Conversation history, file intake, provider requests and per-request AI tool approvals | Provider credential storage or direct Android permission management |
| 设置 | Appearance, display behavior, legal information, system settings links and authorization controls | Duplicate provider or chat configuration |

The multi-AI collaboration implementation is retained as a separate workspace card under the Chat page. It is not shown in the Hall, AI connection or ordinary single-chat area; its UI and history remain owned by CollaborationActivity.

## Runtime lifecycle ownership

- `ProjectionService` owns only the user-authorized MediaProjection session, encoder and video/frame endpoints.
- `FaarAccessibilityService` is an independent Android-bound service. The system Settings component toggle and a live FAAR service binding are separate states.
- `BridgeServer` follows the FAAR runtime master switch and is not owned by the screen-projection session. Ending projection must not stop the command bridge or accessibility service.
- A failure in one capability must not silently terminate another independent capability. Shared authorization gates may restrict an operation, but must not conflate service lifecycles.

## State vocabulary

Every capability must distinguish:
- **Available**: implementation and runtime dependency are present.
- **Needs configuration**: provider or local configuration is missing.
- **Needs permission**: Android or Android AI Access authorization is absent.
- **Enabled**: user has explicitly enabled the relevant capability.
- **Running**: a session or invocation is currently active.
- **Unavailable**: platform, provider or runtime cannot currently provide it.
- **Planned**: not implemented; never present as available.

A configured model does not grant device permissions. A permission does not mean a capability is currently running. An external model connection does not grant Android permissions or inherit unrelated authorization.

## External ecosystem ownership

External integrations are consumers of the same bounded runtime, not owners of Android permissions or device lifecycle:

| External participant | Current connection | Responsibility boundary |
|---|---|---|
| AI model providers | OpenAI-compatible Chat Completions, Anthropic Messages, native Gemini generateContent | Receive only the content the user has approved for that request; provider tool calls are translated into Android AI Access's fixed allowlist |
| External AI clients | Authenticated local Android AI Access capability bridge, when a user chooses to connect one | Can invoke only explicitly exposed capabilities; cannot grant Android permissions or bypass Android AI Access authorization |
| Bluetooth analysis utilities | Host-side offline parsers such as `rardex` or optional `tshark` | Analyze user-provided captures only; no radio ownership, pairing bypass or inferred command semantics |
| Third-party extensions | User-selected packages/connectors with a first-launch responsibility and security disclosure | No official certification or signer hierarchy; arbitrary in-process executable extensions remain disabled until isolation, scoped permissions and revocation exist |

The internal capability bus is the authority for in-app native capability availability, permission state, invocation-bound approval and observed results. The optional paired-client bridge has a separate persistent authorization gate for its limited loopback protocol; it cannot grant Android permissions or inherit in-app AI approvals. Paired tap/swipe is not confirmed per gesture. Every exposed path must state its own authorization and confirmation policy.

## Current Android UI ownership

- **原生能力中心**: 「原生状态」负责 live device snapshot；「可配置项状态」负责无障碍、屏幕采集和已注册原生能力的状态/授权入口。
- **权限与授权**: Accessibility state, MediaProjection session state, battery exemption status, paired automation consent and paired voice consent.
- **AI 接入**: provider/model/API configuration only.
- **AI 聊天**: conversation history, approved data egress, per-action in-app AI tools and the separate multi-AI collaboration workspace entry.
- **设置**: appearance, legal information and authorization switches.
- **AI 活动记录**: local bounded audit trail for AI chat requests and authenticated paired-agent commands.

## Audit privacy and coverage

The local audit log retains at most 100 recent events. It records actor, action, timestamp, outcome and limited non-sensitive metadata. It deliberately excludes prompt content, generated speech text, screen images/OCR text, touch coordinates and API credentials.

Current audit coverage includes direct model chat requests and authenticated external-client actions handled by the optional local bridge. Multi-agent collaboration, external plugins and other internal actions are not yet fully instrumented; the UI must disclose this limitation until those paths emit events.

## Change rules

1. New features must declare one primary owner domain.
2. Other screens may link to a feature but must not duplicate its configuration controls.
3. Permissions are checked independently from capability availability.
4. Every external provider declares data destinations, credential handling and supported request/response format.
5. A feature marked Planned or Needs configuration must not be represented as operational.
6. Preserve working runtime paths; refactor only when required by a concrete integration.
