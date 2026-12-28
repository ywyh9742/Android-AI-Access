# FAAR local video and command protocol

All three TCP listeners bind only to `127.0.0.1` and start after the user grants MediaProjection permission. They are not exposed to Wi-Fi/LAN. The H.264 and JPEG listeners require the per-install 48-character pairing token followed by a newline before sending data; the command listener requires the token inside every JSON-lines request. Tokens are compared in constant time and unauthenticated video/frame connections are closed.

## H.264 video — TCP 18765
After the authentication line, each MediaCodec output buffer is framed by a 16-byte big-endian header: signed 64-bit presentation timestamp in microseconds, signed 32-bit MediaCodec flags, signed 32-bit payload length, then exactly that many H.264 bytes. Codec configuration/SPS/PPS buffers retain their original flags. This is raw H.264, not WebRTC or browser-ready video.

## Latest decoded video frame — TCP 18767
The APK decodes the same continuous H.264 stream with Android MediaCodec and keeps only the newest JPEG frame in memory. After the authentication line, a client receives a 12-byte big-endian header (8-byte capture timestamp in Unix milliseconds, 4-byte JPEG length) followed by the JPEG bytes. Length zero means no decoded frame is available yet. This is a sampled view of the live H.264 stream for image-capable external models, not a replacement for the original video transport. The in-app AI does not consume continuous video: its `screen_recognize_text` tool reads the newest fresh JPEG directly in-process and runs ML Kit Chinese OCR on-device. Every OCR read requires a separate confirmation; only bounded recognized text is returned to the provider, never the screenshot image. If Accessibility node bounds are available, overlapping password/editable regions are excluded on a best-effort basis.

## Authenticated commands — TCP 18766
Enable FAAR AccessibilityService in Android Settings and start screen capture. The dashboard displays a per-install random 192-bit pairing token. It is encrypted at rest with an Android Keystore AES-GCM key; existing plaintext tokens are migrated in place on first access, preserving the paired-client credential. Paired-client tap and swipe are disabled by default; explicitly open **设置 → AI 操作权限** in FAAR and enable **允许 Agent 自动点击与滑动** before a DSH client can execute gestures. The `status` response includes effective `automationAllowed`, the preference-only `automationConsentEnabled`, and `automationBlockReason` (for example `runtime_master_disabled`, `high_privilege_mode_required`, `user_consent_required` or `accessibility_not_enabled`). Tap/swipe return the specific blocking reason instead of implying that every failure is a missing consent switch. Send one UTF-8 JSON object per line; each request must include the token.

```json
{"token":"<pairing-token>","action":"status"}
{"token":"<pairing-token>","action":"tap","x":540,"y":960}
{"token":"<pairing-token>","action":"swipe","x1":500,"y1":1400,"x2":500,"y2":500,"durationMs":350}
```

Coordinates are physical screen pixels from top-left. Swipe duration is clamped to 80–2000 ms. A successful gesture response means Android's AccessibilityService completion callback fired; it does not prove the target app semantically accepted the action. Every command is authenticated. The H.264 and JPEG listeners use the same token handshake. Do not share the token or expose loopback ports through a proxy.

MediaProjection consent is required for each capture session. Touch commands require explicit user enablement of FAAR AccessibilityService, the FAAR runtime master switch, high-privilege mode and the separate paired-automation consent switch. This is a persistent authorization gate, not per-gesture approval: once enabled, a paired client holding the token can send tap/swipe commands without an additional prompt for each gesture. FAAR cannot infer whether a coordinate targets a payment, deletion or message-send control. Enable this only for a fully trusted client and disable it before opening sensitive screens. Turning off high-privilege mode or the FAAR runtime master switch revokes the paired-automation consent; it must be explicitly enabled again.
