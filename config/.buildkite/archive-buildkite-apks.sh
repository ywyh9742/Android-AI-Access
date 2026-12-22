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
  if [[ ( -n "$expected" && "$actual" != "$expected" ) || "$actual" != "$sums_expected" || "$actual" != "$info_expected" ]]; then
    echo "SHA-256 verification failed for Build #$build; refusing to archive." >&2
    echo "  downloaded APK : $actual" >&2
    echo "  configured hash: ${expected:-not separately pinned}" >&2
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
  [[ "$build" =~ ^[0-9]+$ ]] || { echo "Invalid Buildkite build number: $build" >&2; exit 2; }
  artifacts_json="$TMP/build-$build-artifacts.json"
  curl --fail --silent --show-error -H "Authorization: Bearer $BK_TOKEN" "$API/organizations/$ORG/pipelines/$PIPELINE/builds/$build/artifacts?state=finished&per_page=100" -o "$artifacts_json"
  mapfile -t rows < <(python3 - "$artifacts_json" <<'PY'
import json,sys
items=json.load(open(sys.argv[1],encoding="utf-8"))
wanted={"apk":"development/android/app/build/outputs/apk/debug/app-debug.apk","info":"development/android/app/build/outputs/apk/debug/BUILD-INFO.txt","sums":"development/android/app/build/outputs/apk/debug/SHA256SUMS"}
found={k:[] for k in wanted}
for item in items:
    for key,path in wanted.items():
        if item.get("path")==path: found[key].append(item)
missing=[k for k,v in found.items() if len(v)!=1]
if missing: raise SystemExit("Expected exactly one finished artifact for: "+", ".join(missing))
for key in ("apk","info","sums"): print(found[key][0]["job_id"],found[key][0]["id"])
PY
  )
  [[ "${#rows[@]}" -eq 3 ]] || { echo "Build #$build is missing required artifacts." >&2; exit 1; }
  expected=""
  case "$build" in
    70) expected="575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644" ;;
    187) expected="d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f" ;;
    600) expected="8160ed2898e50d8fff0813c77b737125a121117326e40502ecf02cb75d9b638b" ;;
  esac
  archive_one "$build" "$(awk '{print $1}' <<< "${rows[0]}")" "$(awk '{print $2}' <<< "${rows[0]}")" "$(awk '{print $2}' <<< "${rows[1]}")" "$(awk '{print $2}' <<< "${rows[2]}")" "$expected"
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
