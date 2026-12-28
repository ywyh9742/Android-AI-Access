#!/usr/bin/env bash
set -euo pipefail
ROOT="$GITHUB_WORKSPACE"
ARTIFACT_DIR="$1"
RUN_ID="52384012340"
RUN_URL="https://github.com/ywyh9742/Android-AI-Access/actions/runs/$RUN_ID"
BRANCH_NAME="test/0.0.15-core-ui-recovery"
TMP="$(mktemp -d)"
cleanup() {
  git -C "$ROOT" worktree remove --force "$TMP/main" >/dev/null 2>&1 || true
  rm -rf "$TMP"
}
trap cleanup EXIT
APK="$ARTIFACT_DIR/app/build/outputs/apk/debug/app-debug.apk"
APK_SUM="$ARTIFACT_DIR/app/build/outputs/apk/debug/app-debug.apk.sha256"
META="$ARTIFACT_DIR/app/build/outputs/apk/debug/output-metadata.json"
BUILD_INFO="$ARTIFACT_DIR/app/build/outputs/apk/debug/BUILD-INFO.txt"
TEST_REPORT="$ARTIFACT_DIR/app/build/reports/tests/testDebugUnitTest/index.html"
LINT_REPORT="$ARTIFACT_DIR/app/build/reports/lint-results-debug.txt"
DIAG="$ARTIFACT_DIR/diagnostics"
for f in "$APK" "$APK_SUM" "$META" "$BUILD_INFO" "$TEST_REPORT" "$LINT_REPORT" "$DIAG/summary.txt" "$DIAG/control-center-ui.txt" "$DIAG/projection-lifecycle.txt" "$DIAG/ocr-result.txt" "$DIAG/ocr-ui-automation.txt" "$DIAG/install.txt"; do
  test -s "$f" || { echo "Required artifact file missing or empty: $f" >&2; exit 1; }
done
python3 - "$META" <<'PY'
import json,sys
m=json.load(open(sys.argv[1],encoding="utf-8"))
assert m["applicationId"]=="dev.feiyu.faar", m
e=m["elements"][0]
assert e["versionName"]=="0.0.15" and e["versionCode"]==10 and e["outputFile"]=="app-debug.apk", e
PY
SOURCE_COMMIT="$(sed -n 's/^source_commit=//p' "$BUILD_INFO")"
ANDROID_TREE_SHA="$(sed -n 's/^android_tree_sha=//p' "$BUILD_INFO")"
EXPECTED_SHA="$(sed -n 's/^apk_sha256=//p' "$BUILD_INFO")"
EXPECTED_SIZE="$(sed -n 's/^apk_size_bytes=//p' "$BUILD_INFO")"
APK_SHA="$(sha256sum "$APK" | awk '{print $1}')"
APK_SIZE="$(stat -c '%s' "$APK")"
test "$APK_SHA" = "$EXPECTED_SHA"
test "$APK_SIZE" = "$EXPECTED_SIZE"
(cd "$ARTIFACT_DIR" && sha256sum -c "app/build/outputs/apk/debug/app-debug.apk.sha256")
unzip -t "$APK" >/dev/null
git -C "$ROOT" fetch --unshallow --no-tags origin "$BRANCH_NAME"
git -C "$ROOT" cat-file -e "$SOURCE_COMMIT^{commit}"
test "$(git -C "$ROOT" rev-parse "$SOURCE_COMMIT:experiments/android")" = "$ANDROID_TREE_SHA"
ANDROID_FILE_COUNT="$(git -C "$ROOT" ls-tree -r --name-only "$SOURCE_COMMIT" experiments/android | wc -l | tr -d ' ')"
TEST_COUNT="$(python3 - "$TEST_REPORT" <<'PY'
import pathlib,re,sys
s=pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
tests=re.search(r'<div class="infoBox" id="tests">\s*<div class="counter">(\d+)</div>',s)
fails=re.search(r'<div class="infoBox" id="failures">\s*<div class="counter">(\d+)</div>',s)
assert tests and fails and int(fails.group(1))==0, (tests,fails)
print(tests.group(1))
PY
)"
LINT_SUMMARY="$(grep -Eo '0 errors, [0-9]+ warnings' "$LINT_REPORT" | tail -n 1)"
OCR_BLOCKS="$(sed -n 's/.*blockCount=\([0-9][0-9]*\).*/\1/p' "$DIAG/ocr-result.txt" | head -n 1)"
test -n "$LINT_SUMMARY" && test -n "$OCR_BLOCKS"
grep -q 'install_exit=0' "$DIAG/summary.txt"
grep -q 'mediaprojection_session=1' "$DIAG/summary.txt"
grep -q 'jpeg_preview=1' "$DIAG/summary.txt"
grep -q 'ocr_success=1' "$DIAG/summary.txt"
grep -q 'ui_layout_success=1' "$DIAG/summary.txt"
grep -q 'available=true' "$DIAG/ocr-result.txt"
grep -q 'confirmation_dialog_dismissed: PASS' "$DIAG/ocr-ui-automation.txt"
grep -q 'ocr_result_rendered: PASS' "$DIAG/ocr-ui-automation.txt"
test "$(grep -c 'PASS' "$DIAG/control-center-ui.txt")" -eq 16
! grep -q 'FAIL' "$DIAG/control-center-ui.txt"
test "$(grep -c 'PASS' "$DIAG/projection-lifecycle.txt")" -eq 2
grep -q 'Success' "$DIAG/install.txt"
test -f "$DIAG/crash-buffer.txt"
test ! -s "$DIAG/crash-buffer.txt"
git -C "$ROOT" fetch origin main
git -C "$ROOT" worktree add "$TMP/main" origin/main
MAIN="$TMP/main"
OLD_APK="$MAIN/insurance/Android-AI-Access-0.0.15-test.apk"
OLD_SUM="$MAIN/insurance/Android-AI-Access-0.0.15-test.sha256"
test -s "$OLD_APK" && test -s "$OLD_SUM"
OLD_SHA="$(sha256sum "$OLD_APK" | awk '{print $1}')"
python3 - "$MAIN/release/manifest.json" "$OLD_SHA" <<'PY'
import json,sys
d=json.load(open(sys.argv[1],encoding="utf-8"))
g=next(x for x in d["groups"] if x.get("app_version")=="0.0.15")
assert g["sha256"]==sys.argv[2], (g.get("sha256"),sys.argv[2])
assert g["repository_apk_path"]=="insurance/Android-AI-Access-0.0.15-test.apk"
PY
(cd "$MAIN/insurance" && sha256sum -c "$(basename "$OLD_SUM")")
cp "$APK" "$OLD_APK"
printf '%s  %s\n' "$APK_SHA" "Android-AI-Access-0.0.15-test.apk" > "$OLD_SUM"
SNAPSHOT="$MAIN/release/source-code/test-version/0.0.15/development/android"
mkdir -p "$TMP/source"
git -C "$ROOT" archive "$SOURCE_COMMIT" experiments/android | tar -x -C "$TMP/source"
rm -rf "$SNAPSHOT"
mkdir -p "$(dirname "$SNAPSHOT")"
mv "$TMP/source/experiments/android" "$SNAPSHOT"
export APK_SHA APK_SIZE SOURCE_COMMIT ANDROID_TREE_SHA ANDROID_FILE_COUNT RUN_ID RUN_URL BRANCH_NAME TEST_COUNT LINT_SUMMARY OCR_BLOCKS
python3 - "$MAIN" <<'PY'
import json,os,pathlib,re,sys
root=pathlib.Path(sys.argv[1])
v={k:os.environ[k] for k in ("APK_SHA","APK_SIZE","SOURCE_COMMIT","ANDROID_TREE_SHA","ANDROID_FILE_COUNT","RUN_ID","RUN_URL","BRANCH_NAME","TEST_COUNT","LINT_SUMMARY","OCR_BLOCKS")}
manifest=root/"release/manifest.json"
data=json.loads(manifest.read_text(encoding="utf-8"))
g=next(x for x in data["groups"] if x.get("app_version")=="0.0.15")
g["label"]="内部测试版｜唯一 APK、SHA-256 与精确源码快照已替换；Android 16 模拟器验收通过，实机待确认"
g["archive_status"]="apk-sha256-and-exact-source-snapshot-archived-in-main"
g["source"].update({
 "source_branch":v["BRANCH_NAME"],"source_commit":v["SOURCE_COMMIT"],
 "version_name_from_source":"0.0.15","version_code_from_source":10,
 "build_platform":"GitHub Actions","build_run_id":int(v["RUN_ID"]),
 "build_run_url":v["RUN_URL"],"android_tree_sha":v["ANDROID_TREE_SHA"],
 "android_file_count":int(v["ANDROID_FILE_COUNT"]),
 "source_snapshot_path":"release/source-code/test-version/0.0.15/"
})
g["test_status"]="github-actions-166-jvm-tests-passed-lint-zero-errors-150-warnings; android16-emulator-install-control-center-ui-16-checks-mediaprojection-jpeg-preview-and-chinese-ocr-passed; physical-device-ai-tool-e2e-and-mediacodec-fault-injection-pending"
g["notes"]=f"GitHub Actions Run {v['RUN_ID']}：{v['TEST_COUNT']} 项 JVM 单元测试通过、0 失败；Lint {v['LINT_SUMMARY']}；Debug APK 构建成功。Pixel 7 Pro / Android 16 模拟器安装成功，控制中心 16 项 UI 检查通过，MediaProjection 授权会话与实时 JPEG 预览通过，中文 OCR available=true（{v['OCR_BLOCKS']} 个文字块）且结果回显；关闭总开关后投屏会话与服务停止。源码包含 MediaCodec recoverable 恢复分支，但故障注入、长时间稳定性、真实 AI 工具端到端调用和 Redmi K80 实机验收仍待验证。"
g["repository_archive_status"]="verified-in-main"
g["sha256"]=v["APK_SHA"]
g["sha256_sidecar"]="insurance/Android-AI-Access-0.0.15-test.sha256"
g["repository_apk_path"]="insurance/Android-AI-Access-0.0.15-test.apk"
for f in g["files"]:
 if f.get("filename")=="Android-AI-Access-0.0.15-test.apk":
  f.update({"path":"insurance/Android-AI-Access-0.0.15-test.apk","size_bytes":int(v["APK_SIZE"]),"sha256":v["APK_SHA"],"source":{"platform":"GitHub Actions","run_id":int(v["RUN_ID"]),"source_commit":v["SOURCE_COMMIT"]},"role":"0.0.15 唯一测试 APK；用于备份、还原和设备测试"})
 elif f.get("filename")=="Android-AI-Access-0.0.15-test.sha256":
  f.update({"path":"insurance/Android-AI-Access-0.0.15-test.sha256","sha256":v["APK_SHA"]})
manifest.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
(root/"release/source-code/test-version/0.0.15/README.md").write_text(f"""# Android-AI-Access 0.0.15 源码快照

- 软件版本：0.0.15（内部测试版）
- 构建输出元数据：versionName 0.0.15 / versionCode 10
- 来源分支：{v['BRANCH_NAME']}
- 来源 commit：{v['SOURCE_COMMIT']}
- Android 工程路径：experiments/android
- Android tree SHA：{v['ANDROID_TREE_SHA']}
- 文件数：{v['ANDROID_FILE_COUNT']}
- 仓库快照路径：development/android/
- 构建来源：GitHub Actions Run {v['RUN_ID']}（{v['RUN_URL']}）
- 唯一 APK SHA-256：{v['APK_SHA']}

本快照从本轮 APK 的精确来源提交导出；APK、SHA-256 sidecar 与源码快照对应同一构建来源。仅用于备份、还原和追溯，不代表公开发行。
""",encoding="utf-8")
(root/"fixes/0.0.15_TEST_RECORD.md").write_text(f"""# Android-AI-Access 0.0.15 测试与归档记录

## 最终版本身份
- 分类：内部测试版
- 构建输出元数据：包名 dev.feiyu.faar，versionName 0.0.15，versionCode 10
- 来源分支：{v['BRANCH_NAME']}
- 来源 commit：{v['SOURCE_COMMIT']}
- Android tree SHA：{v['ANDROID_TREE_SHA']}（{v['ANDROID_FILE_COUNT']} 个文件）
- 精确源码快照：release/source-code/test-version/0.0.15/

## 唯一 APK（本轮已替换旧归档）
- 仓库路径：insurance/Android-AI-Access-0.0.15-test.apk
- SHA-256 sidecar：insurance/Android-AI-Access-0.0.15-test.sha256
- 文件大小：{v['APK_SIZE']} bytes
- SHA-256：{v['APK_SHA']}
- 构建来源：GitHub Actions Run {v['RUN_ID']}（{v['RUN_URL']}）
- 构建 Artifact：https://github.com/ywyh9742/Android-AI-Access/actions/runs/{v['RUN_ID']}/artifacts/18087062546
- APK SHA-256 已从下载的原始 APK 二进制重新计算，并与构建元数据、sidecar 一致；ZIP 完整性检查通过。
- 每个软件版本只保留这一份 APK；本轮替换了旧 APK、sidecar 和对应源码快照，不新增第二份版本包。

## 自动化构建与测试
- JVM 单元测试：{v['TEST_COUNT']} 项通过，0 失败、0 忽略。
- Android Lint：{v['LINT_SUMMARY']}。
- Debug APK：构建成功，Artifact 上传成功。

## Android 16 模拟器验收（与本轮 APK/源码同一来源）
- 模拟器：Pixel 7 Pro profile，Android 16 / API 36 / x86_64。
- 安装：成功；崩溃日志缓冲区为空。
- 控制中心 UI：16 项检查全部 PASS，包括原生双分类、大厅无聊天面板、聊天页面独立、开关可见性及总开关关闭后的原生空态。
- 屏幕采集：MediaProjection 授权会话建立成功，实时 JPEG 预览通过；关闭总开关后 MediaProjection 会话与 ProjectionService 均停止。
- 中文 OCR：available=true，识别到 {v['OCR_BLOCKS']} 个文字块；确认弹窗关闭，识别结果在页面回显。
- 本轮模拟器证据只证明上述实际检查项，不等同于长时间 H.264 录制稳定性或所有编码器故障恢复场景通过。

## 尚未由本轮证明
- Redmi K80 / Android 16 实机安装与使用反馈。
- AI 模型真实发起 screen_recognize_text 的端到端调用。
- 人为注入 MediaCodec recoverable 异常后的恢复分支专项验证。
- 长时间持续采集、退出投屏界面再返回首页等稳定性场景。

源码中的 ProjectionService.kt 已包含 MediaCodec recoverable 恢复分支；本轮没有进行故障注入，故只记录为代码实现存在，不记录为恢复测试通过。

## 归档
- 唯一 APK：insurance/Android-AI-Access-0.0.15-test.apk
- SHA-256：insurance/Android-AI-Access-0.0.15-test.sha256
- 精确源码快照：release/source-code/test-version/0.0.15/
- manifest、版本总表、源码快照导航、保险归档指南、开发记录和工作日志已同步。
""",encoding="utf-8")
index=root/"release/INDEX.md"
s=index.read_text(encoding="utf-8")
row=f"| **0.0.15** | [唯一归档 APK](../insurance/Android-AI-Access-0.0.15-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.15-test.sha256)（{v['APK_SIZE']} bytes；{v['APK_SHA'][:8]}…） | [精确源码快照](source-code/test-version/0.0.15/README.md) | Run {v['RUN_ID']}：{v['TEST_COUNT']} 项单测通过、Lint {v['LINT_SUMMARY']}；同一来源 Android 16 模拟器 16 项 UI、MediaProjection/JPEG 预览和中文 OCR 通过；实机、AI 工具端到端与 MediaCodec 故障注入待验证。详见 [测试记录](../fixes/0.0.15_TEST_RECORD.md)。 |"
lines=s.splitlines()
matches=[i for i,x in enumerate(lines) if x.startswith("| **0.0.15** |")]
assert len(matches)==1, matches
lines[matches[0]]=row
index.write_text("\n".join(lines)+"\n",encoding="utf-8")
srcnav=root/"release/source-code/README.md"
s=srcnav.read_text(encoding="utf-8")
lines=s.splitlines()
matches=[i for i,x in enumerate(lines) if x.startswith("| 0.0.15 |")]
assert len(matches)==1, matches
lines[matches[0]]=f"| 0.0.15 | {v['SOURCE_COMMIT']} | {v['ANDROID_TREE_SHA']} | {v['ANDROID_FILE_COUNT']} |"
srcnav.write_text("\n".join(lines)+"\n",encoding="utf-8")
insurance=root/"index/archives/INSURANCE.md"
s=insurance.read_text(encoding="utf-8")
start=s.index("## 0.0.15 测试版")
s=s[:start]+f"""## 0.0.15 测试版

- 唯一 APK：Android-AI-Access-0.0.15-test.apk
- SHA-256 sidecar：Android-AI-Access-0.0.15-test.sha256
- 大小：{v['APK_SIZE']} bytes
- SHA-256：{v['APK_SHA']}
- 来源：GitHub Actions Run {v['RUN_ID']}，提交 {v['SOURCE_COMMIT']}。
- 精确源码快照：[0.0.15](../../release/source-code/test-version/0.0.15/README.md)，Android tree SHA {v['ANDROID_TREE_SHA']}（{v['ANDROID_FILE_COUNT']} 个文件）。
- 自动化：{v['TEST_COUNT']} 项 JVM 单测通过；Lint {v['LINT_SUMMARY']}。
- Android 16 模拟器：与本轮 APK 同一来源；安装、16 项 UI、MediaProjection/JPEG 预览、中文 OCR（{v['OCR_BLOCKS']} 个文字块）通过。
- 实机、真实 AI 工具端到端、长时间采集与 MediaCodec 故障注入仍待验证。归档仅用于备份、还原和追溯，不代表公开发行。
"""
insurance.write_text(s,encoding="utf-8")
dev=root/"fixes/0.0.15_DEVELOPMENT_RECORD.md"
dev.write_text(dev.read_text(encoding="utf-8")+f"""

### 2026-12-29 · 同一源码版本 Android 16 模拟器验收与唯一 APK 替换
- GitHub Actions Run {v['RUN_ID']}（{v['RUN_URL']}）：{v['TEST_COUNT']} 项 JVM 单元测试通过、0 失败；Lint {v['LINT_SUMMARY']}；Debug APK 构建和 Artifact 上传成功。
- 本轮 APK：{v['APK_SIZE']} bytes，SHA-256 {v['APK_SHA']}；构建输出元数据确认 versionName 0.0.15 / versionCode 10。
- 来源 commit {v['SOURCE_COMMIT']}；Android tree SHA {v['ANDROID_TREE_SHA']}，共 {v['ANDROID_FILE_COUNT']} 个文件。APK、sidecar 与源码快照来自同一来源。
- Android 16 模拟器安装成功；控制中心 16 项 UI 检查通过；MediaProjection 授权会话与实时 JPEG 预览通过；中文 OCR available=true、{v['OCR_BLOCKS']} 个文字块，确认弹窗关闭且结果回显；关闭总开关后投屏会话和服务停止。
- 本轮将该 APK、SHA-256 sidecar 和精确源码快照替换为 0.0.15 唯一归档，旧 APK 不再保留为第二份版本包。
- 代码含 MediaCodec recoverable 恢复分支，但本轮未做故障注入；实机、长时间采集与真实 AI 工具端到端仍待验证。
""",encoding="utf-8")
worklog=root/"WORK-LOG.md"
w=worklog.read_text(encoding="utf-8")
entry=f"""- **2026-12-29｜替换 0.0.15 唯一 APK 并完成同源码模拟器验收归档** — 复用已成功构建的 GitHub Actions Run {v['RUN_ID']} Artifact，不重复构建。下载 APK 后复算 SHA-256：{v['APK_SHA']}，大小 {v['APK_SIZE']} bytes；与 BUILD-INFO、APK sidecar 一致，ZIP 完整性检查通过，构建输出元数据为 versionName 0.0.15 / versionCode 10。来源 commit {v['SOURCE_COMMIT']}，Android tree SHA {v['ANDROID_TREE_SHA']}，{v['ANDROID_FILE_COUNT']} 个文件。Run {v['RUN_ID']} 的 {v['TEST_COUNT']} 项 JVM 单测通过、Lint {v['LINT_SUMMARY']}；同一 APK/源码 Android 16 模拟器安装、16 项 UI、MediaProjection/JPEG 预览、中文 OCR（{v['OCR_BLOCKS']} 块）通过。用新 APK 替换旧 0.0.15 APK/sidecar/源码快照，并同步 manifest、版本总表、源码导航、保险指南、测试/开发记录和本日志。MediaCodec 故障注入、长时间采集、AI 工具端到端与实机仍待验证；未更改七个固定一级目录或任何分支结构。

"""
assert len(re.findall(r"^- \*\*",w,re.M))==19, len(re.findall(r"^- \*\*",w,re.M))
worklog.write_text(entry+w,encoding="utf-8")
PY
(
  cd "$MAIN"
  git add insurance/Android-AI-Access-0.0.15-test.apk insurance/Android-AI-Access-0.0.15-test.sha256 release/INDEX.md release/manifest.json release/source-code/README.md release/source-code/test-version/0.0.15 index/archives/INSURANCE.md fixes/0.0.15_TEST_RECORD.md fixes/0.0.15_DEVELOPMENT_RECORD.md WORK-LOG.md
  git diff --cached --check -- . ':!release/source-code/test-version/0.0.15/development/android/**'
  git diff --cached --name-only
  git config user.name "github-actions[bot]"
  git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
  git commit -m "Replace Android-AI-Access 0.0.15 canonical APK and evidence"
  COMMIT="$(git rev-parse HEAD)"
  test "$(git rev-parse "$COMMIT:release/source-code/test-version/0.0.15/development/android")" = "$ANDROID_TREE_SHA"
  test "$(sha256sum insurance/Android-AI-Access-0.0.15-test.apk | awk '{print $1}')" = "$APK_SHA"
  git push origin HEAD:main
  echo "ARCHIVE_COMMIT=$COMMIT"
)
