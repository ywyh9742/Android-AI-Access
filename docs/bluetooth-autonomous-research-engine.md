# FAAR Bluetooth Autonomous Research Engine

## Purpose

The Bluetooth research engine is an AI-assisted capability-discovery subsystem. It helps an agent understand what a user-owned Bluetooth device exposes, investigate vendor-specific behavior, and build evidence-backed adapters. "Not shown in the vendor app" must not be treated as "impossible", and the engine must not claim every device can be fully controlled.

## First integrated slice

This branch adds a deterministic analysis core to the DSH plugin:
- Normalize imported GATT service and characteristic inventories.
- Distinguish advertised read, write, notify, and indicate properties.
- Identify custom 128-bit UUIDs without pretending their semantics are known.
- Compare inventories and report added, removed, and changed characteristics.
- Diff captured hexadecimal payloads and highlight varying byte offsets.
- Produce a conservative observation plan; writable characteristics are marked for manual review and are never written automatically.

A byte offset that changes during an experiment is only a candidate field, not a decoded command.

## AI autonomy model

The DSH agent supplies the reasoning loop around these tools:
1. Collect a baseline inventory and device/firmware identity.
2. Form one falsifiable hypothesis at a time.
3. Ask the user to perform one reversible action in the vendor app, or run an explicitly authorized read/notify observation.
4. Compare before/after inventories and captured payloads.
5. Record evidence, confidence, and alternative explanations.
6. Generate an adapter only after independent repetition and device-side verification.
7. Reuse an adapter only for matching model/protocol/firmware fingerprints; revalidate mismatches.

The AI value is experiment selection, evidence correlation, protocol hypotheses, parser/adapter generation, and transfer of validated knowledge—not merely packet summarization.

## Current boundary

This first slice is an offline analysis engine. It does not yet provide Android BLE scanning, pairing, GATT connection, HCI snoop extraction, classic Bluetooth RFCOMM/HFP/AVRCP access, vendor-app capture, firmware extraction, or device writes. The existing Node.js DSH plugin and ADB screen-control path are preserved unchanged. A live Android transport requires a separately permissioned Android companion/runtime component and Android Bluetooth permission handling.

No attempt is made to bypass pairing, encryption, authentication, vendor authorization, secure boot, or device access controls. If a device requires unavailable keys, proprietary hardware, server authorization, or unsupported firmware, the engine reports the limitation rather than claiming success.

## Evidence and confidence

Every discovered capability should eventually carry device model, hardware revision, firmware version, transport, UUID or command identifier, capture source and timestamp, hypothesis and alternatives, reproduction count, required permissions, reversibility/risk, and confidence state: observed, hypothesized, verified, or blocked. Only verified capabilities should become ordinary AI actions. Hypothesized capabilities remain research-only; blocked capabilities include a reason.

## Next implementation boundary

The next stage is the Android-side BLE transport: scan and enumerate services, expose read/notify observations, export evidence bundles, and bind them to this analysis core. Classic Bluetooth profiles require separate transport modules. Active writes stay disabled by default and require explicit user authorization, documented safe values, and a tested rollback path.
