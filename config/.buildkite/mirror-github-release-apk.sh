#!/usr/bin/env bash
set -euo pipefail

# Mirror an already-published GitHub Release APK into insurance/ without rebuilding.
TAG="${1:?Usage: mirror-github-release-apk.sh <release-tag>}"
REPO="ywyh9742/Android-AI-Access"
API="https://api.github.com"
TOKEN="$(buildkite-agent secret get ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN)"
[[ -n "$TOKEN" ]] || { echo "GitHub token is empty." >&2; exit 1; }

auth=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28")
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

curl -fsS "${API}/repos/${REPO}/releases/tags/${TAG}" "${auth[@]}" -o "$tmp/release.json"
python3 - "$tmp/release.json" "$TAG" <<'PY'
import json,sys
r=json.load(open(sys.argv[1]))
if r.get("tag_name") != sys.argv[2]:
    raise SystemExit("Release tag mismatch")
if not r.get("prerelease") and not r.get("draft"):
    raise SystemExit("Refusing to mirror a non-test release with this script")
assets={a["name"]:a for a in r.get("assets",[])}
for name in ("BUILD-INFO.txt","SHA256SUMS"):
    if name not in assets:
        raise SystemExit(f"Missing required release asset: {name}")
apk=[a for a in assets.values() if a["name"].lower().endswith(".apk")]
if len(apk) != 1:
    raise SystemExit(f"Expected exactly one APK asset, found {len(apk)}")
print(apk[0]["id"])
print(assets["BUILD-INFO.txt"]["id"])
print(assets["SHA256SUMS"]["id"])
PY
mapfile -t ids < <(python3 - "$tmp/release.json" <<'PY'
import json,sys
r=json.load(open(sys.argv[1]))
assets=r.get("assets",[])
apk=[a for a in assets if a["name"].lower().endswith(".apk")]
if len(apk)!=1: raise SystemExit("Expected exactly one APK asset")
for name in (apk[0]["name"],"BUILD-INFO.txt","SHA256SUMS"):
    matches=[a for a in assets if a["name"]==name]
    if len(matches)!=1: raise SystemExit(f"Expected one asset named {name}")
    print(matches[0]["id"])
PY
)
APK_ASSET_ID="${ids[0]}"
INFO_ASSET_ID="${ids[1]}"
SUMS_ASSET_ID="${ids[2]}"

asset_auth=(-H "Authorization: Bearer $TOKEN" -H "Accept: application/octet-stream" -H "X-GitHub-Api-Version: 2022-11-28")
curl -fLsS "${API}/repos/${REPO}/releases/assets/${APK_ASSET_ID}" "${asset_auth[@]}" -o "$tmp/app.apk"
curl -fLsS "${API}/repos/${REPO}/releases/assets/${INFO_ASSET_ID}" "${asset_auth[@]}" -o "$tmp/BUILD-INFO.txt"
curl -fLsS "${API}/repos/${REPO}/releases/assets/${SUMS_ASSET_ID}" "${asset_auth[@]}" -o "$tmp/SHA256SUMS"

EXPECTED="$(sed -n 's/^apk_sha256=//p' "$tmp/BUILD-INFO.txt" | head -n 1)"
ACTUAL="$(sha256sum "$tmp/app.apk" | cut -d ' ' -f 1)"
SUMS_EXPECTED="$(awk 'NR==1 {print $1}' "$tmp/SHA256SUMS")"
[[ -n "$EXPECTED" && "$ACTUAL" == "$EXPECTED" && "$ACTUAL" == "$SUMS_EXPECTED" ]] || {
  echo "APK SHA-256 mismatch; refusing to commit." >&2
  exit 1
}

BUILD_NUMBER="$(python3 - "$tmp/release.json" <<'PY'
import json,sys
body=json.load(open(sys.argv[1])).get("body","")
for line in body.splitlines():
    if line.startswith("- Buildkite build: #"):
        print(line.split("#",1)[1].strip())
        break
else:
    raise SystemExit("Buildkite build number missing from release notes")
PY
)"
SOURCE_COMMIT="$(sed -n 's/^commit=//p' "$tmp/BUILD-INFO.txt" | head -n 1)"
SOURCE_BRANCH="$(sed -n 's/^branch=//p' "$tmp/BUILD-INFO.txt" | head -n 1)"
BUILD_ID="$(sed -n 's/^build_id=//p' "$tmp/BUILD-INFO.txt" | head -n 1)"
[[ "$BUILD_NUMBER" =~ ^[0-9]+$ && "$SOURCE_COMMIT" =~ ^[0-9a-f]{40}$ ]] || {
  echo "Invalid build metadata; refusing to commit." >&2
  exit 1
}
if [[ "$TAG" == *"-test-build-"* ]]; then
  python3 - "$tmp/release.json" "$TAG" "$BUILD_NUMBER" "$SOURCE_COMMIT" "$SOURCE_BRANCH" "$ACTUAL" <<'PY'
import json,sys
release_path,tag,build,commit,branch,digest=sys.argv[1:]
r=json.load(open(release_path))
body=r.get("body","")
if not tag.endswith("-test-build-"+build):
    raise SystemExit("Release tag build number does not match release notes.")
for expected in (f"- Buildkite build: #{build}",f"- Commit: {commit}",f"- Branch: {branch}",f"- APK SHA-256: {digest}"):
    if expected not in body:
        raise SystemExit("Release notes do not match BUILD-INFO/APK identity; refusing to archive.")
PY
fi

BUILD_BRANCH="${BUILDKITE_BRANCH:?BUILDKITE_BRANCH is required}"
TARGET_BRANCH="${ARCHIVE_TARGET_BRANCH:-$BUILD_BRANCH}"
if [[ -z "${ARCHIVE_TARGET_BRANCH:-}" && "$BUILD_BRANCH" != "$SOURCE_BRANCH" ]]; then
  echo "Mirror build must run on the APK source branch ($SOURCE_BRANCH), unless an explicit archive target branch is set." >&2
  exit 1
fi

APK_NAME="Build-$(printf '%03d' "$BUILD_NUMBER")-app-debug.apk"
APK_PATH="insurance/$APK_NAME"
MANIFEST_PATH="insurance/Build-$(printf '%03d' "$BUILD_NUMBER")-manifest.json"
mkdir -p insurance
if [[ -e "$APK_PATH" ]]; then
  EXISTING="$(sha256sum "$APK_PATH" | cut -d ' ' -f 1)"
  [[ "$EXISTING" == "$ACTUAL" ]] || {
    echo "$APK_PATH already exists with a different digest; refusing to overwrite." >&2
    exit 1
  }
else
  cp "$tmp/app.apk" "$APK_PATH"
fi

SIZE="$(wc -c < "$APK_PATH" | tr -d '\n')"
BLOB_SHA="$(git hash-object "$APK_PATH")"
python3 - "$MANIFEST_PATH" "$REPO" "$TAG" "$BUILD_NUMBER" "$BUILD_ID" "$SOURCE_BRANCH" "$SOURCE_COMMIT" "$APK_NAME" "$APK_PATH" "$SIZE" "$ACTUAL" "$BLOB_SHA" "$APK_ASSET_ID" <<'PY'
import json,re,sys
(path,repo,tag,build,build_id,branch,commit,name,repo_path,size,digest,blob,asset_id)=sys.argv[1:]
data={
  "archive":f"Build #{build}",
  "repository":repo,
  "source":{
    "provider":"Buildkite","pipeline":"android-ai-access","build_number":int(build),
    "build_id":build_id,"branch":branch,"commit":commit,"original_filename":"app-debug.apk"
  },
  "release":{"tag":tag,"url":f"https://github.com/{repo}/releases/tag/{tag}","asset_id":int(asset_id)},
  "file":{
    "filename":name,"repository_path":repo_path,"size_bytes":int(size),
    "sha256":digest,"git_blob_sha":blob,"mirror_status":"archived"
  },
  "verification":{
    "release_asset_download":"passed","sha256_match":"passed",
    "build_info_match":"passed","repository_commit":"recorded_in_containing_git_commit"
  },
  "download_url":f"https://github.com/{repo}/releases/download/{tag}/"+name,
  "raw_download_url":f"https://github.com/{repo}/raw/"+branch+"/"+repo_path
}
gradle=open("development/android/app/build.gradle.kts",encoding="utf-8").read()
version_name=re.search(r'versionName\s*=\s*"([^"]+)"',gradle)
version_code=re.search(r'versionCode\s*=\s*(\d+)',gradle)
if not version_name or not version_code:
    raise SystemExit("Unable to determine Android application version from build.gradle.kts")
data["source"]["application_version"]=version_name.group(1)
data["source"]["version_code"]=int(version_code.group(1))
data["application"]={"version_name":version_name.group(1),"version_code":int(version_code.group(1))}
data["catalog_visibility"]=True
data["artifact_kind"]="installable_apk"
data["release_channel"]="test"
with open(path,"w") as f: json.dump(data,f,ensure_ascii=False,indent=2); f.write("\n")
PY

git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
python3 config/.buildkite/update-apk-catalog.py
python3 config/.buildkite/update-apk-archive-docs.py "$MANIFEST_PATH"
git add "$APK_PATH" "$MANIFEST_PATH" insurance/APK-CATALOG.json insurance/APK-CATALOG.md insurance/README.md release/INDEX.md index/IMPLEMENTATION_STATUS.md WORK-LOG.md
if git diff --cached --quiet; then
  echo "APK already mirrored with matching bytes in this checkout; no commit needed."
  exit 0
fi
git commit -m "archive: mirror Build #${BUILD_NUMBER} APK [skip ci]"

AUTH="$(printf 'x-access-token:%s' "$TOKEN" | base64 -w0)"
ARCHIVE_COMMIT="$(git rev-parse HEAD)"
PUSHED=0

# Multiple Buildkite builds can finish concurrently on the same branch.
# Rebase this single-file archive commit onto the latest target branch before pushing.
for attempt in 1 2 3 4 5; do
  git -c "http.extraheader=AUTHORIZATION: basic $AUTH" fetch origin "+refs/heads/${TARGET_BRANCH}:refs/remotes/origin/${TARGET_BRANCH}"
  REMOTE_REF="refs/remotes/origin/${TARGET_BRANCH}"

  if git cat-file -e "${REMOTE_REF}:${APK_PATH}" 2>/dev/null; then
    REMOTE_DIGEST="$(git show "${REMOTE_REF}:${APK_PATH}" | sha256sum | cut -d ' ' -f 1)"
    [[ "$REMOTE_DIGEST" == "$ACTUAL" ]] || {
      echo "$APK_PATH already exists on target branch with a different digest; refusing to overwrite." >&2
      exit 1
    }
    git cat-file -e "${REMOTE_REF}:${MANIFEST_PATH}" || {
      echo "APK exists on target branch but its manifest is missing; refusing to claim success." >&2
      exit 1
    }
    REMOTE_MANIFEST_DIGEST="$(git show "${REMOTE_REF}:${MANIFEST_PATH}" | python3 -c 'import json,sys; print(json.load(sys.stdin)["file"]["sha256"])')"
    [[ "$REMOTE_MANIFEST_DIGEST" == "$ACTUAL" ]] || {
      echo "Existing manifest digest differs from the APK; refusing to claim success." >&2
      exit 1
    }
    echo "APK and matching manifest already exist on target branch."
    exit 0
  fi

  git reset --hard "$ARCHIVE_COMMIT"
  if ! git rebase "$REMOTE_REF"; then
    git rebase --abort || true
    echo "Unable to rebase APK archive commit onto $TARGET_BRANCH; refusing to force-push." >&2
    exit 1
  fi

  if git -c "http.extraheader=AUTHORIZATION: basic $AUTH" push origin "HEAD:refs/heads/${TARGET_BRANCH}"; then
    PUSHED=1
    break
  fi
  echo "Target branch advanced during push attempt $attempt; fetching and rebasing again." >&2
done

if [[ "$PUSHED" -ne 1 ]]; then
  echo "Unable to push APK archive after five branch-update retries." >&2
  exit 1
fi

# Verify the committed APK and manifest from the remote target branch, not only the local checkout.
git -c "http.extraheader=AUTHORIZATION: basic $AUTH" fetch origin "+refs/heads/${TARGET_BRANCH}:refs/remotes/origin/${TARGET_BRANCH}"
REMOTE_REF="refs/remotes/origin/${TARGET_BRANCH}"
REMOTE_DIGEST="$(git show "${REMOTE_REF}:${APK_PATH}" | sha256sum | cut -d ' ' -f 1)"
REMOTE_MANIFEST_DIGEST="$(git show "${REMOTE_REF}:${MANIFEST_PATH}" | python3 -c 'import json,sys; print(json.load(sys.stdin)["file"]["sha256"])')"
if [[ "$REMOTE_DIGEST" != "$ACTUAL" || "$REMOTE_MANIFEST_DIGEST" != "$ACTUAL" ]]; then
  echo "Remote archive verification failed: APK/manifest digest mismatch." >&2
  exit 1
fi

echo "Mirrored and remotely verified $APK_PATH (SHA-256 $ACTUAL) on $TARGET_BRANCH."
