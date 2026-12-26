#!/usr/bin/env bash
set -euo pipefail
set +x

: "${ARTIFACTS_READ_TOKEN:?Missing Buildkite secret ARTIFACTS_READ_TOKEN}"
: "${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN:?Missing GitHub write secret}"
[[ "${BUILDKITE_BRANCH:-}" == "recovery/0.0.13-only" ]] || { echo "Wrong recovery branch." >&2; exit 2; }
[[ "${BUILDKITE_PIPELINE_SLUG:-}" == "android-ai-access" ]] || { echo "Wrong pipeline." >&2; exit 2; }
[[ "${RECOVER_0_0_13_ONLY:-}" == "1" ]] || { echo "Set RECOVER_0_0_13_ONLY=1." >&2; exit 2; }

BUILD=1660
BRANCH="test/0.0.13-ui-hierarchy-gradient"
COMMIT="70fecf0b37822a2ef44085b6c5a272636eddec42"
JOB="01a2b0ea-f3e8-4422-9156-82da69485fe9"
APK_ID="01a2b0f3-867f-4173-9293-3eeca53dcdc7"
SUMS_ID="01a2b0f3-8a43-4317-8f2f-7cd6b8014ebc"
APK_PATH="development/android/app/build/outputs/apk/debug/app-debug.apk"
SUMS_PATH="development/android/app/build/outputs/apk/debug/SHA256SUMS"
TREE="212d819daea81553dc91fa190ab116542966378d"
API="https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/$BUILD"
AUTH=(-H "Authorization: Bearer ${ARTIFACTS_READ_TOKEN}")
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

meta="$(curl --fail --silent --show-error "${AUTH[@]}" "$API")"
[[ "$(jq -r .state <<<"$meta")" == "passed" ]]
[[ "$(jq -r .branch <<<"$meta")" == "$BRANCH" ]]
[[ "$(jq -r .commit <<<"$meta")" == "$COMMIT" ]]

fetch_exact() {
  local id="$1" path="$2" out="$3" listing item detail headers status signed
  listing="$(curl --fail --silent --show-error "${AUTH[@]}" "$API/artifacts")"
  item="$(jq -cer --arg id "$id" --arg job "$JOB" --arg path "$path" '[.[]|select(.id==$id and .job_id==$job and .path==$path and .state=="finished")]|if length==1 then .[0] else error("Artifact exact match count != 1") end' <<<"$listing")"
  detail="$(curl --fail --silent --show-error "${AUTH[@]}" "$API/jobs/$JOB/artifacts/$id")"
  jq -e --arg id "$id" --arg job "$JOB" --arg path "$path" 'select(.id==$id and .job_id==$job and .path==$path and .state=="finished")' <<<"$detail" >/dev/null
  headers="$TMP/headers-$id"
  status="$(curl --silent --show-error --dump-header "$headers" --output /dev/null --write-out '%{http_code}' "${AUTH[@]}" "$API/jobs/$JOB/artifacts/$id/download")"
  [[ "$status" == "302" ]] || { echo "Expected 302, got $status" >&2; exit 1; }
  signed="$(awk 'tolower($0)~/^location:/{sub(/^[^:]*:[[:space:]]*/,"");sub(/\r$/,"");v=$0}END{print v}' "$headers")"
  [[ "$signed" == https://* ]] || { echo "Missing HTTPS signed URL" >&2; exit 1; }
  curl --fail --location --silent --show-error --max-time 300 "$signed" -o "$out"
  test -s "$out"
}
fetch_exact "$SUMS_ID" "$SUMS_PATH" "$TMP/SHA256SUMS"
EXPECTED="$(awk 'NR==1{print $1;exit}' "$TMP/SHA256SUMS")"
[[ "$EXPECTED" =~ ^[a-fA-F0-9]{64}$ ]]
fetch_exact "$APK_ID" "$APK_PATH" "$TMP/app-debug.apk"
ACTUAL="$(sha256sum "$TMP/app-debug.apk" | awk '{print $1}')"
[[ "$ACTUAL" == "$EXPECTED" ]] || { echo "APK SHA-256 mismatch" >&2; exit 1; }

git fetch --no-tags origin "$COMMIT"
[[ "$(git rev-parse "$COMMIT:development/android")" == "$TREE" ]]
COUNT="$(git ls-tree -r --name-only "$COMMIT:development/android" | wc -l | tr -d ' ')"
[[ "$COUNT" == "108" ]]
# The hosted ARM64 recovery agent does not run the Android CI Docker image.
# Fetch the same pinned ARM64 aapt2 binary and verify it before inspecting the APK.
AAPT2="$TMP/aapt2"
AAPT2_URL="https://github.com/Commit451/android-arm-build-tools/releases/download/platform-tools-36.0.0/aapt2"
curl --fail --silent --show-error --location "$AAPT2_URL" -o "$AAPT2"
echo "7512ff7e381bea6fd310b6f6e347422c8fda21e07c6e3f0162742e95eb9d7f98  $AAPT2" | sha256sum --check -
chmod 0755 "$AAPT2"
BADGING="$("$AAPT2" dump badging "$TMP/app-debug.apk")"
python3 - "$BADGING" <<'PY'
import re, sys
text = sys.argv[1]
m = re.search(r"^package: .*?versionCode='([^']+)'.*?versionName='([^']+)'", text, re.M)
if not m:
    raise SystemExit("Unable to read APK package version from aapt2 badging output")
code, name = m.groups()
if (name, code) != ("0.0.13", "8"):
    raise SystemExit(f"APK version mismatch: versionName={name}, versionCode={code}")
print(f"Verified APK versionName={name}, versionCode={code}")
PY

git fetch --no-tags origin main
git checkout -B main origin/main
APK="insurance/Android-AI-Access-0.0.13-test.apk"
SIDE="insurance/Android-AI-Access-0.0.13-test.sha256"
[[ ! -e "$APK" && ! -e "$SIDE" ]] || { echo "0.0.13 archive target already exists; refusing overwrite." >&2; exit 3; }
cp "$TMP/app-debug.apk" "$APK"
printf '%s  %s\n' "$ACTUAL" "$(basename "$APK")" > "$SIDE"
SNAP="release/source-code/test-version/0.0.13"
mkdir -p "$SNAP"
git archive "$COMMIT" development/android | tar -x -C "$TMP"
mkdir -p "$SNAP/development"
mv "$TMP/development/android" "$SNAP/development/android"
[[ "$(git write-tree 2>/dev/null || true)" == "" ]] || true
cat > "$SNAP/README.md" <<EOF
# Android-AI-Access 0.0.13 源码快照

- 软件版本：0.0.13
- Android versionCode：8（APK 二进制已独立核验）
- 来源分支：$BRANCH
- 来源完整 commit：$COMMIT
- Android 源码 Git tree SHA：$TREE
- Android 文件数：$COUNT
- CI 来源：Buildkite [#$BUILD](https://buildkite.com/ywyh9742/android-ai-access/builds/$BUILD)（Passed）

本快照从精确来源 commit 导出，不包含后续修改。
EOF

python3 - "$ACTUAL" "$TREE" "$COUNT" <<'PY'
import json, pathlib, sys, copy
sha, tree, count = sys.argv[1:]
p=pathlib.Path("release/manifest.json")
m=json.loads(p.read_text(encoding="utf-8"))
if any(x.get("app_version")=="0.0.13" for x in m.get("groups",[])):
    raise SystemExit("0.0.13 manifest entry already exists; refusing duplicate")
template=next(x for x in m["groups"] if x.get("app_version")=="0.0.12")
v=copy.deepcopy(template)
v.update({
 "id":"app-version-0.0.13","app_version":"0.0.13",
 "label":"内部测试版｜APK 与源码快照已归档",
 "archive_status":"apk-and-source-snapshot-in-repository",
 "test_status":"buildkite-1660-passed; device-test-not-recorded",
 "notes":"Buildkite #1660 全流程 Passed；APK 已按精确 Artifact ID 下载，SHA-256 与同构建 SHA256SUMS 一致，并独立核验 versionName=0.0.13、versionCode=8。CI 结果不代表实机测试。",
 "source":{"source_commit":"70fecf0b37822a2ef44085b6c5a272636eddec42","branch":"test/0.0.13-ui-hierarchy-gradient","version_name_from_source":"0.0.13","version_code_from_source":8,"android_file_count":int(count),"android_tree_sha":tree,"buildkite_build_number":1660,"buildkite_job_id":"01a2b0ea-f3e8-4422-9156-82da69485fe9","apk_artifact_id":"01a2b0f3-867f-4173-9293-3eeca53dcdc7","sha256sums_artifact_id":"01a2b0f3-8a43-4317-8f2f-7cd6b8014ebc"},
 "source_snapshot_path":"release/source-code/test-version/0.0.13/",
 "apk_repository_path":"insurance/Android-AI-Access-0.0.13-test.apk",
 "sha256_sidecar":"insurance/Android-AI-Access-0.0.13-test.sha256",
 "sha256":sha,
 "files":[
  {"id":"app-0.0.13-canonical-apk","path":"insurance/Android-AI-Access-0.0.13-test.apk","filename":"Android-AI-Access-0.0.13-test.apk","extension":".apk","media_type":"application/vnd.android.package-archive","sha256":sha,"sha256_source":"Buildkite #1660 SHA256SUMS; exact artifact bytes independently verified.","source":{"platform":"Buildkite","pipeline":"android-ai-access","build_number":1660,"branch":"test/0.0.13-ui-hierarchy-gradient","source_commit":"70fecf0b37822a2ef44085b6c5a272636eddec42","job_id":"01a2b0ea-f3e8-4422-9156-82da69485fe9","artifact_id":"01a2b0f3-867f-4173-9293-3eeca53dcdc7"},"role":"0.0.13 唯一测试 APK；用于备份、还原和设备测试","app_version":"0.0.13","source_tree_sha":tree,"archive_status":"canonical-apk-mirrored-to-main"},
  {"id":"app-0.0.13-apk-sha256","path":"insurance/Android-AI-Access-0.0.13-test.sha256","filename":"Android-AI-Access-0.0.13-test.sha256","sha256":sha}
 ]
})
m["groups"].insert(0,v)
for x in m.get("version_classification",[]):
 if x.get("app_version")=="0.0.13": raise SystemExit("classification already exists")
m.setdefault("version_classification",[]).insert(0,{"app_version":"0.0.13","track":"test","label":"内部测试版","status":"canonical-apk-and-source-recorded","source_commit":"70fecf0b37822a2ef44085b6c5a272636eddec42","android_tree_sha":tree,"source_archive":"release/source-code/test-version/0.0.13/"})
m.setdefault("archive_verification",{})["0.0.13_recovery"]={"buildkite_build":1660,"state":"passed","branch":"test/0.0.13-ui-hierarchy-gradient","commit":"70fecf0b37822a2ef44085b6c5a272636eddec42","apk_artifact_id":"01a2b0f3-867f-4173-9293-3eeca53dcdc7","sha256sums_artifact_id":"01a2b0f3-8a43-4317-8f2f-7cd6b8014ebc","job_id":"01a2b0ea-f3e8-4422-9156-82da69485fe9","status":"apk-and-source-snapshot-verified"}
p.write_text(json.dumps(m,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
PY
cat >> release/INDEX.md <<'EOF'

## 0.0.13（内部测试）
- 唯一 APK：`insurance/Android-AI-Access-0.0.13-test.apk`
- SHA-256：`insurance/Android-AI-Access-0.0.13-test.sha256`
- 完整源码快照：`source-code/test-version/0.0.13/`
- 来源：Buildkite [#1660](https://buildkite.com/ywyh9742/android-ai-access/builds/1660)，来源 commit `$COMMIT`；APK 二进制 versionName/versionCode 与 SHA-256 已独立核验。CI Passed 不代表实机测试。
EOF
cat >> insurance/README.md <<'EOF'

- 0.0.13（唯一 APK、SHA-256 sidecar 与精确源码快照已归档；Buildkite #1660 CI Passed，实机状态单独记录）。
EOF
cat >> release/source-code/README.md <<'EOF'

- **0.0.13** — [完整源码快照](test-version/0.0.13/README.md)；来源 commit `$COMMIT`；Android tree SHA `$TREE`；108 个文件。
EOF
cat >> index/FILE-CATALOG.md <<'EOF'

- `insurance/Android-AI-Access-0.0.13-test.apk` — 0.0.13 唯一测试 APK 归档。
- `insurance/Android-AI-Access-0.0.13-test.sha256` — 对应 APK SHA-256 sidecar。
- `release/source-code/test-version/0.0.13/` — 来源 commit `$COMMIT` 的完整 Android 源码快照（tree `$TREE`，108 文件）。
EOF
cat >> WORK-LOG.md <<EOF

- **2026-12-26｜归档 Android-AI-Access 0.0.13** — 从 Buildkite #1660 精确恢复 APK，按同构建 SHA256SUMS 校验，并独立核验 versionName=0.0.13、versionCode=8；从来源 commit $COMMIT 导出 Android tree $TREE（$COUNT 文件），同步版本清单、索引、保险目录说明、源码导航和文件目录。CI Passed；实机测试未记录。本记录由单版本恢复任务写入。
EOF

git config user.name "Android-AI-Access Archive Bot"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add "$APK" "$SIDE" "$SNAP" release/manifest.json release/INDEX.md insurance/README.md release/source-code/README.md index/FILE-CATALOG.md WORK-LOG.md
STAGED_TREE="$(git write-tree)"
STAGED_SOURCE="$(git rev-parse "${STAGED_TREE}:$SNAP/development/android")"
[[ "$STAGED_SOURCE" == "$TREE" ]] || { echo "Staged source tree mismatch: $STAGED_SOURCE" >&2; exit 1; }
git commit -m "archive: restore verified Android-AI-Access 0.0.13 APK"
AUTH64="$(printf 'x-access-token:%s' "$ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN" | base64 -w0)"
git -c "http.extraheader=AUTHORIZATION: basic $AUTH64" push "https://github.com/ywyh9742/Android-AI-Access.git" HEAD:main
echo "0.0.13 APK and exact source snapshot archived to main."
