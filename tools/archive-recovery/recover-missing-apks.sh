#!/usr/bin/env bash
set -euo pipefail
set +x


ROOT="$PWD"
TMP="$(mktemp -d)"
WORKTREE="$TMP/main"
APK_PATH="development/android/app/build/outputs/apk/debug/app-debug.apk"
RAW14="https://raw.githubusercontent.com/ywyh9742/APK-Test-Warning/844b1b0fd0c930c8492f7d498029f025559a9e33/apks/build-014-app-debug.apk"

cleanup() {
  status=$?
  if [ "$status" -ne 0 ]; then
    find "$TMP" -type f -name '*.apk' -print -exec buildkite-agent artifact upload {} \; || true
  fi
  git -C "$ROOT" worktree remove --force "$WORKTREE" >/dev/null 2>&1 || true
  rm -rf "$TMP"
  exit "$status"
}
trap cleanup EXIT

download_build() {
  local build="$1" expected="$2" destination="$3"
  local dir="$TMP/build-$build" apk actual
  mkdir -p "$dir"
  buildkite-agent artifact download "$APK_PATH" "$dir" --build "$build"
  apk="$(find "$dir" -type f -name app-debug.apk -print -quit)"
  [ -n "$apk" ] && [ -s "$apk" ] || { echo "Build #$build APK missing after artifact download" >&2; return 1; }
  actual="$(sha256sum "$apk" | awk '{print $1}')"
  [ "$actual" = "$expected" ] || { echo "Build #$build SHA mismatch: $actual" >&2; return 1; }
  mkdir -p "$(dirname "$destination")"
  cp "$apk" "$TMP/$(basename "$destination")"
}

# Same-pipeline Buildkite artifacts: retain only the known canonical APKs.
download_build 679 "8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669" "$TMP/Build-679-app-debug.apk"
download_build 776 "cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5" "$TMP/Build-776-app-debug.apk"
download_build 790 "cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5" "$TMP/Build-790-app-debug.apk"

# Keep #825 as unassigned evidence: branch/commit identity conflicts.
download_build 825 "4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab" "$TMP/Build-825-app-debug.apk"

# Restore Build #14 from its exact historical GitHub commit, checking Git's blob identity.
curl --fail --location --retry 3 --silent --show-error "$RAW14" -o "$TMP/Build-014-app-debug.apk"
[ "$(stat -c '%s' "$TMP/Build-014-app-debug.apk")" = "67610240" ]
[ "$(git hash-object "$TMP/Build-014-app-debug.apk")" = "fac69d3db2e66b161bf3410583a8c01c778f0562" ]

git fetch origin main
git worktree add "$WORKTREE" origin/main
mkdir -p "$WORKTREE/insurance/unassigned"
cp "$TMP/Build-014-app-debug.apk" "$WORKTREE/insurance/Build-014-app-debug.apk"
cp "$TMP/Build-679-app-debug.apk" "$WORKTREE/insurance/Build-679-app-debug.apk"
cp "$TMP/Build-776-app-debug.apk" "$WORKTREE/insurance/Build-776-app-debug.apk"
cp "$TMP/Build-790-app-debug.apk" "$WORKTREE/insurance/Build-790-app-debug.apk"
cp "$TMP/Build-825-app-debug.apk" "$WORKTREE/insurance/unassigned/Build-825-app-debug.apk"

git -C "$WORKTREE" config user.name "Android-AI-Access Archive Recovery"
git -C "$WORKTREE" config user.email "archive-recovery@users.noreply.github.com"
git -C "$WORKTREE" add insurance/Build-014-app-debug.apk insurance/Build-679-app-debug.apk insurance/Build-776-app-debug.apk insurance/Build-790-app-debug.apk insurance/unassigned/Build-825-app-debug.apk
git -C "$WORKTREE" commit -m "Restore verified historical APK archives"

# Request a one-hour, repository-scoped token authorized by the workflow policy.
if ! response=$(curl --fail-with-body --silent --show-error \
  --request POST \
  --header "Authorization: Token $BUILDKITE_AGENT_ACCESS_TOKEN" \
  --header "Content-Type: application/json" \
  --data '{"repo_url":"'$BUILDKITE_REPO'","workflow":"archive-recovery.yml","permissions":{"contents":"write"}}' \
  "$BUILDKITE_AGENT_ENDPOINT/jobs/$BUILDKITE_JOB_ID/github_workflow_access_token"); then
  printf '%s\\n' "$response" >&2
  exit 1
fi
if ! printf '%s' "$response" | buildkite-agent redactor add --format json; then
  unset response
  exit 1
fi
if ! GITHUB_TOKEN=$(printf '%s' "$response" | jq --exit-status --raw-output '.token'); then
  unset response
  exit 1
fi
export GITHUB_TOKEN
unset response

AUTH="$(python3 -c 'import base64,os; print(base64.b64encode(("x-access-token:"+os.environ["GITHUB_TOKEN"]).encode()).decode())')"
git -C "$WORKTREE" -c "http.extraheader=AUTHORIZATION: basic $AUTH" push https://github.com/ywyh9742/Android-AI-Access.git HEAD:refs/heads/main
echo "Historical APK recovery pushed to main."
