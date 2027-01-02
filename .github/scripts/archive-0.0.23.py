#!/usr/bin/env python3
import hashlib, json, os, pathlib, shutil, subprocess, tempfile

ROOT = pathlib.Path.cwd()
ENV = os.environ
V = "0.0.23"
VC = 21
APK = "Android-AI-Access-0.0.23-test.apk"
SHA = "Android-AI-Access-0.0.23-test.sha256"
APK_REL = pathlib.Path("insurance") / APK
SHA_REL = pathlib.Path("insurance") / SHA
SNAP = pathlib.Path("release/source-code/test-version") / V
ART = pathlib.Path(ENV["ARTIFACT_DIR"])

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

def upsert_after(path, anchor_prefix, row_prefix, new_line):
    target = ROOT / path
    lines = target.read_text(encoding="utf-8").splitlines()
    rows = [i for i, line in enumerate(lines) if line.startswith(row_prefix)]
    need(len(rows) <= 1, f"Duplicate version rows in {path}: {row_prefix}")
    if rows:
        lines[rows[0]] = new_line
    else:
        anchors = [i for i, line in enumerate(lines) if line.startswith(anchor_prefix)]
        need(len(anchors) == 1, f"Expected one anchor in {path}, got {len(anchors)}: {anchor_prefix}")
        lines.insert(anchors[0] + 1, new_line)
    target.write_text("\n".join(lines).rstrip() + "\n", encoding="utf-8")


def upsert_version(items, value):
    matches = [i for i, item in enumerate(items) if item.get("app_version") == V]
    need(len(matches) <= 1, f"Duplicate {V} entries in manifest.")
    if matches:
        items[matches[0]] = value
    else:
        items.append(value)


def replace_section_text(text, heading, body):
    lines = text.splitlines()
    matches = [i for i, line in enumerate(lines) if line.strip() == heading]
    need(len(matches) <= 1, f"Duplicate section heading: {heading}")
    if matches:
        start = matches[0]
        end = next((i for i in range(start + 1, len(lines)) if lines[i].startswith("## ")), len(lines))
        lines[start:end] = [heading, "", body.rstrip(), ""]
    else:
        lines.extend(["", heading, "", body.rstrip(), ""])
    return "\n".join(lines).rstrip() + "\n"

apk_src, sha_src, info_src = ART / APK, ART / SHA, ART / "BUILD-INFO.txt"
need(apk_src.is_file() and sha_src.is_file() and info_src.is_file(), "Incomplete CI artifact.")
# A newer validated test build replaces the canonical same-version APK and source snapshot.
# The previous build is not kept as a second APK or a separate backup.

info = read_info(info_src)
need(info.get("app_version") == V and info.get("version_code") == str(VC), "Wrong APK version.")
need(info.get("package_name") == "dev.feiyu.faar", "Wrong APK package.")
need(info.get("test_signature_verified") == "true", "Debug/test signature not verified.")
cert_sha = info.get("test_signing_certificate_sha256", "")
need(bool(cert_sha), "Missing test signing certificate fingerprint.")
digest = hashlib.sha256(apk_src.read_bytes()).hexdigest()
size = apk_src.stat().st_size
need(digest == info.get("apk_sha256"), "APK digest mismatch.")
need(size == int(info.get("apk_size_bytes", -1)) and size > 60000000, "APK size mismatch.")
need(sha_src.read_text(encoding="utf-8").split()[0] == digest, "SHA sidecar mismatch.")
counts = [int(x) for x in info["test_counts"].split(",")]
need(len(counts) == 4 and counts[0] > 0 and counts[1] == 0 and counts[2] == 0, f"JVM tests failed: {counts}")
bridge = int(info["bridge_tests"])
need(bridge > 0, "Missing bridge test count.")

commit = ENV["SOURCE_COMMIT"]
branch = ENV["SOURCE_BRANCH"]
run_id = int(ENV["RUN_ID"])
run_url = ENV["RUN_URL"]
tree_sha = subprocess.check_output(["git", "rev-parse", f"{commit}:development/android"], text=True).strip()
all_files = subprocess.check_output(["git", "ls-tree", "-r", "--name-only", commit, "development/android"], text=True).splitlines()
generated_dirs = {".gradle", "build", ".kotlin", ".idea", "out"}
files = [
    path for path in all_files
    if not any(part in generated_dirs for part in pathlib.PurePosixPath(path).parts)
    and not path.endswith(".iml")
    and not path.endswith("/local.properties")
    and path != "development/android/local.properties"
]
excluded_generated_count = len(all_files) - len(files)
need(len(files) >= 130, f"Unexpected Android source-only file count: {len(files)}")

(ROOT / "insurance").mkdir(exist_ok=True)
shutil.copy2(apk_src, ROOT / APK_REL)
shutil.copy2(sha_src, ROOT / SHA_REL)
snapshot = ROOT / SNAP
if snapshot.exists():
    shutil.rmtree(snapshot)
(snapshot / "development").mkdir(parents=True, exist_ok=True)
with tempfile.TemporaryDirectory(prefix="aa023-") as temp:
    archive_path = pathlib.Path(temp) / "source.tar"
    with archive_path.open("wb") as output:
        subprocess.run(["git", "archive", commit, *files], check=True, stdout=output)
    stage = pathlib.Path(temp) / "stage"
    stage.mkdir()
    subprocess.run(["tar", "-xf", str(archive_path), "-C", str(stage)], check=True)
    shutil.copytree(stage / "development/android", snapshot / "development/android")

passed = counts[0] - counts[1] - counts[2] - counts[3]
status = "bridge-jvm-lint-build-test-signature-passed;live-provider-image-request-not-run;emulator-not-run;physical-device-pending"
(snapshot / "README.md").write_text(
    f"# Android-AI-Access {V} source snapshot\n\n"
    f"Source branch: {branch}\n\nSource commit: {commit}\n\n"
    f"Android tree SHA (full committed tree): {tree_sha} ({len(all_files)} files)\n\n"
    f"Source-only snapshot files: {len(files)}; excluded generated/cache files: {excluded_generated_count}.\n\n"
    "Excluded generated path components: .gradle, build, .kotlin, .idea, out; also *.iml and local.properties.\n\n"
    f"APK: {APK_REL.as_posix()} ({size} bytes)\n\nSHA-256: {digest}\n\n"
    f"GitHub Actions Run {run_id}: {run_url}\n\n"
    f"Debug/test signing certificate SHA-256: {cert_sha}\n\nThis snapshot is immutable.\n",
    encoding="utf-8"
)
(ROOT / "fixes/0.0.23_TEST_RECORD.md").write_text(
    f"# Android-AI-Access {V} test record\n\n"
    f"- GitHub Actions Run {run_id}: {run_url}\n"
    f"- Python bridge tests: {bridge} passed.\n"
    f"- Android JVM tests (tests/failures/errors/skipped): {counts}; {passed} passed.\n"
    "- Android Lint, instrumentation APK compilation, Debug APK build and Android debug/test signature verification passed.\n"
    f"- APK identity: dev.feiyu.faar / {V} / versionCode {VC}; size {size} bytes; SHA-256 {digest}.\n"
    f"- Debug/test certificate SHA-256: {cert_sha}.\n\n"
    "Not run: instrumentation runner, emulator matrix, Redmi K80 / Android 16 physical-device test, and a live DeepSeek image request. CI does not prove end-to-end provider image understanding.\n",
    encoding="utf-8"
)
(ROOT / "fixes/0.0.23_DEVELOPMENT_RECORD.md").write_text(
    f"# Android-AI-Access {V} development record\n\n"
    "- Based on the 0.0.23 implementation snapshot; 0.0.23, 0.2.0 and v1.0.0 archives remain untouched.\n"
    "- Screen-understanding tasks now prefer screen_get_visual_snapshot and send the locally redacted image through the provider-native image input format; OCR/UI text is only a fallback when image capture is unavailable or the endpoint rejects it.\n"
    "- Any configured non-empty model ID may request the visual tool; model-name recognition is advisory, not a registration gate. The actual endpoint response determines image acceptance. Android screen-capture, Accessibility and user-consent gates remain in force.\n"
    "- Fixed screen redaction: decoded immutable frames are copied into mutable ARGB_8888 working bitmaps before constructing Canvas; a regression test covers the immutable decode path.\n"
    "- Normalized full and shortened Android ComponentName values in ENABLED_ACCESSIBILITY_SERVICES; accessibility status now reports settings/connection mismatch and precise screen-read/gesture gate reasons without bypassing permission checks.\n"
    "- Web-search failure results now retain a bounded failure type/detail for diagnosis while preserving HTTPS, redirect and public-host restrictions.\n"
    "- Existing provider-native OpenAI-compatible, Anthropic and Gemini image payload construction remains in place.\n"
    "- ui_tap permission failures expose output.blockReason; the assistant must distinguish FAAR high-privilege/paired-consent gates from Android Accessibility state and never bypass either.\n\n"
    f"Source branch: {branch}\n\nSource commit: {commit}\n\nAndroid tree SHA: {tree_sha}\n\n"
    f"CI Run {run_id}: {run_url}\n\nAPK SHA-256: {digest}\n\nDebug/test signature verified; certificate SHA-256: {cert_sha}\n",
    encoding="utf-8"
)

manifest_path = ROOT / "release/manifest.json"
manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
for key in ("groups", "source_archives", "version_classification"):
    manifest.setdefault(key, [])
group = {
    "id": "app-version-0.0.23",
    "app_version": V,
    "path": "release/source-code/test-version/0.0.23/",
    "label": "Internal test version; native screen image input is preferred; OCR is fallback; model-name allow-list is not a gate",
    "archive_status": "apk-sha256-and-exact-source-snapshot-archived-in-git-repository",
    "classification": "test",
    "promotion_status": "not-promoted",
    "source": {
        "platform": "GitHub Actions", "source_branch": branch, "source_commit": commit,
        "build_run_id": run_id, "build_run_url": run_url,
        "version_name_from_apk": V, "version_code_from_apk": VC,
        "android_tree_sha": tree_sha, "android_file_count": len(files),
        "test_signing_certificate_sha256": cert_sha
    },
    "test_status": status,
    "notes": f"Based on 0.0.23. Bridge {bridge}; JVM tests/failures/errors/skipped={counts}; lint, instrumentation APK compilation, Debug APK build and debug/test signature verification passed. Live provider image request, emulator and device tests not run.",
    "repository_archive_status": "verified-in-repository-git-tree",
    "repository_apk_path": APK_REL.as_posix(), "sha256": digest, "sha256_sidecar": SHA_REL.as_posix(),
    "source_snapshot_path": "release/source-code/test-version/0.0.23/",
    "files": [
        {"id": "app-0.0.23-canonical-apk", "path": APK_REL.as_posix(), "filename": APK, "size_bytes": size, "sha256": digest},
        {"id": "app-0.0.23-apk-sha256", "path": SHA_REL.as_posix(), "filename": SHA, "sha256": digest}
    ],
    "latest_validation": {
        "platform": "GitHub Actions", "run_id": run_id, "run_url": run_url, "source_commit": commit,
        "bridge_tests": {"passed": bridge, "failed": 0},
        "android_unit_tests": {"passed": passed, "failed": counts[1], "errors": counts[2], "skipped": counts[3]},
        "instrumentation_tests": "test APK compiled; runner not executed",
        "lint": {"errors": 0, "status": "passed"},
        "debug_apk": {
            "package": "dev.feiyu.faar", "version_name": V, "version_code": VC,
            "size_bytes": size, "sha256": digest, "signing": "Android debug/test signature",
            "signature_verified": True, "signing_certificate_sha256": cert_sha
        },
        "emulator_matrix": {"status": "not-run"},
        "physical_device": {"status": "pending", "device": "Redmi K80 / Android 16"}
    }
}
upsert_version(manifest["groups"], group)
upsert_version(manifest["source_archives"], {
    "id": "app-version-0.0.23-source", "app_version": V,
    "path": "release/source-code/test-version/0.0.23/",
    "source_commit": commit, "android_tree_sha": tree_sha,
    "file_count": len(files), "path_count": len(files) + 1
})
upsert_version(manifest["version_classification"], {
    "app_version": V, "track": "test",
    "label": "Internal test; visual-tool request access separated from advisory model hints; CI and debug/test signature passed",
    "status": status, "version_code_from_source": VC,
    "test_record": "fixes/0.0.23_TEST_RECORD.md",
    "development_record": "fixes/0.0.23_DEVELOPMENT_RECORD.md",
    "source_branch": branch, "apk_version_name": V, "apk_version_code": VC,
    "apk_binary_metadata_verified": True, "source_commit": commit,
    "android_tree_sha": tree_sha, "source_archive": "release/source-code/test-version/0.0.23/",
    "source_file_count": len(files), "apk_sha256": digest, "apk_size_bytes": size,
    "apk_repository_path": APK_REL.as_posix(), "sha256_sidecar": SHA_REL.as_posix(),
    "emulator_matrix_status": "not-run", "physical_device_retest": "Redmi K80 / Android 16 pending"
})
manifest.setdefault("archive_verification", {})[V] = {
    "result": "canonical-apk-sha256-and-exact-source-snapshot-archived",
    "run_id": run_id, "run_url": run_url, "apk_sha256": digest, "apk_size_bytes": size,
    "android_tree_sha": tree_sha, "android_file_count": len(files),
    "test_signature_verified": True, "test_signing_certificate_sha256": cert_sha,
    "emulator_matrix_status": "not-run", "physical_device_retest": "pending"
}
sequence = manifest.setdefault("versioning", {}).setdefault("sequence_change", {})
current = sequence.setdefault("current_test_sequence", [])
if V not in current:
    current.append(V)
sequence["display_order"] = "Internal test sequence 0.0.11-0.0.23; 0.0.21/0.1.0 and 0.0.22/0.2.0 remain paired stage identities; 0.0.23 is the current internal test iteration based on the prior 0.0.22 code line."
manifest["description"] = "0.0.23 is the current internal test iteration based on the prior 0.0.22 code line; screen-understanding tasks prefer native image input and use OCR only as a fallback, without changing the historical 0.0.22/0.2.0/v1.0.0 mapping."
manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

upsert_after("release/INDEX.md", "| **0.0.23** |", "| **0.0.23** |",
    f"| **0.0.23** | [唯一 APK](../insurance/{APK}) · [SHA-256](../insurance/{SHA})（{size:,} bytes） | [精确源码快照](source-code/test-version/0.0.23/README.md) | Run {run_id}：桥接 {bridge} 项、JVM {passed} 项、Lint、Instrumentation APK 编译、Debug APK 构建与测试签名验证通过；真实模型图片请求/模拟器/实机未执行。详见 [测试记录](../fixes/0.0.23_TEST_RECORD.md)。 |")
upsert_after("release/source-code/README.md", "| 0.0.23 |", "| 0.0.23 |", f"| 0.0.23 | {commit} | {tree_sha} | {len(files)} |")
upsert_after("insurance/README.md", "- 0.0.23：", "- 0.0.23：", f"- 0.0.23：[唯一测试 APK]({APK})；{size:,} bytes；SHA-256 {digest}。")
p = ROOT / "release/source-code/README.md"
txt = p.read_text(encoding="utf-8")
if "0.0.23 源码快照" not in txt:
    txt += "\n\n0.0.23 源码快照排除已跟踪的 Gradle 缓存与 build 输出，仅保留源码/工程文件；完整来源 commit、原始 Android tree SHA、排除规则与文件数记录在版本 README/manifest。\n"
p.write_text(txt, encoding="utf-8")

p = ROOT / "insurance/README.md"
tick = chr(96)
txt = p.read_text(encoding="utf-8").replace(tick + "0.0.23" + tick + " 均已归档唯一 APK", tick + "0.0.23" + tick + "、" + tick + "0.0.23" + tick + " 均已归档唯一 APK")
p.write_text(txt, encoding="utf-8")
upsert_after("fixes/README.md", "| 0.0.23 视觉通道资格修复", "| 0.0.23 图像优先链路 |", "| 0.0.23 图像优先链路 | [测试记录](0.0.23_TEST_RECORD.md) · [开发记录](0.0.23_DEVELOPMENT_RECORD.md) |")

p = ROOT / "AI-START-HERE.md"
txt = p.read_text(encoding="utf-8")
old = [line for line in txt.splitlines() if line.startswith("- **当前 0.0.23 测试版：**") or line.startswith("- **当前 0.0.23 测试版：**")]
need(len(old) == 1, "Could not locate the current 0.0.22/0.0.23 status in AI-START-HERE.md.")
new = f"- **当前 0.0.23 测试版：** 基于 0.0.23 优先走原生截图图像输入链路；图像不可用或服务商拒绝时才回退 OCR/界面文字。任意已配置非空模型 ID 均可申请视觉工具；权限失败会解释具体 blockReason。Run {run_id} 已通过桥接/JVM/Lint/Instrumentation APK 编译/Debug APK 构建和 Debug/Test 签名验证；真实模型图片请求、模拟器与 Redmi K80 实机未执行。详见 [测试记录](fixes/0.0.23_TEST_RECORD.md)。"
p.write_text(txt.replace(old[0], new, 1), encoding="utf-8")

p = ROOT / "README.md"
txt = p.read_text(encoding="utf-8")
old_home = "当前最新测试版为 0.0.23，已修复屏幕图像隐私遮挡中的不可变 Bitmap 异常，并补充无障碍状态诊断和权限阻断原因；视觉工具申请权不按模型名称限制。CI 构建与归档不代表真实模型图片请求、模拟器和实机验证通过。状态以版本总表为准。"
new_home = "当前最新测试版为 0.0.23，屏幕理解任务优先使用原生截图图像输入；仅在图像不可用或服务商拒绝时回退 OCR/界面文字。CI 构建与归档不代表真实模型图片请求、模拟器和实机验证通过。状态以版本总表为准。"
need(old_home in txt or new_home in txt, "Could not locate the current 0.0.23 homepage status.")
if old_home in txt:
    txt = txt.replace(old_home, new_home, 1)
p.write_text(txt, encoding="utf-8")

impl_body = (
    "- 已修复：BitmapFactory 不可变图像进入 Canvas 的异常；截图先复制为可变 ARGB 位图，再执行本机隐私遮挡。\n"
    "- 已修复：无障碍组件状态兼容完整/缩写 ComponentName；状态工具明确报告系统设置与服务连接不一致，并返回屏幕读取/手势权限的具体阻断原因。\n"
    "- 屏幕理解任务优先调用 screen_get_visual_snapshot，通过服务商原生图片载荷发送截图；图像不可用或服务商拒绝时才回退 OCR/界面树。\n"
    f"- CI Run {run_id}：桥接 {bridge}、JVM {passed}、Lint、Instrumentation APK 编译、Debug APK 构建与 Debug/Test 签名验证通过。\n"
    "- 任意已配置非空模型 ID 可申请视觉工具；ui_tap 权限失败读取 output.blockReason，区分高权限、配对授权和 Android 能力门槛。\n"
    "- 未验证：真实 DeepSeek 图片请求、模拟器和 Redmi K80 / Android 16 实机。"
)
impl_path = ROOT / "index/IMPLEMENTATION_STATUS.md"
impl_path.write_text(replace_section_text(impl_path.read_text(encoding="utf-8"), "## 0.0.23 图像优先链路", impl_body), encoding="utf-8")

p = ROOT / "release/VERSIONING.md"
txt = p.read_text(encoding="utf-8")
versioning_body = (
    "0.0.23 是基于 0.0.23 的独立内部测试迭代，不是 0.2.0 或 v1.0.0 的别名。它将屏幕理解任务改为优先使用原生截图图像输入，只有图像不可用或服务商拒绝时才回退 OCR/界面文字；ui_tap 权限失败会读取具体 blockReason。源码快照排除 Gradle 缓存与 build 输出。APK 使用 versionName 0.0.23、versionCode 22。0.0.23、0.2.0 和 v1.0.0 的历史 APK、源码快照与签名身份均保持不变。"
)
p.write_text(replace_section_text(txt, "## 1.4 0.0.23 测试迭代", versioning_body), encoding="utf-8")

p = ROOT / "release/TRACEABILITY.md"
txt = p.read_text(encoding="utf-8")
traceability_body = (
    "0.0.23 是基于 0.0.23 的独立内部测试迭代，versionCode 为 22；其唯一 APK、SHA-256、源码快照和测试记录分别归档在 insurance/、release/source-code/test-version/0.0.23/ 与 fixes/。源码快照排除已跟踪的 Gradle 缓存与 build 输出。它不改变 0.0.22 → 0.2.0 → v1.0.0 的历史映射。"
)
p.write_text(replace_section_text(txt, "## 0.0.23 测试版本", traceability_body), encoding="utf-8")

p = ROOT / "index/QUICK-FIND.md"
txt = p.read_text(encoding="utf-8").rstrip()
if "../.github/workflows/android-0.0.23-validation.yml" not in txt:
    txt += "\n\n当前活动验证 workflow：[0.0.23 validation](../.github/workflows/android-0.0.23-validation.yml)。"
p.write_text(txt + "\n", encoding="utf-8")

p = ROOT / "index/FILE-CATALOG.md"
catalog_body = (
    "- .github/workflows/android-0.0.23-validation.yml — 0.0.23 统一 CI、Debug/Test 签名验证与归档。\n"
    "- .github/scripts/archive-0.0.23.py — 0.0.23 APK、SHA-256、精确源码快照和版本索引归档脚本（支持更新同版本最新验证产物）。\n"
    "- development/android/app/src/main/java/dev/feiyu/faar/ScreenVisualSnapshot.kt — 可变 ARGB 图像副本与本机隐私遮挡。\n"
    "- development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt — 无障碍组件状态规范化。\n"
    "- development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt — 屏幕读取/手势门禁的具体阻断原因。\n"
    "- development/android/app/src/main/java/dev/feiyu/faar/AiWebSearch.kt — 联网搜索失败类型与详情诊断。\n"
    f"- insurance/{APK} 与 insurance/{SHA} — 0.0.23 唯一测试 APK 与 SHA-256。\n"
    "- release/source-code/test-version/0.0.23/README.md — 0.0.23 精确源码快照来源记录。\n"
    "- fixes/0.0.23_DEVELOPMENT_RECORD.md、fixes/0.0.23_TEST_RECORD.md — 0.0.23 开发与验证记录。"
)
p.write_text(replace_section_text(p.read_text(encoding="utf-8"), "### 0.0.23 图像优先链路与源码快照", catalog_body), encoding="utf-8")

p = ROOT / "WORK-LOG.md"
rows = p.read_text(encoding="utf-8").splitlines()
work_entry = f"- **2027-01-02｜完成 Android-AI-Access 0.0.23 视觉链路与无障碍修复归档** — Run {run_id}；桥接 {bridge} 项、JVM {passed} 项、Lint、Instrumentation APK 编译、Debug APK 构建与 Debug/Test 签名验证通过；APK SHA-256 {digest}；源码 commit {commit}；实时模型图片请求、模拟器与实机未执行。"
if not any(f"Run {run_id}" in line for line in rows):
    rows.insert(0, work_entry)
p.write_text("\n".join(rows).rstrip() + "\n", encoding="utf-8")

print(f"Archived {V}: {APK_REL} ({size} bytes), SHA-256 {digest}; source {commit}, full tree {tree_sha}; source-only files {len(files)}; excluded generated files {excluded_generated_count}.")
