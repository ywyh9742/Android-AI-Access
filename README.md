# SkyPilot

SkyPilot is a DSH bundle plugin project for AI-assisted visual guidance in Sky: Children of the Light.

**Primary deliverable: a standard DSH plugin package (.tgz).** It is intended to be installed into a DSH profile with `dsh plugin add`, not installed as a standalone Android app.

> **Development status:** the DSH bundle scaffold is being established. The current package can be installed as a bundle, but vision-model integration, Android screen access, device pairing, accessibility action transport, and autonomous route planning are not implemented yet.

## Repository layout

- `dsh-plugin/` — standard DSH bundle package and packaging workflow.
- `android/` — retained experimental Android companion source from the earlier prototype. It is not the primary deliverable and is not built or distributed by the default workflow.
- `docs/` — architecture notes.

## Package

The GitHub Actions workflow **Build DSH plugin bundle** creates a `.tgz` artifact from `dsh-plugin/`. Download the artifact from the workflow run and install the package into a DSH profile:

```bash
dsh plugin --profile <your-profile> add ./dsh-skypilot-0.1.0.tgz
```

Then restart DSH with the same profile. The exact file name may change with the package version.

## Planned capabilities

1. Connect a user-authorized Android device to DSH.
2. Receive selected screen frames over an authenticated local/network transport.
3. Send frames and context to the user's configured vision model.
4. Validate proposed actions against strict bounds before forwarding them.
5. Receive execution feedback and provide pause/stop controls.

## Important limitations and safety

- Installing the DSH bundle alone does **not** grant Android screen-capture or Accessibility permissions.
- Android requires explicit user authorization for MediaProjection and AccessibilityService; a separate local companion or supported device bridge is required.
- The current bundle scaffold does not yet control the game.
- Keep the game in the foreground for any future screen-capture workflow.
- Game automation may be restricted by the game's current terms. Check official rules before using automation on a live account.
- Never expose an unauthenticated device-control endpoint to the public internet.
