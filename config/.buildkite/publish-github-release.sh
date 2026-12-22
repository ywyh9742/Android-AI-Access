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
: "${BUILDKITE_BUILD_NUMBER:?BUILDKITE_BUILD_NUMBER is required}"
: "${BUILDKITE_COMMIT:?BUILDKITE_COMMIT is required}"
: "${BUILDKITE_BRANCH:?BUILDKITE_BRANCH is required}"

VERSION="$(grep -m1 'versionName' "$VERSION_FILE" | cut -d '"' -f 2)"
VERSION_CODE="$(grep -m1 'versionCode' "$VERSION_FILE" | sed 's/[^0-9]//g')"
if [[ -z "$VERSION" || -z "$VERSION_CODE" ]]; then
  echo "Unable to read Android versionName/versionCode." >&2
  exit 1
fi
if (( VERSION_CODE < 6 )); then
  echo "GitHub test release skipped: versionCode $VERSION_CODE predates the 0.2.3 test candidate."
  exit 0
fi

# A unique immutable tag and asset name for every Buildkite build.
TAG="v${VERSION}-test-build-${BUILDKITE_BUILD_NUMBER}"
APK_NAME="Android-AI-Access-${VERSION}-test-build-${BUILDKITE_BUILD_NUMBER}.apk"
TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

cp "$APK" "$TMP_DIR/$APK_NAME"
APK_SHA256="$(sha256sum "$TMP_DIR/$APK_NAME" | cut -d ' ' -f 1)"
BUILD_INFO_SHA256="$(sed -n 's/^apk_sha256=//p' "$BUILD_INFO" | head -n 1)"
if [[ -z "$BUILD_INFO_SHA256" || "$BUILD_INFO_SHA256" != "$APK_SHA256" ]]; then
  echo "BUILD-INFO APK digest does not match the APK bytes; refusing to publish." >&2
  exit 1
fi
(
  cd "$TMP_DIR"
  sha256sum "$APK_NAME" > SHA256SUMS
)
cp "$BUILD_INFO" "$TMP_DIR/BUILD-INFO.txt"

TOKEN="$(buildkite-agent secret get ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN)"
if [[ -z "$TOKEN" ]]; then
  echo "GitHub release token is empty." >&2
  exit 1
fi
auth_args=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28")
release_json="$TMP_DIR/release.json"
status="$(curl -sS -o "$release_json" -w '%{http_code}' "${API}/repos/${REPO}/releases/tags/${TAG}" "${auth_args[@]}")"

if [[ "$status" == "404" ]]; then
  python3 - "$TMP_DIR/release-create.json" "$VERSION" "$TAG" "$BUILDKITE_BUILD_NUMBER" "$BUILDKITE_COMMIT" "$BUILDKITE_BRANCH" "$APK_SHA256" <<'PY'
import json,sys
path,version,tag,build,commit,branch,digest=sys.argv[1:]
body=(f"Android-AI-Access {version} immutable test build.\n\n"
      f"- Buildkite build: #{build}\n- Commit: {commit}\n"
      f"- Branch: {branch}\n- APK SHA-256: {digest}\n"
      "- Automated test build; device installation and startup validation may still be pending.")
json.dump({"tag_name":tag,"target_commitish":commit,"name":f"Android-AI-Access {version} 测试构建 #{build}","body":body,"draft":False,"prerelease":True},open(path,"w"),ensure_ascii=False)
PY
  curl -fsS -X POST "${API}/repos/${REPO}/releases" "${auth_args[@]}" -H "Content-Type: application/json" --data-binary "@$TMP_DIR/release-create.json" -o "$release_json"
elif [[ "$status" == "200" ]]; then
  # Safe retry: reuse only the exact same Buildkite build and commit.
  python3 - "$release_json" "$TAG" "$BUILDKITE_BUILD_NUMBER" "$BUILDKITE_COMMIT" "$APK_SHA256" <<'PY'
import json,sys
r=json.load(open(sys.argv[1]))
tag,build,commit,digest=sys.argv[2:]
body=r.get("body","")
if r.get("tag_name") != tag or f"- Buildkite build: #{build}" not in body or f"- Commit: {commit}" not in body or f"- APK SHA-256: {digest}" not in body:
    raise SystemExit("Immutable release tag already belongs to a different build; refusing to modify it.")
PY
else
  echo "GitHub release lookup failed with HTTP $status." >&2
  cat "$release_json" >&2
  exit 1
fi

RELEASE_ID="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["id"])' "$release_json")"
assets_json="$TMP_DIR/assets.json"
curl -fsS "${API}/repos/${REPO}/releases/${RELEASE_ID}/assets?per_page=100" "${auth_args[@]}" -o "$assets_json"

# Upload only missing assets. Existing assets must match exact local bytes; never delete/replace.
for file in "$APK_NAME" SHA256SUMS BUILD-INFO.txt; do
  expected="sha256:$(sha256sum "$TMP_DIR/$file" | cut -d ' ' -f 1)"
  size="$(wc -c < "$TMP_DIR/$file" | tr -d ' ')"
  existing="$(python3 - "$assets_json" "$file" "$expected" "$size" <<'PY'
import json,sys
assets=json.load(open(sys.argv[1]))
name,digest,size=sys.argv[2:]
matches=[a for a in assets if a.get("name")==name]
if len(matches)>1:
    raise SystemExit(f"Duplicate release assets named {name}; refusing to continue.")
if not matches:
    print("missing")
else:
    a=matches[0]
    if a.get("digest") != digest or str(a.get("size")) != size or a.get("state") != "uploaded":
        raise SystemExit(f"Existing asset {name} differs from this build; refusing to overwrite it.")
    print("verified")
PY
)"
  if [[ "$existing" == "missing" ]]; then
    curl -fsS -X POST "https://uploads.github.com/repos/${REPO}/releases/${RELEASE_ID}/assets?name=${file}" "${auth_args[@]}" -H "Content-Type: application/octet-stream" --data-binary "@$TMP_DIR/$file" >/dev/null
  fi
  curl -fsS "${API}/repos/${REPO}/releases/${RELEASE_ID}/assets?per_page=100" "${auth_args[@]}" -o "$assets_json"
done

# Final delivery gate: all uploaded assets must match local size and SHA-256.
python3 - "$assets_json" "$APK_NAME" "$TMP_DIR" <<'PY'
import hashlib,json,os,sys
assets=json.load(open(sys.argv[1]))
apk_name,tmp=sys.argv[2:]
for name in (apk_name,"SHA256SUMS","BUILD-INFO.txt"):
    matches=[a for a in assets if a.get("name")==name]
    if len(matches)!=1:
        raise SystemExit(f"Expected exactly one uploaded asset named {name}")
    a=matches[0]
    path=os.path.join(tmp,name)
    digest="sha256:"+hashlib.sha256(open(path,"rb").read()).hexdigest()
    if a.get("state")!="uploaded" or a.get("size")!=os.path.getsize(path) or a.get("digest")!=digest:
        raise SystemExit(f"GitHub asset verification failed for {name}")
PY

echo "Published immutable test APK: https://github.com/${REPO}/releases/download/${TAG}/${APK_NAME}"
