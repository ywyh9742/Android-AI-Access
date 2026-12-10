# SkyPilot — DSH bundle

SkyPilot is distributed as a standard DSH bundle package. This directory is the package root.

## Current status

This is the first installable bundle scaffold. It registers a small DSH plugin entry so the package can be installed and loaded, but it does not yet read Android screens, call a vision model, pair with a phone, or execute game controls.

## Package layout

```text
dsh-plugin/
├── package.json
├── index.js
├── cordis.patch.yml
└── README.md
```

The package declares `dsh.bundle.patch` in `package.json`; the patch inserts the plugin by its package name.

## Build the distributable

From this directory:

```bash
npm pack
```

This creates `dsh-skypilot-0.1.0.tgz` (or the version declared in package.json).

Install into a DSH profile:

```bash
dsh plugin --profile <your-profile> add ./dsh-skypilot-0.1.0.tgz
```

Restart DSH using the same profile after installation.

## Planned implementation

- Explicit device pairing and revocable authentication.
- Screen-frame transport from an authorized Android capture source.
- Vision-model analysis using the user's configured model.
- Strict action schema and coordinate/duration limits.
- Feedback, pause, and stop controls.

Do not interpret the current scaffold as an autonomous gameplay plugin. Android screen capture and AccessibilityService permissions cannot be granted by a Node.js DSH plugin; an Android-side bridge or another supported control endpoint is required.
