# FAAR local H.264 stream protocol (prototype)

The Android app starts a loopback-only TCP listener at `127.0.0.1:18765` after the user grants MediaProjection permission. One client may connect at a time.

Each encoded access unit is sent as:
- 8-byte signed big-endian presentation timestamp in microseconds
- 4-byte signed big-endian MediaCodec flags
- 4-byte signed big-endian payload length
- exactly `length` bytes of H.264 data

Codec-configuration buffers are forwarded with their original MediaCodec flags. Consumers must parse the codec config/SPS/PPS and keyframe flags before decoding. This is a raw framed H.264 stream, not WebRTC and not a browser-ready stream.

The listener binds to loopback only; it is intentionally not exposed to the LAN. This keeps the first prototype local to the Android device and avoids silently opening a remote-control port. A future authenticated pairing/transport layer is required before LAN or internet access.

Touch execution is exposed through Android AccessibilityService only after the user explicitly enables it in Android Settings. The current APK prototype does not yet expose a network command endpoint for touch; it is an Android-side execution primitive awaiting the authenticated adapter.
