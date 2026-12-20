# FAAR Engineering Follow-up — 2026-12-18

Scope: follow-up source review and targeted fixes on `feature/faar-android-runtime-apk`. This is not a successful build or device test.

## Findings fixed in this pass

1. **AI connection and chat responsibilities were mixed.**
   - The primary control center keeps AI provider configuration in the AI connection page and conversation history in the separate chat page.
   - Device permissions and automation authorization remain outside the provider configuration page.
   - Existing multi-AI collaboration implementation was retained and given a distinct home-dashboard workspace card; no feature or source file was deleted.
   - Duplicate native-page shortcuts for screen capture, BLE, accessibility and battery settings were removed from the same page after their authoritative status rows were made actionable. No underlying capability or destination was removed.
   - The native page now includes a local-only Android TTS test and reports system voice-engine readiness separately from paired-Agent voice consent.
   - Home/live-session status now distinguishes saved AI configuration, Android AccessibilityService enablement, actual paired touch authorization and active screen-capture sessions.

2. **Paired-Agent touch authorization was easy to misunderstand.**
   - The external loopback bridge's tap/swipe path uses a persistent consent gate (runtime master switch + high-privilege mode + Android AccessibilityService + paired-automation switch). It does not display a prompt for each gesture.
   - The previous high-privilege disclosure could imply that payment/delete/send actions would always receive semantic per-action confirmation. FAAR cannot infer the meaning of a coordinate, so the disclosure now states the actual limitation.
   - The native capability panel now distinguishes Android AccessibilityService enablement from the complete paired-Agent touch authorization state.
   - A shared PairedAutomationPolicy now drives the bridge, native capability discovery, AccessibilityService and UI status. The bridge reports the exact missing gate; the service rechecks authorization immediately before dispatch to close a preference-change race. JVM tests cover every gate.
   - The local AI path remains separately approval-aware and uses invocation-bound bus approvals.

3. **Pairing credentials were stored in plaintext SharedPreferences.**
   - PairingStore now encrypts the 192-bit token with Android Keystore AES-GCM.
   - Existing plaintext tokens migrate in place: ciphertext is committed before the legacy preference is removed, preserving the same token and existing paired-client configuration.
   - Imported tokens use the encrypted store too. If the old Keystore entry is unusable, an explicit user-initiated import can rotate that entry and re-encrypt the supplied token; ordinary reads never silently rotate credentials.
   - The live-session dashboard now handles Keystore read failure without crashing and leaves the explicit import path available.
   - Android instrumentation tests were added for migration, import and plaintext absence. These tests have not yet been executed in a device/emulator run.

4. **Remote AI provider endpoints could be configured as HTTP.**
   - AiProviderHttpClient now validates the endpoint before opening a connection or attaching the provider credential.
   - HTTPS is required for remote providers; HTTP is limited to localhost, 127.0.0.1 and ::1.
   - URLs containing embedded credentials, query strings or fragments are rejected.
   - MainActivity validates provider URLs before saving configuration.
   - JVM regression tests cover remote cleartext rejection, loopback allowance and unsafe URL forms. These tests have not yet been executed by CI.

5. **Capability refresh could block the UI.**
   - MainActivity and the legacy native workspace now initialize/refresh the capability runtime on worker threads and return UI updates to the main thread.
   - The primary control center already uses guarded asynchronous refresh and exposes the last refresh error/status.

6. **Documentation drift was corrected.**
   - Root and Android README now describe the current Buildkite pipeline rather than a missing GitHub Actions/CircleCI workflow.
   - The docs no longer claim an Android 16 emulator smoke test is part of the current pipeline.
   - Authorization wording now distinguishes per-action local-AI approval from persistent paired-client touch consent.
   - System map and native capability documentation reflect the current AI connection/chat separation.

- Disabling high-privilege mode now revokes all dependent one-shot/persistent grants (paired touch, paired voice, paired BLE export and local-AI intents), so re-enabling high privilege cannot silently reactivate previously granted operations.

## Current verification state

- Current pipeline definition: `.buildkite/pipeline.yml`.
- Pipeline steps: Python bridge unit tests, Android JVM unit tests, Android lint, debug APK assembly.
- The current pipeline definition does not include Android emulator smoke tests.
- The branch does not contain a GitHub Actions workflow for Android APK builds.
- A CircleCI status previously reported that no project configuration was found. This is an external CI configuration error, not a Kotlin/Gradle diagnostic.
- A successful Buildkite run for the latest branch state has not been independently confirmed. No APK from this pass is declared verified or deliverable.
- PairingStore instrumentation tests and the new JVM provider-policy tests are committed as source but remain unexecuted until a runner/device test runs them.
- No Redmi K80 / Android 16 physical-device test is claimed.

## Remaining work

### Blocking delivery
1. Obtain a successful Buildkite run for the latest branch head.
2. Verify the uploaded APK's `BUILD-INFO.txt` commit matches the branch head and verify `SHA256SUMS`.
3. Only then provide a new APK download artifact.

### Further source and runtime validation
1. Add/execute tests for loopback bridge authentication, malformed requests, client limits and revocation.
2. Exercise MediaProjection start/stop/revocation, encoder failure, socket reconnect and repeated service teardown.
3. Exercise accessibility-service revocation and gesture timeout behavior on an Android emulator/device.
4. Verify Android Keystore migration and imported-token continuity on a real upgrade path.
5. Review the legacy `FaarHomeActivity`: the primary launcher is `FaarControlCenterActivity`, and the older workspace remains in the project/manifest. It has not been deleted or silently redirected.
6. Collaboration implementation remains separate from AI connection and ordinary chat, and is exposed through a dedicated home-dashboard workspace card. Its execution/history remains owned by CollaborationActivity.

## Preservation rules

No project files, features, pages, CI definitions or old packages were deleted in this pass. Existing working code was preserved; changes were limited to the issues described above.

## Additional BLE lifecycle fixes

- GATT service-discovery timeout now invalidates the active session generation through the shared cleanup path, rather than only marking the connection disconnected. This prevents callbacks from the timed-out connection from being treated as current during a later reconnect while retaining the last user-collected snapshot.
- A synchronous exception while creating a GATT connection now invalidates the just-created session generation, closes any partially assigned GATT handle, and reports that the connection state was released.
- These are source changes only. The latest Buildkite pipeline and physical-device BLE behavior still require validation.

## AI chat and collaboration follow-up

- Attachment staging expiry is now checked immediately before sending, not only when the Activity resumes. This prevents an attachment held in the foreground for more than the 10-minute in-memory TTL from being sent without first being cleared and reselected.
- Collaboration result labels now map the Anthropic provider to the user-facing name “Claude”.
- These changes have not yet been run through the Android build or on physical devices.

- **Chat UI smoke-test assertion drift:** the instrumentation test still expected the old “模型设置” label after the UI had been renamed to “模型接入”. Updated the assertion to the current visible label. This is a test-source correction; it has not yet been executed on an emulator.

## Projection-session teardown follow-up

- **Paired command bridge outlived the screen-capture session:** BridgeServer.start() was called by ProjectionService, but the service teardown path did not call the already-implemented BridgeServer.stop(). Stopping screen capture could therefore leave the authenticated loopback command listener alive for the remainder of the app process.
- ProjectionService.onDestroy() now stops the paired command bridge on every teardown path, including user stop, MediaProjection revocation, encoder failure and service startup failure. A stop failure is recorded without preventing the remaining codec/socket cleanup.
- This closes the lifecycle ownership gap in source. Repeated start/stop, revocation and authenticated command rejection still require runtime tests and device verification.
- Added an Android instrumentation test for authenticated loopback command-bridge status requests, invalid-token rejection, request-ID preservation, and clean stop behavior. The test temporarily isolates the runtime/voice preferences and restores their previous values. It is committed but not yet executed on an emulator/device.
## High-privilege consent sequencing fix

- Found a latent-consent path: the settings UI previously allowed paired-agent and local-AI grants to be switched on while high-privilege mode was still locked. Those stored grants could become effective later when the user unlocked high privilege, without revisiting the individual consent switches.
- The settings UI now blocks enabling every high-privilege-dependent grant until high-privilege mode is unlocked. Unlocking also resets any grants left over from the pre-unlock state, requiring a fresh, separate opt-in after the disclosure. Existing app-owned TTS initialization is left untouched.
- This is a source-level policy/UI fix; the Android instrumentation suite and device behavior still need execution.
## Snapshot decoder lifecycle and readiness follow-up

- FrameSnapshotBridge.configure(), offer(), stop(), and start() now share the same monitor. This prevents the encoder thread from queueing/dequeuing against a MediaCodec decoder while service teardown concurrently stops/releases that decoder. Snapshot decoding remains auxiliary and does not block the primary H.264 path beyond the existing non-blocking codec buffer operations.
- The bridge exposes decoder readiness only after AVC decoder configuration and start succeed; teardown and configuration failure clear it. ProjectionService no longer reports JPEG snapshots as available merely because the ImageReader/socket listener started; it reports availability only after the decoder is ready.
- This corrects a misleading capability status and closes a decoder use-after-release race at source level. Encoder/decoder behavior, concurrent stop, and snapshot delivery still need emulator/device execution.
- A runtime exception from the auxiliary snapshot decoder now clears the ready flag and releases the failed decoder instance. The H.264 encoder/stream continues independently, and the command bridge status no longer reports snapshot readiness after a decoder failure.
## Consent UI state feedback

- The per-capability consent switches now update their adjacent “已允许/未允许” text immediately after confirmation, cancellation, or revocation. Previously the switch thumb could change while the status text remained stale until the page was reopened.
- This is a UI consistency fix; the confirmation and permission gates remain unchanged.
## Projection encoder lifecycle hardening

- Encoder startup now retains the newly created MediaCodec and input Surface in local/owned references before subsequent setup steps. If configuration, start, or VirtualDisplay creation fails, partial resources are stopped/released rather than being lost inside a throwing Kotlin apply block.
- Thermal bitrate updates and encoder dequeue/output-buffer processing now share a codec lock with teardown. The encoder dequeue wait is bounded to 100 ms, allowing service teardown to wait for an in-flight codec operation without the previous 10-second dequeue window. Output-buffer processing/release failures are audited and stop the service instead of silently killing the drain thread while the UI continues to report capture as active.
- Teardown now marks capture stopped, closes the display/projection, and serializes codec stop/surface release/codec release. These source-level lifecycle changes still require repeated start/stop, MediaProjection revocation, thermal transitions, and OEM device tests.
## Accessibility gesture outcome safety

- Accessibility gestures now distinguish `COMPLETED`, `NOT_DISPATCHED`, and `UNKNOWN`. A callback cancellation, a wait timeout, or an exception after dispatch is attempted is treated as an unknown outcome, because Android may already have applied part or all of the gesture.
- The paired command bridge now returns `outcome=unknown` and `retrySafe=false` rather than a plain failure for uncertain gestures. The local native capability adapter returns `TIMED_OUT` with the same reconciliation metadata.
- CapabilityTaskEngine now propagates adapter-reported unknown outcomes and halts subsequent task/batch dispatch, not only timeouts generated by its own worker wrapper. Added a JVM regression test that simulates a gesture adapter timeout and proves the next task is not dispatched.
- This prevents unsafe blind replay at the application orchestration layer. Android gesture callback timing and real device cancellation behavior still require instrumentation/device testing.
- AccessibilityService now clears its active-instance reference on both system unbind and destruction, so permission revocation cannot leave the UI/bridge reporting a stale active service.
- Paired swipe requests now reject non-integral or out-of-range durations instead of silently clamping them to a different gesture. A pure JVM policy helper and regression tests cover omitted defaults, valid boundaries, fractional values, malformed values and invalid types.
- ProjectionService also refreshes the published snapshot-availability flag after each decoder offer, so a decoder that fails during streaming is no longer reported as ready after its initial configuration.
- Encoder and video-listener failures now immediately clear both the internal running flag and the published `ProjectionService.isRunning`/snapshot-ready state before scheduling service teardown. Startup also checks that the encoder is still running before publishing the session as active, closing a fast-failure race during initial startup.
- The command bridge now validates the encrypted pairing credential before binding its listener. A damaged/unavailable Keystore token therefore fails bridge startup visibly instead of leaving a socket that appears healthy but cannot authenticate any request.
## Collaboration timeout and connection ownership follow-up

- Found a late-dispatch race in the two-round collaboration workflow: a worker that had not yet started when the 120-second deadline fired could still create a provider connection afterward, because timeout handling disconnected only the connections already present in a global set.
- Active connections are now keyed by session, round, and provider. Each worker verifies that its exact in-flight marker still belongs to the active session both before creating a connection and immediately after registering it. Timeout handling cancels only the corresponding pending provider requests; replacing a session disconnects its old connections, and Activity teardown closes all remaining connections.
- Request-body construction is now inside the connection cleanup scope, so malformed Gemini content or other request-building failures cannot leave a registered connection behind.
- This prevents expired or superseded collaboration jobs from starting late API calls and reduces accidental duplicate provider charges. Network race behavior still needs execution under tests and device conditions.
## Native capability adapter wait bounds

- Review found that refresh/unregister had bounded adapter-lock waits, but direct `invoke()` and `approve()` still used an unbounded lock acquisition. A stuck platform adapter could therefore leave a later direct caller waiting indefinitely.
- Invocation and approval now wait at most two seconds for the adapter lock. A busy invocation returns `NOT_STARTED` with `ADAPTER_BUSY`; an interrupted wait restores the thread interrupt flag and returns a non-dispatched result. Approval fails explicitly rather than issuing a receipt while another operation owns the adapter.
- Added a JVM regression test proving a second invocation returns the bounded busy result while the first adapter call remains blocked.
## Shared TTS ownership correction

- The settings page previously called `VoiceOutputEngine.shutdown()` when revoking paired-agent voice consent, disabling high privilege, or turning off the FAAR master switch. The engine is explicitly shared by local AI tools and paired-agent output, so destroying it for a paired-agent-only permission change could interrupt unrelated local AI voice use and force unnecessary reinitialization.
- These revocation paths now stop active speech but keep the app-owned TTS engine alive. The paired bridge still checks the master/high-privilege/voice-consent gates before every paired-agent voice action.
- A further gesture race was closed: if the main-thread dispatch runnable remained queued longer than the caller's three-second wait, it could previously execute after the caller had already received an unknown result. The dispatch boundary and timeout now coordinate; if dispatch has not begun when the wait expires, the queued runnable is marked expired and cannot perform a late tap/swipe. If Android dispatch has already begun, the result remains explicitly unknown and non-retry-safe.
- The same queued-work timeout guard now applies to accessibility UI-tree snapshots: if the main-thread read has not begun by the 2.5-second deadline, the queued runnable expires and does not inspect the active window later.
- AI tool wrappers now preserve the `ADAPTER_BUSY` reason when approval cannot acquire a busy adapter, instead of misreporting the condition as a missing Android permission. This keeps the UI/model response aligned with the new bounded lock behavior.
- Gesture timeout classification now distinguishes a runnable that expired before dispatch (known `NOT_DISPATCHED`, safe to retry) from a gesture whose Android dispatch call had already begun (unknown, do not retry). This avoids both late actions and unnecessary unknown-outcome warnings when the gesture never left the queue.
- Accessibility UI-tree redaction now explicitly recognizes numeric PIN/password input types and web/visible text-password variations in addition to `AccessibilityNodeInfo.isPassword`. Editable fields remain fully redacted as before.
- Task approval-provider exceptions are no longer collapsed into a null approval (which looked like user denial). They now return `APPROVAL_PROVIDER_FAILED`, explicitly state that no operation was dispatched, and have a JVM regression test.
## Paired-agent consent revocation race closure

- Paired voice and BLE export previously checked consent before doing work, but settings could revoke consent between the check and the side effect. The final paired voice queue operation and BLE snapshot acquisition now execute under the same policy monitor used by consent updates.
- BLE export keeps that monitor through the response socket write and rechecks consent immediately before sending; if consent was revoked after snapshot creation, the payload is discarded and a denial response is sent instead.
- Accessibility gesture dispatch now serializes its final policy check and Android dispatch call with the same monitor. The primary settings page and retained legacy workspace both update paired automation/voice consent under that monitor; voice revocation stops queued speech without destroying the shared TTS engine.
- This closes the known check-then-act window for paired touch, voice and BLE export at the app boundary. Android-side in-flight gesture behavior and socket revocation timing still need instrumentation/device testing.
- The retained legacy workspace now displays paired automation/voice switches according to effective master/high-privilege gates and blocks new paired grants until high privilege is unlocked, matching the primary settings page.
## Final consent-state presentation pass

- The primary settings page now renders each consent switch from its effective state (stored grant plus active FAAR master and high-privilege gates), rather than showing a saved-but-inactive legacy grant as currently allowed.
- The retained legacy workspace also reflects effective master/high-privilege state and blocks new paired grants while high privilege is locked. All paired consent mutation paths remain serialized with command execution and revocation.
