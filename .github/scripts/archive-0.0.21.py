#!/usr/bin/env python3
import hashlib, json, os, pathlib, re, shutil, subprocess, tempfile

ROOT = pathlib.Path.cwd()
ENV = os.environ
V = "0.1.0"
VC = 17
APK = f"Android-AI-Access-{V}-internal.apk"
SHA = f"Android-AI-Access-{V}-internal.sha256"
APK_REL = f"insurance/{APK}"
SHA_REL = f"insurance/{SHA}"
SNAP = pathlib.Path("release/source-code/formal-validation") / V
ART = pathlib.Path(ENV["ARTIFACT_DIR"])
APK_SRC, SHA_SRC, INFO = ART / APK, ART / SHA, ART / "BUILD-INFO.txt"

def need(ok, msg):
    if not ok: raise SystemExit(msg)

def read_info(path):
    result = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        if "=" in line:
            k, v = line.split("=", 1)
            result[k] = v
    return result

need(APK_SRC.is_file() and SHA_SRC.is_file() and INFO.is_file(), "Incomplete CI artifact.")
need(not (ROOT / APK_REL).exists() and not (ROOT / SHA_REL).exists(), "Refusing to overwrite an existing version archive.")
need(not (ROOT / SNAP).exists(), "Refusing to overwrite an existing source snapshot.")
info = read_info(INFO)
need(info.get("app_version") == V and info.get("version_code") == str(VC), "Wrong APK version identity.")
need(info.get("package_name") == "dev.feiyu.faar", "Wrong APK package.")
digest = hashlib.sha256(APK_SRC.read_bytes()).hexdigest()
need(digest == info.get("apk_sha256"), "APK SHA-256 mismatch.")
need(APK_SRC.stat().st_size == int(info.get("apk_size_bytes", -1)), "APK size mismatch.")
need(APK_SRC.stat().st_size > 60_000_000, "APK is unexpectedly small.")
counts = [int(x) for x in info["test_counts"].split(",")]
need(len(counts) == 4 and counts[0] > 0 and counts[1] == 0 and counts[2] == 0, f"JVM tests failed: {counts}")
bridge = int(info["bridge_tests"])
need(bridge > 0, "Missing bridge test count.")


commit = ENV["SOURCE_COMMIT"]
tree_sha = subprocess.check_output(["git", "rev-parse", f"{commit}:development/android"], text=True).strip()
files = subprocess.check_output(["git", "ls-tree", "-r", "--name-only", commit, "development/android"], text=True).splitlines()
need(len(files) >= 100, f"Unexpected source file count: {len(files)}")

(ROOT / "insurance").mkdir(exist_ok=True)
shutil.copy2(APK_SRC, ROOT / APK_REL)
shutil.copy2(SHA_SRC, ROOT / SHA_REL)
need((ROOT / SHA_REL).read_text().split()[0] == digest, "SHA sidecar does not match APK.")
snapshot = ROOT / SNAP
need(not snapshot.exists(), "Refusing to overwrite an existing source snapshot.")
(snapshot / "development").mkdir(parents=True, exist_ok=True)
with tempfile.TemporaryDirectory(prefix="aa021-") as temp:
    tar = pathlib.Path(temp) / "src.tar"
    with tar.open("wb") as out:
        subprocess.run(["git", "archive", commit, "development/android"], check=True, stdout=out)
    stage = pathlib.Path(temp) / "stage"
    stage.mkdir()
    subprocess.run(["tar", "-xf", str(tar), "-C", str(stage)], check=True)
    shutil.copytree(stage / "development/android", snapshot / "development/android")

size = APK_SRC.stat().st_size
run_id = int(ENV["RUN_ID"])
run_url = ENV["RUN_URL"]
branch = ENV["SOURCE_BRANCH"]
passed = counts[0] - counts[1] - counts[2] - counts[3]
status = f"bridge-{bridge}-passed;jvm-{passed}-passed;lint-passed;debug-apk-built;instrumentation-compiled-not-run;emulator-not-run;physical-device-pending"
group = {
 "id": "app-version-0.1.0", "app_version": V, "path": str(SNAP) + "/",
 "label": "内部正式验证版（非公开发行）｜APK、SHA-256 与精确源码快照已归档；CI 通过；设备验收待完成",
 "archive_status": "apk-sha256-and-exact-source-snapshot-archived-in-git-repository",
 "classification": "official", "promotion_status": "internal-formal-validation",
 "source": {"platform": "GitHub Actions", "source_branch": branch, "source_commit": commit,
  "build_run_id": run_id, "build_run_url": run_url, "version_name_from_apk": V,
  "version_code_from_apk": VC, "android_tree_sha": tree_sha, "android_file_count": len(files)},
 "test_status": status,
 "notes": f"与 0.0.21 为同一功能版本；仅 versionName/versionCode 从 0.0.21/16 调整为 0.1.0/17。Run {run_id}: bridge {bridge}; JVM tests/failures/errors/skipped={counts}; Lint and Debug APK build passed. Instrumentation APK compiled but not run; emulator matrix not run; Redmi K80 / Android 16 pending.",
 "repository_archive_status": "verified-in-repository-git-tree", "repository_apk_path": APK_REL,
 "sha256": digest, "sha256_sidecar": SHA_REL, "source_snapshot_path": str(SNAP) + "/",
 "files": [{"id":"app-0.1.0-canonical-apk","path":APK_REL,"filename":APK,"size_bytes":size,"sha256":digest},
           {"id":"app-0.1.0-apk-sha256","path":SHA_REL,"filename":SHA,"sha256":digest}],
 "latest_validation": {"platform":"GitHub Actions","run_id":run_id,"run_url":run_url,"source_commit":commit,
  "bridge_tests":{"passed":bridge,"failed":0},
  "android_unit_tests":{"passed":passed,"failed":counts[1],"errors":counts[2],"skipped":counts[3]},
  "instrumentation_tests":"test APK compiled; not executed by instrumentation runner",
  "lint":{"errors":0,"status":"passed"},
  "debug_apk":{"package":"dev.feiyu.faar","version_name":V,"version_code":VC,"size_bytes":size,"sha256":digest,"archive_role":"canonical"},
  "emulator_matrix":{"status":"not-run","profiles":["Pixel 2 / API 29","Pixel 6 / API 34","Pixel 8 / API 36"]},
  "physical_device":{"status":"pending","device":"Redmi K80 / Android 16"}}
}
mp = ROOT / "release/manifest.json"
manifest = json.loads(mp.read_text(encoding="utf-8"))
manifest["groups"] = [x for x in manifest.get("groups", []) if x.get("app_version") != V]
manifest["groups"].append(group)
manifest["source_archives"] = [x for x in manifest.get("source_archives", []) if x.get("app_version") != V]
manifest.setdefault("source_archives", []).append({
 "id":"app-version-0.1.0-source","app_version":V,"path":str(SNAP)+"/",
 "source_commit":commit,"android_tree_sha":tree_sha,"file_count":len(files),
 "path_count":len(files)+1,
 "notes":"与 0.1.0 唯一归档 APK 对应的精确源码快照；0.1.0 与 0.0.21 属于同一功能版本，仅版本元数据不同；CI 构建通过，模拟器与实机待测。"})
manifest["version_classification"] = [x for x in manifest.get("version_classification", []) if x.get("app_version") != V]
manifest.setdefault("version_classification", []).append({
 "app_version":V,"track":"official","label":"内部正式验证版（非公开发行；与 0.0.21 同一功能版本）｜唯一 APK、SHA-256 与精确源码快照已归档；CI 通过；模拟器/实机待测",
 "status":status+";canonical-apk-source-and-sha256-archived","version_code_from_source":VC,
 "test_record":"fixes/0.1.0_TEST_RECORD.md","development_record":"fixes/0.1.0_DEVELOPMENT_RECORD.md",
 "source_branch":branch,"apk_version_name":V,"apk_version_code":VC,"apk_binary_metadata_verified":True,
 "source_commit":commit,"android_tree_sha":tree_sha,"source_archive":str(SNAP)+"/",
 "source_file_count":len(files),"apk_sha256":digest,"apk_size_bytes":size,
 "apk_repository_path":APK_REL,"sha256_sidecar":SHA_REL,
 "emulator_matrix_status":"not-run","physical_device_retest":"Redmi K80 / Android 16 pending"})
manifest.setdefault("archive_verification", {})[V] = {
 "result":"canonical-apk-sha256-and-exact-source-snapshot-archived","run_id":run_id,"run_url":run_url,
 "apk_sha256":digest,"apk_size_bytes":size,"android_tree_sha":tree_sha,"android_file_count":len(files),
 "emulator_matrix_status":"not-run","physical_device_retest":"pending"}
manifest["version_tracks"] = {
 "test": {"pattern":"0.0.x","purpose":"internal iteration, fixes and test builds"},
 "official": {"pattern":"0.x.0","purpose":"internal formal validation and functional freeze; not public distribution"},
 "public_release": {"pattern":"vX.Y.Z","purpose":"actual public distribution only"}
}
manifest["versioning"] = manifest.get("versioning", {})
manifest["versioning"].update({"internal_test":"0.0.x","internal_formal_validation":"0.x.0","external_public_release":"vX.Y.Z","external_release_only_when":"actually distributed to end users"})
manifest["historical_formal_slots"] = ["0.2.0"]
manifest["former_formal_track_status"] = "0.1.0 assigned; 0.2.0 remains an unassigned placeholder; 0.0.21 and 0.1.0 are the same functional version under test and internal formal-validation labels"
manifest["versioning"]["historical_formal_slots"] = ["0.2.0"]
manifest["versioning"]["former_formal_track_status"] = "0.1.0 assigned; 0.2.0 remains an unassigned placeholder; 0.0.21 and 0.1.0 are the same functional version under test and internal formal-validation labels"
if isinstance(manifest["versioning"].get("sequence_change"), dict):
    manifest["versioning"]["sequence_change"]["display_order"] = "Historical APKs 0.2.1–0.2.10 retain original identities; 0.0.21 and 0.1.0 are the same functional version under test and internal formal-validation labels; 0.2.0 remains an unassigned placeholder."
    manifest["versioning"]["sequence_change"]["note"] = "0.1.0 is assigned to the first internal formal-validation identity of the same functional version as 0.0.21. 0.2.0 remains an unassigned placeholder."
manifest["version_tracks"] = {
 "test": {"pattern":"0.0.x","purpose":"internal iteration, fixes and test builds"},
 "official": {"pattern":"0.x.0","purpose":"internal formal validation and functional freeze; not public distribution"},
 "public_release": {"pattern":"vX.Y.Z","purpose":"actual public distribution only"}
}
manifest["versioning"] = manifest.get("versioning", {})
manifest["versioning"].update({"internal_test":"0.0.x","internal_formal_validation":"0.x.0","external_public_release":"vX.Y.Z","external_release_only_when":"actually distributed to end users"})
mp.write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")

(snapshot / "README.md").write_text(
 f"# Android-AI-Access {V} 源码快照\n\n来源分支：{branch}\n\n来源 commit：{commit}\n\n"
 f"Android tree SHA：{tree_sha}（{len(files)} 个文件）\n\nAPK：{APK_REL}（{size} bytes）\n\n"
 f"SHA-256：{digest}\n\nGitHub Actions Run {run_id}：{run_url}\n\n该快照不可直接修改。\n",
 encoding="utf-8")

ip = ROOT / "release/INDEX.md"
text = ip.read_text(encoding="utf-8")
text = text.replace("所有内部软件版本统一按**测试版**管理。新测试序列使用 `0.0.x`；历史 `0.2.1–0.2.10` 保留原编号。只有真正对外发行时才使用独立的 `vX.Y.Z`。详见 [版本编号规范](../index/standards/VERSIONING.md)。","内部测试版使用 `0.0.x`，内部正式验证版使用 `0.x.0`；只有真正对外发行时才使用独立的 `vX.Y.Z`。详见 [版本编号规范](VERSIONING.md)。")
row = (f"| **{V}** | [唯一 APK](../{APK_REL}) · [SHA-256](../{SHA_REL})（{size:,} bytes） | "
       f"[精确源码快照](source-code/formal-validation/{V}/README.md) | Run {run_id}：桥接 {bridge} 项、"
       f"JVM {passed} 项、Lint 与 Debug APK 构建通过；Instrumentation/模拟器/实机状态见 "
       f"[测试记录](../fixes/0.1.0_TEST_RECORD.md)。 |")
lines = text.splitlines()
found = next((i for i,x in enumerate(lines) if x.startswith(f"| **{V}** |")), None)
if found is None:
    anchor = next((i for i,x in enumerate(lines) if x.startswith("| **0.0.21** |")), None)
    need(anchor is not None, "Release index missing 0.0.20 anchor.")
    lines.insert(anchor+1,row)
else: lines[found] = row
ip.write_text("\n".join(lines).rstrip()+"\n",encoding="utf-8")

sp = ROOT / "release/source-code/README.md"
text = sp.read_text(encoding="utf-8")
text = text.replace("本目录保存按软件版本组织的不可变源码快照。","本目录保存按软件版本组织的不可变源码快照，分别区分 `test-version/` 与 `formal-validation/`。")
text = text.replace("每个版本的完整工程位于对应的 `test-version/<版本>/development/android/`；","测试版完整工程位于 `test-version/<版本>/development/android/`；内部正式验证版完整工程位于 `formal-validation/<版本>/development/android/`；")
row = f"| {V} | {commit} | {tree_sha} | {len(files)} |"
if re.search(rf"^\| {V} \|.*$",text,re.M):
    text = re.sub(rf"^\| {V} \|.*$",row,text,flags=re.M)
else:
    anchor = re.search(r"^\| 0\.0\.21 \|.*$",text,re.M)
    need(anchor is not None,"Source index missing 0.0.20 anchor.")
    text = text[:anchor.end()]+"\n"+row+text[anchor.end():]
sp.write_text(text,encoding="utf-8")

ins = ROOT / "insurance/README.md"
text = ins.read_text(encoding="utf-8")
text = text.replace("- 内部测试 APK：`Android-AI-Access-<版本>-test.apk`。","- 内部测试 APK：`Android-AI-Access-<版本>-test.apk`。\\n- 内部正式验证 APK：`Android-AI-Access-<版本>-internal.apk`；不代表公开发行。")
text = text.replace("- 所有内部版本均为测试版；`0.1.0`、`0.2.0` 只是保留的历史测试编号槽。","- 内部测试版与内部正式验证版分开管理；`0.1.0` 为首个内部正式验证版，`0.2.0` 仍为空位标记。")
text = text.replace("- `0.1.0`、`0.2.0` 无 APK，保留占位，不代表归档完成。","- `0.1.0`：本轮正式验证版已归档；`0.2.0` 仍为空位标记。")
row = f"- 0.1.0：{size:,} bytes；SHA-256 {digest}。"
if re.search(r"^- 0\.0\.21：.*$",text,re.M):
    text = re.sub(r"^- 0\.0\.21：.*$",row,text,flags=re.M)
else:
    text = text.rstrip()+"\n"+row+"\n"
ins.write_text(text,encoding="utf-8")

fr = ROOT / "fixes/README.md"
ft = fr.read_text(encoding="utf-8")
if "0.1.0_TEST_RECORD.md" not in ft:
    fr.write_text(ft.rstrip()+"\n\n## 内部正式验证版本\n\n- [0.1.0 开发记录](0.1.0_DEVELOPMENT_RECORD.md)\n- [0.1.0 验证记录](0.1.0_TEST_RECORD.md)\n",encoding="utf-8")

fc = ROOT / "index/FILE-CATALOG.md"
fct = fc.read_text(encoding="utf-8")
if "0.1.0_TEST_RECORD.md" not in fct:
    fc.write_text(fct.rstrip()+"\n\n## 内部正式验证版本\n\n- `fixes/0.1.0_DEVELOPMENT_RECORD.md`：0.1.0 开发来源与晋升范围。\n- `fixes/0.1.0_TEST_RECORD.md`：0.1.0 CI、模拟器与实机验收。\n- `release/source-code/formal-validation/0.1.0/`：不可变源码快照。\n- `insurance/Android-AI-Access-0.1.0-internal.apk`：唯一内部正式验证 APK。\n",encoding="utf-8")

tp = ROOT / "fixes/0.1.0_TEST_RECORD.md"
t = tp.read_text(encoding="utf-8")
t = t.replace("- [ ] 桥接工具测试通过。","- [x] 桥接工具测试通过。")
t = t.replace("- [ ] Android JVM 单元测试全部通过。","- [x] Android JVM 单元测试全部通过。")
t = t.replace("- [ ] Android Lint 通过。","- [x] Android Lint 通过。")
t = t.replace("- [ ] Debug APK 与 Instrumentation APK 构建成功。","- [x] Debug APK 与 Instrumentation APK 构建成功（Instrumentation 仅编译，未执行）。")
t += (f"\n\n## GitHub Actions 构建与归档（2026-12-30）\n\n- Run {run_id}：{run_url}。\n"
      f"- 桥接测试 {bridge} 项通过；JVM tests/failures/errors/skipped={counts}。\n"
      f"- Lint、Instrumentation APK 编译与 Debug APK 构建通过。APK {size:,} bytes；SHA-256 {digest}。\n"
      f"- 源码 commit {commit}；Android tree SHA {tree_sha}；{len(files)} 个文件。\n"
      "- Instrumentation runner 未执行；API 29/34/36 模拟器矩阵未执行；Redmi K80 / Android 16 实机待测。\n")
tp.write_text(t,encoding="utf-8")

dp = ROOT / "fixes/0.1.0_DEVELOPMENT_RECORD.md"
d = dp.read_text(encoding="utf-8")
d += (f"\n\n## CI 构建与精确归档（2026-12-30）\n\n- Run {run_id}：{run_url}。\n"
      f"- 来源 commit {commit}；Android tree SHA {tree_sha}；{len(files)} 个文件。\n"
      f"- APK {V} / versionCode {VC}；{size:,} bytes；SHA-256 {digest}。\n"
      "- 桥接测试、JVM 单元测试、Lint、Instrumentation APK 编译与 Debug APK 构建通过。\n"
      "- Instrumentation runner、模拟器矩阵和 Redmi K80 / Android 16 实机验收未执行。\n")
dp.write_text(d,encoding="utf-8")

wp = ROOT / "WORK-LOG.md"
w = wp.read_text(encoding="utf-8")
entry = f"- **2026-12-30｜完成 Android-AI-Access {V} CI 与归档** — Run {run_id}；桥接 {bridge} 项、JVM {passed} 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。"
if entry not in w:
    matches = list(re.finditer(r"(?m)^- \*\*.*$",w))
    pos = matches[0].start() if matches else len(w)
    w = w[:pos]+entry+"\n"+w[pos:]
    matches = list(re.finditer(r"(?m)^- \*\*.*$",w))
    if len(matches)>20:
        overflow = [m.group(0) for m in matches[20:]]
        hist = ROOT / "index/history/work-logs/WORK-LOG-2026.md"
        hist.write_text(hist.read_text(encoding="utf-8").rstrip()+"\n"+"\n".join(overflow)+"\n",encoding="utf-8")
        keep = set(overflow)
        w = "\n".join(line for line in w.splitlines() if not (line.startswith("- **") and line in keep))+"\n"
wp.write_text(w.rstrip()+"\n",encoding="utf-8")
