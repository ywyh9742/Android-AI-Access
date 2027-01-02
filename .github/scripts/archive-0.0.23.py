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

def insert_after(path, prefix, new_line):
    target = ROOT / path
    lines = target.read_text(encoding="utf-8").splitlines()
    matches = [i for i, line in enumerate(lines) if line.startswith(prefix)]
    need(len(matches) == 1, f"Expected one anchor in {path}, got {len(matches)}: {prefix}")
    lines.insert(matches[0] + 1, new_line)
    target.write_text("\n".join(lines).rstrip() + "\n", encoding="utf-8")

apk_src, sha_src, info_src = ART / APK, ART / SHA, ART / "BUILD-INFO.txt"
need(apk_src.is_file() and sha_src.is_file() and info_src.is_file(), "Incomplete CI artifact.")
need(not (ROOT / APK_REL).exists(), "0.0.23 APK already exists; refusing overwrite.")
need(not (ROOT / SHA_REL).exists(), "0.0.23 SHA sidecar already exists; refusing overwrite.")
need(not (ROOT / SNAP).exists(), "0.0.23 source snapshot already exists; refusing overwrite.")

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
files = subprocess.check_output(["git", "ls-tree", "-r", "--name-only", commit, "development/android"], text=True).splitlines()
need(len(files) >= 130, f"Unexpected Android source file count: {len(files)}")

(ROOT / "insurance").mkdir(exist_ok=True)
shutil.copy2(apk_src, ROOT / APK_REL)
shutil.copy2(sha_src, ROOT / SHA_REL)
snapshot = ROOT / SNAP
(snapshot / "development").mkdir(parents=True, exist_ok=True)
with tempfile.TemporaryDirectory(prefix="aa023-") as temp:
    archive_path = pathlib.Path(temp) / "source.tar"
    with archive_path.open("wb") as output:
        subprocess.run(["git", "archive", commit, "development/android"], check=True, stdout=output)
    stage = pathlib.Path(temp) / "stage"
    stage.mkdir()
    subprocess.run(["tar", "-xf", str(archive_path), "-C", str(stage)], check=True)
    shutil.copytree(stage / "development/android", snapshot / "development/android")

passed = counts[0] - counts[1] - counts[2] - counts[3]
status = "bridge-jvm-lint-build-test-signature-passed;live-provider-image-request-not-run;emulator-not-run;physical-device-pending"
(snapshot / "README.md").write_text(
    f"# Android-AI-Access {V} source snapshot\n\n"
    f"Source branch: {branch}\n\nSource commit: {commit}\n\n"
    f"Android tree SHA: {tree_sha} ({len(files)} files)\n\n"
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
    "- Based on the immutable 0.0.22 source snapshot; 0.0.22, 0.2.0 and v1.0.0 archives remain untouched.\n"
    "- Visual snapshot tool availability is no longer gated by model-name allow-lists: every configured non-empty model ID can receive the request tool. Model-name capability recognition is advisory only; the actual image-input capability is determined by the selected provider API response.\n"
    "- Text-only model endpoints may also see the request tool; the model is instructed to call it only when its endpoint accepts image input. If the API rejects the image, the provider error is surfaced instead of claiming the image was analyzed. Android screen-capture, Accessibility and user-consent gates remain in force.\n"
    "- Existing provider-native image payload construction is unchanged.\n\n"
    f"Source branch: {branch}\n\nSource commit: {commit}\n\nAndroid tree SHA: {tree_sha}\n\n"
    f"CI Run {run_id}: {run_url}\n\nAPK SHA-256: {digest}\n\nDebug/test signature verified; certificate SHA-256: {cert_sha}\n",
    encoding="utf-8"
)

manifest_path = ROOT / "release/manifest.json"
manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
for key in ("groups", "source_archives", "version_classification"):
    items = manifest.setdefault(key, [])
    need(not any(item.get("app_version") == V for item in items), f"{V} already exists in manifest.{key}.")
group = {
    "id": "app-version-0.0.23",
    "app_version": V,
    "path": "release/source-code/test-version/0.0.23/",
    "label": "Internal test version; visual-tool request access no longer gated by model name; APK, SHA-256 and exact source archived",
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
    "notes": f"Based on 0.0.22. Bridge {bridge}; JVM tests/failures/errors/skipped={counts}; lint, instrumentation APK compilation, Debug APK build and debug/test signature verification passed. Live provider image request, emulator and device tests not run.",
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
manifest["groups"].append(group)
manifest["source_archives"].append({
    "id": "app-version-0.0.23-source", "app_version": V,
    "path": "release/source-code/test-version/0.0.23/",
    "source_commit": commit, "android_tree_sha": tree_sha,
    "file_count": len(files), "path_count": len(files) + 1
})
manifest["version_classification"].append({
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
sequence["display_order"] = "Internal test sequence 0.0.11-0.0.23; 0.0.21/0.1.0 and 0.0.22/0.2.0 remain paired stage identities; 0.0.23 is a new test iteration based on 0.0.22."
manifest["description"] = "0.0.23 is a new internal test iteration based on 0.0.22; it separates visual-tool request access from advisory model-name hints without changing the historical 0.0.22/0.2.0/v1.0.0 mapping."
manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

insert_after("release/INDEX.md", "| **0.0.22** |",
    f"| **0.0.23** | [唯一 APK](../insurance/{APK}) · [SHA-256](../insurance/{SHA})（{size:,} bytes） | [精确源码快照](source-code/test-version/0.0.23/README.md) | Run {run_id}：桥接 {bridge} 项、JVM {passed} 项、Lint、Instrumentation APK 编译、Debug APK 构建与测试签名验证通过；真实模型图片请求/模拟器/实机未执行。详见 [测试记录](../fixes/0.0.23_TEST_RECORD.md)。 |")
insert_after("release/source-code/README.md", "| 0.0.22 |", f"| 0.0.23 | {commit} | {tree_sha} | {len(files)} |")
insert_after("insurance/README.md", "- " + chr(96) + "0.0.22" + chr(96) + "：", f"- 0.0.23：[唯一测试 APK]({APK})；{size:,} bytes；SHA-256 {digest}。")
p = ROOT / "insurance/README.md"
tick = chr(96)
txt = p.read_text(encoding="utf-8").replace(tick + "0.0.22" + tick + " 均已归档唯一 APK", tick + "0.0.22" + tick + "、" + tick + "0.0.23" + tick + " 均已归档唯一 APK")
p.write_text(txt, encoding="utf-8")
insert_after("fixes/README.md", "| 0.0.22 联网搜索", "| 0.0.23 视觉通道资格修复 | [测试记录](0.0.23_TEST_RECORD.md) · [开发记录](0.0.23_DEVELOPMENT_RECORD.md) |")

p = ROOT / "AI-START-HERE.md"
txt = p.read_text(encoding="utf-8")
old = [line for line in txt.splitlines() if line.startswith("- **当前 0.0.22 测试版：**")]
need(len(old) == 1, "Could not locate current 0.0.22 status in AI-START-HERE.md.")
new = f"- **当前 0.0.23 测试版：** 基于 0.0.22 调整截图工具开放机制：不再按模型名称隐藏工具；所有已配置模型均可申请，图片是否被接受由实际 API 响应决定。Run {run_id} 已通过桥接/JVM/Lint/Instrumentation APK 编译/Debug APK 构建和 Debug/Test 签名验证；真实模型图片请求、模拟器与 Redmi K80 实机未执行。详见 [测试记录](fixes/0.0.23_TEST_RECORD.md)。"
p.write_text(txt.replace(old[0], new, 1), encoding="utf-8")

with (ROOT / "index/IMPLEMENTATION_STATUS.md").open("a", encoding="utf-8") as out:
    out.write(
        "\n\n## 0.0.23 视觉通道资格修复\n\n"
        "- 已实现：视觉截图工具申请权不再依赖模型名称；所有已配置模型均可获得申请入口，图片是否被当前 API 接受由实际请求响应确认。\n"
        "- 截图工具不再依赖模型名称白名单；图片发送是否成功由当前模型 API 响应确认。Android 屏幕采集、无障碍和用户授权门控保持不变。\n"
        f"- CI Run {run_id}：桥接 {bridge}、JVM {passed}、Lint、Instrumentation APK 编译、Debug APK 构建与 Debug/Test 签名验证通过。\n"
        "- 未验证：真实供应商图片请求、模拟器和 Redmi K80 / Android 16 实机。\n"
    )

p = ROOT / "release/VERSIONING.md"
txt = p.read_text(encoding="utf-8")
anchor = "## 2. 外部发行版本号"
need(txt.count(anchor) == 1, "Missing versioning insertion anchor.")
txt = txt.replace(anchor,
    "## 1.3 0.0.23 测试迭代\n\n"
    "0.0.23 是基于 0.0.22 的独立内部测试迭代，不是 0.2.0 或 v1.0.0 的别名。它调整视觉工具开放机制，不再按模型名称隐藏工具；APK 使用 versionName 0.0.23、versionCode 21。0.0.22、0.2.0 和 v1.0.0 的历史 APK、源码快照与签名身份均保持不变。\n\n" + anchor, 1)
p.write_text(txt, encoding="utf-8")

p = ROOT / "release/TRACEABILITY.md"
txt = p.read_text(encoding="utf-8")
anchor = "## 内外版本映射要求"
need(txt.count(anchor) == 1, "Missing traceability insertion anchor.")
txt = txt.replace(anchor,
    "## 新测试版本\n\n0.0.23 是基于 0.0.22 的独立内部测试迭代，versionCode 为 21；其 APK、SHA-256、精确源码快照和测试记录分别归档在 insurance/、release/source-code/test-version/0.0.23/ 与 fixes/。它不改变 0.0.22 → 0.2.0 → v1.0.0 的历史映射。\n\n" + anchor, 1)
p.write_text(txt, encoding="utf-8")

p = ROOT / "index/QUICK-FIND.md"
txt = p.read_text(encoding="utf-8").rstrip()
p.write_text(txt + "\n\n当前活动验证 workflow：[0.0.23 validation](../.github/workflows/android-0.0.23-validation.yml)。\n", encoding="utf-8")

p = ROOT / "index/FILE-CATALOG.md"
txt = p.read_text(encoding="utf-8").replace("按服务商/模型 ID 判断是否开放原生图像输入工具", "分离视觉工具申请权与模型能力提示；模型名称不作为工具开放门槛").rstrip()
txt += (
    "\n\n### 0.0.23 视觉通道资格修复与归档\n\n"
    "- .github/workflows/android-0.0.23-validation.yml — 0.0.23 统一 CI、Debug/Test 签名验证与归档。\n"
    "- .github/scripts/archive-0.0.23.py — 0.0.23 APK、SHA-256、精确源码快照和版本索引归档脚本。\n"
    "- development/android/app/src/main/java/dev/feiyu/faar/AiVisionCapabilityPolicy.kt — 分离视觉工具申请权与模型名称能力提示；模型名称不作为工具开放门槛。\n"
    "- development/android/app/src/test/java/dev/feiyu/faar/AiVisionCapabilityPolicyTest.kt — 视觉工具申请权与模型能力提示分离、文本模型未被误标为视觉模型的回归。\n"
    f"- insurance/{APK} 与 insurance/{SHA} — 0.0.23 唯一测试 APK 与 SHA-256。\n"
    "- release/source-code/test-version/0.0.23/README.md — 0.0.23 精确源码快照来源记录。\n"
    "- fixes/0.0.23_DEVELOPMENT_RECORD.md、fixes/0.0.23_TEST_RECORD.md — 0.0.23 开发与验证记录。\n"
)
p.write_text(txt, encoding="utf-8")

p = ROOT / "WORK-LOG.md"
rows = p.read_text(encoding="utf-8").splitlines()
rows.insert(0, f"- **2027-01-02｜完成 Android-AI-Access 0.0.23 视觉通道资格修复与 CI 归档** — Run {run_id}；桥接 {bridge} 项、JVM {passed} 项、Lint、Instrumentation APK 编译、Debug APK 构建与 Debug/Test 签名验证通过；APK SHA-256 {digest}；源码 commit {commit}；实时模型图片请求、模拟器与实机未执行。")
p.write_text("\n".join(rows).rstrip() + "\n", encoding="utf-8")

print(f"Archived {V}: {APK_REL} ({size} bytes), SHA-256 {digest}; source {commit}, tree {tree_sha}.")
