# Feiyu Android Agent Runtime (FAAR)

**Android screen perception and guarded device control for DSH agents.**

FAAR connects DSH to an Android device through an already-authorized ADB Wireless debugging connection. It gives the active DSH agent a way to capture the screen, inspect the returned image, perform explicitly enabled touch actions, and capture again to verify the result. It does not install a companion APK or run a separate AI model.

## First-stage workflow

1. Use `faar_connect` to connect to the paired Android device endpoint.
2. Use `faar_device_status` to confirm that the device is authorized and online.
3. Use `faar_capture_screen` for a one-shot screenshot, or `faar_watch_start` and `faar_watch_analyze` for sampled frames.
4. The configured DSH vision model interprets the actual screenshot and decides whether an action is appropriate.
5. After explicit input unlock, use `faar_tap` or `faar_swipe` for a bounded action.
6. Capture a fresh screenshot and verify the resulting screen state before continuing.

The observer defaults to one screenshot per second and a rolling buffer of 12 frames. The interval can be set from 500 to 5000 ms and the buffer from 3 to 30 frames. This is sampled screenshot observation, not a full-frame-rate video stream.

## Android control backends

The existing `faar_autopilot_start` tool accepts `controlBackend`:

- `adb`: use FAAR's standalone ADB observer and touch tools.
- `dsha`: delegate screen and touch operations to the existing `dsha-computer-use-android` tools.
- `auto`: prefer those DSH Android tools when they are available in the active Agent session; otherwise use the standalone ADB route.

The DSH-native route depends on `dsha-computer-use-android` already being installed and its tools being registered in the same Agent session. FAAR does not bundle that separate plugin or call undocumented private endpoints.

The autonomous loop is an existing optional capability, not a requirement for the first-stage integration. The core purpose of this package is the reusable Android screen-observation and control bridge; game-specific skills and task workflows can be layered on later.

## Screen image handling

Screenshots are normalized to RGB PNG for DSH image output and bounded to 3.8 megapixels, 8192 pixels per side, and 3.5 MiB. Source decoding is capped at 16 megapixels. Oversized images are proportionally downscaled. The observer verifies its worker process before reporting or stopping it, and plugin unload requests the observer to stop.

Run `faar_full_diagnostic` to perform read-only checks of the Node runtime, ADB availability, authorized device state, screenshot capture, PNG processing, DSH attachment normalization, temporary storage, and input-lock state. A passing simulated test is not a substitute for running this diagnostic in the actual DSH host with a real Android device.

## Touch safety

Touch input starts locked unless `FAAR_ALLOW_INPUT=1` is explicitly set in the DSH process environment. Alternatively, call `faar_input_unlock` only after the device owner has explicitly requested control. The runtime unlock lasts only for the current plugin process. Call `faar_input_lock` to lock input immediately.

Tap and swipe coordinates are validated against the current screen dimensions. Always inspect a recent screenshot before acting, use short reversible gestures, and capture again after each action. Never guess coordinates. Do not use unattended control for purchases, deletion, sending messages, publishing, account/security changes, or other irreversible actions.

## Android setup

1. Enable Developer options and Wireless debugging on Android.
2. Pair ADB using `adb pair HOST:PAIR_PORT PAIRING_CODE` in the environment where DSH can reach ADB.
3. Connect with `faar_connect` using the separate device connection endpoint, not the pairing port.
4. Verify with `faar_device_status`.

Set `FAAR_ADB` if ADB is not on `PATH`. Set `FAAR_DEVICE_SERIAL` when multiple devices are connected. These are the current FAAR environment-variable names; the former SkyPilot-prefixed names are not supported.

## Install

Download the FAAR `.tgz` package from the repository's Releases page and install it into the intended DSH profile:

```sh
dsh plugin --profile <your-profile> add /absolute/path/to/feiyu-android-agent-runtime-<version>.tgz
```

Restart that DSH profile after updating. No standalone APK is required.

## Limitations and validation status

- Wireless debugging can disconnect; Android may suspend or restrict capture when the screen is locked.
- ADB screenshot sampling is not full-motion video and may be too slow for fast scenes.
- The configured DSH model must support image understanding.
- The DSH-native backend requires the separate Android-control plugin to be installed in the same Agent session.
- Build and simulated tests do not certify real-device behavior, background survival, or long-duration stability. Installation and end-to-end validation on the target DSH host are still required.

## Naming

The package and plugin are named `feiyu-android-agent-runtime` (FAAR). All registered tool IDs use the `faar_*` prefix, and all plugin environment variables use the `FAAR_*` prefix. The old SkyPilot identifiers are not retained as aliases; update any saved DSH tool references and environment configuration.
