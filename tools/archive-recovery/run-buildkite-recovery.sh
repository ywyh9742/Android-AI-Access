#!/usr/bin/env bash
set -euo pipefail
set +x

: "${ARTIFACTS_READ_TOKEN:?Buildkite secret ARTIFACTS_READ_TOKEN is required}"
: "${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN:?Buildkite GitHub write token is required}"
[[ "${BUILDKITE_BRANCH:-}" == "main" ]] || { echo "Recovery is restricted to main." >&2; exit 2; }
[[ "${BUILDKITE_PIPELINE_SLUG:-}" == "android-ai-access" ]] || { echo "Unexpected pipeline." >&2; exit 2; }

API="https://api.buildkite.com/v2"
ARTIFACTS_API="${API}/organizations/ywyh9742/pipelines/android-ai-access/builds"
ARTIFACT_PATH="development/android/app/build/outputs/apk/debug/app-debug.apk"
mkdir -p insurance
FILES=()

fetch_buildkite_artifact() {
  local build="$1" expected_path="$2" output="$3"
  local expected_id="${4:-}" expected_job="${5:-}"
  local metadata artifact artifact_id job_id artifact_detail url

  metadata="$(curl --fail --silent --show-error \
    --header "Authorization: Bearer ${ARTIFACTS_READ_TOKEN}" \
    "${ARTIFACTS_API}/${build}/artifacts")"
  artifact="$(printf '%s' "${metadata}" | jq -cer \
    --arg path "${expected_path}" --arg id "${expected_id}" --arg job "${expected_job}" \
    '[.[] | select(.path == $path and .state == "finished" and ($id == "" or .id == $id) and ($job == "" or .job_id == $job))] |
     if length == 1 then .[0] else error("Expected exactly one finished artifact match; found " + (length|tostring)) end')"
  artifact_id="$(printf '%s' "${artifact}" | jq -er '.id')"
  job_id="$(printf '%s' "${artifact}" | jq -er '.job_id')"

  # Current Buildkite list endpoints omit download_url. Fetch the single
  # artifact detail using its id + job_id before using its short-lived URL.
  artifact_detail="$(curl --fail --silent --show-error \
    --header "Authorization: Bearer ${ARTIFACTS_READ_TOKEN}" \
    "${ARTIFACTS_API}/${build}/jobs/${job_id}/artifacts/${artifact_id}")"
  url="$(printf '%s' "${artifact_detail}" | jq -er \
    --arg id "${artifact_id}" --arg job "${job_id}" --arg path "${expected_path}" \
    'select(.id == $id and .job_id == $job and .path == $path and .state == "finished") | .download_url')"

  curl --fail --location --retry 3 --retry-all-errors --silent --show-error \
    "$url" -o "$output"
  test -s "$output"
}

download_buildkite() {
  local build="$1" expected="$2" version="$3"
  local output="insurance/Android-AI-Access-${version}-test.apk"
  fetch_buildkite_artifact "$build" "$ARTIFACT_PATH" "$output"
  verify_apk "$output" "$expected" "$version"
}

download_release_asset() {
  local asset_id="$1" expected="$2" version="$3"
  local output="insurance/Android-AI-Access-${version}-test.apk"
  local url="https://api.github.com/repos/ywyh9742/Android-AI-Access/releases/assets/${asset_id}"
  # Use the stable GitHub asset API; it redirects to the actual APK bytes.
  curl --fail --location --retry 3 --retry-all-errors --silent --show-error \
    --header "Authorization: Bearer ${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN}" \
    --header "Accept: application/octet-stream" \
    --header "X-GitHub-Api-Version: 2022-11-28" \
    "$url" -o "$output"
  verify_apk "$output" "$expected" "$version"
}

verify_apk() {
  local output="$1" expected="$2" version="$3" actual
  test -s "$output"
  actual="$(sha256sum "$output" | awk '{print $1}')"
  [[ "$actual" == "$expected" ]] || {
    echo "SHA-256 mismatch for ${version}: expected ${expected}, got ${actual}" >&2
    return 1
  }
  printf '%s  %s\n' "$actual" "$(basename "$output")" > "${output%.apk}.sha256"
  FILES+=("$output" "${output%.apk}.sha256")
  echo "Verified ${version}: ${actual}"
}

# 0.2.1: historical candidate from the original APK-Test-Warning repository.
# Verify both the recorded Git blob SHA-1 and the newly calculated SHA-256.
v="insurance/Android-AI-Access-0.2.1-test.apk"
curl --fail --location --retry 3 --silent --show-error \
  "https://raw.githubusercontent.com/ywyh9742/APK-Test-Warning/06fdfacca69b537311e00656f6bc5797ca7c5296/apks/build-014-app-debug.apk" -o "$v"
test "$(wc -c < "$v" | tr -d ' ')" = "67610240"
blob_sha="$(git hash-object "$v")"
[[ "$blob_sha" == "fac69d3db2e66b161bf3410583a8c01c778f0562" ]] || {
  echo "0.2.1 candidate Git blob SHA mismatch: $blob_sha" >&2; exit 1;
}
verify_apk "$v" "$(sha256sum "$v" | awk '{print $1}')" "0.2.1"
printf '%s  %s\n' "$blob_sha" "$(basename "$v")" > "insurance/Android-AI-Access-0.2.1-test.git-blob-sha1"
FILES+=("insurance/Android-AI-Access-0.2.1-test.git-blob-sha1")

# Buildkite artifact: 0.2.2.
download_buildkite 776 "cbd0071aa6b78d9a7676227954ea08c88ad5cb76a36430f84add0acd47dc09e7" "0.2.2"

# Buildkite #1363: Android-AI-Access 0.0.11 UI recovery test APK.
# Obtain its expected SHA-256 from the same build's archived SHA256SUMS artifact,
# then download the exact debug APK artifact and verify it before committing.
build="1363"
apk_path="development/android/app/build/outputs/apk/debug/app-debug.apk"
sum_path="development/android/app/build/outputs/apk/debug/SHA256SUMS"
sum_file="$(mktemp)"
fetch_buildkite_artifact "${build}" "${sum_path}" "${sum_file}"
expected="$(awk 'NR==1 {print $1}' "${sum_file}")"
rm -f "${sum_file}"
[[ "${expected}" =~ ^[a-fA-F0-9]{64}$ ]] || { echo "Build #1363 SHA256SUMS is invalid." >&2; exit 1; }
download_buildkite "${build}" "${expected}" "0.0.11"

# Buildkite #1497: exact 0.0.12 recovery. Never substitute another run/artifact.
build="1497"
expected_branch="test/0.0.12-panel-logic-rebuild"
expected_commit="c7537ca5883a3f87295b18f195443a66f42298df"
apk_artifact_id="01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1"
sums_artifact_id="01a2ae3b-4f36-42d0-b7cd-14ce7c321f84"
expected_job_id="01a2ae30-716e-4d8e-8908-621ee6d94b24"
build_info="$(curl --fail --silent --show-error --header "Authorization: Bearer ${ARTIFACTS_READ_TOKEN}" "${ARTIFACTS_API}/${build}")"
[[ "$(printf '%s' "$build_info" | jq -r '.state')" == "passed" ]] || { echo "Build #1497 is not passed." >&2; exit 1; }
[[ "$(printf '%s' "$build_info" | jq -r '.branch')" == "$expected_branch" ]] || { echo "Build #1497 branch mismatch." >&2; exit 1; }
[[ "$(printf '%s' "$build_info" | jq -r '.commit')" == "$expected_commit" ]] || { echo "Build #1497 commit mismatch." >&2; exit 1; }
fetch_exact_artifact() {
  local artifact_id="$1" expected_path="$2" output="$3"
  fetch_buildkite_artifact "${build}" "${expected_path}" "${output}" "${artifact_id}" "${expected_job_id}"
}
apk_path="development/android/app/build/outputs/apk/debug/app-debug.apk"
sum_path="development/android/app/build/outputs/apk/debug/SHA256SUMS"
apk_file="insurance/Android-AI-Access-0.0.12-test.apk"
sum_file="$(mktemp)"
fetch_exact_artifact "$sums_artifact_id" "$sum_path" "$sum_file"
expected="$(awk 'NR==1 {print $1; exit}' "$sum_file")"
rm -f "$sum_file"
[[ "$expected" =~ ^[a-fA-F0-9]{64}$ ]] || { echo "Build #1497 SHA256SUMS is invalid." >&2; exit 1; }
fetch_exact_artifact "$apk_artifact_id" "$apk_path" "$apk_file"
verify_apk "$apk_file" "$expected" "0.0.12"
APK_ANALYZER="${ANDROID_HOME:-/opt/android-sdk}/cmdline-tools/latest/bin/apkanalyzer"
if [[ ! -x "$APK_ANALYZER" ]]; then APK_ANALYZER="$(command -v apkanalyzer || true)"; fi
[[ -n "$APK_ANALYZER" && -x "$APK_ANALYZER" ]] || { echo "apkanalyzer unavailable; refusing unverified APK identity." >&2; exit 1; }
apk_version_name="$("$APK_ANALYZER" manifest version-name "$apk_file")"
apk_version_code="$("$APK_ANALYZER" manifest version-code "$apk_file")"
[[ "$apk_version_name" == "0.0.12" && "$apk_version_code" == "7" ]] || { echo "APK identity mismatch: versionName=${apk_version_name}, versionCode=${apk_version_code}" >&2; exit 1; }
echo "Verified APK identity: versionName=${apk_version_name}, versionCode=${apk_version_code}"
# Mirror the exact Android source tree used by Buildkite #1497.
source_tree_sha="d5af494cf0243d365d987b56f6df0805a46685f7"
actual_source_tree="$(git rev-parse "${expected_commit}:development/android")"
[[ "$actual_source_tree" == "$source_tree_sha" ]] || { echo "0.0.12 source tree mismatch: $actual_source_tree" >&2; exit 1; }
source_file_count="$(git ls-tree -r --name-only "${expected_commit}:development/android" | wc -l | tr -d " ")"
[[ "$source_file_count" == "108" ]] || { echo "0.0.12 source file count mismatch: $source_file_count" >&2; exit 1; }
git fetch --no-tags origin "$expected_commit"
snapshot_dir="release/source-code/test-version/0.0.12"
tmp_source="$(mktemp -d)"
git archive "$expected_commit" development/android | tar -x -C "$tmp_source"
mkdir -p "$snapshot_dir"
rm -rf "$snapshot_dir/development/android"
mv "$tmp_source/development/android" "$snapshot_dir/development/android"
cat > "$snapshot_dir/README.md" <<EOF
# Android-AI-Access 0.0.12 源码快照

- 软件版本：`0.0.12`
- Android `versionCode`：`7`
- 来源分支：`test/0.0.12-panel-logic-rebuild`
- 来源完整 commit：`$expected_commit`
- Android 源码 Git tree SHA：`$source_tree_sha`
- Android 文件数：`$source_file_count`
- CI 来源：Buildkite [#1497](https://buildkite.com/ywyh9742/android-ai-access/builds/1497)（ARM64 全流程 Passed）

本快照直接从 Buildkite #1497 实际构建 commit 导出，保留全部原始 Git blob；不采用后续分支中与构建提交不同的文档版本。
EOF

# Canonical historical GitHub Release assets, mirrored into this repository's Git tree.
download_release_asset 916836318 "35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04" "0.2.3"
download_release_asset 917144310 "9a48e2724b47ec902fd8ce0654b6fc86890b58d9ee05bca2c38ec03b84ba1ecb" "0.2.4"
download_release_asset 919108271 "ff243d2ef7e795263ed409a0f3fde6f283a8ddf15f1128a84fc2ecfae790457d" "0.2.5"
download_release_asset 919480551 "525b35c08b6d17757d452b987ca00d0098cfeb4208bc1649b4120cb3e8d5d97a" "0.2.6"
download_release_asset 922154523 "c61aaa19b48585e49b82f83684cd42573953dd105d84515b196fe71829ecc156" "0.2.7"
download_release_asset 924558289 "09f96c70232ffeca8a1f40965b0be069d4b7634bc7b4ed417dfb383c8f73d71b" "0.2.8"

# 0.2.9 and 0.2.10 are already in insurance/ and are verified on main.
for version in 0.2.9 0.2.10; do
  apk="insurance/Android-AI-Access-${version}-test.apk"
  sidecar="${apk%.apk}.sha256"
  test -s "$apk" && test -s "$sidecar"
  expected="$(awk '{print $1}' "$sidecar")"
  actual="$(sha256sum "$apk" | awk '{print $1}')"
  [[ "$actual" == "$expected" ]] || { echo "${version} existing archive checksum mismatch" >&2; exit 1; }
done

git config user.name "Android-AI-Access Archive Bot"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add "${FILES[@]}"
git add "release/source-code/test-version/0.0.12"
staged_tree="$(git write-tree)"
staged_source_tree="$(git rev-parse "${staged_tree}:release/source-code/test-version/0.0.12/development/android")"
[[ "$staged_source_tree" == "$source_tree_sha" ]] || { echo "Staged 0.0.12 source tree mismatch: $staged_source_tree" >&2; exit 1; }
if git diff --cached --quiet; then
  echo "All recovered historical APK files are already present."
  exit 0
fi
git commit -m "Mirror verified historical test APKs into repository archive"
AUTH="$(printf 'x-access-token:%s' "${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN}" | base64 -w0)"
git -c "http.extraheader=AUTHORIZATION: basic ${AUTH}" push "https://github.com/ywyh9742/Android-AI-Access.git" HEAD:main
echo "Historical APKs and SHA-256 sidecars committed to main."
