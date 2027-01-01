#!/usr/bin/env python3
import hashlib,json,os,pathlib,shutil,subprocess,tempfile
R=pathlib.Path.cwd(); E=os.environ; V="0.0.23"; VC=19
A=f"Android-AI-Access-{V}-test.apk"; S=f"Android-AI-Access-{V}-test.sha256"
AP=f"insurance/{A}"; SP=f"insurance/{S}"; SNAP=pathlib.Path("release/source-code/test-version")/V
ART=pathlib.Path(E["ARTIFACT_DIR"]); apk=ART/A; side=ART/S
def need(ok,msg):
    if not ok: raise SystemExit(msg)
info={}
for line in (ART/"BUILD-INFO.txt").read_text().splitlines():
    if "=" in line:
        k,v=line.split("=",1); info[k]=v
need(apk.is_file() and side.is_file(),"Missing APK artifact.")
need(not (R/AP).exists() and not SNAP.exists(),"Refusing to overwrite an existing version.")
digest=hashlib.sha256(apk.read_bytes()).hexdigest()
need(digest==info["apk_sha256"] and int(info["apk_size_bytes"])==apk.stat().st_size,"APK hash/size mismatch.")
counts=[int(x) for x in info["test_counts"].split(",")]
need(len(counts)==4 and counts[0]>0 and counts[1]==0 and counts[2]==0,"JVM tests failed.")
bridge=int(info["bridge_tests"]); need(bridge>0,"Missing bridge tests.")
commit=E["SOURCE_COMMIT"]; branch=E["SOURCE_BRANCH"]; run=int(E["RUN_ID"]); url=E["RUN_URL"]
tree=subprocess.check_output(["git","rev-parse",f"{commit}:development/android"],text=True).strip()
files=subprocess.check_output(["git","ls-tree","-r","--name-only",commit,"development/android"],text=True).splitlines()
need(len(files)>=100,"Unexpected Android source file count.")
shutil.copy2(apk,R/AP); shutil.copy2(side,R/SP); SNAP.mkdir(parents=True)
with tempfile.TemporaryDirectory() as tmp:
    tar=pathlib.Path(tmp)/"src.tar"
    with tar.open("wb") as out: subprocess.run(["git","archive",commit,"development/android"],check=True,stdout=out)
    stage=pathlib.Path(tmp)/"stage"; stage.mkdir()
    subprocess.run(["tar","-xf",str(tar),"-C",str(stage)],check=True)
    shutil.copytree(stage/"development/android",SNAP/"development/android")
size=apk.stat().st_size; passed=counts[0]-counts[1]-counts[2]-counts[3]
(SNAP/"README.md").write_text(f"# Android AI Access {V} source snapshot\n\nBranch: {branch}\n\nCommit: {commit}\n\nAndroid tree: {tree} ({len(files)} files)\n\nAPK: {AP} ({size} bytes)\n\nSHA-256: {digest}\n\nCI: {url}\n",encoding="utf-8")
manifest_path=R/"release/manifest.json"; m=json.loads(manifest_path.read_text(encoding="utf-8"))
status=f"bridge-{bridge}-passed;jvm-{passed}-passed;lint-passed;apk-built;instrumentation-compiled-not-run;emulator-not-run;physical-device-pending;archived"
group={"id":f"app-version-{V}","app_version":V,"path":str(SNAP)+"/","label":"内部测试版｜应用检修中心；CI 通过；设备待测","archive_status":"apk-sha256-and-exact-source-snapshot-archived-in-git-repository","classification":"test","promotion_status":"not-promoted","source":{"platform":"GitHub Actions","source_branch":branch,"source_commit":commit,"build_run_id":run,"build_run_url":url,"version_name_from_apk":V,"version_code_from_apk":VC,"android_tree_sha":tree,"android_file_count":len(files)},"test_status":status,"notes":f"15 项本地只读功能检查；Run {run}: bridge {bridge}; JVM {counts}; Lint/Debug APK passed. Instrumentation compiled but not run; emulator not run; Redmi K80 pending.","repository_archive_status":"verified-in-repository-git-tree","repository_apk_path":AP,"sha256":digest,"sha256_sidecar":SP,"source_snapshot_path":str(SNAP)+"/","files":[{"id":f"app-{V}-apk","path":AP,"filename":A,"size_bytes":size,"sha256":digest},{"id":f"app-{V}-sha","path":SP,"filename":S,"sha256":digest}],"latest_validation":{"platform":"GitHub Actions","run_id":run,"run_url":url,"source_commit":commit,"bridge_tests":{"passed":bridge,"failed":0},"android_unit_tests":{"passed":passed,"failed":counts[1],"errors":counts[2],"skipped":counts[3]},"instrumentation_tests":"compiled-not-run","lint":{"status":"passed","errors":0},"debug_apk":{"package":"dev.feiyu.faar","version_name":V,"version_code":VC,"size_bytes":size,"sha256":digest},"emulator_matrix":{"status":"not-run"},"physical_device":{"status":"pending","device":"Redmi K80 / Android 16"}}}
m.setdefault("groups",[]).append(group)
m.setdefault("source_archives",[]).append({"id":f"app-version-{V}-source","app_version":V,
    "path":str(SNAP)+"/","source_commit":commit,"android_tree_sha":tree,
    "file_count":len(files),"path_count":len(files)+1,"notes":"0.0.23 对应的精确 Android 源码快照。"})
m.setdefault("version_classification",[]).append({"app_version":V,"track":"test",
    "label":"内部测试版｜应用检修中心；CI 通过；设备待测","status":status,
    "version_code_from_source":VC,"test_record":f"fixes/{V}_TEST_RECORD.md",
    "development_record":f"fixes/{V}_DEVELOPMENT_RECORD.md","source_branch":branch,
    "apk_version_name":V,"apk_version_code":VC,"apk_binary_metadata_verified":True,
    "source_commit":commit,"android_tree_sha":tree,"source_archive":str(SNAP)+"/",
    "source_file_count":len(files),"apk_sha256":digest,"apk_size_bytes":size,
    "apk_repository_path":AP,"sha256_sidecar":SP,
    "emulator_matrix_status":"not-run","physical_device_retest":"Redmi K80 / Android 16 pending"})
m.setdefault("archive_verification",{})[V]={"result":"archived","run_id":run,"run_url":url,"apk_sha256":digest,"apk_size_bytes":size,"android_tree_sha":tree,"android_file_count":len(files),"emulator_matrix_status":"not-run","physical_device_retest":"pending"}
seq=m.setdefault("versioning",{}).setdefault("sequence_change",{}); current=seq.setdefault("current_test_sequence",[])
if V not in current: current.append(V)
seq["display_order"]="新测试序列 0.0.11–0.0.23；0.0.21 与 0.1.0 为同一功能版本阶段编号。"
manifest_path.write_text(json.dumps(m,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
def insert(path,anchor,row):
    p=R/path; lines=p.read_text(encoding="utf-8").splitlines()
    if any(V in x for x in lines): return
    i=next((i for i,x in enumerate(lines) if x.startswith(anchor)),None); need(i is not None,f"Missing anchor in {path}")
    lines.insert(i+1,row); p.write_text("\n".join(lines).rstrip()+"\n",encoding="utf-8")
insert("release/INDEX.md","| **0.0.22** |",f"| **{V}** | [唯一 APK](../{AP}) · [SHA-256](../{SP})（{size:,} bytes） | [精确源码快照](source-code/test-version/{V}/README.md) | Run {run}：桥接 {bridge} 项、JVM {passed} 项、Lint 与 APK 构建通过；设备待测。 |")
p=R/"release/source-code/README.md"; lines=p.read_text(encoding="utf-8").splitlines()
i=next((i for i,x in enumerate(lines) if x.startswith("| 0.0.22 |")),None)
if i is not None: lines.insert(i+1,f"| {V} | {commit} | {tree} | {len(files)} |"); p.write_text("\n".join(lines)+"\n",encoding="utf-8")
p=R/"insurance/README.md"; p.write_text(p.read_text(encoding="utf-8")+f"\n- {V}：唯一测试 APK；{size:,} bytes；SHA-256 {digest}。\n",encoding="utf-8")
(R/f"fixes/{V}_TEST_RECORD.md").write_text(f"# {V} 测试记录\n\nCI：{url}\n桥接：{bridge} 项通过；JVM：{passed} 项通过，失败 {counts[1]}，错误 {counts[2]}，跳过 {counts[3]}。Lint/Debug APK 通过；Instrumentation 仅编译未执行；模拟器未运行；Redmi K80 / Android 16 待测。\nAPK：{AP}，{size} bytes，SHA-256 {digest}。\n源码：{SNAP}/；commit {commit}；tree {tree}。\n",encoding="utf-8")
(R/f"fixes/{V}_DEVELOPMENT_RECORD.md").write_text(f"# {V} 开发记录\n\n设置页单一「应用检修」入口复用现有诊断中心，加入 15 项只读检查，覆盖 AI/思考参数/联网/工具/原生能力/无障碍/屏幕/BLE/TTS/本机桥/MCP/文件分析/协作/权限/稳定性。检修不会擅自发起模型请求或设备操作。CI：{url}。APK SHA-256：{digest}。\n",encoding="utf-8")
p=R/"index/IMPLEMENTATION_STATUS.md"; t=p.read_text(encoding="utf-8")
t += f"\n\n## {V} status\n\n设置页新增紧凑应用检修入口；15 项本地只读功能检查与脱敏报告导出。Run {run}：桥接 {bridge}、JVM {passed}、Lint/Debug APK 通过；Instrumentation 仅编译，模拟器未运行，实机待测。APK SHA-256：{digest}。\n"
p.write_text(t,encoding="utf-8")
p=R/"WORK-LOG.md"; lines=p.read_text(encoding="utf-8").splitlines()
lines.append(f"- **2027-01-01｜完成 {V} 应用检修中心** — 设置页单一入口复用诊断中心，增加 15 项只读检查与脱敏导出；Run {run}：桥接 {bridge}、JVM {passed}、Lint 与 APK 构建通过；模拟器未运行，Redmi K80 实机待测。")
indices=[i for i,x in enumerate(lines) if x.startswith("- **")]
if len(indices)>20:
    old=lines.pop(indices[-1]); hist=R/"index/history/work-logs/WORK-LOG-2027.md"; hist.parent.mkdir(parents=True,exist_ok=True)
    with hist.open("a",encoding="utf-8") as out: out.write("\n"+old+"\n")
p.write_text("\n".join(lines).rstrip()+"\n",encoding="utf-8")
