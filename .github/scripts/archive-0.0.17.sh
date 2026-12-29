#!/usr/bin/env bash
set -euo pipefail
ROOT="$GITHUB_WORKSPACE"
OUT="$RUNNER_TEMP/android-ai-access-0.0.17"
APK="$OUT/Android-AI-Access-0.0.17-test.apk"
SHA_FILE="$OUT/Android-AI-Access-0.0.17-test.sha256"
test -s "$APK" && test -s "$SHA_FILE" && test -s "$OUT/BUILD-INFO.txt"
TREE="$(git rev-parse "$GITHUB_SHA:development/android")"
COUNT="$(git ls-tree -r --name-only "$GITHUB_SHA" development/android | wc -l | tr -d ' ')"
test "$COUNT" -ge 118
SNAP="$ROOT/release/source-code/test-version/0.0.17"
mkdir -p "$ROOT/insurance" "$SNAP/development"
STAGE="$RUNNER_TEMP/android-ai-access-0.0.17-archive-stage"
rm -rf "$STAGE"
mkdir -p "$STAGE/insurance" "$STAGE/source/development"
cp "$APK" "$STAGE/insurance/Android-AI-Access-0.0.17-test.apk"
cp "$SHA_FILE" "$STAGE/insurance/Android-AI-Access-0.0.17-test.sha256"
(cd "$STAGE/insurance" && sha256sum -c Android-AI-Access-0.0.17-test.sha256)
cp -a "$ROOT/development/android" "$STAGE/source/development/android"
test -s "$STAGE/source/development/android/app/build.gradle.kts"
# Keep the previous canonical archive intact until the new APK checksum and source are staged.
mv -f "$STAGE/insurance/Android-AI-Access-0.0.17-test.apk" "$ROOT/insurance/Android-AI-Access-0.0.17-test.apk"
mv -f "$STAGE/insurance/Android-AI-Access-0.0.17-test.sha256" "$ROOT/insurance/Android-AI-Access-0.0.17-test.sha256"
rm -rf "$SNAP"
mv "$STAGE/source" "$SNAP"
rm -rf "$STAGE"
(cd "$ROOT/insurance" && sha256sum -c Android-AI-Access-0.0.17-test.sha256)
export APK_SHA="$(cut -d ' ' -f 1 "$SHA_FILE")"
export APK_SIZE="$(stat -c '%s' "$APK")"
export SOURCE_COMMIT="$GITHUB_SHA"
export SOURCE_BRANCH="$GITHUB_REF_NAME"
export TREE_SHA="$TREE"
export FILE_COUNT="$COUNT"
export RUN_ID="$GITHUB_RUN_ID"
export RUN_URL="https://github.com/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID"
export TEST_COUNTS="$(sed -n 's/^test_counts=//p' "$OUT/BUILD-INFO.txt")"
export EMULATOR_MATRIX_STATUS="${EMULATOR_MATRIX_STATUS:-not-run}"
export EMULATOR_PROFILES="${EMULATOR_PROFILES:-Pixel 2 API 29; Pixel 6 API 34; Pixel 8 API 36}"

python3 - "$ROOT" <<'PY'
import json, os, pathlib, re, sys
root = pathlib.Path(sys.argv[1])
v = os.environ
apk = "insurance/Android-AI-Access-0.0.17-test.apk"
sidecar = "insurance/Android-AI-Access-0.0.17-test.sha256"
snapshot = "release/source-code/test-version/0.0.17/"
matrix = "passed" if v["EMULATOR_MATRIX_STATUS"] == "success" else ("pending" if v["EMULATOR_MATRIX_STATUS"] in ("not-run-yet", "not-run", "pending") else "failed-or-incomplete")
manifest_path = root / "release/manifest.json"
manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
group = next((x for x in manifest["groups"] if x.get("app_version") == "0.0.17"), None)
if group is None:
    group = {"id":"app-version-0.0.17","app_version":"0.0.17","classification":"test","promotion_status":"not-promoted"}
    pos = next((i for i,x in enumerate(manifest["groups"]) if x.get("app_version") in ("0.1.0","0.2.0")),len(manifest["groups"]))
    manifest["groups"].insert(pos,group)
group.update({
 "path":snapshot,"label":"内部测试版｜唯一 APK、SHA-256 与精确源码快照已归档；模拟器矩阵 "+matrix,
 "archive_status":"apk-sha256-and-source-snapshot-archived-in-integration-branch",
 "source":{"platform":"GitHub Actions","source_branch":v["SOURCE_BRANCH"],"source_commit":v["SOURCE_COMMIT"],
  "build_run_id":int(v["RUN_ID"]),"build_run_url":v["RUN_URL"],"version_name_from_apk":"0.0.17",
  "version_code_from_apk":12,"android_tree_sha":v["TREE_SHA"],"android_file_count":int(v["FILE_COUNT"])},
 "test_status":"unit-tests-passed-lint-passed-debug-apk-built;multi-device-emulator-matrix-"+matrix,
 "notes":f"Run {v['RUN_ID']}：JVM tests/failures/errors/skipped={v['TEST_COUNTS']}；Lint 与 APK 构建通过；Instrumentation 测试 APK 已编译、未在设备执行。模拟器矩阵：{v['EMULATOR_MATRIX_STATUS']}；{v['EMULATOR_PROFILES']}。Redmi K80 实机复测待完成。",
 "repository_archive_status":"verified-in-integration-branch","repository_apk_path":apk,"sha256":v["APK_SHA"],
 "sha256_sidecar":sidecar,"source_snapshot_path":snapshot,
 "files":[{"id":"app-0.0.17-apk","path":apk,"filename":pathlib.Path(apk).name,"size_bytes":int(v["APK_SIZE"]),"sha256":v["APK_SHA"]},
          {"id":"app-0.0.17-sha256","path":sidecar,"filename":pathlib.Path(sidecar).name,"sha256":v["APK_SHA"]}]
})
classification = next((x for x in manifest["version_classification"] if x.get("app_version")=="0.0.17"),None)
if classification is None:
 classification={"app_version":"0.0.17","track":"test"}
 manifest["version_classification"].append(classification)
classification.update({"label":"内部测试版｜0.0.17","status":"canonical-apk-source-and-sha256-archived;multi-device-emulator-matrix-"+matrix,
 "source_commit":v["SOURCE_COMMIT"],"android_tree_sha":v["TREE_SHA"],"source_archive":snapshot,
 "source_file_count":int(v["FILE_COUNT"]),"apk_version_name":"0.0.17","apk_version_code":12,
 "apk_sha256":v["APK_SHA"],"apk_size_bytes":int(v["APK_SIZE"]),
 "test_record":"fixes/0.0.17_TEST_RECORD.md","development_record":"fixes/0.0.17_DEVELOPMENT_RECORD.md",
 "apk_repository_path":apk,"sha256_sidecar":sidecar,"emulator_matrix_status":v["EMULATOR_MATRIX_STATUS"],
 "emulator_profiles":v["EMULATOR_PROFILES"],"physical_device_retest":"Redmi K80 / Android 16 pending"})
manifest.setdefault("archive_verification",{})["0.0.17"]={"result":"canonical-apk-sha256-and-exact-source-snapshot-archived;unit-tests-and-lint-passed;multi-device-emulator-matrix-"+matrix,
 "run_id":int(v["RUN_ID"]),"run_url":v["RUN_URL"],"apk_sha256":v["APK_SHA"],"android_tree_sha":v["TREE_SHA"],
 "android_file_count":int(v["FILE_COUNT"]),"emulator_matrix_status":v["EMULATOR_MATRIX_STATUS"],
 "emulator_profiles":v["EMULATOR_PROFILES"],"physical_device_retest":"pending"}
manifest_path.write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")

(root/snapshot/"README.md").write_text(
 f"# Android-AI-Access 0.0.17 源码快照\n\n来源：{v['SOURCE_BRANCH']} / {v['SOURCE_COMMIT']}\n\n"
 f"Android tree SHA：{v['TREE_SHA']}（{v['FILE_COUNT']} 文件）\n\nAPK：{apk}\n\nSHA-256：{v['APK_SHA']}\n\n"
 f"Run {v['RUN_ID']}：{v['RUN_URL']}\n\n模拟器矩阵：{v['EMULATOR_MATRIX_STATUS']}；{v['EMULATOR_PROFILES']}\n\n"
 "Redmi K80 / Android 16 实机复测仍待执行。\n",encoding="utf-8")

with (root/"fixes/0.0.17_TEST_RECORD.md").open("a",encoding="utf-8") as f:
 f.write(f"\n## CI 与多机型模拟器结果\n\n- Run {v['RUN_ID']}：{v['RUN_URL']}。\n"
  f"- JVM tests/failures/errors/skipped：{v['TEST_COUNTS']}；Lint 与 Debug APK 构建通过。\n"
  f"- 模拟器矩阵：{v['EMULATOR_MATRIX_STATUS']}；{v['EMULATOR_PROFILES']}。\n"
  f"- APK 大小：{v['APK_SIZE']} bytes；SHA-256：{v['APK_SHA']}。\n"
  f"- 源码 tree SHA：{v['TREE_SHA']}；文件数：{v['FILE_COUNT']}。\n"
  "- Redmi K80 / Android 16 实机复测尚未完成；模拟器结果不替代真实设备验收。\n")
with (root/"fixes/0.0.17_DEVELOPMENT_RECORD.md").open("a",encoding="utf-8") as f:
 f.write(f"\n## 构建与验证结果\n\n- Run {v['RUN_ID']}：JVM tests/failures/errors/skipped={v['TEST_COUNTS']}；Lint、Debug APK 构建通过。\n"
  f"- 模拟器矩阵：{v['EMULATOR_MATRIX_STATUS']}；{v['EMULATOR_PROFILES']}。\n- APK SHA-256：{v['APK_SHA']}；源码 tree SHA：{v['TREE_SHA']}。\n"
  "- Redmi K80 实机复测待执行。\n")

idx_path=root/"release/INDEX.md"
idx=idx_path.read_text(encoding="utf-8")
row=(f"| **0.0.17** | [Android-AI-Access-0.0.17-test.apk](../{apk}) · [SHA-256](../{sidecar})（{v['APK_SIZE']} bytes） | "
 f"[精确源码快照](source-code/test-version/0.0.17/README.md) | Run {v['RUN_ID']}：JVM tests {v['TEST_COUNTS']}、Lint 与 APK 构建通过；"
 f"多机型模拟器矩阵 {v['EMULATOR_MATRIX_STATUS']}（{v['EMULATOR_PROFILES']}）；Redmi K80 实机复测待完成。"
 f"详见 [测试记录](../fixes/0.0.17_TEST_RECORD.md)。 |")
if re.search(r"^\| \*\*0\.0\.17\*\* \|.*$",idx,re.M):
 idx=re.sub(r"^\| \*\*0\.0\.17\*\* \|.*$",lambda _:row,idx,flags=re.M)
else:
 anchor=re.search(r"^\| \*\*0\.0\.16\*\* \|.*$",idx,re.M)
 if anchor: idx=idx[:anchor.end()]+"\n"+row+idx[anchor.end():]
idx += f"\n\n### 0.0.17 构建与归档状态（更新于 2026-12-29）\n\n- APK：{apk}；{v['APK_SIZE']} bytes；SHA-256 {v['APK_SHA']}。\n- 源码快照：{snapshot}；来源 {v['SOURCE_COMMIT']}；tree SHA {v['TREE_SHA']}；{v['FILE_COUNT']} 文件。\n- Run {v['RUN_ID']}：JVM tests/failures/errors/skipped={v['TEST_COUNTS']}；Lint 与 APK 构建通过。\n- 模拟器矩阵：{v['EMULATOR_MATRIX_STATUS']}；{v['EMULATOR_PROFILES']}。\n- Redmi K80 实机复测待执行。\n"
idx_path.write_text(idx,encoding="utf-8")

nav=root/"release/source-code/README.md"
s=nav.read_text(encoding="utf-8")
row_source=f"| 0.0.17 | {v['SOURCE_COMMIT']} | {v['TREE_SHA']} | {v['FILE_COUNT']} |"
if re.search(r"^\| 0\.0\.17 \|.*$",s,re.M): s=re.sub(r"^\| 0\.0\.17 \|.*$",lambda _:row_source,s,flags=re.M)
else:
 m=re.search(r"^\| 0\.0\.16 \|.*$",s,re.M)
 if m: s=s[:m.end()]+"\n"+row_source+s[m.end():]
nav.write_text(s,encoding="utf-8")

ins=root/"insurance/README.md"
s=ins.read_text(encoding="utf-8")
tick=chr(96)
s=s.replace(tick+"0.0.15"+tick+"、"+tick+"0.0.16"+tick+"（待构建归档）。",
 tick+"0.0.15"+tick+"、"+tick+"0.0.16"+tick+"、"+tick+"0.0.17"+tick+"。")
s=s.replace(tick+"0.0.17"+tick+"（待构建归档）",tick+"0.0.17"+tick)
s=s.replace(tick+"0.0.17"+tick+"：构建待完成，成功后归档唯一 APK 与 SHA-256 sidecar。",
 tick+"0.0.17"+tick+f"：{v['APK_SIZE']} bytes；SHA-256 "+tick+v["APK_SHA"]+tick+"。")
if "0.0.17 唯一 APK" not in s: s+=f"\n- 0.0.17 唯一 APK：{v['APK_SIZE']} bytes；SHA-256 {v['APK_SHA']}。\n"
ins.write_text(s,encoding="utf-8")

cat=root/"index/FILE-CATALOG.md"
s=cat.read_text(encoding="utf-8")
if "### 0.0.17 归档" not in s:
 s+="\n\n### 0.0.17 归档\n\n"+f"- {apk} 与 {sidecar} — 唯一测试 APK 与 SHA-256 sidecar。\n"+f"- {snapshot} — 本次构建对应的精确 Android 源码快照。\n"+"- fixes/0.0.17_TEST_RECORD.md 与 fixes/0.0.17_DEVELOPMENT_RECORD.md — 测试和开发记录。\n"
cat.write_text(s,encoding="utf-8")

log=root/"WORK-LOG.md"
s=log.read_text(encoding="utf-8")
entry=f"- **2026-12-29｜归档 Android-AI-Access 0.0.17** — APK、SHA-256 与精确源码快照已归档；JVM tests {v['TEST_COUNTS']}、Lint 与构建通过；多机型模拟器矩阵 {v['EMULATOR_MATRIX_STATUS']}（{v['EMULATOR_PROFILES']}）；Redmi K80 实机复测待执行。Run {v['RUN_ID']}。"
if "归档 Android-AI-Access 0.0.17" not in s:
 pos=s.find("\n- **")
 s=s[:pos+1]+entry+"\n\n"+s[pos+1:] if pos>=0 else s+"\n"+entry+"\n"
lines=s.splitlines()
indexes=[i for i,line in enumerate(lines) if line.startswith("- **")]
if len(indexes)>20:
 drop=indexes[20:]
 with (root/"index/history/work-logs/WORK-LOG-2026.md").open("a",encoding="utf-8") as f:
  f.write("\n\n".join(lines[i] for i in drop)+"\n")
 lines=[line for i,line in enumerate(lines) if i not in set(drop)]
log.write_text("\n".join(lines).rstrip()+"\n",encoding="utf-8")
PY

git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add insurance/Android-AI-Access-0.0.17-test.apk insurance/Android-AI-Access-0.0.17-test.sha256 insurance/README.md \
 release/manifest.json release/INDEX.md release/source-code/README.md release/source-code/test-version/0.0.17 \
 fixes/0.0.17_TEST_RECORD.md fixes/0.0.17_DEVELOPMENT_RECORD.md fixes/README.md \
 index/FILE-CATALOG.md WORK-LOG.md index/history/work-logs/WORK-LOG-2026.md
git commit -m "Archive Android-AI-Access 0.0.17 APK and multi-device results"
git push origin "HEAD:$GITHUB_REF_NAME"
