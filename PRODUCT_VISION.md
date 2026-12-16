# FAAR Product Vision

**Product direction:** Open multi-AI collaboration and task-execution platform  
**Core project:** Feiyu Android Agent Runtime (FAAR)  
**Status:** Product direction and research proposals; not a claim that every capability is implemented.

## 1. Product definition

FAAR is an open, provider-neutral platform where people can assemble AI teams, connect independent agents and tools, collaborate with them, and execute tasks across software and devices.

Android is an important execution environment, not the product boundary. The Android runtime should prioritize operation without Root, using user-authorized platform capabilities where available. Other hosts and device adapters may be added without changing the collaboration model.

### Product principles

- **Provider-neutral:** users choose model providers, local models, hosted APIs, or custom endpoints.
- **Agent-neutral:** support FAAR-native agents and external agents through documented adapters and open protocols.
- **Capability-oriented:** expose tools and devices as permissioned capabilities, not vendor-specific features.
- **Human-steerable:** users can join, interrupt, redirect, approve, reject, or take over work.
- **Evidence-aware:** important decisions and actions should be linked to inputs, outputs, tool results, and verification.
- **Open but safe:** users may choose third-party extensions without an official certification gate; clear responsibility/security disclosures, declared permissions and data flows, compatibility information, and revocation controls are required. Executable code must still be isolated before it can run inside FAAR.
- **Progressive complexity:** simple task entry for ordinary users; team design and workflow controls for advanced users; APIs, SDKs, manifests, and diagnostics for developers.

## 2. Product areas

1. **AI Collaboration Room** — multi-agent discussions, expert panels, adversarial review, consensus or explicit dissent, and user participation.
2. **AI Team Studio** — create, configure, save, import, export, and share reusable teams with roles, model choices, tools, budgets, and policies.
3. **Task Workspace** — turn a goal into steps, delegate work, track dependencies, collect artifacts, and resume interrupted work.
4. **Research Studio** — source collection, evidence comparison, citation-aware synthesis, uncertainty tracking, and report generation.
5. **Developer Studio** — code/project analysis, repository tools, test execution, review, and controlled patch proposals.
6. **Automation Studio** — event-triggered, scheduled, and multi-step workflows with approvals and recovery.
7. **Device Studio** — Android screen/video perception, accessibility-based interaction, device status, and future device adapters.
8. **Extension Marketplace** — agents, skills, tools, connectors, team templates, and workflow packs.

These are product areas, not claims of current implementation.

## 3. Proposed differentiators to investigate

The market already contains multi-agent frameworks, agent workspaces, shared task boards, MCP/A2A integrations, human approvals, workflow replay, and reusable playbooks. FAAR must not claim those primitives are unique by themselves.

The following are proposed differentiation bets. They require competitor validation and working prototypes before being advertised as unique.

### A. Portable Team Package

A shareable, versioned package that describes an AI team as a reproducible unit:
- role and responsibility definitions;
- supported model/provider requirements and fallback rules;
- agent and tool interfaces;
- workflow templates and review policies;
- permission requests and data-handling declarations;
- budget limits, compatibility constraints, and test cases.

Secrets, personal data, and user-specific credentials must never be bundled. Import should show a human-readable permission and compatibility preview before activation.

**Research note:** reusable playbooks and agent templates already exist elsewhere. FAAR's bet is a stricter, portable, testable package contract spanning agents, tools, workflows, permissions, and compatibility.

### B. Capability Negotiation and Graceful Degradation

Before a task starts, FAAR should ask connected agents and hosts what they can actually do: video input, image input, OCR, touch, files, browser, code execution, persistence, or human approval.

The coordinator should build a task plan around available capabilities and clearly explain substitutions or limitations. If a device lacks a capability, the workflow should degrade safely rather than pretend it is supported.

**Potential differentiator:** a consistent capability contract across AI agents, plugins, and heterogeneous devices, with conformance tests and explicit capability honesty.

### C. Evidence-Linked Debate

Every important claim in a multi-AI discussion should be distinguishable as:
- source-backed evidence;
- observation from a tool or device;
- model inference;
- assumption;
- unresolved disagreement.

Agents should be able to challenge a claim, request evidence, and preserve minority opinions. The final result should show why a decision was selected and what uncertainty remains.

**Potential differentiator:** make disagreement, evidence provenance, and confidence changes first-class objects, rather than treating the discussion as ordinary chat. This needs comparison against existing debate and research-agent products.

### D. Cross-Agent Task Handoff Without Losing Context

A task should be transferable between providers, agent frameworks, and execution hosts without copying a long chat transcript. The handoff bundle should carry the goal, structured state, artifacts, decisions, pending questions, permissions, budget remaining, and verification status.

The receiving agent must explicitly acknowledge what it understands and what it cannot continue.

**Potential differentiator:** practical, protocol-neutral handoff with conformance tests and loss reports across unlike agent runtimes.

### E. Safe Preview and Action Simulation

Before consequential actions, FAAR should support a preview mode:
- show the intended tool calls and affected resources;
- simulate or dry-run where the tool supports it;
- compare expected and observed state;
- request approval for actions outside policy;
- record what was actually executed.

For Android, distinguish visual observation, proposed gesture, executed gesture, and verified outcome. Do not imply that a preview can perfectly predict every app's behavior.

### F. User-Owned Agent Team Memory

Team memory should be portable and inspectable, with clear ownership and scope:
- personal memory;
- project memory;
- team operating rules;
- task-specific context;
- untrusted external content.

Agents may propose memory updates, but sensitive or consequential changes should require user review. Users should be able to export, edit, expire, and revoke memory sources.

### G. Open Team Evaluation and Compatibility Lab

A team or plugin should ship with test scenarios and declared capabilities. FAAR can run controlled evaluations to measure:
- task completion;
- factual accuracy and evidence quality;
- tool-call success;
- safety-policy compliance;
- latency and cost;
- recovery after interruption;
- cross-provider portability.

Publish results with environment and test-version details. Do not reduce quality to a single opaque leaderboard score.

## 4. Collaboration modes

- **Roundtable:** several agents independently analyze a question, then discuss.
- **Debate:** proposer, challenger, evidence checker, and moderator.
- **Expert panel:** domain-specific agents contribute distinct perspectives.
- **Task crew:** agents divide work and produce artifacts.
- **Red team:** one or more agents actively search for flaws, risks, and missing assumptions.
- **Human-led:** the user directs each stage and can invite or dismiss agents.
- **Adaptive team:** FAAR selects the smallest suitable team based on task complexity, available providers, budget, and permissions.

A single-agent path must remain available for simple tasks and cost control. More agents do not automatically mean better results.

## 5. Extension and interoperability model

Keep these concepts separate:

- **Model provider:** supplies inference (hosted or local).
- **Agent runtime:** executes an agent loop or external agent process.
- **Tool/connector:** exposes an external capability or service.
- **Workflow/team package:** composes agents, tools, roles, and process rules.
- **Device adapter:** exposes capabilities of a physical or virtual device.
- **FAAR Core:** coordinates identity, tasks, permissions, events, handoffs, evidence, and user control.

Candidate integration paths include MCP for tools, A2A for agent-to-agent communication, and adapters for existing agent runtimes. FAAR should not require every external system to adopt one framework.

Every extension should declare a stable ID, version, maintainer, compatibility range, capabilities, permissions, data flows, network destinations and update policy. FAAR does not certify publishers or require an official signature hierarchy. Extensions should run with least privilege and be revocable. Marketplace listing must distinguish verified, community, and experimental items.

## 6. Suggested delivery order

### Foundation
1. Define the FAAR Core task, agent, capability, permission, event, artifact, and handoff contracts.
2. Stabilize the Android no-Root capture/control adapter and clearly report Android limitations.
3. Add one real model request path and a provider-neutral interface; configuration-only screens must not be presented as working inference.
4. Connect the existing DSH adapter without making FAAR dependent on DSH.

### First visible product
5. Build the AI Collaboration Room with two or more providers, user interruption, role assignment, and cost limits.
6. Add evidence-linked debate and a clear final decision report.
7. Add portable team packages and import previews.

### Platform expansion
8. Add capability negotiation, graceful degradation, and compatibility tests.
9. Add task handoff, workflow resume, and safe preview.
10. Open the developer SDK and extension marketplace after permissions, signing, isolation, and review processes exist.

## 7. Competitive research snapshot

Research conducted on 2026-12-16 found substantial overlap in the general market:

- **Multigent** describes shared human-agent workspaces, shared context, workflows, permissions, playbooks, tools, and observable runs.
- **Hecate** describes an AI workspace/runtime with providers, projects, memory, approvals, external agent supervision, artifacts, and traces.
- **Agora** describes cross-agent collaboration channels for MCP-capable coding agents, including turn-taking and consensus.
- **OpenWOP** describes a portable workflow protocol with event streams, approvals, pause/resume, replay, and cross-host execution.
- **OpenRath** describes composable multi-agent and multi-session workflows with sandboxing, memory, and lineage.
- Existing ecosystems and curated lists also show that multi-agent orchestration, shared memory, tool protocols, evaluation, and agent infrastructure are active areas.

This scan is not exhaustive and cannot prove that no one has implemented a proposed feature. Treat the differentiators above as hypotheses to validate, not exclusivity claims.

## 8. Product promise

**FAAR lets people assemble the AI team they want, connect the tools and devices they choose, and move work between agents without surrendering control of the task, evidence, permissions, or data.**

The Android no-Root runtime is one important execution adapter within that larger open platform.
