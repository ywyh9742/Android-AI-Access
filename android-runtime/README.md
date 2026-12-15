# FAAR Android Runtime

Independent Android application prototype for Feiyu Android Agent Runtime.

## Implemented in this source snapshot
- User-approved Android MediaProjection capture.
- Hardware AVC/H.264 encoder using a virtual display and MediaCodec surface.
- Framed H.264 access units streamed over a loopback TCP socket on 127.0.0.1:18765.
- AccessibilityService registration and gesture-dispatch primitive, gated by the user's explicit Android Settings authorization.
- No ADB, root, Shizuku, USB debugging, or developer-options dependency.

## Important boundaries
- This is a prototype, not a validated release APK.
- The TCP protocol is documented in PROTOCOL.md. It is local-only and has no LAN exposure or remote command API yet.
- Touch dispatch is currently an in-process Android primitive; the authenticated AI/DSH command bridge is not yet wired.
- No device test has been performed. Cloud CI compilation is the next gate; Android-version/vendor behavior still needs later validation.
- MediaProjection consent is required each capture session by Android design.

## Build
GitHub Actions workflow: `.github/workflows/faar-android-apk.yml`.
It builds `app-debug.apk` and uploads it as a workflow artifact. Debug APK is for engineering verification, not Play Store distribution.
