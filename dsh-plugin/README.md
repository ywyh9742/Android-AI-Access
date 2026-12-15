# DSH FAAR Android Runtime

A native DeepSeek Harness plugin that exposes FAAR Android screen status and AccessibilityService gestures as model-callable tools. The connector runs in the DSH Node process on the **same Android device**. FAAR binds to loopback only (127.0.0.1); this is not a LAN or remote connector.

## Tools exposed to the agent

- `faar_status`: capture state, AccessibilityService state, H.264 socket state, and received-frame counters.
- `faar_tap`: tap physical screen coordinates through Android AccessibilityService.
- `faar_swipe`: swipe physical screen coordinates through Android AccessibilityService.

Tools are registered through the native DSH `ctx.tools.register(defineTool(...))` API. They are model-callable; control gestures should only be invoked when the agent has a grounded reason to interact. A successful Android gesture callback does not prove that the target app accepted the action.

## Install and configure

The package includes a `dsh.bundle.patch` manifest pointing to `cordis.patch.yml`. Install it into the intended profile with the normal DSH plugin manager. The bundle patch inserts the plugin and its default ports.

Before enabling it, replace the empty `token` value in that profile's `cordis.patch.yml` with the per-install pairing token shown in the FAAR dashboard. Keep the token local; do not commit it, paste it into public chat, or expose the bridge ports outside loopback.

Configuration fields:

- `token`: required FAAR pairing token
- `videoPort`: default `18765`
- `commandPort`: default `18766`
- `commandTimeoutMs`: default `5000`

## Video transport boundary

The plugin consumes FAAR's original framed H.264 access units from TCP 18765 and counts incoming frames. It emits each original frame on the DSH context as `faar/video-frame` with `{ ptsUs, flags, data }`, where `data` is a Node Buffer.

**Important:** this transport is real H.264 video, not screenshots, but this package does not yet decode H.264 into model-readable image attachments or a native video content block. Therefore `faar_status` can confirm DSH is receiving video bytes, but it does not yet give the model visual perception of those frames. That decoder/attachment bridge is the next required integration step. The selected model route must support image input for frame-based perception; generic text-only models cannot inspect the video.

## Build

GitHub Actions runs syntax checks, transport tests, DSH tool-registration tests, npm packaging, and artifact upload.
