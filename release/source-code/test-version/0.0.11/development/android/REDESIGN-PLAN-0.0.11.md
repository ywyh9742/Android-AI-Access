# Android-AI-Access 0.0.11 redesign plan

> This is the task plan and decision record for the unified 0.0.11 redesign. No application code or APK has been changed by this planning document.

## Goal

Deliver one coherent 0.0.11 application: consistent navigation and visual language, every existing capability still reachable and working through its real runtime/service, and no parallel or duplicated page implementations.

## Implementation progress

- Completed source-level inventory of the current candidate Manifest, launcher, primary Activity routes, home page workspaces, native/AI/settings entry points, core service/store owners and the existing test catalog.
- Added `FEATURE-ROUTE-MATRIX-0.0.11.md` as the feature-preservation checklist. Every listed capability is tied to its owner, state source, authorization boundary and existing test evidence where identified.
- Unified the primary bottom navigation to five destinations: 大厅、原生、接入、聊天、设置. Matched the 0.2.6 reference's compact icon/label/underline treatment instead of chunky selected tab tiles. Secondary workspaces remain under their canonical owner.
- Reduced duplicate workspace shortcuts on 大厅 while restoring the reference inline AI chat composer with a one-shot draft handoff into the existing chat Activity; moved permission center, MCP connectors and audit log shortcuts into 设置; made live screen session, local bridge/pairing status, BLE Explorer and Accessibility entry points available under 原生, including while the runtime master switch is paused. Kept these native shortcuts present after the asynchronous device-state refresh, and removed duplicate permission switches from the preferences page so the permission center remains the sole owner.
- Added Robolectric regression coverage for the five destinations, retained secondary workspace access, native entry points and settings management routes. The Access workspace test also asserts that the AI capability catalogue remains reachable. Protocol guidance now names the canonical permission-center route without changing any protocol fields or ports.
- No service/runtime/protocol/persistence/Manifest permissions were changed. No existing tests were removed or weakened.
- Pending: inspect the archived 0.2.6 APK's actual rendered pages (source structure was inspected, APK visual inspection is not yet evidenced); complete the remaining shared visual review and inspect current known style-test failures; then perform one final validation/CI run. No CI has been triggered for this redesign yet.

## Evidence reviewed

- Current redesign branch: `design/0.0.11-unified-experience`.
- Current 0.0.11 candidate branch: `test/0.0.11-test-build-001`; launcher is `FaarHomeActivity`.
- Earlier reference branch: `feature/0.2.6-ai-chat-redesign`; its manifest launches `FaarControlCenterActivity`.
- Archived sample package: `insurance/Android-AI-Access-0.2.6-test.apk`; SHA-256 `525b35c08b6d17757d452b987ca00d0098cfeb4208bc1649b4120cb3e8d5d97a`.
- Exact archived source snapshot: `release/source-code/test-version/0.2.6/`; source commit `046c51816299c6d5bbd8ab7bac60d1242cd6b456`, Android tree `021e8196a706eb13fc3bdf02a6938713728c0740`.
- Earlier reference `FaarControlCenterActivity` has five compact bottom destinations: 大厅、原生、接入、聊天、设置. Its lobby includes the runtime master switch, status, multi-AI entry and an inline chat composer. Native, AI access, chat and settings have separate page renderers.
- Buildkite #428 is the known sample build associated with the earlier 0.2.6 design. Its source and archived APK have been located; actual APK rendering still needs visual inspection before finalizing layout details.

## What changes

### A. Navigation and page ownership

Adopt the earlier five-destination structure as the starting point, then validate it against the #428 APK sample:

1. **大厅** — compact global runtime state, clear master switch, one consolidated readiness summary, contextual next action, inline chat composer and collaboration shortcut.
2. **原生** — device status, Accessibility, screen capture/live session, BLE, native TTS and supported Android settings actions.
3. **接入** — provider profiles, endpoint/model discovery, model selection/strength, AI capability catalog and AI-side configuration.
4. **聊天** — full conversation workspace: history, new chat, attachments, image/file intake, selected model, approvals, cancellation and tool results.
5. **设置** — permission center, paired-client authorization, local bridge/MCP connections, appearance, display/video preferences, privacy/legal and diagnostics.

Focused workflows (live screen session, BLE Explorer, collaboration, permission center, activity log, pairing and MCP details) stay as child workspaces under one canonical owner. No duplicate configuration controls or competing state copies.

### B. Visual system

- One shared palette, type scale, spacing scale, corner-radius scale and component set across every Activity.
- Restore the restrained compact five-item bottom navigation from the reference; avoid oversized tab tiles and oversized master switch.
- Cards clip their own backgrounds and gradients to rounded corners; no bleed outside the card.
- Body text remains readable against the actual painted surface in both themes.
- One consistent header, section, status row, card, button, switch, input and dialog style.
- Responsive safe areas, cutouts, compact height, IME, scrolling and large font sizes remain supported.
- Remove duplicate headings, repeated status lists, decorative labels and empty/inactive panels that make the interface noisy.

### C. Functional integration

- UI is only a presentation layer. Keep existing runtime, stores, protocols, services, permission policies and security checks as the source of truth.
- Each capability has one canonical owner and one state source; other pages link to it rather than cloning settings.
- Keep availability, configured, permission granted, enabled and actively running as separate states.
- Never replace real state with demo values or silently turn failures into “off/ready”.
- Do not rewrite provider networking, chat history, tool approvals, MediaProjection, Accessibility, BLE, TTS, bridge/pairing, MCP or collaboration logic as part of visual work unless a verified integration defect requires it.

## What must not disappear

Preserve and account for: first-launch/legal consent; runtime master switch; device diagnostics; Accessibility tree and gated actions; MediaProjection consent/service/live stream/frame endpoint; provider catalogue/custom endpoints/encrypted credentials/model discovery; chat/history/new chat/file and image intake/data consent/cancellation; tool schemas/approval/security; Android TTS and paired voice consent; BLE scan/connect/GATT/read/notifications; loopback-only bridge, pairing token and independent client opt-ins; MCP connector security and per-call confirmation; multi-AI collaboration/checkpoints; capability catalogue; audit log; appearance/display/video profiles; privacy/legal and developer diagnostics; external protocol compatibility and stored user data.

Before implementation, map each item to its actual source file, entry point, owner, state store, permission gate and existing tests. If an item cannot be located, record it as unknown rather than assuming it is absent or implemented.

## How changes will be made

1. **Retrieve and inspect the sample** — obtain Buildkite #428 APK and inspect its actual pages/screenshots. Compare its visible structure with the earlier reference source and current 0.0.11. Do not copy stale behavior blindly.
2. **Create a route/feature matrix** — one row per page/capability, with current entry point, new destination, source owner, state source, permission gate and test coverage. This is the anti-feature-loss checklist.
3. **Lock the integrated page map and visual rules** — no coding until the sample review and matrix are reconciled.
4. **Implement the shared shell once** — common navigation, safe-area handling, theme, reusable components and back/restore behavior.
5. **Integrate all five destinations together** — move/reuse existing controls and routes according to the matrix; do not redesign pages independently.
6. **Add preservation tests** — launcher and route checks, critical feature entry points, permission/consent gates, persistence keys, protocol constants and service wiring. Keep existing behavior tests and assertions.
7. **Run one consolidated validation** — JVM tests, AndroidTest compilation, lint and Debug APK. Trigger only one Buildkite run after the full set is ready; inspect consolidated diagnostics.
8. **Device check** — launch/navigation, theme, provider setup/chat, file intake, screen capture, Accessibility, BLE, TTS, pairing and MCP as supported.

## Retired package handling

The 0.0.11 APK from Buildkite #1288 is superseded as a device-test candidate and must not be presented as the redesigned 0.0.11. Do not delete source, logs, test evidence or unrelated version archives. Before deleting any stored APK, identify its exact repository path/artifact and verify it is the abandoned #1288 package; then remove only that binary and update its index. Buildkite artifact deletion may not be available through the current integration, so do not claim remote deletion without confirmation.

## Time and scope controls

- Planning and sample review first; no repeated speculative UI patches.
- One route matrix, one visual system, one integrated implementation.
- No unrelated refactors or new features during this redesign.
- No intermediate CI runs; one full CI after integration.
- Report only verifiable work and exact links. Never claim sample inspection, APK deletion, test success or device acceptance before it happens.
