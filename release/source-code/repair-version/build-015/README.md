# Build 015 — Repair Version Record

Status: **repair source committed; build and validation pending**.

## Identity

- Project: FAAR (Android AI Access)
- Repair version: Build 015
- Android application version: `0.2.2`
- Android `versionCode`: `4`
- Repository: `ywyh9742/Android-AI-Access`
- Source branch: `fixes/build-015-gradient-drawable-startup-crash`
- Source commit: `694713a39ff3d9a32af61928231248d897131955`
- Pre-repair source baseline: `f8d63c7bb26cb5ce1ea50ddfb4c275933c1f34cc`
- Buildkite build number / job / artifact ID: **pending; no Build 015 build has been confirmed**
- APK, SHA-256 and Buildkite build metadata: **pending**

## Repair summary

Build 014 validation runs #7 and #8 both exposed the same startup rendering crash:

```
java.lang.IllegalArgumentException: needs >= 2 number of colors
at android.graphics.Shader.convertColors
at android.graphics.LinearGradient.<init>
at android.graphics.drawable.GradientDrawable.ensureValidRect
at android.graphics.drawable.GradientDrawable.draw
```

Root cause: `FaarAppearance.kt` used the multi-color `GradientDrawable(orientation, colors)` constructor even when a theme supplied only one color. Android requires at least two colors for that gradient constructor.

The repair preserves multi-color gradients and uses a solid-color `GradientDrawable` when the palette contains fewer than two colors. A fallback fill is used if the palette is empty.

## Source changes

The repair commit sequence on the source line is:

1. `8bb13a48e19d7163cd3644c89d83faef84381ae9` — fix single-color Drawable construction.
2. `2ada4d9c806a595fefd20107741df38e56d770a1` — add Drawable rendering regression coverage.
3. `694713a39ff3d9a32af61928231248d897131955` — set app version to 0.2.2 / versionCode 4.

Changed source files:
- `development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt`
- `development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt`
- `development/android/app/build.gradle.kts`

## Validation record

| Check | Required command / evidence | Status |
|---|---|---|
| Python bridge tests | `python3 -m unittest discover -v -s tools/android-analysis/androguard-mcp-bridge -p "test_*.py"` | Pending |
| Android JVM unit tests | `:app:testDebugUnitTest` | Pending |
| Android lint | `:app:lintDebug` | Pending |
| Debug APK assembly | `:app:assembleDebug` | Pending |
| APK artifact + SHA-256 + BUILD-INFO | Buildkite artifacts | Pending |
| Android emulator / device startup | Separate runtime smoke test | Pending |

The regression test iterates through the appearance styles in light and dark modes and draws the resulting Drawable. It has been committed but **has not yet been executed**. No Build 015 APK has been produced or verified in this record.

## Related Build 014 evidence

- Build 014 validation run #7: [GitHub Actions run 50793584438](https://github.com/ywyh9742/APK-Test-Warning/actions/runs/50793584438)
- Build 014 validation run #8: [GitHub Actions run 50797779442](https://github.com/ywyh9742/APK-Test-Warning/actions/runs/50797779442)
- Both runs used the same test APK source commit `844b1b0`; they are repeat validation runs, not Build 015.
- Build 014 source archive remains at [build-014](../build-014/README.md) and is not modified by this record.

## Archive boundary

This directory currently contains the Build 015 repair record only. It is not yet an immutable full Android source snapshot. The exact source commit is recorded above; a blob-identical source snapshot and binary artifacts must be added only after their identities and contents are verified.

Continue development in `development/android/`. Do not rewrite or replace the Build 014 archive.
