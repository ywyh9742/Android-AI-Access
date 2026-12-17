#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ANDROID_DIR="$ROOT_DIR/android-runtime"

if ! command -v java >/dev/null 2>&1; then
  echo "Java 17+ is required. Install a JDK and set JAVA_HOME." >&2
  exit 2
fi
JAVA_VERSION="$(java -version 2>&1 | sed -n '1s/.*version "\\([^"]*\\)".*/\\1/p')"
JAVA_MAJOR="$(printf '%s' "$JAVA_VERSION" | sed -E 's/^1\\.([0-9]+).*/\\1/; s/^([0-9]+).*/\\1/')"
if [ -z "$JAVA_MAJOR" ] || [ "$JAVA_MAJOR" -lt 17 ]; then
  echo "Java 17+ is required; detected: ${JAVA_VERSION:-unknown}" >&2
  exit 2
fi

if [ -z "${ANDROID_HOME:-}" ] && [ -d "$HOME/Android/Sdk" ]; then
  export ANDROID_HOME="$HOME/Android/Sdk"
fi
if [ -z "${ANDROID_HOME:-}" ] && [ -d "$HOME/android-sdk" ]; then
  export ANDROID_HOME="$HOME/android-sdk"
fi
if [ -z "${ANDROID_HOME:-}" ] || [ ! -d "$ANDROID_HOME" ]; then
  echo "Android SDK not found. Set ANDROID_HOME to an SDK containing platform android-36 and build-tools 36.0.0." >&2
  exit 2
fi

if command -v gradle >/dev/null 2>&1 && gradle --version 2>/dev/null | grep -q 'Gradle 8\\.11\\.1'; then
  GRADLE_CMD=(gradle)
else
  GRADLE_CMD=("$ANDROID_DIR/gradlew")
fi

echo "Running Python bridge tests..."
python3 -m unittest discover -s "$ROOT_DIR/tools/androguard-mcp-bridge" -p 'test_*.py'

echo "Running Android unit tests, lint, and debug APK build..."
"${GRADLE_CMD[@]}" -p "$ANDROID_DIR" --no-daemon \
  :app:testDebugUnitTest \
  :app:lintDebug \
  :app:assembleDebug

APK="$ANDROID_DIR/app/build/outputs/apk/debug/app-debug.apk"
if [ ! -s "$APK" ]; then
  echo "Gradle completed but the expected APK is missing: $APK" >&2
  exit 1
fi
echo "Validation complete. Debug APK: $APK"
