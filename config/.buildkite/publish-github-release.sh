#!/usr/bin/env bash
set -euo pipefail

REPO="ywyh9742/Android-AI-Access"
API="https://api.github.com"
APK="development/android/app/build/outputs/apk/debug/app-debug.apk"
BUILD_INFO="development/android/app/build/outputs/apk/debug/BUILD-INFO.txt"
VERSION_FILE="development/android/app/build.gradle.kts"

if [[ ! -s "$APK" || ! -s "$BUILD_INFO" ]]; then
  echo "Release skipped: APK or build metadata is missing." >&2
  exit 1
fi

VERSION="$(sed -n 's/^[[:space:]]*versionName[[:space:]]*=[[:space:]]*"\([^"]*\)".*/\1/p' "$VERSION_FILE" | head -n 1)"
VERSION_CODE="$(sed -n 's/^[[:space:]]*versionCode[[:space:]]*=[[:space:]]*\([0-9][0-9]*\).*/\1/p' "$VERSION_FILE" | head -n 1)"
if [[ -z "$VERSION" || -z "$VERSION_CODE" ]]; then
  echo "Unable to read Android versionName/versionCode." >&2
  exit 1
fi
if (( VERSION_CODE < 6 )); then
  echo "GitHub test release skipped: versionCode $VERSION_CODE predates the 0.2.3 test candidate."
  exit 0
fi

TAG="v${VERSION}-test"
APK_NAME="Android-AI-Access-${VERSION}-test.apk"
TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

cp "$APK" "$TMP_DIR/$APK_NAME"
(
  cd "$TMP_DIR"
  sha256sum "$APK_NAME" > SHA256SUMS
)
cp "$BUILD_INFO" "$TMP_DIR/BUILD-INFO.txt"
APK_SHA256="$(cut -d ' ' -f 1 "$TMP_DIR/SHA256SUMS")"

TOKEN="$(buildkite-agent secret get ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN)"
if [[ -z "$TOKEN" ]]; then
  echo "GitHub release token is empty." >&2
  exit 1
fi

auth_args=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28")
release_json="$TMP_DIR/release.json"
status="$(curl -sS -o "$release_json" -w '%{http_code}' "${API}/repos/${REPO}/releases/tags/${TAG}" "${auth_args[@]}")"

if [[ "$status" == "200" ]]; then
  RELEASE_ID="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["id"])' "$release_json")"
  python3 - "$TMP_DIR/release-body.json" "$VERSION" "$TAG" "$BUILDKITE_BUILD_NUMBER" "$BUILDKITE_COMMIT" "$BUILDKITE_BRANCH" "$APK_SHA256" <<'PY'
import json,sys
path,version,tag,build,commit,branch,digest=sys.argv[1:]
body=(f"Android-AI-Access {version} test build.\n\n"
      f"- Buildkite build: #{build}\n- Commit: {commit}\n"
      f"- Branch: {branch}\n- APK SHA-256: {digest}\n"
      "- Automated test release; device installation and startup validation may still be pending.")
json.dump({"name":f"Android-AI-Access {version} 测试版","body":body,"prerelease":True},open(path,"w"),ensure_ascii=False)
PY
  curl -fsS -X PATCH "${API}/repos/${REPO}/releases/${RELEASE_ID}" "${auth_args[@]}" -H "Content-Type: application/json" --data-binary "@$TMP_DIR/release-body.json" >/dev/null
elif [[ "$status" == "404" ]]; then
  python3 - "$TMP_DIR/release-create.json" "$VERSION" "$TAG" "$BUILDKITE_BUILD_NUMBER" "$BUILDKITE_COMMIT" "$BUILDKITE_BRANCH" "$APK_SHA256" <<'PY'
import json,sys
path,version,tag,build,commit,branch,digest=sys.argv[1:]
body=(f"Android-AI-Access {version} test build.\n\n"
      f"- Buildkite build: #{build}\n- Commit: {commit}\n"
      f"- Branch: {branch}\n- APK SHA-256: {digest}\n"
      "- Automated test release; device installation and startup validation may still be pending.")
json.dump({"tag_name":tag,"target_commitish":commit,"name":f"Android-AI-Access {version} 测试版","body":body,"draft":False,"prerelease":True},open(path,"w"),ensure_ascii=False)
PY
  curl -fsS -X POST "${API}/repos/${REPO}/releases" "${auth_args[@]}" -H "Content-Type: application/json" --data-binary "@$TMP_DIR/release-create.json" -o "$release_json"
  RELEASE_ID="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["id"])' "$release_json")"
else
  echo "GitHub release lookup failed with HTTP $status." >&2
  cat "$release_json" >&2
  exit 1
fi

assets_json="$TMP_DIR/assets.json"
curl -fsS "${API}/repos/${REPO}/releases/${RELEASE_ID}/assets?per_page=100" "${auth_args[@]}" -o "$assets_json"
for name in "$APK_NAME" SHA256SUMS BUILD-INFO.txt; do
  asset_id="$(python3 - "$assets_json" "$name" <<'PY'
import json,sys
for asset in json.load(open(sys.argv[1])):
    if asset.get("name")==sys.argv[2]:
        print(asset["id"])
        break
PY
)"
  if [[ -n "$asset_id" ]]; then
    curl -fsS -X DELETE "${API}/repos/${REPO}/releases/assets/${asset_id}" "${auth_args[@]}" >/dev/null
  fi
done

UPLOAD_URL="https://uploads.github.com/repos/${REPO}/releases/${RELEASE_ID}/assets"
for file in "$APK_NAME" SHA256SUMS BUILD-INFO.txt; do
  curl -fsS -X POST "${UPLOAD_URL}?name=${file}" "${auth_args[@]}" -H "Content-Type: application/octet-stream" --data-binary "@$TMP_DIR/$file" >/dev/null
done

echo "Published https://github.com/${REPO}/releases/download/${TAG}/${APK_NAME}"
