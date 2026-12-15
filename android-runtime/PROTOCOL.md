# FAAR local video and command protocol

Both TCP listeners bind only to `127.0.0.1` and start after the user grants MediaProjection permission. They are not exposed to Wi-Fi/LAN.

## H.264 video — TCP 18765
Each MediaCodec output buffer is framed by a 16-byte big-endian header: signed 64-bit presentation timestamp in microseconds, signed 32-bit MediaCodec flags, signed 32-bit payload length, then exactly that many H.264 bytes. Codec configuration/SPS/PPS buffers retain their original flags. This is raw H.264, not WebRTC or browser-ready video.

## Authenticated commands — TCP 18766
Enable FAAR AccessibilityService in Android Settings and start screen capture. The dashboard displays a per-install random 192-bit pairing token. Send one UTF-8 JSON object per line; each request must include the token.

```json
{"token":"<pairing-token>","action":"status"}
{"token":"<pairing-token>","action":"tap","x":540,"y":960}
{"token":"<pairing-token>","action":"swipe","x1":500,"y1":1400,"x2":500,"y2":500,"durationMs":350}
```

Coordinates are physical screen pixels from top-left. Swipe duration is clamped to 80–2000 ms. A successful gesture response means Android's AccessibilityService completion callback fired; it does not prove the target app semantically accepted the action. Every command is authenticated. Do not share the token or expose loopback ports through a proxy.

MediaProjection consent is required for each capture session. Touch commands require explicit user enablement of FAAR AccessibilityService.
