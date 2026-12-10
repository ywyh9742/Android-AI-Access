# SkyPilot — background Android visual agent tools for DSH

SkyPilot connects DSH to an Android device over an already-authorized ADB Wireless debugging connection. It does not install an APK.

## Main workflow

1. `skypilot_connect` — connect to the paired Android device endpoint.
2. `skypilot_device_status` — verify the device is online.
3. `skypilot_watch_start` — start a detached background screen observer.
4. `skypilot_watch_analyze` — attach the newest sampled frames in chronological order for vision analysis.
5. The vision model interprets the frames and may call `skypilot_tap` or `skypilot_swipe` based on the observed state.
6. `skypilot_watch_status` — inspect capture health and buffered frame count.
7. `skypilot_watch_stop` — stop capture; the last frames remain available for analysis.

The observer defaults to one screenshot per second and a rolling buffer of 12 frames. The interval can be set from 500 to 5000 ms and the buffer from 3 to 30 frames. It runs as a detached Node child process, so it continues after the start tool returns. Capture is sampled PNG screenshots, not a native real-time video stream.

## Touch control and safety

Touch input starts locked unless `SKYPILOT_ALLOW_INPUT=1` is present in the DSH process environment. Alternatively, call `skypilot_input_unlock` after the user explicitly requests device control; this unlock lasts only for the current plugin process. Call `skypilot_input_lock` to lock it immediately. Tap and swipe coordinates are validated against current screen dimensions. Always analyze recent frames before acting, use short bounded gestures, and re-check the screen after each action.

SkyPilot supplies observation and input tools to the DSH agent. It does **not** itself run a separate vision model in the background or guarantee unattended autonomous behavior: the DSH model must be invoked to analyze frames and decide actions. A continuous agent loop requires orchestration by the DSH agent/runtime.

## Android setup

1. Enable Developer options and Wireless debugging on Android.
2. Pair using `adb pair HOST:PAIR_PORT PAIRING_CODE` in the environment where DSH can reach ADB.
3. Connect with `skypilot_connect` using the separate device connection endpoint (not the pairing port).
4. Verify with `skypilot_device_status`.

Set `SKYPILOT_ADB` if ADB is not on PATH. Set `SKYPILOT_DEVICE_SERIAL` when multiple devices are connected.

## Limitations

- Wireless debugging can disconnect; Android may suspend or restrict capture when the screen is locked.
- ADB screenshot sampling is not full-motion video and may be too slow for fast game scenes.
- This plugin does not request Accessibility or MediaProjection permissions.
- Some games restrict automation; check their current rules. No ban-safety guarantee is made.
- Do not use unattended control where an incorrect touch could cause purchases, deletion, account changes, or other irreversible actions.

## Install

The GitHub Actions workflow tests, packs, and publishes a versioned `.tgz` release when plugin files change. Download the newest release asset and install it into the intended DSH profile:

```sh
dsh plugin --profile <your-profile> add /absolute/path/to/dsh-skypilot-<version>.tgz
```

Restart that DSH profile after updating.
