#!/usr/bin/env bash
set -euo pipefail

cd /work
echo "Native build architecture: $(uname -m)"
java -version

# Keep the independent Python suite and Android validation running even if
# either one fails, then return the first failing status to Buildkite.
python_status=0
(
  cd tools/android-analysis/androguard-mcp-bridge
  python3 -m unittest -v test_server
) || python_status=$?

cd development/android
chmod +x gradlew

gradle_status=0
./gradlew --no-daemon --build-cache --continue --stacktrace \
  :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug :app:assembleDebug || gradle_status=$?

if [ "$python_status" -ne 0 ]; then
  exit "$python_status"
fi
exit "$gradle_status"
