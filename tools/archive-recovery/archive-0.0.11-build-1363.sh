#!/usr/bin/env bash
set -euo pipefail
: "${BUILDKITE_API_TOKEN:?Set BUILDKITE_API_TOKEN with read_artifacts permission}"
mkdir -p insurance
url="https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/1363/jobs/01a2ab7a-5865-4098-a9b1-c9e0bc2293d0/artifacts/01a2ab82-8347-4f48-97be-4f8d99f8f441/download"
curl --fail --location --silent --show-error \
  --header "Authorization: Bearer ${BUILDKITE_API_TOKEN}" \
  "${url}" -o insurance/Android-AI-Access-0.0.11-test.apk
file insurance/Android-AI-Access-0.0.11-test.apk
unzip -t insurance/Android-AI-Access-0.0.11-test.apk >/dev/null
