# FAAR Tool-Direction Research

Research snapshot: 2026-12-16. This is a product hypothesis document, not a claim that any capability is globally unique. Open-source projects change quickly; validate against current releases before implementation.

## What the scan says

Several categories are already well served:
- Multi-agent orchestration and team chat: CrewAI, LangGraph, AutoGen, Agora and others.
- Durable multi-agent workflow, pause/resume, replay, portability and packs: OpenWOP.
- Android no-root UI automation and device access: Droidline, RPAuto, OpenRing, droidremote.
- Agent governance, PII redaction, tool policies and audit: aMaze, AgentGate, EgressVeil and others.
- Agent run recording and deterministic replay: agentrr, Agent VCR, AgentReplay and others.

FAAR should not market these primitives as unique.

## Stronger tool-product opportunities

### 1. Native Android Capability Hub (recommended first)

Most phone automation is presented as screen reading plus coordinate taps, accessibility tree operations, or a virtual display. FAAR can expose a broader set of native, typed Android capabilities alongside UI control, each behind explicit permissions:
- share-in / share-out: receive text, links, images and files from Android's share sheet; return generated artifacts to other apps;
- app intents and deep links: launch supported app actions using declared intents instead of fragile screen coordinates;
- document and media selection using Android system pickers;
- user-approved clipboard read/write, with platform restrictions respected;
- notification actions and notification context only after the user explicitly grants notification access;
- sensor/device state capabilities with per-sensor permission and rate limits;
- accessibility/UI automation and MediaProjection video as separate optional capabilities.

Why this may stand out: it makes FAAR useful even when screen capture or accessibility is unavailable, and combines native Android actions with visual UI automation behind one capability contract. The value is the breadth and graceful fallback, not a claim that no automation app has any of these APIs.

Constraints: Android sandboxing and OS permission boundaries remain. Some capabilities are unavailable or restricted by Android version/OEM/app policy. Do not promise universal cross-app access.

### 2. Capability Negotiator + fallback planner

Before a task runs, every agent, tool and device publishes machine-readable capabilities and limits. FAAR creates a plan based on the actual intersection and can substitute another path when one capability is missing.

Example: if a target phone cannot provide a video stream, use a permitted accessibility tree or a user-selected screenshot; if an app does not expose a deep link, offer UI automation; if the device is offline, queue only actions declared safe for offline execution.

Potential differentiation: a tested, cross-agent and cross-device capability contract with explicit confidence and graceful degradation. This builds on existing capability discovery standards rather than replacing them.

### 3. One Task, Many Surfaces

A single task can move between browser, local files, Android, desktop, APIs and external agents without being tied to one agent framework. Each surface contributes typed artifacts and actions to the same task state.

The key product behavior is not simply “connect many tools”; it is that the coordinator can move the task to the surface best suited to the next step and return a verifiable result.

### 4. Human-readable action preview for every tool

Normalize tool calls into a preview card: what will be read, what will change, where data will go, whether the action is reversible, and what approval is required. After execution, compare actual effects with the preview.

This should cover native Android actions, browser actions, files, APIs and agent handoffs. It must not claim perfect simulation when a tool cannot dry-run.

### 5. Local-first personal tool vault

A user-owned catalog of local tools and connected accounts, with per-agent grants, short-lived access, scoped data, revocation, and local storage where possible. Agents should receive a narrow capability token, not the user's entire account credentials.

Existing governance projects already cover pieces of this. FAAR's opportunity is to make the same understandable permission model usable by non-experts across Android and other connected surfaces.

### 6. Task Outcome Contracts

Before execution, the user and agent define observable completion conditions, not just a natural-language goal. Example: “create a PDF, verify it opens, save it in this folder, and provide a share action.” The runtime checks each condition and labels the result verified, partially verified, or unverified.

This reduces the common failure mode where an agent says “done” after merely attempting an action.

### 7. Portable Tool Conformance Lab

A plugin can include safe test cases describing expected inputs, outputs, permission needs, failure modes and platform limits. FAAR runs them in a sandbox or mock environment before enabling the tool, then displays a compatibility report for Android versions and connected hosts.

This is more useful than a star rating: users can see exactly which capabilities passed and which were unavailable.

## Recommended differentiation stack

1. **Product wedge:** Native Android Capability Hub — useful tools beyond screen tapping.
2. **Platform moat:** Capability Negotiator + fallback planner — one task can use different available capabilities on different devices and agents.
3. **Trust layer:** Human-readable action preview + Task Outcome Contracts — explain and verify what actually happened.
4. **Ecosystem:** Portable Tool Conformance Lab — developers can publish tools with testable compatibility, not just a manifest.
5. **Expansion:** One Task, Many Surfaces — browser, files, Android, desktop, APIs and third-party agents.

## Implementation order

- First: define a versioned capability manifest and implement a small native Android set: share receive/send, document picker, app intents, and basic device state. Keep screen/video and accessibility as separate optional adapters.
- Second: implement capability discovery and fallback selection.
- Third: add action preview, approval and outcome verification.
- Fourth: let third-party plugins ship conformance tests and compatibility reports.
- Later: expand to desktop/browser and external agent runtimes.

## Competitive references reviewed

- Droidline: https://github.com/KnifeLemon/Droidline
- RPAuto: https://github.com/fellow99/RPAuto
- OpenRing: https://github.com/SunZhi-Will/OpenRing
- droidremote: https://github.com/tomakey/droidremote
- OpenWOP: https://github.com/openwop/openwop
- Multigent: https://github.com/multigent/multigent
- aMaze Control Plane: https://github.com/chernomaz/aMazeControlPlane
- agentrr: https://github.com/ip174/agentrr
- AgentGate: https://github.com/chidhvilasa/agentgate

## Positioning

FAAR should not claim “the first multi-agent platform” or “the only no-root phone agent.” A stronger and more defensible promise is:

**A provider-neutral AI work runtime that can use native device capabilities, visual automation and external tools through one permissioned, testable interface — and can fall back gracefully when a device or agent cannot do something.**
