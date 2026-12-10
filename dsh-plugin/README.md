# SkyPilot — DSH bundle

SkyPilot adds a small, supervised Android screen-control toolset to DSH. It uses an already paired ADB connection; it does not install a companion APK.

## Tools

- `skypilot_device_status` — check ADB and authorized devices.
- `skypilot_connect` — connect to an endpoint that has already been paired.
- `skypilot_capture_screen` — capture a PNG and attach it to the tool result for vision-capable models.
- `skypilot_tap` — tap a pixel coordinate.
- `skypilot_swipe` — perform one bounded swipe.

## Android setup

1. Enable Developer options and Wireless debugging on the Android device.
2. In the Wireless debugging page, use **Pair device with pairing code**.
3. Run `adb pair HOST:PAIR_PORT PAIRING_CODE` in the same environment where DSH can reach the ADB executable. The pairing port is not the connect port.
4. Return to the Wireless debugging page and note the separate IP address and port shown for the device connection.
5. In DSH, call `skypilot_connect` with that connection endpoint, then call `skypilot_device_status`.

If DSH cannot find ADB, set `SKYPILOT_ADB` to the executable path. If multiple devices are connected, set `SKYPILOT_DEVICE_SERIAL` to the intended serial.

## Input lock

Screen capture is read-only. Touch input is locked by default. To deliberately unlock it, set `SKYPILOT_ALLOW_INPUT=1` in the DSH process environment and restart that profile. Remove the variable to lock input again.

The tools validate coordinates against the current screen size and limit swipe duration to five seconds. They do not implement an autonomous movement loop. A vision-capable model must inspect a fresh screenshot before planning each action; text-only models cannot visually interpret the attached frame.

## Important limitations

- This bundle does not request Android Accessibility or MediaProjection permissions. It relies on Android Wireless debugging / ADB authorization instead.
- The Android device must be reachable from the machine running DSH. Same-phone localhost ADB may work when DSH and the ADB server share the Android network namespace; this must be tested on the target setup.
- Some games render their world through GPU surfaces and expose little or no accessibility tree. SkyPilot therefore uses screenshots for visual interpretation.
- Android may disconnect Wireless debugging, suspend the DSH process, or block input while the screen is locked.
- Game automation may be restricted by the game's current terms and may risk account penalties. Check the current rules before enabling input; test only with an account you are prepared to lose.
- This plugin cannot guarantee safe navigation, detect every hazard, or operate unattended.

## Install

Download the `.tgz` artifact from the repository's GitHub Actions run, extract the downloaded artifact ZIP if GitHub wraps it, then install the actual tarball:

```sh
dsh plugin --profile <your-profile> add ./dsh-skypilot-0.2.0.tgz
```

Restart DSH with the same profile after installation.
