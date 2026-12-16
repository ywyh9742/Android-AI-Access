# Feiyu Android Agent Runtime (FAAR)

**Android screen perception and guarded device control for DSH agents.**

FAAR connects DSH to an Android device through an already-authorized ADB Wireless debugging connection. It gives the active DSH agent a way to capture the screen, inspect the returned image, perform explicitly enabled touch actions, and capture again to verify the result. It does not install a companion APK or run a separate AI model.


## Bluetooth research: specialist tools first, AI second

The Bluetooth research workflow is deliberately **not** an LLM-only reverse engineer.

1. Run `faar_bt_toolchain_status` to detect specialist tools on the DSH host.
2. Capture traffic from a device you own or are authorized to test, then pass the local HCI/btsnoop/pcap file to `faar_bt_analyze_capture`.
3. The plugin runs **rardex first** (HCI/L2CAP/ATT/GATT, RFCOMM/SPP, headset profile audit, frame/timeline analysis), then runs **tshark** as an independent packet-analysis pass when available.
4. Only after those parsers finish does the AI receive their reports. It should focus on unresolved fields, cross-report correlation, hypotheses, and planning the next controlled experiment.
5. JADX/apktool and binwalk/Ghidra are detected as optional later-stage tools for user-supplied vendor APKs and firmware images; they are not silently invoked on arbitrary files.

The plugin does not install external tools automatically. On a Linux DSH host, install rardex from its upstream project and make the `rardex` executable available on `PATH`; install Wireshark's `tshark` package for the independent second pass. Tool detection reports what is actually present. If rardex is missing or cannot parse the capture, the tool returns an error rather than pretending the AI performed specialist decomposition.

This first integration analyzes evidence offline. It does not pair with, connect to, write to, or modify a Bluetooth device. Active device control must be a separate, explicitly authorized stage after a protocol is understood and validated.


## First-stage workflow

1. Use `faar_connect` to connect to the paired Android device endpoint.
2. Use `faar_device_status` to confirm that the device is authorized and online.
3. Use `faar_video_analyze` to record a short MP4 segment and extract timestamped frames from the actual video. `faar_capture_screen` remains available for a one-shot still image.
4. The configured DSH vision model interprets the timestamped video-derived frames and decides whether an action is appropriate.
5. After explicit input unlock, use `faar_tap` or `faar_swipe` for a bounded action.
6. Record a fresh video segment and verify the resulting screen state before continuing.

## Video-first observation

`faar_video_analyze` records a real MP4 segment on the Android device using `adb shell screenrecord`, pulls it to the DSH host, extracts timestamped frames with FFmpeg, and submits those frames in chronological order through DSH's supported image-attachment path. Defaults are 4 seconds at 2 fps (8 frames); duration is limited to 2–10 seconds, sampling to 1–4 fps, and each request to at most 12 frames. The temporary MP4 and extracted files are removed after the frames are durably attached.

This is video-sourced temporal observation, not native MP4 model input: the current DSH attachment contract accepts images, not video. The model sees a sequence of frames from a real video segment and can infer motion between them. It is not a zero-latency live video stream. Native continuous video input must wait for DSH/provider video support.

FFmpeg must be installed on the DSH host and available as `ffmpeg` on `PATH`; set `FAAR_FFMPEG` to an alternate executable path.

## Android control backends

The existing `faar_autopilot_start` tool accepts `controlBackend`:

- `adb`: use FAAR's standalone ADB video-capture and touch tools.
- `dsha`: delegate screen and touch operations to the existing `dsha-computer-use-android` tools.
- `auto`: prefer FAAR's video-derived ADB route; fall back to those DSH Android tools only when ADB or FFmpeg is unavailable.

The DSH-native route depends on `dsha-computer-use-android` already being installed and its tools being registered in the same Agent session. FAAR does not bundle that separate plugin or call undocumented private endpoints.

The autonomous loop is an existing optional capability, not a requirement for the first-stage integration. The core purpose of this package is the reusable Android screen-observation and control bridge; game-specific skills and task workflows can be layered on later.

## Screen image handling

Video-derived frames and screenshots are normalized to RGB PNG for DSH image output and bounded to 3.8 megapixels, 8192 pixels per side, and 3.5 MiB. Source decoding is capped at 16 megapixels. Oversized images are proportionally downscaled. The observer verifies its worker process before reporting or stopping it, and plugin unload requests the observer to stop.

Run `faar_full_diagnostic` to perform read-only checks of the Node runtime, ADB availability, FFmpeg availability, authorized device state, screenshot capture, PNG processing, DSH attachment normalization, temporary storage, and input-lock state. A passing simulated test is not a substitute for running this diagnostic in the actual DSH host with a real Android device.

## Touch safety

Touch input starts locked unless `FAAR_ALLOW_INPUT=1` is explicitly set in the DSH process environment. Alternatively, call `faar_input_unlock` only after the device owner has explicitly requested control. The runtime unlock lasts only for the current plugin process. Call `faar_input_lock` to lock input immediately.

Tap and swipe coordinates are validated against the current screen dimensions. Always inspect a recent screenshot before acting, use short reversible gestures, and capture again after each action. Never guess coordinates. Do not use unattended control for purchases, deletion, sending messages, publishing, account/security changes, or other irreversible actions.

## Android setup

1. Enable Developer options and Wireless debugging on Android.
2. Pair ADB using `adb pair HOST:PAIR_PORT PAIRING_CODE` in the environment where DSH can reach ADB.
3. Connect with `faar_connect` using the separate device connection endpoint, not the pairing port.
4. Verify with `faar_device_status`.

Set `FAAR_ADB` if ADB is not on `PATH`. Set `FAAR_DEVICE_SERIAL` when multiple devices are connected. Set `FAAR_FFMPEG` if FFmpeg is not on `PATH`. These are the current FAAR environment-variable names; the former SkyPilot-prefixed names are not supported.

## Install

Download the FAAR `.tgz` package from the repository's Releases page and install it into the intended DSH profile:

```sh
dsh plugin --profile <your-profile> add /absolute/path/to/feiyu-android-agent-runtime-<version>.tgz
```

Restart that DSH profile after updating. No standalone APK is required.

## Limitations and validation status

- Wireless debugging can disconnect; Android may suspend or restrict capture when the screen is locked.
- Video is recorded in short MP4 segments, then sampled into timestamped images because DSH's current model attachment path does not accept native video. Very fast motion between sampled frames may be missed.
- The configured DSH model must support image understanding.
- The DSH-native backend requires the separate Android-control plugin to be installed in the same Agent session.
- Build and simulated tests do not certify real-device behavior, background survival, or long-duration stability. Installation and end-to-end validation on the target DSH host are still required.

## Naming

The package and plugin are named `feiyu-android-agent-runtime` (FAAR). All registered tool IDs use the `faar_*` prefix, and all plugin environment variables use the `FAAR_*` prefix. The old SkyPilot identifiers are not retained as aliases; update any saved DSH tool references and environment configuration.
