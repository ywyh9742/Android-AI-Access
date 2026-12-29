#!/usr/bin/env bash
set -euo pipefail
ROOT="$GITHUB_WORKSPACE"
OUT="$RUNNER_TEMP/android-ai-access-0.0.16"
APK="$OUT/Android-AI-Access-0.0.16-test.apk"
SHA_FILE="$OUT/Android-AI-Access-0.0.16-test.sha256"
test -s "$APK"; test -s "$SHA_FILE"; test -s "$OUT/BUILD-INFO.txt"
TREE="$(git rev-parse "$GITHUB_SHA:development/android")"
COUNT="$(git ls-tree -r --name-only "$GITHUB_SHA" development/android | wc -l | tr -d ' ')"
test "$TREE" = "d9e7df8d26db0ffdfe37c97f67cef833150c2a2a"
test "$COUNT" = "118"
SNAP="$ROOT/release/source-code/test-version/0.0.16"
mkdir -p "$ROOT/insurance" "$SNAP/development"
cp "$APK" "$ROOT/insurance/Android-AI-Access-0.0.16-test.apk"
cp "$SHA_FILE" "$ROOT/insurance/Android-AI-Access-0.0.16-test.sha256"
(cd "$ROOT/insurance" && sha256sum -c Android-AI-Access-0.0.16-test.sha256)
rm -rf "$SNAP/development/android"
cp -a "$ROOT/development/android" "$SNAP/development/android"
export APK_SHA="$(cut -d ' ' -f 1 "$SHA_FILE")"
export APK_SIZE="$(stat -c '%s' "$APK")"
export SOURCE_COMMIT="$GITHUB_SHA"
export SOURCE_BRANCH="$GITHUB_REF_NAME"
export TREE_SHA="$TREE"
export FILE_COUNT="$COUNT"
export RUN_ID="$GITHUB_RUN_ID"
export RUN_URL="https://github.com/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID"
export TEST_COUNTS="$(sed -n 's/^test_counts=//p' "$OUT/BUILD-INFO.txt")"
python3 - "$ROOT" <<'PY'
import json, os, pathlib, re, sys
r=pathlib.Path(sys.argv[1]); v=os.environ
apk="Android-AI-Access-0.0.16-test.apk"; sha="Android-AI-Access-0.0.16-test.sha256"
ap="insurance/"+apk; sp="insurance/"+sha; snap="release/source-code/test-version/0.0.16/"
mp=r/"release/manifest.json"; d=json.loads(mp.read_text(encoding="utf-8"))
e=next((x for x in d["groups"] if x.get("app_version")=="0.0.16"),None)
if e is None:
 e={"id":"app-version-0.0.16","app_version":"0.0.16","path":snap,"classification":"test","promotion_status":"not-promoted","source":{}}
 pos=next((i for i,x in enumerate(d["groups"]) if x.get("app_version") in ("0.1.0","0.2.0")),len(d["groups"]))
 d["groups"].insert(pos,e)
e.update({"label":"内部测试版｜唯一 APK、SHA-256 与源码快照已归档；设备验收待执行","archive_status":"apk-sha256-and-source-snapshot-archived-in-integration-branch",
"source":{"platform":"GitHub Actions","source_branch":v["SOURCE_BRANCH"],"source_commit":v["SOURCE_COMMIT"],"build_run_id":int(v["RUN_ID"]),"build_run_url":v["RUN_URL"],"version_name_from_apk":"0.0.16","version_code_from_apk":11,"android_tree_sha":v["TREE_SHA"],"android_file_count":int(v["FILE_COUNT"])},
"test_status":"unit-tests-passed-lint-passed-instrumentation-apk-compiled-debug-apk-built;emulator-and-device-pending",
"notes":f"Run {v['RUN_ID']}：tests/failures/errors/skipped={v['TEST_COUNTS']}；Lint 与 APK 构建通过；Instrumentation 测试 APK 仅编译未执行。APK 身份已核验；Android 16 模拟器及 Redmi K80 实机待验证。",
"repository_archive_status":"verified-in-integration-branch","repository_apk_path":ap,"sha256":v["APK_SHA"],"sha256_sidecar":sp,"source_snapshot_path":snap,
"files":[{"id":"app-0.0.16-apk","path":ap,"filename":apk,"size_bytes":int(v["APK_SIZE"]),"sha256":v["APK_SHA"]},{"id":"app-0.0.16-sha256","path":sp,"filename":sha,"sha256":v["APK_SHA"]}]})
mp.write_text(json.dumps(d,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
(r/snap/"README.md").write_text(f"# Android-AI-Access 0.0.16 源码快照\n\n来源：{v['SOURCE_BRANCH']} / {v['SOURCE_COMMIT']}\n\nAndroid tree SHA：{v['TREE_SHA']}（{v['FILE_COUNT']} 文件）\n\nAPK：{ap}\n\nSHA-256：{v['APK_SHA']}\n\nGitHub Actions Run {v['RUN_ID']}：{v['RUN_URL']}\n\n模拟器与实机验收待执行。\n",encoding="utf-8")
(r/"fixes/0.0.16_TEST_RECORD.md").write_text(f"# Android-AI-Access 0.0.16 测试记录\n\n- CI：Run {v['RUN_ID']}（{v['RUN_URL']}）。\n- 单元测试 tests/failures/errors/skipped：{v['TEST_COUNTS']}。\n- Lint 通过；Instrumentation 测试 APK 编译通过，未在设备执行。\n- Debug APK 构建成功；包名 dev.feiyu.faar、versionName 0.0.16、versionCode 11 已核验。\n- 唯一 APK：{ap}（{v['APK_SIZE']} bytes）；SHA-256：{v['APK_SHA']}；sidecar：{sp}。\n- 源码快照：{snap}，tree {v['TREE_SHA']}，118 文件。\n- Android 16 模拟器与 Redmi K80 实机验收待执行；无障碍故障根因仍待实机日志确认。\n",encoding="utf-8")
(r/"fixes/0.0.16_DEVELOPMENT_RECORD.md").write_text(f"# Android-AI-Access 0.0.16 开发记录\n\n来源：{v['SOURCE_BRANCH']} / {v['SOURCE_COMMIT']}。\n\nRun {v['RUN_ID']}：单元测试 {v['TEST_COUNTS']}；Lint、Instrumentation 测试 APK 编译及 Debug APK 构建通过。\n\nAPK：{ap}；SHA-256：{v['APK_SHA']}；源码快照：{snap}。\n\n模拟器与 Redmi K80 实机测试尚未执行。\n",encoding="utf-8")
idx=r/"release/INDEX.md"; s=idx.read_text(encoding="utf-8")
row=f"| **0.0.16** | [唯一 APK](../{ap}) · [SHA-256](../{sp}) | [源码快照](source-code/test-version/0.0.16/README.md) | Run {v['RUN_ID']}：单元测试 {v['TEST_COUNTS']}，Lint 与 APK 构建通过；模拟器及实机待验证。详见 [测试记录](../fixes/0.0.16_TEST_RECORD.md)。 |"
if re.search(r"^\| \*\*0\.0\.16\*\* \|",s,re.M): s=re.sub(r"^\| \*\*0\.0\.16\*\* \|.*$",lambda _:row,s,flags=re.M)
else:
 m=re.search(r"^\| \*\*0\.0\.14\*\* \|.*$",s,re.M); s=s[:m.end()]+"\n"+row+s[m.end():] if m else s+"\n"+row+"\n"
idx.write_text(s,encoding="utf-8")
p=r/"insurance/README.md"; s=p.read_text(encoding="utf-8")
if "0.0.16" not in s: s=s.replace("- 0.0.14 尚无已验证可安装并归档的 APK。","- 0.0.14 尚无已验证可安装并归档的 APK。\n- 0.0.16 唯一 APK 与 SHA-256 已归档；模拟器和实机验收待执行。")
p.write_text(s,encoding="utf-8")
for rel,line in [("release/source-code/README.md","- [0.0.16](test-version/0.0.16/README.md) — APK、SHA-256 与源码快照已归档。"),("fixes/README.md","- [0.0.16 测试记录](0.0.16_TEST_RECORD.md) 与 [开发记录](0.0.16_DEVELOPMENT_RECORD.md)。")]:
 p=r/rel; s=p.read_text(encoding="utf-8")
 if "0.0.16" not in s: p.write_text(s.rstrip()+"\n\n"+line+"\n",encoding="utf-8")
p=r/"index/FILE-CATALOG.md"; s=p.read_text(encoding="utf-8")
if "0.0.16 源码快照" not in s: p.write_text(s.rstrip()+"\n\n### 0.0.16 归档\n\n- "+ap+" 与 "+sp+" — 唯一测试 APK 与 SHA-256 sidecar。\n- "+snap+" — 本次构建对应的完整 Android 源码快照。\n- fixes/0.0.16_TEST_RECORD.md 与 fixes/0.0.16_DEVELOPMENT_RECORD.md — 测试和开发记录。\n",encoding="utf-8")
with (r/"WORK-LOG.md").open("a",encoding="utf-8") as f:
 f.write(f"\n- **2026-12-29｜归档 Android-AI-Access 0.0.16** — 在现有 integration 工作分支归档唯一 APK、SHA-256 sidecar 与 118 文件精确源码快照；同步 manifest、版本索引、测试/开发记录、保险目录说明、文件目录和源码导航。Run {v['RUN_ID']}；单元测试 {v['TEST_COUNTS']}，Lint 与 APK 构建通过；模拟器及实机验收待执行。\n")
PY
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add insurance/Android-AI-Access-0.0.16-test.apk insurance/Android-AI-Access-0.0.16-test.sha256 insurance/README.md release/manifest.json release/INDEX.md release/source-code/test-version/0.0.16 fixes/0.0.16_TEST_RECORD.md fixes/0.0.16_DEVELOPMENT_RECORD.md fixes/README.md release/source-code/README.md index/FILE-CATALOG.md WORK-LOG.md
git commit -m "Archive Android-AI-Access 0.0.16 on integration branch"
git push origin "HEAD:$GITHUB_REF_NAME"
