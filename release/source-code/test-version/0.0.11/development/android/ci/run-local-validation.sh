#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
ANDROID_DIR="$ROOT_DIR/development/android"

if ! command -v java >/dev/null 2>&1; then
  echo "Java 17+ is required. Install a JDK and set JAVA_HOME." >&2
  exit 2
fi
JAVA_VERSION="$(java -version 2>&1 | awk -F '"' '/version/ {print $2; exit}')"
JAVA_MAJOR="${JAVA_VERSION%%.*}"
if [ -z "$JAVA_MAJOR" ] || [ "$JAVA_MAJOR" -lt 17 ]; then
  echo "Java 17+ is required; detected: ${JAVA_VERSION:-unknown}" >&2
  exit 2
fi

if [ -z "${ANDROID_HOME:-}" ] && [ -n "${ANDROID_SDK_ROOT:-}" ]; then
  export ANDROID_HOME="$ANDROID_SDK_ROOT"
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
if [ ! -f "$ANDROID_HOME/platforms/android-36/android.jar" ] || [ ! -x "$ANDROID_HOME/build-tools/36.0.0/aapt" ]; then
  echo "Android SDK is incomplete. Install platforms;android-36 and build-tools;36.0.0 with sdkmanager." >&2
  exit 2
fi
if ! command -v python3 >/dev/null 2>&1; then
  echo "Python 3 is required for the bridge unit tests." >&2
  exit 2
fi

if command -v gradle >/dev/null 2>&1 && gradle --version 2>/dev/null | grep -Fq 'Gradle 8.11.1'; then
  GRADLE_CMD=(gradle)
else
  GRADLE_CMD=("$ANDROID_DIR/gradlew")
fi

echo "Running Python bridge tests..."
(cd "$ROOT_DIR/tools/android-analysis/androguard-mcp-bridge" && python3 -m unittest -v test_server)

echo "Running Android unit tests, lint, and debug APK build..."
GRADLE_STATUS=0
"${GRADLE_CMD[@]}" -p "$ANDROID_DIR" --no-daemon --continue \
  :app:testDebugUnitTest \
  :app:assembleDebugAndroidTest \
  :app:lintDebug \
  :app:assembleDebug || GRADLE_STATUS=$?

APK="$ANDROID_DIR/app/build/outputs/apk/debug/app-debug.apk"
if [ -s "$APK" ]; then
  echo "Debug APK available: $APK"
else
  echo "Debug APK was not produced: $APK" >&2
  if [ "$GRADLE_STATUS" -eq 0 ]; then GRADLE_STATUS=1; fi
fi
if [ "$GRADLE_STATUS" -ne 0 ]; then
  echo "One or more Gradle validation tasks failed." >&2
  exit "$GRADLE_STATUS"
fi
echo "Validation complete. Debug APK: $APK"
