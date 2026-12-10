# SkyPilot

SkyPilot is a DSH bundle that gives a vision-capable model a supervised Android screen bridge for AI-assisted guidance in Sky: Children of the Light.

**Distribution: standard DSH plugin bundle (`.tgz`). No companion APK is included.**

## Current capabilities

- Detect ADB and authorized Android devices.
- Connect to an already paired Android Wireless debugging endpoint.
- Capture the Android display and attach the PNG to a DSH tool result.
- Perform bounded taps and swipes after the owner explicitly unlocks touch input.

The plugin is a bridge and toolset, not a finished autonomous player. Reliable Sky navigation still needs game-specific visual state recognition, route planning, feedback control, and extensive testing.

## Install and update

Every plugin change is tested and packed automatically. Successful builds publish or refresh a versioned GitHub Release containing the .tgz bundle. Because this repository is private, download the latest release asset while signed in to an account with access, then install it:

```sh
dsh plugin --profile <your-profile> add /absolute/path/to/dsh-skypilot-<version>.tgz
```

Restart DSH with the same profile after installation or update. To update later, download the newer release asset and repeat the command. Build and release are automated; unattended in-app updates are not enabled because they would require DSH to hold GitHub credentials. No access token is bundled.

## Android connection

Enable Android Developer options and Wireless debugging. Pair ADB using the pairing-code port, then connect using the separate device port. The ADB executable must be available to the DSH process.

See [the plugin README](dsh-plugin/README.md) for the exact setup, environment variables, safety lock, and limitations.

## Safety and platform limits

- Touch input is locked unless `SKYPILOT_ALLOW_INPUT=1` is explicitly set in the DSH process environment.
- The bundle does not request Android Accessibility or MediaProjection permissions; it uses the user's ADB authorization.
- Keep the game visible and the screen awake. Android power management and Wireless debugging can interrupt the bridge.
- Check the game's current rules before enabling automation. Unapproved automation may put an account at risk.
