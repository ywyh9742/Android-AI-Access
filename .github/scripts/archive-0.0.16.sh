#!/usr/bin/env bash
set -euo pipefail
set -x

ROOT="$GITHUB_WORKSPACE"
OUT="$RUNNER_TEMP/android-ai-access-0.0.16"
MAIN="$ROOT/main-archive"
APK="$OUT/Android-AI-Access-0.0.16-test.apk"
SHA_FILE="$OUT/Android-AI-Access-0.0.16-test.sha256"
test -s "$APK"
test -s "$SHA_FILE"
test -d "$MAIN/.git"
EXPECTED_TREE="ed1acd1d25a0c28737bf9b5f7bfe13b5cc3fe2f7"
ACTUAL_TREE="$(git rev-parse "$GITHUB_SHA:development/android")"
FILE_COUNT="$(git ls-tree -r --name-only "$GITHUB_SHA" development/android | wc -l | tr -d ' ')"
test "$ACTUAL_TREE" = "$EXPECTED_TREE"
test "$FILE_COUNT" = "118"
mkdir -p "$MAIN/insurance"
cp "$APK" "$MAIN/insurance/Android-AI-Access-0.0.16-test.apk"
cp "$SHA_FILE" "$MAIN/insurance/Android-AI-Access-0.0.16-test.sha256"
(cd "$MAIN/insurance" && sha256sum -c Android-AI-Access-0.0.16-test.sha256)
export APK_SHA="$(cut -d ' ' -f 1 "$SHA_FILE")"
export APK_SIZE="$(stat -c '%s' "$APK")"
export SOURCE_COMMIT="$GITHUB_SHA"
export SOURCE_BRANCH="$GITHUB_REF_NAME"
export ANDROID_TREE_SHA="$ACTUAL_TREE"
export ANDROID_FILE_COUNT="$FILE_COUNT"
export RUN_ID="$GITHUB_RUN_ID"
export RUN_URL="https://github.com/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID"
export TEST_COUNTS="$(sed -n 's/^test_counts=//p' "$OUT/BUILD-INFO.txt")"
python3 - "$MAIN" <<'PY'
import json, os, pathlib, re, sys
root = pathlib.Path(sys.argv[1])
v = {k: os.environ[k] for k in ("APK_SHA","APK_SIZE","SOURCE_COMMIT","SOURCE_BRANCH","ANDROID_TREE_SHA","ANDROID_FILE_COUNT","RUN_ID","RUN_URL","TEST_COUNTS")}
apk = "Android-AI-Access-0.0.16-test.apk"
sidecar = "Android-AI-Access-0.0.16-test.sha256"
mp = root / "release/manifest.json"
data = json.loads(mp.read_text(encoding="utf-8"))
e = next(x for x in data["groups"] if x.get("app_version") == "0.0.16")
e["label"] = "内部测试版｜唯一 APK 与 SHA-256 已归档；自动化构建通过，模拟器与实机待验证"
e["archive_status"] = "apk-sha256-and-source-snapshot-archived-in-main"
e["source"].update({
 "source_branch":v["SOURCE_BRANCH"],"source_commit":v["SOURCE_COMMIT"],
 "build_platform":"GitHub Actions","build_run_id":int(v["RUN_ID"]),"build_run_url":v["RUN_URL"],
 "version_name_from_apk":"0.0.16","version_code_from_apk":11,
 "android_tree_sha":v["ANDROID_TREE_SHA"],"android_file_count":int(v["ANDROID_FILE_COUNT"]),
 "source_snapshot_path":"release/source-code/test-version/0.0.16/"
})
e["test_status"] = "github-actions-unit-tests-passed-lint-passed-instrumentation-apk-compiled-debug-apk-built;android16-emulator-and-physical-device-pending"
e["notes"] = (f"GitHub Actions Run {v['RUN_ID']}：JVM 单元测试 tests/failures/errors/skipped={v['TEST_COUNTS']}；Lint 通过；Android Instrumentation 测试 APK 编译成功（未在设备执行）；Debug APK 构建成功。"
 "APK 内包名 dev.feiyu.faar、versionName 0.0.16、versionCode 11 已由 aapt 与 Gradle 输出元数据双重核验。"
 "源码树与 0.0.16 不可变快照一致（118 文件）。Android 16 模拟器与 Redmi K80 实机验收尚未执行；无障碍服务故障直接根因仍待实机日志确认。")
e["repository_archive_status"] = "verified-in-main"
e["repository_apk_path"] = "insurance/" + apk
e["sha256"] = v["APK_SHA"]
e["sha256_sidecar"] = "insurance/" + sidecar
e["source_snapshot_path"] = "release/source-code/test-version/0.0.16/"
e["files"] = [
 {"id":"app-0.0.16-canonical-apk","path":"insurance/"+apk,"filename":apk,"extension":".apk","media_type":"application/vnd.android.package-archive","size_bytes":int(v["APK_SIZE"]),"sha256":v["APK_SHA"],"source":{"platform":"GitHub Actions","run_id":int(v["RUN_ID"]),"source_commit":v["SOURCE_COMMIT"]},"role":"0.0.16 唯一测试 APK；用于备份、还原和设备测试"},
 {"id":"app-0.0.16-apk-sha256","path":"insurance/"+sidecar,"filename":sidecar,"sha256":v["APK_SHA"]}
]
mp.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")

p = root / "release/source-code/test-version/0.0.16/README.md"
s = p.read_text(encoding="utf-8")
s = s.replace("- 源码侧 versionCode：11（尚未由 APK 二进制核验）","- APK 已核验：包名 dev.feiyu.faar，versionName 0.0.16，versionCode 11")
s = s.replace("- APK：尚未构建",f"- 唯一 APK：insurance/{apk}\n- SHA-256：{v['APK_SHA']}\n- APK 大小：{v['APK_SIZE']} bytes\n- 构建：GitHub Actions Run {v['RUN_ID']}（{v['RUN_URL']}）")
s = s.replace("本快照尚未执行 Gradle 单元测试、Lint、APK 构建、Android 16 模拟器或 Redmi K80 实机验证。","本轮 GitHub Actions 已完成 Gradle JVM 单元测试、Lint、Android Instrumentation 测试 APK 编译及 Debug APK 构建；模拟器与 Redmi K80 实机验证仍待执行。")
p.write_text(s,encoding="utf-8")

p = root / "fixes/0.0.16_TEST_RECORD.md"
s = p.read_text(encoding="utf-8")
s = s.replace("**尚未测试**","**自动化构建通过；模拟器与实机验收待执行**",1)
s = s.replace("0.0.16 当前只有源码快照，尚未生成 APK。Gradle、Lint、模拟器和 Redmi K80 实机测试均未执行；没有任何项目可标记为通过。",
 f"GitHub Actions Run {v['RUN_ID']} 已完成 Gradle JVM 单元测试、Lint、Android Instrumentation 测试 APK 编译及 Debug APK 构建。测试计数（tests/failures/errors/skipped）：{v['TEST_COUNTS']}。APK 已核验并归档；Android 16 模拟器与 Redmi K80 实机测试尚未执行。")
s += f"""

## 2026-12-29 自动化构建与 APK 归档
- CI：GitHub Actions Run {v['RUN_ID']}（{v['RUN_URL']}）。
- 来源分支：{v['SOURCE_BRANCH']}；来源提交：{v['SOURCE_COMMIT']}。
- Android 源码树：{v['ANDROID_TREE_SHA']}（{v['ANDROID_FILE_COUNT']} 个文件），与不可变 0.0.16 源码快照一致。
- JVM 单元测试计数（tests/failures/errors/skipped）：{v['TEST_COUNTS']}。
- Android Lint：通过。
- Android Instrumentation 测试 APK：编译通过；未在模拟器/设备执行。
- Debug APK：构建成功；aapt 与 Gradle 输出元数据均确认包名 dev.feiyu.faar、versionName 0.0.16、versionCode 11。
- 唯一 APK：insurance/{apk}；大小 {v['APK_SIZE']} bytes。
- SHA-256：{v['APK_SHA']}；sidecar：insurance/{sidecar}。
- 自动化构建不代表模拟器或 Redmi K80 实机验收通过；无障碍故障直接根因仍待设备日志确认。
"""
p.write_text(s,encoding="utf-8")

p = root / "fixes/0.0.16_DEVELOPMENT_RECORD.md"
p.write_text(p.read_text(encoding="utf-8") + f"""

## 2026-12-29 · 首轮自动化构建与归档
- GitHub Actions Run {v['RUN_ID']}：JVM 单元测试计数（tests/failures/errors/skipped）{v['TEST_COUNTS']}；Lint 通过；Android Instrumentation 测试 APK 编译通过；Debug APK 构建成功。
- APK 二进制身份：dev.feiyu.faar / 0.0.16 / versionCode 11。
- APK 已按唯一版本规则归档至 insurance/{apk}，SHA-256 {v['APK_SHA']}，大小 {v['APK_SIZE']} bytes。
- 构建来源提交 {v['SOURCE_COMMIT']}；Android tree SHA {v['ANDROID_TREE_SHA']}，118 个文件，与不可变源码快照一致。
- 模拟器与 Redmi K80 实机尚未执行；不宣称无障碍故障已实机修复。
""",encoding="utf-8")

p = root / "release/INDEX.md"
s = p.read_text(encoding="utf-8")
row = (f"| **0.0.16** | [唯一 APK](../insurance/{apk}) · [SHA-256](../insurance/{sidecar}) | "
 "[源码快照](source-code/test-version/0.0.16/README.md) | "
 f"Run {v['RUN_ID']}：单元测试 {v['TEST_COUNTS']}（tests/failures/errors/skipped），Lint 通过，APK 构建并归档；"
 "Android 16 模拟器与 Redmi K80 实机待验证。详见 [测试记录](../fixes/0.0.16_TEST_RECORD.md)。 |")
s,n = re.subn(r"^\\| \\*\\*0\\.0\\.16\\*\\* \\|.*$",row,s,flags=re.M)
assert n == 1, f"0.0.16 index rows={n}"
p.write_text(s,encoding="utf-8")

p = root / "index/archives/INSURANCE.md"
s = p.read_text(encoding="utf-8")
s = re.sub(r"新测试序列：([^\\n]*)",lambda m:m.group(0).rstrip("。")+"、0.0.16。",s,count=1)
s += f"""

## 0.0.16 测试版

- 唯一 APK：{apk}
- SHA-256 sidecar：{sidecar}
- 大小：{v['APK_SIZE']} bytes
- SHA-256：{v['APK_SHA']}
- 来源：GitHub Actions Run {v['RUN_ID']}（{v['RUN_URL']}），提交 {v['SOURCE_COMMIT']}。
- 包名：dev.feiyu.faar；versionName：0.0.16；versionCode：11。
- 源码快照：[0.0.16 精确源码快照](../../release/source-code/test-version/0.0.16/README.md)，Android tree SHA {v['ANDROID_TREE_SHA']}（118 个文件）。
- 自动化构建通过；Android 16 模拟器与 Redmi K80 实机验收待执行。
- 用途：备份与还原，不代表公开发行。
"""
p.write_text(s,encoding="utf-8")

p = root / "index/FILE-CATALOG.md"
s = p.read_text(encoding="utf-8")
s = s.replace(
 "insurance/Android-AI-Access-0.0.15-test.apk 与同名 .sha256：0.0.15 当前归档 APK 及校验文件。",
 "insurance/Android-AI-Access-0.0.15-test.apk 与同名 .sha256：0.0.15 当前归档 APK 及校验文件。\\n- insurance/Android-AI-Access-0.0.16-test.apk 与同名 .sha256：0.0.16 当前唯一归档 APK 及校验文件。")
s = s.replace(
 "release/source-code/test-version/0.0.16/：基于 0.0.15 创建的 0.0.16 完整 Android 源码快照；APK 尚未构建。",
 "release/source-code/test-version/0.0.16/：基于 0.0.15 创建的 0.0.16 完整 Android 源码快照；唯一 APK 已归档至 insurance/。")
p.write_text(s,encoding="utf-8")

p = root / "WORK-LOG.md"
p.write_text(p.read_text(encoding="utf-8") + f"""

- **2026-12-29｜0.0.16 首轮自动化构建与 APK 归档** — GitHub Actions Run {v['RUN_ID']}（{v['RUN_URL']}）完成：JVM 单元测试计数（tests/failures/errors/skipped）{v['TEST_COUNTS']}，Lint 通过，Android Instrumentation 测试 APK 编译通过，Debug APK 构建成功。由 aapt 与 Gradle 输出元数据双重核验包名 dev.feiyu.faar、versionName 0.0.16、versionCode 11。APK 大小 {v['APK_SIZE']} bytes，SHA-256 {v['APK_SHA']}，已作为 0.0.16 唯一 APK 归档至 insurance/，并更新 sidecar、manifest、版本总表、源码快照说明、保险指南、测试/开发记录与文件目录。来源提交 {v['SOURCE_COMMIT']}，Android tree SHA {v['ANDROID_TREE_SHA']}（118 个文件），与不可变源码快照一致。模拟器和 Redmi K80 实机尚未验证；未宣称无障碍故障已修复。
""",encoding="utf-8")
PY

cd "$MAIN"
git diff --check
git add insurance/Android-AI-Access-0.0.16-test.apk insurance/Android-AI-Access-0.0.16-test.sha256 release/manifest.json release/INDEX.md release/source-code/test-version/0.0.16/README.md fixes/0.0.16_TEST_RECORD.md fixes/0.0.16_DEVELOPMENT_RECORD.md index/archives/INSURANCE.md index/FILE-CATALOG.md WORK-LOG.md
git diff --cached --check
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git commit -m "Archive Android-AI-Access 0.0.16 test APK"
git push origin HEAD:main
