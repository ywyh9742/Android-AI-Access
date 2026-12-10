# SkyPilot

SkyPilot is a DSH bundle plugin project exploring AI-assisted visual guidance for Sky: Children of the Light.

**Distribution format: a standard DSH plugin package (`.tgz`).** No Android application or Android project is part of this repository.

## Status

The repository is being rebuilt around the DSH bundle format. The current package is a minimal plugin scaffold; it does not yet capture a phone screen, connect to a vision model, or control the game.

## Build

GitHub Actions runs **Build DSH plugin bundle** and publishes the generated `.tgz` as a workflow artifact.

To build locally:

```bash
cd dsh-plugin
npm pack
```

To install a downloaded package:

```bash
dsh plugin --profile <your-profile> add ./dsh-skypilot-0.1.0.tgz
```

Use the exact filename from the downloaded package, then restart DSH with the same profile.

## Technical boundary

A DSH bundle runs inside the DSH/Node.js environment. It cannot independently request Android MediaProjection or Accessibility permissions, capture another app's screen, or inject Android gestures. Those capabilities require an already-authorized device bridge. The project will not pretend that a DSH-only package can bypass this platform boundary.

Any future game automation must also be checked against the game's current rules. Do not expose device-control endpoints without authentication.
