# Android AI Access

Android AI Access is an Android application and runtime that exposes selected Android-native capabilities to AI through explicit, permission-aware interfaces. Android remains in control of platform permissions; the app exposes only bounded capabilities that are implemented and authorized.

**New here? Start with the [Repository Working Guide](index/WORKING-GUIDE.md).** It explains the architecture, repository layout, task entry points, local build/test workflow, security boundaries and how to resume work without prior chat context.

## Quick entry points

- [Repository Working Guide](index/WORKING-GUIDE.md) — understand the whole repository and start work.
- [Project index](index/README.md) — documentation and navigation.
- [AI work rules](index/AGENTS.md) — constraints for contributors and coding agents.
- [System map](index/ANDROID_AI_ACCESS_SYSTEM_MAP.md) — UI ownership, capability and integration boundaries.
- [Implementation status](index/IMPLEMENTATION_STATUS.md) — documented feature status and limitations.
- [Complete file catalog](index/FILE-CATALOG.md) — find any tracked file by path and purpose.
- [File relationship/history index](index/FILE-RELATION-INDEX.md) — related source, tests, records and Git history.
- [Android project](development/android/) — complete Gradle application.
- [Build and validation](development/android/BUILDING.md) — local validation and CI behavior.

## Core architecture

```text
Android OS APIs → native adapters → capability bus and policies
                                  ├→ in-app AI runtime
                                  └→ authenticated local client bridge
```

AI providers supply reasoning; Android AI Access supplies controlled Android interfaces. External clients are optional consumers and cannot grant themselves Android permissions or bypass app authorization.

## Repository areas

- `development/android/`: complete Android app source, resources, tests and project-specific build scripts.
- `config/`: repository-level CI and build environment configuration.
- `tools/`: standalone developer and analysis utilities.
- `experiments/`: research and proposals, not proof of implementation.
- `fixes/`: engineering audit and repair records.
- `index/`: architecture, status, onboarding and file indexes.
- `insurance/` and `release/`: archived artifacts, integrity evidence and build provenance.

## Validate changes

From the repository root, with JDK 17+, Android SDK 36/build-tools 36.0.0 and Python 3 available:

```sh
./development/android/ci/run-local-validation.sh
```

This runs Python bridge tests, Android JVM tests, lint and debug APK assembly. It does not replace emulator or physical-device validation. See [BUILDING.md](development/android/BUILDING.md).
