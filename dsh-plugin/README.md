# DSH FAAR Android Runtime

A native DeepSeek Harness plugin that exposes FAAR Android screen status and AccessibilityService gestures as model-callable tools. The connector runs in the DSH Node process on the **same Android device**. FAAR binds to loopback only (127.0.0.1); this is not a LAN or remote connector.

## Tools exposed to the agent

- `faar_status`: capture state, AccessibilityService state, paired-automation authorization, H.264 socket state, and received-frame counters.
- `faar_look`: fetch the newest frame decoded from the continuous H.264 stream and attach it as a durable image for an image-capable model.
- `faar_tap`: tap physical screen coordinates through Android AccessibilityService.
- `faar_swipe`: swipe physical screen coordinates through Android AccessibilityService.

Tools are registered through the native DSH `ctx.tools.register(defineTool(...))` API. They are model-callable; control gestures should only be invoked when the agent has a grounded reason to interact. A successful Android gesture callback does not prove that the target app accepted the action.

## Install and configure

The package includes a `dsh.bundle.patch` manifest pointing to `cordis.patch.yml`. Install it into the intended profile with the normal DSH plugin manager. The bundle patch inserts the plugin and its default ports.

Before using gesture tools, open **设置 → AI 操作权限** in FAAR and enable **允许 Agent 自动点击与滑动**. It is off by default; without this explicit opt-in, `faar_tap` and `faar_swipe` are rejected with `user_consent_required`. This is a session-wide consent switch, not per-gesture approval. Replace the empty `token` value in that profile's `cordis.patch.yml` with the per-install 48-character pairing token shown in the FAAR dashboard. The connector sends this token as a newline-terminated handshake before opening either video or JPEG data, and includes it in every command. Keep the token local; do not commit it, paste it into public chat, or expose the bridge ports outside loopback.

Configuration fields:

- `token`: required FAAR pairing token
- `videoPort`: default `18765`
- `commandPort`: default `18766`
- `framePort`: default `18767`
- `commandTimeoutMs`: default `5000`

## Video transport boundary

The plugin consumes FAAR's original framed H.264 access units from TCP 18765 and counts incoming frames. It emits each original frame on the DSH context as `faar/video-frame` with `{ ptsUs, flags, data }`, where `data` is a Node Buffer. The APK also decodes the same H.264 stream with Android MediaCodec and exposes the newest decoded JPEG frame on loopback TCP 18767. `faar_look` stores that frame through `ctx.attachments` and returns a native image content block to the model.

**Important:** the continuous source remains H.264 video, not a screenshot sequence. `faar_look` samples the newest decoded frame from that stream because current model routes generally accept image blocks rather than a native live-video block. The selected model route must support image input; generic text-only models cannot inspect the frame.

## Build

GitHub Actions runs syntax checks, transport tests, DSH tool-registration tests, npm packaging, and artifact upload. Each `.tgz` artifact is accompanied by a SHA-256 checksum for transfer-integrity verification. A checksum detects accidental corruption but is not a publisher signature; signed catalogue trust and isolated third-party adapter loading remain future work.
