# SkyPilot DSH plugin — planned component

This directory is a documented placeholder, not a functioning plugin.

Before implementation, inspect the exact DSH/Cordis version and plugin API available in the target installation. Do not guess lifecycle hooks, tool registration APIs, model-call interfaces, or package metadata.

Planned responsibilities:

- pair with an explicitly authorized Android companion;
- receive selected frames over an authenticated transport;
- pass frames and context to the configured vision model;
- validate model output against a strict action schema;
- send bounded actions to the companion and receive execution results;
- provide pause/stop controls and session status.

Security requirements: no public unauthenticated listener; explicit pairing and revocable credentials; strict coordinate and duration bounds; visible pause/stop control; no raw frame storage by default.
