# 0.0.11 — Unified application redesign contract

> Status: implementation contract for the 0.0.11 redesign. This is the single source of truth for page ownership, navigation, shared visual rules and feature-preservation checks. It is not a claim that every listed capability is complete.

## 1. Non-negotiable rules

1. One application shell, one launcher (FaarHomeActivity), one visual language and one navigation model. No parallel home screen or legacy control-center page.
2. Redesign the whole application as one connected product. A page may link to another domain, but it must not create a second copy of that domain's settings or state.
3. Preserve existing runtime capabilities, stored user data, permission gates, security checks, external protocols and working routes. UI cleanup is not permission to delete functionality.
4. Every feature has one owner, one canonical state source, one entry point and explicit cross-links. No feature is implemented independently of the shared navigation/state contract.
5. Never label a capability as ready merely because a card exists. Show availability, configuration, permission, enabled and running as separate states.
6. No speculative rewrite of native services, AI transport, BLE, MediaProjection, accessibility, pairing, persistence or security policies as part of visual redesign.
7. All pages use shared appearance tokens, typography, spacing, card, status, button, form, dialog and safe-area helpers. No page-local palette or one-off component style.
8. Do not trigger CI while the integrated design and implementation are incomplete. When ready, push once and wait for that single build.

## 2. Product structure

The product has four connected layers:

- Experience shell: global navigation, theme, safe areas, typography, shared components and route restoration.
- Workspace pages: Home, Native, AI, Connections and Settings. These are destinations inside the same shell, not separate mini-apps.
- Capability/runtime layer: native adapters, capability bus, permission and consent policies, AI runtime, providers, bridge, BLE and screen-session services.
- Persistence/integration layer: existing encrypted stores, chat/history stores, collaboration checkpoints, MCP connector store, audit log and local bridge protocol.

The experience shell must not own business logic. Workspace pages must call existing runtime/services rather than recreating their logic.

## 3. Canonical navigation

Use the five-destination navigation model found in the earlier reference implementation, pending visual review of its APK/screenshots:

| Destination | Responsibility | Canonical contents |
|---|---|---|
| 大厅 | Overall runtime overview | Compact global switch, unified status, inline AI chat composer, multi-AI collaboration entry and next action |
| 原生 | Android native capabilities | Device diagnostics, Accessibility, screen capture/live session, BLE Explorer, native voice/TTS and supported Android settings actions |
| 接入 | AI and capability access configuration | Provider/model profiles, endpoint discovery, model selection/strength, AI capability catalog and AI-related configuration |
| 聊天 | Full AI conversation workspace | Chat history, new conversation, attachments, image/file intake, model selection, approvals and tool interactions |
| 设置 | App-wide preferences and authorization | Permission center, paired-client consent, bridge/MCP connection management, appearance, display/video preferences, privacy/legal and diagnostics |

This is a reference-based starting point, not a blind restoration of old code. The earlier branch `feature/0.2.6-ai-chat-redesign` contains `FaarControlCenterActivity` with this five-tab structure and the launcher declaration; its Buildkite #428 APK is the visual/behavioral sample to retrieve and inspect before finalizing layout details. The current 0.0.11 implementation has `FaarHomeActivity` as launcher and a different page structure. Compare both implementations and the sample APK before deciding which controls move, merge or remain focused subpages.

Live screen session, BLE Explorer, collaboration, permission center, activity log, bridge pairing and MCP configuration remain focused workspaces opened from their canonical owner. They are not duplicated as extra tabs. Back returns to the exact caller; app relaunch restores the last safe primary destination.

## 4. Home page contract

Home is a status dashboard, not a directory of every feature.

Order:
1. Compact identity/header and a truthful runtime state.
2. Small but clearly visible global runtime switch with an explanation of what it controls and what it does not grant.
3. One unified readiness panel: AI provider, Accessibility, screen session, battery/background state and bridge; each item has a direct route to its canonical owner.
4. One contextual next action, chosen from real state, not a static wizard.
5. Current session summary when a session exists.
6. A compact set of shortcuts to Native, AI chat, Connections and Permission Center.
7. Recent activity summary, with a route to the full audit page.

Do not repeat the full setup checklist and then repeat the same capabilities as another large workspace directory. Do not display a second set of configuration controls on Home.

## 5. Workspace contracts

### Native
- Device diagnostics remain read-only and come from AndroidDeviceAdapter / NativeCapabilityRuntime.
- Accessibility status and UI-tree access remain governed by FaarAccessibilityService and existing privacy filters.
- Screen capture remains a user-started MediaProjection session through MainActivity / ProjectionService; Android system consent remains mandatory.
- BLE remains user-initiated through BleExplorerActivity, BleSessionController and Android runtime permissions. Preserve scan, connect, GATT inspection, samples and analysis context.
- TTS remains Android TextToSpeech through VoiceOutputEngine, with explicit status and stop controls.
- The workspace must distinguish capability availability from permission and live session state.

### AI
- Provider catalogue, endpoint/model discovery, encrypted credential storage and provider policy remain owned by AiProviderCatalog, AiProviderStore, AiProviderPolicy and AiProviderHttpClient.
- Chat history, file intake, attachment consent, model requests, cancellation, error classification and per-tool approval remain owned by AiChatActivity and its existing stores/runtime.
- AI tool calls continue through AiToolRuntime, fixed schemas, permission gates and confirmation policy. Never replace these with arbitrary intents or unrestricted commands.
- Multi-AI collaboration remains a distinct workspace backed by its encrypted checkpoint/session stores. Do not merge it into ordinary chat or provider settings.
- AI tool catalog must describe actual registered capabilities and truthful implementation status.

### Connections
- Local bridge remains loopback-only and pairing-token authenticated. Preserve all three existing bridge ports/protocol roles, token encryption/migration, and independent paired automation/voice/BLE-export opt-ins.
- MCP remains Streamable HTTP with existing HTTPS/loopback rules, encrypted bearer tokens and per-call confirmation.
- External clients and MCP connectors consume bounded capabilities; neither can grant Android permissions or bypass in-app authorization.
- Keep connector configuration separate from model-provider credentials.

### Settings and permissions
- One canonical permission/authorization center. Android runtime permissions, special settings access, AccessibilityService, MediaProjection session consent, internal FAAR consent and paired-client consent must remain separate.
- Preserve direct Android settings links, current live state, denial feedback and revocation guidance.
- Appearance, display, video profile, legal/privacy and developer diagnostics remain app-wide settings.
- The runtime master switch is not a substitute for Android permission grants and must not silently grant them.

## 6. Shared visual system

- One shared FaarAppearance palette and component layer for every Activity/workspace.
- Use one consistent spacing scale, type hierarchy, corner-radius scale, elevation/border treatment and button sizing.
- Card backgrounds must be clipped to their own rounded bounds; no gradient or decoration may bleed beyond the card.
- Text contrast is computed against the actual rendered surface and must meet the existing 4.5:1 body-text target.
- Dark mode uses a restrained dark canvas and readable layered surfaces; light mode uses a clean neutral canvas. Accent color is for actions/status, not every label.
- Keep text concise, avoid repeated eyebrow labels, decorative jargon, oversized hero blocks and stacks of near-identical cards.
- Respect cutouts, status/navigation bars, IME, compact height, tablets and large font settings. Scrolling and focus must remain usable.
- Buttons, cards and switches must have accessible labels, clear touch targets and visible enabled/disabled/loading states.

## 7. Shared state and integration contract

Every visible state is sourced from its owning service/store:
- Runtime master state: faar_settings.
- Provider readiness and selected model: provider catalog/store/policy.
- Capability availability and invocation: NativeCapabilityRuntime / CapabilityHub.
- Android permissions and special access: Android framework APIs, refreshed on resume.
- Screen session: ProjectionService.
- Accessibility: FaarAccessibilityService.
- Bridge and pairing: BridgeServer / PairingStore / paired automation policy.
- BLE: BleSessionController and current user-driven session.
- Chat and collaboration: their existing history/session stores.
- Activity log: AuditLog.
- MCP: McpConnectorStore.

No UI page may maintain a second authoritative copy of these states. Refresh on resume and after returning from Android settings or a child workspace. Failed, denied, unavailable and unknown outcomes must be shown distinctly; do not silently convert errors into off or ready.

## 8. Feature-preservation inventory

Before removing, renaming or hiding any route/control, verify its owner and current runtime path. The redesign must preserve:

- First-launch agreement and agreement-version re-acceptance.
- Runtime master switch and its independent authorization behavior.
- Device diagnostics: battery, charging, thermal, memory, storage, network and display rotation.
- Accessibility service status, filtered UI-tree snapshot and gated tap/swipe.
- MediaProjection permission, foreground service, live session, H.264 stream, JPEG frame endpoint and stop/recovery.
- AI provider catalogue, regional endpoints, custom OpenAI-compatible profiles, endpoint/model discovery and encrypted API keys.
- AI chat, model selection, history, new conversation, image/file intake, outbound data consent, cancellation and error details.
- Fixed AI tool schemas, runtime context, action dependency validation, individual high-risk approvals and safe handling of unknown outcomes.
- Native TTS preview, speak/stop/status and paired voice opt-in.
- BLE permissions, scan, connect, GATT services/characteristics, read/notification samples and AI analysis context.
- Local paired bridge, token display/import/migration, loopback-only authentication, tap/swipe gate and BLE-export opt-in.
- MCP connector add/test/discover/enable/disable/remove, encrypted token and per-call approval.
- Multi-AI collaboration, independent model analysis, checkpoints, resume and unknown-outcome handling.
- AI capability catalogue, audit/activity log, appearance, display, video profiles, privacy/legal and developer diagnostics.
- Existing external protocol compatibility and stored user data.

This list is a preservation checklist, not a promise that every item is fully implemented or supported on every device. Implementation status remains documented separately.

## 9. Delivery sequence and acceptance gates

Work must proceed as one coordinated redesign, in this order:

1. Inventory and route audit: map every Activity, page, control, service, store, permission and test to its owner. Record all existing routes before changing UI.
2. Shared shell/components: consolidate palette, safe-area, navigation, route/back handling, reusable cards/forms/status/buttons and text contrast.
3. Workspace integration: implement Home, Native, AI, Connections and Settings against the canonical ownership table. Keep existing feature implementations and route them through the shared shell.
4. Feature-preservation tests: assert launcher uniqueness, every canonical route, every preserved entry point, permission gates, stored-data keys, external protocol constants and critical runtime service wiring.
5. Visual/accessibility tests: light/dark, all supported themes if retained, rounded-corner clipping, text contrast, compact screen, IME, cutout and large-screen layout.
6. Functional validation: JVM tests, AndroidTest compilation, lint, Debug APK. Then one CI run only; inspect the consolidated diagnostics and artifacts.
7. Device acceptance: install on the target device and verify launch, navigation, theme, AI setup/chat, file intake, screen capture, Accessibility, BLE, TTS, paired bridge and MCP as supported.

A gate cannot be marked complete based only on compilation or a passing unit-test suite. No feature is considered preserved until its route, implementation and relevant authorization path are all accounted for.

## 10. Change discipline

- One integrated design change set; no page-by-page redesigns that invent their own navigation or component rules.
- Each code change must update this contract only when the contract itself changes, plus the implementation status, work log and file catalog as appropriate.
- Do not delete a feature because it is inconvenient to fit in the new UI. Re-home it under its canonical owner.
- Do not replace real state with hardcoded demo status.
- Do not run CI on intermediate design commits. Run exactly one full CI after the integrated implementation and preservation tests are ready.
