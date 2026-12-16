#!/usr/bin/env bash
# Bounded Android 16 instrumentation smoke run. Kept in a standalone Bash
# script because android-emulator-runner's inline shell wrapper truncated
# compound commands on some runner images.
set +e
RESULT_FILE="${RUNNER_TEMP:-${TMPDIR:-/tmp}}/faar-ci-results.txt"
mkdir -p "$(dirname "$RESULT_FILE")"
timeout --signal=TERM --kill-after=30s 8m gradle --no-daemon --stacktrace -p android-runtime :app:connectedDebugAndroidTest
result=$?
if [ "$result" -eq 0 ]; then
  state="PASSED"
  touch android-runtime/app/build/faar-smoke-passed
elif [ "$result" -eq 124 ] || [ "$result" -eq 137 ]; then
  state="TIMED_OUT"
else
  state="EXIT_$result"
fi
printf 'android16_smoke=%s (exit=%s)\n' "$state" "$result" | tee -a "$RESULT_FILE" >> "${GITHUB_STEP_SUMMARY:-/dev/null}"
exit "$result"
