#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
APK="${1:-$ROOT_DIR/development/android/app/build/outputs/apk/debug/app-debug.apk}"
GRADLE_FILE="$ROOT_DIR/development/android/app/build.gradle.kts"
MANIFEST="$ROOT_DIR/development/android/app/src/main/AndroidManifest.xml"
JAVA_SRC="$ROOT_DIR/development/android/app/src/main/java/dev/feiyu/faar"
AAPT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}/build-tools/36.0.0/aapt"

fail() {
  echo "APK identity verification failed: $*" >&2
  exit 1
}

[[ -s "$APK" ]] || fail "APK missing or empty: $APK"
[[ -x "$AAPT" ]] || fail "aapt not found: $AAPT"

EXPECTED_APP_ID="$(sed -nE 's/^[[:space:]]*applicationId[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' "$GRADLE_FILE" | head -n1)"
EXPECTED_VERSION_NAME="$(sed -nE 's/^[[:space:]]*versionName[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' "$GRADLE_FILE" | head -n1)"
EXPECTED_VERSION_CODE="$(sed -nE 's/^[[:space:]]*versionCode[[:space:]]*=[[:space:]]*([0-9]+).*/\1/p' "$GRADLE_FILE" | head -n1)"
[[ -n "$EXPECTED_APP_ID" && -n "$EXPECTED_VERSION_NAME" && -n "$EXPECTED_VERSION_CODE" ]] || fail "could not read applicationId/versionName/versionCode from Gradle"

BADGING="$("$AAPT" dump badging "$APK")"
PACKAGE_LINE="$(printf '%s\n' "$BADGING" | grep -m1 '^package: ' || true)"
LAUNCHER_LINE="$(printf '%s\n' "$BADGING" | grep -m1 '^launchable-activity: ' || true)"
ACTUAL_APP_ID="$(printf '%s\n' "$PACKAGE_LINE" | sed -nE "s/^package: name='([^']+)'.*/\1/p")"
ACTUAL_VERSION_NAME="$(printf '%s\n' "$PACKAGE_LINE" | sed -nE "s/.*versionName='([^']+)'.*/\1/p")"
ACTUAL_VERSION_CODE="$(printf '%s\n' "$PACKAGE_LINE" | sed -nE "s/.*versionCode='([^']+)'.*/\1/p")"

[[ "$ACTUAL_APP_ID" == "$EXPECTED_APP_ID" ]] || fail "APK package $ACTUAL_APP_ID != Gradle $EXPECTED_APP_ID"
[[ "$ACTUAL_VERSION_NAME" == "$EXPECTED_VERSION_NAME" ]] || fail "APK versionName $ACTUAL_VERSION_NAME != Gradle $EXPECTED_VERSION_NAME"
[[ "$ACTUAL_VERSION_CODE" == "$EXPECTED_VERSION_CODE" ]] || fail "APK versionCode $ACTUAL_VERSION_CODE != Gradle $EXPECTED_VERSION_CODE"
[[ "$LAUNCHER_LINE" == *"name='dev.feiyu.faar.FaarHomeActivity'"* ]] || fail "APK launcher is not FaarHomeActivity: $LAUNCHER_LINE"

grep -Fq 'android:name=".FaarHomeActivity"' "$MANIFEST" || fail "source Manifest does not declare the Home launcher"
if grep -Fq 'FaarControlCenterActivity' "$MANIFEST"; then fail "retired control center remains registered in Manifest"; fi
if grep -R -n --include='*.kt' 'FaarControlCenterActivity' "$JAVA_SRC"; then
  fail "retired FaarControlCenterActivity is still referenced by active Kotlin source"
fi
if grep -R -n --include='*.kt' -E '(^|[^0-9])0\.2\.1([^0-9]|$)' "$JAVA_SRC"; then
  fail "stale hard-coded app version 0.2.1 remains in active Kotlin source"
fi

LEGAL="$JAVA_SRC/FaarLegalActivity.kt"
HOME="$JAVA_SRC/FaarHomeActivity.kt"
SESSION="$JAVA_SRC/MainActivity.kt"
CHAT="$JAVA_SRC/AiChatActivity.kt"
grep -Eq 'const val AGREEMENT_VERSION = "[^"]+"' "$LEGAL" || fail "canonical legal version constant missing"
[[ "$(grep -c 'const val AGREEMENT_VERSION' "$LEGAL")" -eq 1 ]] || fail "legal version must have exactly one declaration"
for source in "$HOME" "$SESSION" "$CHAT"; do
  grep -Fq 'FaarLegalActivity.AGREEMENT_VERSION' "$source" || fail "legal entry point does not use the canonical version: $source"
done
grep -Fq 'putString("accepted_version", agreementVersion)' "$LEGAL" || fail "legal acceptance is not persisted"
grep -Fq 'Intent(this, FaarHomeActivity::class.java)' "$LEGAL" || fail "legal acceptance no longer routes to the current Home"
grep -Fq 'BuildConfig.VERSION_NAME' "$JAVA_SRC/McpHttpClient.kt" || fail "MCP client metadata is not using the APK version"
CURRENT_LEGAL="$(sed -nE 's/^[[:space:]]*const val AGREEMENT_VERSION[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' "$LEGAL" | head -n1)"

# A child commit may keep the same app version for documentation-only changes,
# but the parent must be readable and all version identities must be parseable.
GIT=(git -c "safe.directory=$ROOT_DIR")
PARENT="$("${GIT[@]}" rev-parse HEAD^ 2>/dev/null)" || fail "cannot inspect parent commit; refusing to bypass rollback gate"
[[ -n "$PARENT" ]] || fail "parent commit is empty; refusing to bypass rollback gate"

PARENT_GRADLE="$("${GIT[@]}" show "$PARENT:development/android/app/build.gradle.kts" 2>/dev/null || true)"
PARENT_CODE="$(printf '%s\n' "$PARENT_GRADLE" | sed -nE 's/^[[:space:]]*versionCode[[:space:]]*=[[:space:]]*([0-9]+).*/\1/p' | head -n1)"
PARENT_NAME="$(printf '%s\n' "$PARENT_GRADLE" | sed -nE 's/^[[:space:]]*versionName[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' | head -n1)"
PARENT_LEGAL="$("${GIT[@]}" show "$PARENT:development/android/app/src/main/java/dev/feiyu/faar/FaarLegalActivity.kt" 2>/dev/null | sed -nE 's/^[[:space:]]*const val AGREEMENT_VERSION[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' | head -n1)"
CURRENT_LEGAL="$(sed -nE 's/^[[:space:]]*const val AGREEMENT_VERSION[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' "$LEGAL" | head -n1)"

[[ "$PARENT_CODE" =~ ^[0-9]+$ ]] || fail "parent versionCode is missing or invalid; refusing to bypass rollback gate"
[[ -n "$PARENT_NAME" ]] || fail "parent versionName is missing; refusing to bypass rollback gate"
[[ -n "$PARENT_LEGAL" && -n "$CURRENT_LEGAL" ]] || fail "parent/current legal agreement version is missing; refusing to bypass rollback gate"
if (( EXPECTED_VERSION_CODE < PARENT_CODE )); then
  fail "versionCode rollback: current $EXPECTED_VERSION_CODE < parent $PARENT_CODE"
fi

python3 - "$EXPECTED_VERSION_NAME" "$PARENT_NAME" "$CURRENT_LEGAL" "$PARENT_LEGAL" <<'PY'
import re
import sys

def parse_version(label, value):
    match = re.fullmatch(r"(\d+)\.(\d+)\.(\d+)", value)
    if not match:
        raise SystemExit(f"rollback gate cannot parse {label}: {value!r}")
    return tuple(map(int, match.groups()))

current_app, parent_app, current_legal, parent_legal = [
    parse_version(label, value)
    for label, value in zip(
        ("current versionName", "parent versionName", "current legal version", "parent legal version"),
        sys.argv[1:5],
    )
]
if current_app < parent_app:
    raise SystemExit(f"versionName rollback: current {sys.argv[1]} < parent {sys.argv[2]}")
if current_legal < parent_legal:
    raise SystemExit(f"legal agreement version rollback: current {sys.argv[3]} < parent {sys.argv[4]}")
PY

echo "APK identity verified: package=$ACTUAL_APP_ID versionName=$ACTUAL_VERSION_NAME versionCode=$ACTUAL_VERSION_CODE legalVersion=$CURRENT_LEGAL launcher=FaarHomeActivity"
