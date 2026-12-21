#!/usr/bin/env bash
set -euo pipefail
# Compatibility entry point. APKs are archived in the repository, not GitHub Releases.
exec bash config/.buildkite/upload-github-apk.sh
