# SkyPilot

SkyPilot is an early-stage Android companion + DSH plugin project exploring AI-assisted visual guidance and accessibility controls for mobile games.

> **Status: prototype.** The Android companion source is included. DSH integration and vision-based decision making are not implemented yet. Do not treat this as a finished autonomous gameplay tool.

## Repository layout

- `android/` — Android companion app source (Kotlin).
- `dsh-plugin/` — DSH integration plan; the executable plugin is not implemented yet.
- `docs/` — architecture and security notes.
- `.github/workflows/` — CI workflow for building the Android debug APK.

## Intended runtime flow

1. The user keeps the game in the foreground.
2. The Android companion requests MediaProjection permission and captures frames in a foreground service.
3. A future authenticated connection sends selected frames to the DSH plugin.
4. DSH invokes a configured vision model and receives a structured action proposal.
5. The Android companion validates and executes user-authorized accessibility gestures, then reports the result.

## Important limitations

- Screen capture and AccessibilityService are separate Android capabilities and require explicit user authorization.
- Android and manufacturer battery-management policies may stop background work.
- The prototype does not yet connect to a vision model or DSH, and does not implement autonomous route planning.
- Game automation may be restricted by the game's terms. Check current official rules before using automation in a live account.
- Never expose an unauthenticated control endpoint to the public internet.

## Build the Android prototype

Open `android/` in Android Studio with JDK 17 and Android SDK 35, or run the GitHub Actions workflow named **Build Android companion** to build a debug APK artifact.

The APK has not yet been validated on physical devices. CI compilation and device testing are still required.
