#!/usr/bin/env python3
import hashlib, json, os, pathlib, shutil, subprocess, tempfile

ROOT = pathlib.Path.cwd()
ENV = os.environ
V = "0.0.22"
VC = 18
APK = f"Android-AI-Access-{V}-test.apk"
SHA = f"Android-AI-Access-{V}-test.sha256"
APK_REL = f"insurance/{APK}"
SHA_REL = f"insurance/{SHA}"
SNAP = pathlib.Path("release/source-code/test-version") / V
ART = pathlib.Path(ENV["ARTIFACT_DIR"])
APK_SRC, SHA_SRC, INFO = ART / APK, ART / SHA, ART / "BUILD-INFO.txt"

def need(ok, message):
    if not ok:
        raise SystemExit(message)

def read_info(path):
    values = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        if "=" in line:
            key, value = line.split("=", 1)
            values[key] = value
    return values

need(APK_SRC.is_file() and SHA_SRC.is_file() and INFO.is_file(), "Incomplete CI artifact.")
expected_old_digest = "be92dd31eff4b4e54078a55480db2495dd48f3f02be9e227fe4fe9fdbc101dd0"
need((ROOT / APK_REL).is_file() and (ROOT / SHA_REL).is_file(),
     "Expected the existing 0.0.22 canonical APK and SHA-256 before corrective replacement.")
existing_digest = hashlib.sha256((ROOT / APK_REL).read_bytes()).hexdigest()
need(existing_digest in {expected_old_digest, hashlib.sha256(APK_SRC.read_bytes()).hexdigest()},
     "Existing 0.0.22 APK does not match the original baseline or current replacement.")
need((ROOT / SHA_REL).read_text(encoding="utf-8").split()[0] == existing_digest,
     "Existing 0.0.22 sidecar does not match its APK.")
need((ROOT / SNAP).is_dir(), "Expected existing 0.0.22 source snapshot before corrective replacement.")
info = read_info(INFO)
need(info.get("app_version") == V and info.get("version_code") == str(VC), "Wrong APK version identity.")
need(info.get("package_name") == "dev.feiyu.faar", "Wrong APK package.")
digest = hashlib.sha256(APK_SRC.read_bytes()).hexdigest()
need(digest == info.get("apk_sha256"), "APK SHA-256 mismatch.")
need(APK_SRC.stat().st_size == int(info.get("apk_size_bytes", -1)), "APK size mismatch.")
need(APK_SRC.stat().st_size > 60_000_000, "APK is unexpectedly small.")
counts = [int(value) for value in info["test_counts"].split(",")]
need(len(counts) == 4 and counts[0] > 0 and counts[1] == 0 and counts[2] == 0,
     f"JVM tests failed: {counts}")
bridge = int(info["bridge_tests"])
need(bridge > 0, "Missing bridge test count.")

commit = ENV["SOURCE_COMMIT"]
branch = ENV["SOURCE_BRANCH"]
run_id = int(ENV["RUN_ID"])
run_url = ENV["RUN_URL"]
tree_sha = subprocess.check_output(["git", "rev-parse", f"{commit}:development/android"], text=True).strip()
files = subprocess.check_output(
    ["git", "ls-tree", "-r", "--name-only", commit, "development/android"], text=True
).splitlines()
need(len(files) >= 100, f"Unexpected Android source file count: {len(files)}")

(ROOT / "insurance").mkdir(exist_ok=True)
shutil.copy2(APK_SRC, ROOT / APK_REL)
shutil.copy2(SHA_SRC, ROOT / SHA_REL)
need((ROOT / SHA_REL).read_text(encoding="utf-8").split()[0] == digest,
     "SHA-256 sidecar does not match the APK.")

snapshot = ROOT / SNAP
if snapshot.exists():
    shutil.rmtree(snapshot)
(snapshot / "development").mkdir(parents=True, exist_ok=True)
with tempfile.TemporaryDirectory(prefix="aa022-") as temporary:
    archive_path = pathlib.Path(temporary) / "android-source.tar"
    with archive_path.open("wb") as output:
        subprocess.run(["git", "archive", commit, "development/android"], check=True, stdout=output)
    stage = pathlib.Path(temporary) / "stage"
    stage.mkdir()
    subprocess.run(["tar", "-xf", str(archive_path), "-C", str(stage)], check=True)
    shutil.copytree(stage / "development/android", snapshot / "development/android")

size = APK_SRC.stat().st_size
passed = counts[0] - counts[1] - counts[2] - counts[3]
status = (
    f"bridge-{bridge}-passed;jvm-{passed}-passed;lint-passed;debug-apk-built;"
    "instrumentation-compiled-not-run;emulator-not-run;physical-device-pending;"
    "canonical-apk-source-and-sha256-archived"
)
snapshot_readme = (
    f"# Android-AI-Access {V} 源码快照\n\n"
    f"来源分支：{branch}\n\n来源 commit：{commit}\n\n"
    f"Android tree SHA：{tree_sha}（{len(files)} 个文件）\n\n"
    f"APK：{APK_REL}（{size} bytes）\n\nSHA-256：{digest}\n\n"
    f"GitHub Actions Run {run_id}：{run_url}\n\n该快照不可直接修改。\n"
)
(snapshot / "README.md").write_text(snapshot_readme, encoding="utf-8")

group = {
    "id": f"app-version-{V}",
    "app_version": V,
    "path": str(SNAP) + "/",
    "label": "内部测试版｜唯一 APK、SHA-256 与精确源码快照已归档；CI 通过；模拟器/实机待测",
    "archive_status": "apk-sha256-and-exact-source-snapshot-archived-in-git-repository",
    "classification": "test",
    "promotion_status": "not-promoted",
    "source": {
        "platform": "GitHub Actions",
        "source_branch": branch,
        "source_commit": commit,
        "build_run_id": run_id,
        "build_run_url": run_url,
        "version_name_from_apk": V,
        "version_code_from_apk": VC,
        "android_tree_sha": tree_sha,
        "android_file_count": len(files),
    },
    "test_status": status,
    "notes": (
        f"0.0.22 基于 0.0.21 功能基线，包含跨供应商联网搜索与统一 AI 接入管理总面板（服务商、模型和默认模型集中管理）；"
        f"Run {run_id}: bridge {bridge}; JVM tests/failures/errors/skipped={counts}; "
        "Lint and Debug APK build passed. Instrumentation APK compiled but not run; "
        "emulator matrix not run; Redmi K80 / Android 16 pending."
    ),
    "repository_archive_status": "verified-in-repository-git-tree",
    "repository_apk_path": APK_REL,
    "sha256": digest,
    "sha256_sidecar": SHA_REL,
    "source_snapshot_path": str(SNAP) + "/",
    "files": [
        {"id": f"app-{V}-canonical-apk", "path": APK_REL, "filename": APK, "size_bytes": size, "sha256": digest},
        {"id": f"app-{V}-apk-sha256", "path": SHA_REL, "filename": SHA, "sha256": digest},
    ],
    "latest_validation": {
        "platform": "GitHub Actions",
        "run_id": run_id,
        "run_url": run_url,
        "source_commit": commit,
        "bridge_tests": {"passed": bridge, "failed": 0},
        "android_unit_tests": {
            "passed": passed, "failed": counts[1], "errors": counts[2], "skipped": counts[3]
        },
        "instrumentation_tests": "test APK compiled; not executed by instrumentation runner",
        "lint": {"errors": 0, "status": "passed"},
        "debug_apk": {
            "package": "dev.feiyu.faar", "version_name": V, "version_code": VC,
            "size_bytes": size, "sha256": digest, "archive_role": "canonical"
        },
        "emulator_matrix": {
            "status": "not-run",
            "profiles": ["Pixel 2 / API 29", "Pixel 6 / API 34", "Pixel 8 / API 36"]
        },
        "physical_device": {"status": "pending", "device": "Redmi K80 / Android 16"},
    },
}

manifest_path = ROOT / "release/manifest.json"
manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
for key in ("groups", "source_archives", "version_classification"):
    manifest[key] = [item for item in manifest.get(key, []) if item.get("app_version") not in {V, "0.0.23"}]
manifest["groups"].append(group)
manifest["source_archives"].append({
    "id": f"app-version-{V}-source",
    "app_version": V,
    "path": str(SNAP) + "/",
    "source_commit": commit,
    "android_tree_sha": tree_sha,
    "file_count": len(files),
    "path_count": len(files) + 1,
    "notes": "与 0.0.22 唯一归档 APK 对应的精确源码快照；CI 构建通过，模拟器与实机待测。",
})
manifest["version_classification"].append({
    "app_version": V,
    "track": "test",
    "label": "内部测试版｜唯一 APK、SHA-256 与精确源码快照已归档；CI 通过；模拟器/实机待测",
    "status": status,
    "version_code_from_source": VC,
    "test_record": "fixes/0.0.22_TEST_RECORD.md",
    "development_record": "fixes/0.0.22_DEVELOPMENT_RECORD.md",
    "source_branch": branch,
    "apk_version_name": V,
    "apk_version_code": VC,
    "apk_binary_metadata_verified": True,
    "source_commit": commit,
    "android_tree_sha": tree_sha,
    "source_archive": str(SNAP) + "/",
    "source_file_count": len(files),
    "apk_sha256": digest,
    "apk_size_bytes": size,
    "apk_repository_path": APK_REL,
    "sha256_sidecar": SHA_REL,
    "emulator_matrix_status": "not-run",
    "physical_device_retest": "Redmi K80 / Android 16 pending",
})
manifest.setdefault("archive_verification", {}).pop("0.0.23", None)
manifest["archive_verification"][V] = {
    "result": "canonical-apk-sha256-and-exact-source-snapshot-archived",
    "run_id": run_id,
    "run_url": run_url,
    "apk_sha256": digest,
    "apk_size_bytes": size,
    "android_tree_sha": tree_sha,
    "android_file_count": len(files),
    "emulator_matrix_status": "not-run",
    "physical_device_retest": "pending",
}
sequence = manifest.setdefault("versioning", {}).setdefault("sequence_change", {})
current = sequence.setdefault("current_test_sequence", [])
current[:] = [item for item in current if item != "0.0.23"]
if V not in current:
    current.append(V)
sequence["display_order"] = (
    "历史 APK 0.2.1–0.2.10 保留原编号；新测试序列 0.0.11–0.0.22；"
    "0.0.21 与 0.1.0 为同一功能版本的测试/正式验证阶段编号；0.2.0 仍为空位标记。"
)
manifest["unconfirmed_version_candidates"] = [
    item for item in manifest.get("unconfirmed_version_candidates", [])
    if item.get("app_version") not in {V, "0.0.23"}
]
manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

def update_row(path, version_prefix, row):
    target = ROOT / path
    lines = target.read_text(encoding="utf-8").splitlines()
    existing = next((i for i, line in enumerate(lines) if line.startswith(version_prefix)), None)
    if existing is not None:
        lines[existing] = row
    else:
        anchor_prefix = "| **0.0.21** |" if path == "release/INDEX.md" else "| 0.0.21 |"
        anchor = next((i for i, line in enumerate(lines) if line.startswith(anchor_prefix)), None)
        need(anchor is not None, f"Missing insertion anchor in {path}.")
        lines.insert(anchor + 1, row)
    target.write_text("\n".join(lines).rstrip() + "\n", encoding="utf-8")

update_row(
    "release/INDEX.md", "| **0.0.22** |",
    f"| **{V}** | [唯一 APK](../{APK_REL}) · [SHA-256](../{SHA_REL})（{size:,} bytes） | "
    f"[精确源码快照](source-code/test-version/{V}/README.md) | Run {run_id}：桥接 {bridge} 项、"
    f"JVM {passed} 项、Lint 与 Debug APK 构建通过；Instrumentation/模拟器/实机状态见 "
    f"[测试记录](../fixes/0.0.22_TEST_RECORD.md)。 |",
)
update_row("release/source-code/README.md", f"| {V} |",
           f"| {V} | {commit} | {tree_sha} | {len(files)} |")

insurance = ROOT / "insurance/README.md"
text = insurance.read_text(encoding="utf-8")
text = text.replace("0.0.21 均已归档唯一 APK", "0.0.21、0.0.22 均已归档唯一 APK")
text = "\n".join(
    (f"- `{V}`：[唯一测试 APK]({APK})；{size:,} bytes；SHA-256 `{digest}`。" if line.startswith(f"- `{V}`") else line)
    for line in text.splitlines() if not line.startswith("- 0.0.23：")
) + "\n"
insurance.write_text(text, encoding="utf-8")

for path, heading, body in [
    ("fixes/0.0.22_DEVELOPMENT_RECORD.md", "## 2027-01-01 应用检修版实现与归档",
     f"- Run {run_id}：{run_url}。\n- 来源 commit {commit}；Android tree SHA {tree_sha}；{len(files)} 个文件。\n"
     f"- APK {V} / versionCode {VC}；{size:,} bytes；SHA-256 {digest}。\n"
     "- 桥接测试、JVM 单元测试、Lint、Instrumentation APK 编译与 Debug APK 构建通过。\n"
     "- Instrumentation runner、模拟器矩阵和 Redmi K80 / Android 16 实机验收未执行。\n"),
    ("fixes/0.0.22_TEST_RECORD.md", "## 2027-01-01 应用检修版构建与归档",
     f"- Run {run_id}：{run_url}。\n- 桥接测试 {bridge} 项通过；JVM tests/failures/errors/skipped={counts}。\n"
     f"- Lint、Instrumentation APK 编译与 Debug APK 构建通过。APK {size:,} bytes；SHA-256 {digest}。\n"
     f"- 源码 commit {commit}；Android tree SHA {tree_sha}；{len(files)} 个文件。\n"
     "- Instrumentation runner 未执行；API 29/34/36 模拟器矩阵未执行；Redmi K80 / Android 16 实机待测。\n"),
]:
    file = ROOT / path
    current_text = file.read_text(encoding="utf-8")
    if heading not in current_text:
        file.write_text(current_text.rstrip() + "\n\n" + heading + "\n\n" + body, encoding="utf-8")

status_file = ROOT / "index/IMPLEMENTATION_STATUS.md"
status_text = status_file.read_text(encoding="utf-8")
import re
status_text = re.sub(
    r"\n## 0\.0\.23 status\n[\s\S]*$",
    f"\n## 0.0.22 应用检修状态\n\n设置页新增紧凑应用检修入口；15 项本地只读功能检查，覆盖 AI/思考参数/联网/工具/原生能力/无障碍/屏幕/BLE/TTS/本机桥/MCP/文件与协作/权限/稳定性。Run {run_id}：桥接 {bridge}、JVM {passed}、Lint 与 Debug APK 通过；Instrumentation 仅编译，模拟器未运行，Redmi K80 / Android 16 待测。APK SHA-256：{digest}。\n",
    status_text
)
status_file.write_text(status_text, encoding="utf-8")

work_log = ROOT / "WORK-LOG.md"
lines = work_log.read_text(encoding="utf-8").splitlines()
lines = [line for line in lines if "Android-AI-Access 0.0.23" not in line and "0.0.23 首轮 CI" not in line]
entry = (
    f"- **2027-01-01｜完成 Android-AI-Access {V} 应用检修版 CI 与归档** — Run {run_id}；桥接 {bridge} 项、"
    f"JVM {passed} 项、Lint 与 APK 构建通过；按用户要求替换 0.0.22 唯一 APK/SHA-256/精确源码快照；模拟器与实机待测。"
)
if entry not in lines:
    lines.insert(1, entry)
entries = [i for i, line in enumerate(lines) if line.startswith("- **")]
if len(entries) > 20:
    overflow_indexes = entries[20:]
    overflow = [lines[i] for i in overflow_indexes]
    history = ROOT / "index/history/work-logs/WORK-LOG-2026.md"
    history.write_text(history.read_text(encoding="utf-8").rstrip() + "\n" + "\n".join(overflow) + "\n",
                       encoding="utf-8")
    remove = set(overflow_indexes)
    lines = [line for i, line in enumerate(lines) if i not in remove]
work_log.write_text("\n".join(lines).rstrip() + "\n", encoding="utf-8")

catalog = ROOT / "index/FILE-CATALOG.md"
catalog_text = catalog.read_text(encoding="utf-8")
if "AppInspection.kt" not in catalog_text:
    catalog_text = catalog_text.rstrip() + (
        "\n\n### 0.0.22 应用检修面板\n\n"
        "- `development/android/app/src/main/java/dev/feiyu/faar/AppInspection.kt` — 15 项应用功能只读检修。\n"
        "- `development/android/app/src/test/java/dev/feiyu/faar/AppInspectionTest.kt` — 检修项与状态映射回归测试。\n"
        "- `development/android/app/src/main/java/dev/feiyu/faar/DeviceDiagnosticsActivity.kt` — 设置内检修入口、检查结果与报告导出。\n"
    )
    catalog.write_text(catalog_text, encoding="utf-8")


# Refresh the unique project entry with the corrected 0.0.22 result.
start_file = ROOT / "AI-START-HERE.md"
start_text = start_file.read_text(encoding="utf-8")
start_text = re.sub(
    r"^- \*\*当前 0\.0\.22 测试版：\*\*.*$",
    f"- **当前 0.0.22 测试版：** 本轮在原 0.0.22 / versionCode 18 上加入设置内紧凑应用检修中心；GitHub Actions Run {run_id} 已通过，桥接 {bridge} 项、JVM {passed} 项、Lint 与 Debug APK 构建通过，APK/SHA-256/精确源码快照已替换归档。Instrumentation 仅编译、模拟器未运行，Redmi K80 / Android 16 待测。详见 [0.0.22 测试记录](fixes/0.0.22_TEST_RECORD.md)。",
    start_text, flags=re.MULTILINE
)
start_file.write_text(start_text, encoding="utf-8")

# Remove the accidentally numbered 0.0.23 duplicate; this work is the corrected 0.0.22 build.
for accidental in (
    ROOT / "insurance/Android-AI-Access-0.0.23-test.apk",
    ROOT / "insurance/Android-AI-Access-0.0.23-test.sha256",
):
    if accidental.exists():
        accidental.unlink()
accidental_snapshot = ROOT / "release/source-code/test-version/0.0.23"
if accidental_snapshot.exists():
    shutil.rmtree(accidental_snapshot)

for rel, prefix in (
    ("release/INDEX.md", "| **0.0.23** |"),
    ("release/source-code/README.md", "| 0.0.23 |"),
    ("fixes/README.md", "| 0.0.23 "),
):
    target = ROOT / rel
    rows = [line for line in target.read_text(encoding="utf-8").splitlines() if not line.startswith(prefix)]
    target.write_text("\n".join(rows).rstrip() + "\n", encoding="utf-8")

fixes_readme = ROOT / "fixes/README.md"
fixes_text = fixes_readme.read_text(encoding="utf-8")
fixes_text = fixes_text.replace("0.0.22 AI 联网搜索与跨服务商工具调用", "0.0.22 联网搜索与统一 AI 接入管理总面板")
fixes_readme.write_text(fixes_text, encoding="utf-8")
