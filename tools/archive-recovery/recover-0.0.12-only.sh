#!/usr/bin/env bash
set -euo pipefail
set +x

: "${ARTIFACTS_READ_TOKEN:?Missing Buildkite secret ARTIFACTS_READ_TOKEN}"
: "${ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN:?Missing GitHub write secret}"
[[ "${BUILDKITE_BRANCH:-}" == "recovery/0.0.12-only" ]] || { echo "Wrong recovery branch." >&2; exit 2; }
[[ "${BUILDKITE_PIPELINE_SLUG:-}" == "android-ai-access" ]] || { echo "Wrong Buildkite pipeline." >&2; exit 2; }
[[ "${RECOVER_0_0_12_ONLY:-}" == "1" ]] || { echo "Set RECOVER_0_0_12_ONLY=1." >&2; exit 2; }

API="https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/1497"
EXPECTED_SHA="4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0"
EXPECTED_BRANCH="test/0.0.12-panel-logic-rebuild"
EXPECTED_COMMIT="c7537ca5883a3f87295b18f195443a66f42298df"
APK_ID="01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1"
SUMS_ID="01a2ae3b-4f36-42d0-b7cd-14ce7c321f84"
JOB_ID="01a2ae30-716e-4d8e-8908-621ee6d94b24"
APK_PATH="development/android/app/build/outputs/apk/debug/app-debug.apk"
SUMS_PATH="development/android/app/build/outputs/apk/debug/SHA256SUMS"
AUTH=(-H "Authorization: Bearer ${ARTIFACTS_READ_TOKEN}")

echo "[recovery] Checking Buildkite #1497 metadata."
build="$(curl --fail --silent --show-error "${AUTH[@]}" "$API")"
[[ "$(jq -r .state <<<"$build")" == "passed" ]]
[[ "$(jq -r .branch <<<"$build")" == "$EXPECTED_BRANCH" ]]
[[ "$(jq -r .commit <<<"$build")" == "$EXPECTED_COMMIT" ]]

tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
fetch_exact() {
  local id="$1" path="$2" out="$3" listing item detail
  echo "[recovery] Listing source artifacts for exact match: $id"
  listing="$(curl --fail --silent --show-error "${AUTH[@]}" "${API}/artifacts")"
  item="$(jq -cer --arg id "$id" --arg job "$JOB_ID" --arg path "$path"     '[.[] | select(.id==$id and .job_id==$job and .path==$path and .state=="finished")] |
     if length==1 then .[0] else error("Exact artifact listing match count is not one") end' <<<"$listing")"
  echo "[recovery] Reading metadata for artifact: $id"
  detail="$(curl --fail --silent --show-error "${AUTH[@]}" "${API}/jobs/$JOB_ID/artifacts/$id")"
  jq -e --arg id "$id" --arg job "$JOB_ID" --arg path "$path"     'select(.id==$id and .job_id==$job and .path==$path and .state=="finished" and (.download_url|type=="string" and length>0))' <<<"$detail" >/dev/null
  local headers status signed_url endpoint attempt rc
  headers="$tmp/headers-$id"
  endpoint="${API}/jobs/$JOB_ID/artifacts/$id/download"
  for attempt in 1 2 3; do
    echo "[recovery] Requesting fresh authenticated download redirect (attempt $attempt/3): $id"
    : > "$headers"
    if status="$(curl --silent --show-error --dump-header "$headers" --output /dev/null --write-out '%{http_code}' "${AUTH[@]}" "$endpoint")"; then
      :
    else
      rc=$?
      echo "Buildkite redirect request failed (curl exit $rc)." >&2
      sleep 2
      continue
    fi
    if [[ "$status" != "302" ]]; then
      echo "Expected Buildkite download redirect (302), got HTTP $status." >&2
      sleep 2
      continue
    fi
    signed_url="$(awk 'tolower($0) ~ /^location:/ {sub(/^[^:]*:[[:space:]]*/, ""); sub(/\r$/, ""); value=$0} END{print value}' "$headers")"
    if [[ "$signed_url" != https://* ]]; then
      echo "Buildkite returned no valid HTTPS signed artifact URL." >&2
      sleep 2
      continue
    fi
    echo "[recovery] Downloading from fresh signed URL without forwarding API credentials: $id"
    if status="$(curl --fail --silent --show-error --location --connect-timeout 20 --max-time 300 --retry 2 --retry-all-errors --output "$out" --write-out '%{http_code}' "$signed_url")"; then
      if [[ "$status" == "200" ]] && test -s "$out"; then return 0; fi
      rc=0
    else
      rc=$?
    fi
    echo "Artifact transfer attempt $attempt failed (curl exit $rc, HTTP ${status:-unknown})." >&2
    rm -f "$out"
    sleep 2
  done
  echo "Artifact download failed after 3 fresh signed-URL attempts: $id" >&2
  return 1
}
fetch_exact "$SUMS_ID" "$SUMS_PATH" "$tmp/SHA256SUMS"
expected="$(awk 'NR==1 {print $1; exit}' "$tmp/SHA256SUMS")"
[[ "$expected" == "$EXPECTED_SHA" ]] || { echo "Buildkite checksum source mismatch." >&2; exit 1; }
fetch_exact "$APK_ID" "$APK_PATH" "$tmp/app-debug.apk"
echo "[recovery] Both source artifacts downloaded; checking APK file."
test -s "$tmp/app-debug.apk" || { echo "Downloaded APK is missing or empty." >&2; exit 1; }
if command -v sha256sum >/dev/null 2>&1; then
  actual="$(sha256sum "$tmp/app-debug.apk" | awk '{print $1}')"
elif command -v openssl >/dev/null 2>&1; then
  actual="$(openssl dgst -sha256 "$tmp/app-debug.apk" | awk '{print $NF}')"
else
  echo "Neither sha256sum nor openssl is available to verify the APK." >&2
  exit 1
fi
echo "[recovery] APK SHA-256: $actual"
[[ "$actual" == "$EXPECTED_SHA" ]] || { echo "APK SHA-256 mismatch; expected $EXPECTED_SHA, got $actual." >&2; exit 1; }

# Verify package metadata with explicit diagnostics; prefer apkanalyzer, then aapt.
analyzer="${ANDROID_HOME:-/opt/android-sdk}/cmdline-tools/latest/bin/apkanalyzer"
if [[ ! -x "$analyzer" ]]; then analyzer="$(command -v apkanalyzer || true)"; fi
version_name=""
version_code=""
if [[ -n "$analyzer" && -x "$analyzer" ]]; then
  echo "[recovery] Reading APK metadata with apkanalyzer: $analyzer"
  if version_name="$("$analyzer" manifest version-name "$tmp/app-debug.apk" 2>"$tmp/apkanalyzer-name.err")"; then
    :
  else
    rc=$?
    echo "apkanalyzer version-name failed (exit $rc): $(cat "$tmp/apkanalyzer-name.err")" >&2
    version_name=""
  fi
  if [[ -n "$version_name" ]]; then
    if version_code="$("$analyzer" manifest version-code "$tmp/app-debug.apk" 2>"$tmp/apkanalyzer-code.err")"; then
      :
    else
      rc=$?
      echo "apkanalyzer version-code failed (exit $rc): $(cat "$tmp/apkanalyzer-code.err")" >&2
      version_code=""
    fi
  fi
fi
if [[ -z "$version_name" || -z "$version_code" ]]; then
  aapt_root="${ANDROID_HOME:-/opt/android-sdk}/build-tools"
  aapt="$(find "$aapt_root" -type f -name aapt -perm -111 2>/dev/null | sort -V | tail -n1)"
  if [[ -z "$aapt" ]]; then aapt="$(command -v aapt || true)"; fi
  [[ -n "$aapt" && -x "$aapt" ]] || { echo "Neither usable apkanalyzer nor aapt is available; refusing archive." >&2; exit 1; }
  echo "[recovery] Reading APK metadata with aapt: $aapt"
  if badging="$("$aapt" dump badging "$tmp/app-debug.apk" 2>"$tmp/aapt.err")"; then
    :
  else
    rc=$?
    echo "aapt dump badging failed (exit $rc): $(cat "$tmp/aapt.err")" >&2
    exit 1
  fi
  package_line="$(grep -m1 '^package:' <<<"$badging" || true)"
  echo "[recovery] APK package metadata: ${package_line:-<missing package line>}"
  version_name="$(sed -n "s/^package:.*versionName='\\([^']*\\)'.*/\\1/p" <<<"$package_line")"
  version_code="$(sed -n "s/^package:.*versionCode='\\([^']*\\)'.*/\\1/p" <<<"$package_line")"
fi
echo "[recovery] APK versionName: ${version_name:-<empty>}; versionCode: ${version_code:-<empty>}"
[[ "$version_name" == "0.0.12" ]] || { echo "APK versionName mismatch: expected 0.0.12, got ${version_name:-<empty>}." >&2; exit 1; }
[[ "$version_code" == "7" ]] || { echo "APK versionCode mismatch: expected 7, got ${version_code:-<empty>}." >&2; exit 1; }

git fetch --no-tags origin main
git checkout -B main origin/main
SOURCE_TREE="$(git rev-parse "HEAD:release/source-code/test-version/0.0.12/development/android")"
[[ "$SOURCE_TREE" == "d5af494cf0243d365d987b56f6df0805a46685f7" ]] || { echo "Main source snapshot tree mismatch." >&2; exit 1; }
APK="insurance/Android-AI-Access-0.0.12-test.apk"
SIDE="insurance/Android-AI-Access-0.0.12-test.sha256"
if git cat-file -e "HEAD:$APK" 2>/dev/null || git cat-file -e "HEAD:$SIDE" 2>/dev/null; then
  echo "0.0.12 archive target already exists; refusing to overwrite."
  exit 3
fi
cp "$tmp/app-debug.apk" "$APK"
printf '%s  %s\n' "$actual" "$(basename "$APK")" > "$SIDE"

ACTUAL_SHA="$actual" python3 - <<'PY'
import json, re, pathlib, os
actual=os.environ["ACTUAL_SHA"]
root=pathlib.Path(".")
p=root/"release/manifest.json"
m=json.loads(p.read_text(encoding="utf-8"))
v=next(x for x in m["groups"] if x.get("app_version")=="0.0.12")
v["label"]="内部测试版｜APK 与源码快照均已归档"
v["archive_status"]="apk-and-source-snapshot-in-repository"
v["test_status"]="buildkite-1497-passed; user-test-record-exists; summary-relink-pending"
v["notes"]="Buildkite #1497 ARM64 全流程通过；唯一 APK 已按精确 Artifact ID 下载，SHA-256 与同构建 SHA256SUMS 一致，并独立核验 versionName=0.0.12、versionCode=7。APK 与 sidecar 已进入本仓库 insurance/；源码快照 tree SHA 与来源一致。CI 结果不代表模拟器或实机测试。"
v["repository_archive_status"]="apk-and-source-snapshot-verified-in-main"
v["apk_archive_path"]="insurance/Android-AI-Access-0.0.12-test.apk"
v["sha256"]=actual
v["sha256_sidecar"]="insurance/Android-AI-Access-0.0.12-test.sha256"
v["files"]=[
 {"id":"app-0.0.12-canonical-apk","path":"insurance/Android-AI-Access-0.0.12-test.apk","filename":"Android-AI-Access-0.0.12-test.apk","extension":".apk","media_type":"application/vnd.android.package-archive","sha256":actual,"sha256_source":"Buildkite #1497 SHA256SUMS; recovery script independently verified downloaded bytes.","source":{"platform":"Buildkite","pipeline":"android-ai-access","build_number":1497,"branch":"test/0.0.12-panel-logic-rebuild","source_commit":"c7537ca5883a3f87295b18f195443a66f42298df","job_id":"01a2ae30-716e-4d8e-8908-621ee6d94b24","artifact_id":"01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1"},"role":"0.0.12 唯一测试 APK；用于备份、还原和设备测试","derived_from":"Buildkite build #1497","test_status":"ci-passed; user-test-record-exists","archive_status":"canonical-apk-mirrored-to-main","app_version":"0.0.12","source_tree_sha":"d5af494cf0243d365d987b56f6df0805a46685f7","repository_archive_status":"verified-in-main"},
 {"id":"app-0.0.12-apk-sha256","path":"insurance/Android-AI-Access-0.0.12-test.sha256","filename":"Android-AI-Access-0.0.12-test.sha256","role":"0.0.12 唯一 APK 的 SHA-256 校验 sidecar","sha256":actual}
]
for x in m.get("version_classification",[]):
 if x.get("app_version")=="0.0.12": x["status"]="canonical-apk-and-source-recorded"
av=m.get("archive_verification",{}).get("0.0.12_recovery",{})
av.update({"status":"apk-and-sidecar-downloaded-verified-and-committed","repository_apk_path":"insurance/Android-AI-Access-0.0.12-test.apk","sha256":actual,"version_name":"0.0.12","version_code":7})
p.write_text(json.dumps(m,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")

p=root/"release/INDEX.md"; s=p.read_text(encoding="utf-8")
s=re.sub(r"\| \*\*0\.0\.12\*\*[^\n]*", "| **0.0.12**（内部测试） | [唯一 APK](../insurance/Android-AI-Access-0.0.12-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.12-test.sha256) | [完整 Android 源码快照](source-code/test-version/0.0.12/README.md) | Buildkite [#1497 Passed](https://buildkite.com/ywyh9742/android-ai-access/builds/1497)；APK 已按 Artifact 与 SHA-256 校验并进入仓库；用户实测记录已存在，摘要由助手重新关联。CI 与用户实测分开记录。", s, count=1)
p.write_text(s,encoding="utf-8")

p=root/"insurance/README.md"; s=p.read_text(encoding="utf-8")
s=s.replace("0.0.12（源码快照已在本仓库；#1497 APK 来源 SHA-256 已核对记录，但 APK 二进制尚未进入 `insurance/`，归档未完成）","0.0.12（唯一 APK、SHA-256 sidecar 与源码快照均已进入本仓库）")
s=s.replace("- 0.0.12 来源 APK：Buildkite [#1497](https://buildkite.com/ywyh9742/android-ai-access/builds/1497)，64.6 MB，来源 SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`；此值仅作来源证据，待 APK 二进制入库后再生成并验证仓库 sidecar。","- 0.0.12 唯一 APK 来自 Buildkite [#1497](https://buildkite.com/ywyh9742/android-ai-access/builds/1497)；恢复时已独立核验 SHA-256、versionName 与 versionCode，sidecar 随 APK 一同入库。")
p.write_text(s,encoding="utf-8")

p=root/"index/FILE-CATALOG.md"; s=p.read_text(encoding="utf-8")
s=s.replace("尚未进入 main；唯一来源为 Buildkite #1497 Artifact", "已进入 main；唯一来源为 Buildkite #1497 Artifact")
s=s.replace("APK 二进制尚未进入 main，归档未完成", "APK 与 SHA-256 sidecar 已进入 main，归档完成")
s=s.replace("当前因 Buildkite API 401 暂停", "现已提供 0.0.12 单版本恢复入口；旧批量脚本继续停用")
s=s.replace("待认证修复后仅允许收窄为 0.0.12 单版本流程", "仅允许通过 recover-0.0.12-only.sh 恢复指定版本")
p.write_text(s,encoding="utf-8")

p=root/"WORK-LOG.md"; s=p.read_text(encoding="utf-8")
entry="- **2026-12-26｜完成 0.0.12 APK 仓库归档** — 从 Buildkite #1497 精确 Artifact 恢复唯一 APK，核对 SHA-256 与 SHA256SUMS 一致，并验证 APK versionName=0.0.12、versionCode=7；确认源码快照 tree SHA 与来源一致。APK、sidecar、manifest、版本索引、保险目录说明及文件目录同步提交 main。\n\n"
if "完成 0.0.12 APK 仓库归档" not in s:
 s=s.replace("\n", "\n"+entry, 1)
p.write_text(s,encoding="utf-8")
PY

git add "$APK" "$SIDE" release/manifest.json release/INDEX.md insurance/README.md index/FILE-CATALOG.md WORK-LOG.md
git diff --cached --check
git config user.name "Android-AI-Access Archive Bot"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git commit -m "archive: restore verified Android-AI-Access 0.0.12 APK"
AUTH="$(printf 'x-access-token:%s' "$ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN" | base64 -w0)"
git -c "http.extraheader=AUTHORIZATION: basic $AUTH" push https://github.com/ywyh9742/Android-AI-Access.git HEAD:main
echo "0.0.12 APK archive committed to main."
