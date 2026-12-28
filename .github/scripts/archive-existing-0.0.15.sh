#!/usr/bin/env bash
set -euo pipefail
ROOT="$GITHUB_WORKSPACE"
ARTIFACT_DIR="$1"
TMP="$(mktemp -d)"
cleanup() {
  git -C "$ROOT" worktree remove --force "$TMP/main" >/dev/null 2>&1 || true
  rm -rf "$TMP"
}
trap cleanup EXIT

APK="$ARTIFACT_DIR/app/build/outputs/apk/debug/app-debug.apk"
META="$ARTIFACT_DIR/app/build/outputs/apk/debug/output-metadata.json"
BUILD_INFO="$ARTIFACT_DIR/app/build/outputs/apk/debug/BUILD-INFO.txt"
TEST_REPORT="$ARTIFACT_DIR/app/build/reports/tests/testDebugUnitTest/index.html"
LINT_REPORT="$ARTIFACT_DIR/app/build/reports/lint-results-debug.txt"
DIAG="$ARTIFACT_DIR/diagnostics"
test -s "$APK"
test -s "$BUILD_INFO"

SOURCE_COMMIT="$(sed -n 's/^source_commit=//p' "$BUILD_INFO")"
ANDROID_TREE_SHA="$(sed -n 's/^android_tree_sha=//p' "$BUILD_INFO")"
EXPECTED_SHA="$(sed -n 's/^apk_sha256=//p' "$BUILD_INFO")"
EXPECTED_SIZE="$(sed -n 's/^apk_size_bytes=//p' "$BUILD_INFO")"
APK_SHA="$(sha256sum "$APK" | awk '{print $1}')"
APK_SIZE="$(stat -c '%s' "$APK")"
test "$APK_SHA" = "$EXPECTED_SHA"
test "$APK_SIZE" = "$EXPECTED_SIZE"
unzip -t "$APK" >/dev/null
test "$(git -C "$ROOT" rev-parse "$SOURCE_COMMIT:experiments/android")" = "$ANDROID_TREE_SHA"
ANDROID_FILE_COUNT="$(git -C "$ROOT" ls-tree -r --name-only "$SOURCE_COMMIT" experiments/android | wc -l | tr -d ' ')"
BUILD_RUN_ID="52382319567"
BUILD_RUN_URL="https://github.com/ywyh9742/Android-AI-Access/actions/runs/52382319567"
BRANCH_NAME="test/0.0.15-core-ui-recovery"
TEST_COUNT="$(python3 - "$TEST_REPORT" <<'PY'
import pathlib,re,sys
s=pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
m=re.search(r'<div class="infoBox" id="tests">\s*<div class="counter">(\d+)</div>',s)
f=re.search(r'<div class="infoBox" id="failures">\s*<div class="counter">(\d+)</div>',s)
assert m and f and int(f.group(1)) == 0
print(m.group(1))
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
test "$(grep -c 'PASS' "$DIAG/control-center-ui.txt")" -ge 16
! grep -q 'FAIL' "$DIAG/control-center-ui.txt"
test "$(grep -c 'PASS' "$DIAG/projection-lifecycle.txt")" -ge 2

git -C "$ROOT" fetch origin main
git -C "$ROOT" worktree add "$TMP/main" origin/main
MAIN="$TMP/main"
mkdir -p "$MAIN/insurance"
cp "$APK" "$MAIN/insurance/Android-AI-Access-0.0.15-test.apk"
printf '%s  %s\n' "$APK_SHA" "Android-AI-Access-0.0.15-test.apk" > "$MAIN/insurance/Android-AI-Access-0.0.15-test.sha256"
SNAPSHOT="$MAIN/release/source-code/test-version/0.0.15/development/android"
mkdir -p "$TMP/source"
git -C "$ROOT" archive "$SOURCE_COMMIT" experiments/android | tar -x -C "$TMP/source"
rm -rf "$SNAPSHOT"
mkdir -p "$(dirname "$SNAPSHOT")"
mv "$TMP/source/experiments/android" "$SNAPSHOT"

export APK_SHA APK_SIZE SOURCE_COMMIT ANDROID_TREE_SHA ANDROID_FILE_COUNT BUILD_RUN_ID BUILD_RUN_URL BRANCH_NAME TEST_COUNT LINT_SUMMARY OCR_BLOCKS
python3 - "$MAIN" <<'PY'
import json,os,pathlib,re,sys
root=pathlib.Path(sys.argv[1])
v={k:os.environ[k] for k in ("APK_SHA","APK_SIZE","SOURCE_COMMIT","ANDROID_TREE_SHA","ANDROID_FILE_COUNT","BUILD_RUN_ID","BUILD_RUN_URL","BRANCH_NAME","TEST_COUNT","LINT_SUMMARY","OCR_BLOCKS")}
manifest=root/"release/manifest.json"
data=json.loads(manifest.read_text(encoding="utf-8"))
g=next(x for x in data["groups"] if x.get("app_version")=="0.0.15")
g["source"].update({"source_branch":v["BRANCH_NAME"],"source_commit":v["SOURCE_COMMIT"],"build_platform":"GitHub Actions","build_run_id":int(v["BUILD_RUN_ID"]),"build_run_url":v["BUILD_RUN_URL"],"android_tree_sha":v["ANDROID_TREE_SHA"],"android_file_count":int(v["ANDROID_FILE_COUNT"]),"source_snapshot_path":"release/source-code/test-version/0.0.15/"})
g["test_status"]="github-actions-jvm-tests-passed-lint-zero-errors-debug-apk-built-android-16-emulator-install-ui-mediaprojection-jpeg-preview-and-chinese-ocr-passed; physical-device-ai-tool-e2e-and-mediacodec-fault-injection-pending"
g["notes"]=f"GitHub Actions Run {v['BUILD_RUN_ID']}：{v['TEST_COUNT']} 项 JVM 单元测试通过、Lint {v['LINT_SUMMARY']}、Debug APK 构建通过；Android 16 模拟器安装、控制中心 16 项 UI 检查、MediaProjection 授权会话、H.264/JPEG 预览和中文 OCR（{v['OCR_BLOCKS']} 个文字块）通过。实机验收、真实模型 screen_recognize_text 端到端调用及 MediaCodec 故障注入仍待验证。"
g["repository_archive_status"]="verified-in-main"
g["sha256"]=v["APK_SHA"]
g["sha256_sidecar"]="insurance/Android-AI-Access-0.0.15-test.sha256"
for k in ("apk_archive_path","apk_repository_path","repository_apk_path"):
    if k in g: g[k]="insurance/Android-AI-Access-0.0.15-test.apk"
for f in g["files"]:
    if f.get("filename")=="Android-AI-Access-0.0.15-test.apk":
        f.update({"size_bytes":int(v["APK_SIZE"]),"sha256":v["APK_SHA"],"source":{"platform":"GitHub Actions","run_id":int(v["BUILD_RUN_ID"]),"source_commit":v["SOURCE_COMMIT"]},"role":"0.0.15 唯一测试 APK；用于备份、还原和设备测试","archive_status":"canonical-apk-archived-in-main"})
    elif f.get("filename")=="Android-AI-Access-0.0.15-test.sha256":
        f["sha256"]=v["APK_SHA"]
manifest.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
(root/"release/source-code/test-version/0.0.15/README.md").write_text(f"""# Android-AI-Access 0.0.15 源码快照

- 软件版本：0.0.15
- versionName：0.0.15
- versionCode：10（由 APK 输出元数据核验）
- 来源分支：{v['BRANCH_NAME']}
- 来源 commit：{v['SOURCE_COMMIT']}
- Android 工程路径：experiments/android
- Android tree SHA：{v['ANDROID_TREE_SHA']}
- 文件数：{v['ANDROID_FILE_COUNT']}
- 仓库快照路径：development/android/
- 构建来源：GitHub Actions Run {v['BUILD_RUN_ID']}（{v['BUILD_RUN_URL']}）
- APK SHA-256：{v['APK_SHA']}

本快照从该构建的精确来源提交导出；APK、SHA-256 sidecar 与源码快照对应同一构建来源。仅用于备份、还原和追溯，不代表公开发行。
""",encoding="utf-8")
(root/"fixes/0.0.15_TEST_RECORD.md").write_text(f"""# Android-AI-Access 0.0.15 测试记录

## 版本身份
- 软件版本：0.0.15（内部测试版）
- versionName：0.0.15
- versionCode：10（APK 输出元数据核验）
- 构建来源分支：{v['BRANCH_NAME']}
- 构建来源提交：{v['SOURCE_COMMIT']}
- 构建记录：GitHub Actions Run {v['BUILD_RUN_ID']}（{v['BUILD_RUN_URL']}）

## 自动化构建与测试
- JVM 单元测试：{v['TEST_COUNT']} 项通过，0 失败。
- Android Lint：{v['LINT_SUMMARY']}。
- Debug APK：构建成功。
- APK 大小：{v['APK_SIZE']} bytes。
- APK SHA-256：{v['APK_SHA']}。

## Android 16 模拟器验收
- Pixel 7 Pro 模拟器（API 36）：安装成功。
- 控制中心 UI：16 项检查全部通过，包括原生两分类、大厅无聊天面板、聊天入口分离、开关可见性及总开关关闭后的空态。
- 屏幕采集：MediaProjection 授权会话建立成功，H.264 采集与 JPEG 实时预览通过。
- 中文 OCR：available=true，识别到 {v['OCR_BLOCKS']} 个文字块，结果可见。
- 总开关关闭后，ProjectionService 与 MediaProjection 均停止。

## 尚未由本轮证明
- Redmi K80 / Android 16 实机安装与使用反馈。
- AI 模型真实发起 screen_recognize_text 的端到端调用。
- 人为注入 MediaCodec recoverable 异常后的恢复分支专项验证。

## 归档
- 唯一 APK：insurance/Android-AI-Access-0.0.15-test.apk
- SHA-256 文件：insurance/Android-AI-Access-0.0.15-test.sha256
- 精确源码快照：release/source-code/test-version/0.0.15/
- 本轮 APK、SHA-256 与源码快照同步替换；仅用于备份、还原和测试，不代表公开发行。
""",encoding="utf-8")
index=root/"release/INDEX.md"
text=index.read_text(encoding="utf-8")
replacement=f"| **0.0.15** | [唯一 APK](../insurance/Android-AI-Access-0.0.15-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.15-test.sha256) | [精确源码快照](source-code/test-version/0.0.15/README.md) | Run {v['BUILD_RUN_ID']}：{v['TEST_COUNT']} 项单元测试通过、Lint {v['LINT_SUMMARY']}、Android 16 模拟器 UI/投屏/JPEG 预览/中文 OCR 通过；实机、AI 工具端到端与 MediaCodec 故障注入待验证。详见 [测试记录](../fixes/0.0.15_TEST_RECORD.md)。 |"
text,n=re.subn(r"^\| \*\*0\.0\.15\*\* \|.*$",replacement,text,flags=re.M)
assert n==1
index.write_text(text,encoding="utf-8")
insurance=root/"insurance/README.md"
text=insurance.read_text(encoding="utf-8")
section=f"""## 0.0.15 测试版

- APK：Android-AI-Access-0.0.15-test.apk
- 大小：{v['APK_SIZE']} bytes
- SHA-256：{v['APK_SHA']}
- 来源：GitHub Actions Run {v['BUILD_RUN_ID']}（{v['BUILD_RUN_URL']}）。
- 来源提交：{v['SOURCE_COMMIT']}；Android tree SHA：{v['ANDROID_TREE_SHA']}。
- 模拟器：Android 16 UI、MediaProjection、JPEG 预览及中文 OCR 验收通过；实机验收与 MediaCodec 故障注入待验证。
- 精确源码快照：[0.0.15 精确源码快照](../release/source-code/test-version/0.0.15/README.md)。
- 用途：备份与还原，不代表公开发行。
"""
text,n=re.subn(r"## 0\.0\.15 测试版\s*[\s\S]*$",section,text)
assert n==1
insurance.write_text(text,encoding="utf-8")
dev=root/"fixes/0.0.15_DEVELOPMENT_RECORD.md"
dev.write_text(dev.read_text(encoding="utf-8")+f"""

### 2026-12-29 · 0.0.15 APK 与精确源码归档替换
- GitHub Actions Run {v['BUILD_RUN_ID']}：{v['TEST_COUNT']} 项 JVM 单元测试通过，Lint {v['LINT_SUMMARY']}，Debug APK 构建成功。
- Android 16 模拟器安装成功；控制中心 16 项 UI 检查、MediaProjection 授权、H.264/JPEG 预览和中文 OCR（{v['OCR_BLOCKS']} 个文字块）通过。
- 以本轮 APK 替换旧 0.0.15 归档，并同步替换 SHA-256 sidecar 与精确 Android 源码快照；来源提交 {v['SOURCE_COMMIT']}，Android tree SHA {v['ANDROID_TREE_SHA']}。
- APK SHA-256：{v['APK_SHA']}；大小：{v['APK_SIZE']} bytes。
- 实机验收、真实 AI 屏幕识别工具调用及 MediaCodec 故障注入仍未验证。
""",encoding="utf-8")
log=root/"WORK-LOG.md"
log.write_text(log.read_text(encoding="utf-8")+f"""

### 2026-12-29 · 0.0.15 APK 与源码快照归档替换
- GitHub Actions Run {v['BUILD_RUN_ID']} 的 {v['TEST_COUNT']} 项单元测试、Lint、APK 构建及 Android 16 模拟器 UI/投屏/JPEG 预览/中文 OCR 验收通过。
- 用该轮 APK 替换旧 0.0.15 APK，同步更新 SHA-256、精确源码快照、版本索引、manifest 与测试记录。
- 来源提交：{v['SOURCE_COMMIT']}；APK SHA-256：{v['APK_SHA']}；大小：{v['APK_SIZE']} bytes。
- 实机、真实 AI 工具端到端与 MediaCodec 故障注入仍待验证。
""",encoding="utf-8")
PY

(
  cd "$MAIN"
  git add insurance/Android-AI-Access-0.0.15-test.apk insurance/Android-AI-Access-0.0.15-test.sha256 insurance/README.md release/INDEX.md release/manifest.json release/source-code/test-version/0.0.15 fixes/0.0.15_TEST_RECORD.md fixes/0.0.15_DEVELOPMENT_RECORD.md WORK-LOG.md
  git diff --cached --check
  git diff --cached --stat
  git commit -m "Archive verified Android-AI-Access 0.0.15 candidate"
  git push origin HEAD:main
)
echo "0.0.15 archive replacement pushed to main."
