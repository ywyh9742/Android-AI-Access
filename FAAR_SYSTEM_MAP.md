# FAAR System Map

This document defines the ownership boundaries for the Android runtime UI and capability system.

## Four distinct domains

| Domain | Owns | Must not own |
|---|---|---|
| Native Capability Center | Android framework adapters, device state, screen capture, accessibility, system intents, audio routing | AI provider credentials or AI task history |
| Permission & Authorization Center | Android permission state, FAAR consent switches, paired-agent scope, revocation guidance | Model configuration or capability implementation |
| AI Capability Center | Model providers, AI-facing capabilities such as perception, speech, generation, planning and collaboration | Android system permission state |
| AI Activity & Audit | Timestamped records of model requests and capability invocations, outcomes and bounded metadata | Prompt bodies, speech text, screen frames, coordinates or secrets |

## State vocabulary

Every capability must distinguish:
- **Available**: implementation and runtime dependency are present.
- **Needs configuration**: provider or local configuration is missing.
- **Needs permission**: Android or FAAR authorization is absent.
- **Enabled**: user has explicitly enabled the relevant capability.
- **Running**: a session or invocation is currently active.
- **Unavailable**: platform, provider or runtime cannot currently provide it.
- **Planned**: not implemented; never present as available.

A configured model does not grant device permissions. A permission does not mean a capability is currently running. An external model connection does not grant Android permissions or inherit unrelated authorization.

## External ecosystem ownership

External integrations are consumers of the same bounded runtime, not owners of Android permissions or device lifecycle:

| External participant | Current connection | Responsibility boundary |
|---|---|---|
| AI model providers | OpenAI-compatible Chat Completions, Anthropic Messages, native Gemini generateContent | Receive only the content the user has approved for that request; provider tool calls are translated into FAAR's fixed allowlist |
| External AI clients | Authenticated local FAAR capability bridge, when a user chooses to connect one | Can invoke only explicitly exposed capabilities; cannot grant Android permissions or bypass FAAR authorization |
| Bluetooth analysis utilities | Host-side offline parsers such as `rardex` or optional `tshark` | Analyze user-provided captures only; no radio ownership, pairing bypass or inferred command semantics |
| Third-party extensions | User-selected packages/connectors with a first-launch responsibility and security disclosure | No official certification or signer hierarchy; arbitrary in-process executable extensions remain disabled until isolation, scoped permissions and revocation exist |

The internal capability bus is the authority for Android capability availability, permission state, invocation approval and observed results. External AI clients and tool services cannot grant themselves Android permissions or inherit another client's consent. Every exposed capability must follow its declared authorization and confirmation policy.

## Current Android UI ownership

- **原生能力中心**: live device snapshot and Android system settings entry points.
- **权限与授权**: Accessibility state, MediaProjection session state, battery exemption status, paired automation consent and paired voice consent.
- **AI 能力中心**: model configuration, approved Android context, native capability tool calls, and system TTS output. Third-party TTS providers are explicitly marked as pending.
- **AI 活动记录**: local bounded audit trail for AI chat requests and authenticated paired-agent commands.

## Audit privacy and coverage

The local audit log retains at most 100 recent events. It records actor, action, timestamp, outcome and limited non-sensitive metadata. It deliberately excludes prompt content, generated speech text, screen images, touch coordinates and API credentials.

Current audit coverage includes direct model chat requests and authenticated external-client actions handled by the optional local bridge. Multi-agent collaboration, external plugins and other internal actions are not yet fully instrumented; the UI must disclose this limitation until those paths emit events.

## Change rules

1. New features must declare one primary owner domain.
2. Other screens may link to a feature but must not duplicate its configuration controls.
3. Permissions are checked independently from capability availability.
4. Every external provider declares data destinations, credential handling and supported request/response format.
5. A feature marked Planned or Needs configuration must not be represented as operational.
6. Preserve working runtime paths; refactor only when required by a concrete integration.
