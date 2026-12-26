#!/usr/bin/env bash
set -euo pipefail
set +x

: "${BUILDKITE_API_TOKEN:?Repository secret BUILDKITE_API_TOKEN is required (Buildkite read_artifacts scope)}"
API="https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds"
ARTIFACT_PATH="development/android/app/build/outputs/apk/debug/app-debug.apk"

download_and_verify() {
  local build="$1" expected="$2" version="$3"
  local metadata url output actual
  output="insurance/Android-AI-Access-${version}-test.apk"

  metadata="$(curl --fail --silent --show-error \
    --header "Authorization: Bearer ${BUILDKITE_API_TOKEN}" \
    "${API}/${build}/artifacts?path=${ARTIFACT_PATH}")"

  url="$(printf '%s' "${metadata}" | jq -er --arg path "${ARTIFACT_PATH}" \
    '[.[] | select(.path == $path and .state == "finished")][0].download_url')"

  curl --fail --location --retry 3 --silent --show-error "${url}" -o "${output}"
  test -s "${output}"

  actual="$(sha256sum "${output}" | awk '{print $1}')"
  if [[ "${actual}" != "${expected}" ]]; then
    echo "Build #${build} SHA-256 mismatch: expected ${expected}, got ${actual}" >&2
    exit 1
  fi

  printf '%s  %s\n' "${actual}" "$(basename "${output}")" > "${output%.apk}.sha256"
  echo "Verified ${version}: ${actual}"
}

mkdir -p insurance
download_and_verify 679 "8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669" "0.2.9"
download_and_verify 790 "cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5" "0.2.10"
