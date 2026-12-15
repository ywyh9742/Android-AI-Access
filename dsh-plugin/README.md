# DSH FAAR Android Runtime connector

Connects the DSH Node process to FAAR on the **same Android device**. FAAR binds only to loopback (127.0.0.1); this is not a LAN or remote connector.

## Configuration

Set the per-install pairing token shown in the FAAR dashboard:

- `token`: required
- `videoPort`: optional, default `18765`
- `commandPort`: optional, default `18766`
- `commandTimeoutMs`: optional, default `5000`

Install the packed package with the normal DSH plugin manager and enable it in the target profile. Never put the pairing token in repository files, public chat, or shared logs.

## Runtime API

The plugin exposes `ctx.faar` to trusted local DSH extensions:

- `ctx.faar.status()`
- `ctx.faar.tap(x, y)`
- `ctx.faar.swipe(x1, y1, x2, y2, durationMs)`
- `ctx.faar.connect()` / `ctx.faar.close()`
- `ctx.faar.videoConnected`, `ctx.faar.framesReceived`, `ctx.faar.lastVideoAt`

It emits `faar/video-frame` on the DSH context. Each event is `{ ptsUs, flags, data }`; `data` is the original H.264 access unit as a Node Buffer. Downstream model adapters must decode or forward H.264 to a compatible video input. This plugin does not turn frames into screenshots and does not claim that an AI model has received the video.

The `faar.status` command reports Android capture, accessibility, socket, and received-frame status. Touch methods are exposed only to trusted local DSH extensions, not as public chat commands.

## Scope

This package establishes the local DSH transport and extension API. It does **not** automatically make every AI model accept video. The selected model adapter must support video input or an explicit real-time frame-ingestion pipeline. MediaProjection and AccessibilityService permissions remain user-controlled.

The package also exports a Koishi `Config` schema for the pairing token and local ports.
