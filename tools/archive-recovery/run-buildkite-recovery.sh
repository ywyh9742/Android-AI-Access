#!/usr/bin/env bash
set -euo pipefail
set +x

: "${ARTIFACTS_READ_TOKEN:?Buildkite secret ARTIFACTS_READ_TOKEN is required}"
: "${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN:?Buildkite GitHub write token is required}"
[[ "${BUILDKITE_BRANCH:-}" == "main" ]] || { echo "Recovery is restricted to main." >&2; exit 2; }
[[ "${BUILDKITE_PIPELINE_SLUG:-}" == "android-ai-access" ]] || { echo "Unexpected pipeline." >&2; exit 2; }

API="https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds"
ARTIFACT_PATH="development/android/app/build/outputs/apk/debug/app-debug.apk"

download_verify() {
  local build="$1" expected="$2" version="$3"
  local output="insurance/Android-AI-Access-${version}-test.apk"
  local metadata url actual

  metadata="$(curl --fail --silent --show-error \
    --header "Authorization: Bearer ${ARTIFACTS_READ_TOKEN}" \
    --get --data-urlencode "path=${ARTIFACT_PATH}" "${API}/${build}/artifacts")"
  url="$(printf '%s' "${metadata}" | jq -er --arg path "${ARTIFACT_PATH}" \
    '[.[] | select(.path == $path and .state == "finished")][0].download_url')"
  curl --fail --location --retry 3 --silent --show-error "${url}" -o "${output}"
  test -s "${output}"
  actual="$(sha256sum "${output}" | awk '{print $1}')"
  [[ "${actual}" == "${expected}" ]] || {
    echo "Build #${build} SHA-256 mismatch for ${version}: ${actual}" >&2
    return 1
  }
  printf '%s  %s\n' "${actual}" "$(basename "${output}")" > "${output%.apk}.sha256"
  echo "Verified ${version} APK."
}

mkdir -p insurance
download_verify 679 "8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669" "0.2.9"
download_verify 790 "cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5" "0.2.10"

# Preserve a Buildkite-side recovery copy before attempting the GitHub archive push.
buildkite-agent artifact upload "insurance/Android-AI-Access-0.2.9-test.apk"
buildkite-agent artifact upload "insurance/Android-AI-Access-0.2.9-test.sha256"
buildkite-agent artifact upload "insurance/Android-AI-Access-0.2.10-test.apk"
buildkite-agent artifact upload "insurance/Android-AI-Access-0.2.10-test.sha256"

git config user.name "Android-AI-Access Archive Bot"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add insurance/Android-AI-Access-0.2.9-test.apk insurance/Android-AI-Access-0.2.9-test.sha256 insurance/Android-AI-Access-0.2.10-test.apk insurance/Android-AI-Access-0.2.10-test.sha256
if git diff --cached --quiet; then
  echo "The verified APKs are already present in the repository."
  exit 0
fi
git commit -m "Archive verified 0.2.9 and 0.2.10 test APKs"
AUTH="$(printf 'x-access-token:%s' "${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN}" | base64 -w0)"
git -c "http.extraheader=AUTHORIZATION: basic ${AUTH}" push "https://github.com/ywyh9742/Android-AI-Access.git" HEAD:main
echo "Verified APKs committed to main."
