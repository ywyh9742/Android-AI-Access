# SkyPilot — DSH bundle

This directory is the root of the distributable DSH bundle.

## Package contents

- `package.json` — npm metadata and DSH bundle declaration.
- `cordis.patch.yml` — inserts the plugin into a DSH profile.
- `index.js` — DSH plugin entry point.

## Build

Run from this directory:

```bash
npm pack
```

The resulting `.tgz` can be installed into a profile:

```bash
dsh plugin --profile <your-profile> add ./dsh-skypilot-0.1.0.tgz
```

Restart DSH with the same profile after installation.

## Current implementation status

This is a minimal loadable-plugin scaffold, not an autonomous game controller. A DSH bundle alone cannot obtain Android screen-capture or Accessibility permissions. Screen observation and touch execution would require a separately authorized device-control bridge; this repository intentionally contains no Android application.

Future features must be implemented against verified DSH APIs and must expose clear user-controlled pause and stop behavior.
