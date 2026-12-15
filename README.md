# Feiyu Android Agent Runtime (FAAR)

**A DSH plugin that gives an AI agent visual access to an Android device and a guarded way to control it.**

FAAR is the Android screen-observation and device-control layer for DSH. It records short MP4 screen segments, extracts timestamped frames for the active DSH agent to understand motion and screen changes, performs bounded touch actions when explicitly enabled, and records again to verify the result.

## First-stage scope

The initial integration focuses on one reliable loop:

1. Record a short MP4 segment of the Android screen.
2. Extract timestamped frames from the video and provide them to the DSH agent through its supported image path.
3. Let the configured vision-capable model interpret the screen and choose an action.
4. Execute a bounded tap or swipe only when input has been explicitly unlocked.
5. Record a fresh video segment so the agent can verify what changed.

Video-first standalone observation uses an already-authorized ADB connection and FFmpeg on the DSH host. DSH currently accepts image attachments rather than native video, so FAAR records MP4 and submits timestamped extracted frames; this is not zero-latency live video input. One-shot screenshots remain available as a fallback. FAAR can also delegate to the existing `dsha-computer-use-android` tools when they are installed and registered in the same DSH agent session. That optional route is an integration with an existing plugin; this repository does **not** claim to bundle or replace that plugin.

## What is included

- Android ADB device discovery and Wireless debugging connection.
- Short MP4 screen recording through Android `screenrecord`.
- FFmpeg extraction of timestamped frames, attached as PNGs for DSH visual analysis.
- One-shot screenshot capture and a background screenshot observer as fallback tools.
- Bounded tap and swipe tools with screen-coordinate validation.
- Explicit input lock/unlock controls; touch input is locked by default.
- Read-only diagnostics for ADB, screenshot capture, PNG handling, and DSH attachment compatibility.

The video path requires FFmpeg on the DSH host (`FAAR_FFMPEG` can select its executable). The package does not include a separate Android APK, start a separate AI model, or require a cloud account. The model used is the one already configured in DSH. The current DSH attachment contract accepts images rather than native video, so this is video-sourced temporal perception, not a zero-latency native video stream.

## Install

FAAR is distributed as a standard DSH plugin bundle (`.tgz`), not as an APK. Download the package asset from the repository's Releases page, then install it into the intended DSH profile:

```sh
dsh plugin --profile <your-profile> add /absolute/path/to/feiyu-android-agent-runtime-<version>.tgz
```

Restart that DSH profile after installation or update. Because this repository is private, you must be signed in to an account that has repository access to obtain private release assets.

## Connect Android

1. Enable Developer options and Wireless debugging on Android.
2. Pair ADB from the environment where DSH runs, using the pairing-code port:
   `adb pair HOST:PAIR_PORT PAIRING_CODE`.
3. Connect using the separate Wireless debugging device port with the FAAR connection tool.
4. Confirm the device is authorized and online before capturing the screen.

The ADB executable and FFmpeg must be available to the DSH process. Set `FAAR_ADB` or `FAAR_FFMPEG` if either is not on `PATH`, and `FAAR_DEVICE_SERIAL` if more than one device is connected. These are the current FAAR environment-variable names; the former SkyPilot-prefixed names are not supported.

## Safety

- Touch input is locked by default. Unlock it only when the device owner explicitly intends to allow control.
- Coordinates are checked against the current screen dimensions.
- Prefer short, reversible actions and inspect a fresh screenshot after each action.
- Do not automate purchases, deletion, messages, publishing, account/security changes, or other irreversible actions without direct human supervision.
- FAAR uses the user's ADB authorization and Android's `screenrecord`; it does not request Android Accessibility or MediaProjection permissions.
- Wireless debugging may disconnect, and Android may restrict capture while the screen is locked.

## Compatibility note

All tool identifiers and environment variables use the `faar_*` and `FAAR_*` prefixes. The old SkyPilot identifiers are not retained as aliases; update saved DSH tool references and environment configuration. The product and package name is **Feiyu Android Agent Runtime (FAAR)**.

## Project status

The plugin package and video-sourced Android control path are under active integration. A successful build or simulated test does not prove that the complete screen-read/AI-control/feedback loop works on every device. Host-side DSH installation and real-device validation are still required.
