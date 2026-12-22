#!/usr/bin/env bash
set -euo pipefail

# Archive exact historical Buildkite APK artifacts into insurance/ without rebuilding.
# Usage: ARCHIVE_EXISTING_BUILDKITE_BUILDS=70,187 in a Buildkite build.
BUILDS="${1:-${ARCHIVE_EXISTING_BUILDKITE_BUILDS:-}}"
[[ -n "$BUILDS" ]] || { echo "Set ARCHIVE_EXISTING_BUILDKITE_BUILDS (for example: 70,187)." >&2; exit 2; }
ORG="ywyh9742"
PIPELINE="android-ai-access"
REPO="ywyh9742/Android-AI-Access"
API="https://api.buildkite.com/v2"
BK_TOKEN="${ARTIFACTS_READ_TOKEN:-$(buildkite-agent secret get ARTIFACTS_READ_TOKEN 2>/dev/null || true)}"
GH_TOKEN="${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN:-$(buildkite-agent secret get ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN 2>/dev/null || true)}"
[[ -n "$BK_TOKEN" ]] || { echo "Missing Buildkite secret ARTIFACTS_READ_TOKEN (scope: read_artifacts)." >&2; exit 1; }
[[ -n "$GH_TOKEN" ]] || { echo "Missing GitHub secret ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN." >&2; exit 1; }
TARGET_BRANCH="${BUILDKITE_BRANCH:?Run this archive job on the intended target branch.}"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

download_artifact() {
  local build="$1" job="$2" artifact="$3" output="$4"
  local url="https://api.buildkite.com/v2/organizations/$ORG/pipelines/$PIPELINE/builds/$build/jobs/$job/artifacts/$artifact/download"
  # curl forwards Authorization only to the API host; the signed storage URL receives no API token.
  curl --fail --silent --show-error --location \
    -H "Authorization: Bearer $BK_TOKEN" \
    "$url" -o "$output"
  [[ -s "$output" ]] || { echo "Empty artifact download: build #$build / $artifact" >&2; exit 1; }
}

archive_one() {
  local build="$1" job="$2" apk_id="$3" info_id="$4" sums_id="$5" expected="$6"
  local prefix
  printf -v prefix "%03d" "$build"
  local apk="$TMP/Build-$prefix-app-debug.apk"
  local info="$TMP/Build-$prefix-BUILD-INFO.txt"
  local sums="$TMP/Build-$prefix-SHA256SUMS"
  local repo_apk="insurance/Build-$prefix-app-debug.apk"
  local manifest="insurance/Build-$prefix-manifest.json"

  download_artifact "$build" "$job" "$apk_id" "$apk"
  download_artifact "$build" "$job" "$info_id" "$info"
  download_artifact "$build" "$job" "$sums_id" "$sums"

  local actual sums_expected info_expected
  actual="$(sha256sum "$apk" | awk '{print $1}')"
  sums_expected="$(awk 'NR==1 {print $1}' "$sums")"
  info_expected="$(sed -n 's/^apk_sha256=//p' "$info" | head -n 1)"
  if [[ "$actual" != "$expected" || "$actual" != "$sums_expected" || "$actual" != "$info_expected" ]]; then
    echo "SHA-256 verification failed for Build #$build; refusing to archive." >&2
    echo "  downloaded APK : $actual" >&2
    echo "  configured hash: $expected" >&2
    echo "  SHA256SUMS hash: $sums_expected" >&2
    echo "  BUILD-INFO hash: $info_expected" >&2
    exit 1
  fi

  if [[ -e "$repo_apk" ]]; then
    local existing
    existing="$(sha256sum "$repo_apk" | awk '{print $1}')"
    [[ "$existing" == "$actual" ]] || {
      echo "$repo_apk exists with different bytes; refusing to overwrite." >&2
      exit 1
    }
  else
    install -D -m 0644 "$apk" "$repo_apk"
  fi

  local size blob
  size="$(wc -c < "$repo_apk" | tr -d ' ')"
  blob="$(git hash-object "$repo_apk")"
  python3 - "$manifest" "$build" "$repo_apk" "$size" "$actual" "$blob" <<'PY'
import json,sys
path,build,repo_path,size,digest,blob=sys.argv[1:]
data=json.load(open(path))
f=data.setdefault("file",{})
f.update({
  "filename":repo_path.rsplit("/",1)[-1],
  "repository_path":repo_path,
  "planned_repository_path":repo_path,
  "size_bytes":int(size),
  "sha256":digest,
  "git_blob_sha":blob,
  "mirror_status":"archived"
})
v=data.setdefault("verification",{})
v.update({
  "artifact_bytes_downloaded":"passed",
  "local_sha256_recalculation":"passed",
  "sha256_match_buildkite_display":"passed",
  "sha256_match_build_info":"passed",
  "sha256_match_sha256sums":"passed",
  "repository_binary_mirror":"committed_in_git_tree"
})
data["note"]=f"Build #{build} 原始 Buildkite APK 已下载并完成 SHA-256 三方校验，归档于 {repo_path}；未重新编译。"
with open(path,"w") as out:
    json.dump(data,out,ensure_ascii=False,indent=2)
    out.write("\n")
PY
  ARCHIVE_FILES+=("$repo_apk" "$manifest")
  echo "Verified Build #$build: $repo_apk ($size bytes, SHA-256 $actual)"
}

mkdir -p insurance
ARCHIVE_FILES=()
IFS=',' read -r -a requested <<< "$BUILDS"
for raw in "${requested[@]}"; do
  build="$(printf '%s' "$raw" | tr -d '[:space:]')"
  case "$build" in
    70)
      archive_one 70 \
        "01a298af-a5a7-4a78-bb49-a2b89cb77d7f" \
        "01a298b2-fcf0-4334-9b78-a130036f5a9b" \
        "01a298b3-0130-40b4-84f2-0b2dfab781b8" \
        "01a298b3-008a-4525-a9ef-bdca9177eeb8" \
        "575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644"
      ;;
    187)
      archive_one 187 \
        "01a299f4-7750-4712-83fc-0a0af213a74c" \
        "01a299f8-265c-4c4d-b955-ec6b881011e5" \
        "01a299f8-2c1f-4c12-89a9-841fc0530b81" \
        "01a299f8-2b66-432a-b86c-b6d0daa7cfd0" \
        "d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f"
      ;;
    *)
      echo "Unsupported historical build number: $build (supported: 70,187)." >&2
      exit 2
      ;;
  esac
done

python3 config/.buildkite/update-apk-catalog.py
ARCHIVE_FILES+=( "insurance/APK-CATALOG.json" "insurance/APK-CATALOG.md" )

git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add "${ARCHIVE_FILES[@]}"
if git diff --cached --quiet; then
  echo "Requested APKs already exist with matching bytes; no commit required."
  exit 0
fi
git commit -m "archive: mirror historical Buildkite APKs [skip ci]"
AUTH="$(printf 'x-access-token:%s' "$GH_TOKEN" | base64 | tr -d '\n')"
git -c "http.extraheader=AUTHORIZATION: basic $AUTH" \
  push origin "HEAD:refs/heads/$TARGET_BRANCH"
echo "Historical APK archive committed to $TARGET_BRANCH."
