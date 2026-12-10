# SkyPilot

SkyPilot is a DSH bundle that gives a vision-capable model a supervised Android screen bridge for AI-assisted guidance in Sky: Children of the Light.

**Distribution: standard DSH plugin bundle (`.tgz`). No companion APK is included.**

## Current capabilities

- Detect ADB and authorized Android devices.
- Connect to an already paired Android Wireless debugging endpoint.
- Capture the Android display and attach the PNG to a DSH tool result.
- Perform bounded taps and swipes after the owner explicitly unlocks touch input.

The plugin is a bridge and toolset, not a finished autonomous player. Reliable Sky navigation still needs game-specific visual state recognition, route planning, feedback control, and extensive testing.

## Install

Download the `.tgz` file from a successful GitHub Actions run. If the artifact downloads as a ZIP, extract it first. Install the actual tarball:

```sh
dsh plugin --profile <your-profile> add ./dsh-skypilot-0.2.0.tgz
```

Restart DSH using the same profile.

## Android connection

Enable Android Developer options and Wireless debugging. Pair ADB using the pairing-code port, then connect using the separate device port. The ADB executable must be available to the DSH process.

See [the plugin README](dsh-plugin/README.md) for the exact setup, environment variables, safety lock, and limitations.

## Safety and platform limits

- Touch input is locked unless `SKYPILOT_ALLOW_INPUT=1` is explicitly set in the DSH process environment.
- The bundle does not request Android Accessibility or MediaProjection permissions; it uses the user's ADB authorization.
- Keep the game visible and the screen awake. Android power management and Wireless debugging can interrupt the bridge.
- Check the game's current rules before enabling automation. Unapproved automation may put an account at risk.
