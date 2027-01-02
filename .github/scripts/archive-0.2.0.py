#!/usr/bin/env python3
import hashlib,json,os,pathlib,shutil,subprocess,tempfile
R=pathlib.Path.cwd(); E=os.environ
BASE="99f8b0430805072ccec95a7e36eb1c9e84a4d2a"
APK="Android-AI-Access-0.2.0-internal.apk"; SHA="Android-AI-Access-0.2.0-internal.sha256"
AR=pathlib.Path("insurance")/APK; SR=pathlib.Path("insurance")/SHA
SN=pathlib.Path("release/source-code/formal-validation/0.2.0")
ART=pathlib.Path(E["ARTIFACT_DIR"])
def need(ok,msg):
    if not ok: raise SystemExit(msg)
def cmd(args,env=None):
    return subprocess.check_output(args,text=True,env=env).strip()
need(E["SOURCE_BRANCH"]=="integration/repository-cleanup-2026-12-26","wrong branch")
need(cmd(["git","rev-parse","HEAD"])==E["SOURCE_COMMIT"],"commit mismatch")
need(not (R/AR).exists() and not (R/SR).exists() and not (R/SN).exists(),"0.2.0 archive already exists")
base=R/"insurance/Android-AI-Access-0.0.22-test.apk"
side=R/"insurance/Android-AI-Access-0.0.22-test.sha256"
d0=hashlib.sha256(base.read_bytes()).hexdigest()
need(d0=="d91a5a3e0855a63b4ef98b1955b75d475b462c93f11d300d1fcfbc07ad19c7b3" and side.read_text().split()[0]==d0,"0.0.22 archive mismatch")
BASE_SNAPSHOT=R/"release/source-code/test-version/0.0.22/development/android"
CURRENT=R/"development/android"
need(BASE_SNAPSHOT.is_dir(),"missing canonical 0.0.22 source snapshot")
def source_files(root):
    return {p.relative_to(root).as_posix():p for p in root.rglob("*") if p.is_file()}
base_files=source_files(BASE_SNAPSHOT)
current_files={k:v for k,v in source_files(CURRENT).items() if not any(part in {".gradle","build"} for part in pathlib.PurePosixPath(k).parts)}
need(set(base_files)==set(current_files),"Android source file set differs from canonical 0.0.22 snapshot")
for rel in sorted(base_files):
    if rel!="app/build.gradle.kts":
        need(base_files[rel].read_bytes()==current_files[rel].read_bytes(),"unexpected functional source change: "+rel)
old=base_files["app/build.gradle.kts"].read_text()
new=current_files["app/build.gradle.kts"].read_text()
old=old.replace("versionCode = 18","versionCode = X").replace('versionName = "0.0.22" // internal test version',"versionName = X")
new=new.replace("versionCode = 19","versionCode = X").replace('versionName = "0.2.0" // internal formal validation version',"versionName = X")
need(old==new,"source differs beyond version metadata")
A=ART/APK; S=ART/SHA; I=ART/"BUILD-INFO.txt"
need(A.is_file() and S.is_file() and I.is_file(),"missing build artifacts")
info=dict(x.split("=",1) for x in I.read_text().splitlines() if "=" in x)
digest=hashlib.sha256(A.read_bytes()).hexdigest(); size=A.stat().st_size
need(info.get("app_version")=="0.2.0" and info.get("version_code")=="19" and info.get("package_name")=="dev.feiyu.faar","APK identity mismatch")
need(digest==info.get("apk_sha256") and digest==S.read_text().split()[0] and size==int(info["apk_size_bytes"]) and size>60000000,"APK checksum mismatch")
counts=[0,0,0,0]
bridge=0
(SN/"development").mkdir(parents=True)
shutil.copytree(BASE_SNAPSHOT,SN/"development/android")
gp=SN/"development/android/app/build.gradle.kts"; g=gp.read_text()
g=g.replace("versionCode = 18","versionCode = 19").replace('versionName = "0.0.22" // internal test version','versionName = "0.2.0" // internal formal validation version')
need("versionCode = 19" in g and 'versionName = "0.2.0"' in g,"snapshot patch failed"); gp.write_text(g)
with tempfile.TemporaryDirectory() as td:
    idx=pathlib.Path(td)/"index"; env=dict(os.environ,GIT_INDEX_FILE=str(idx))
    subprocess.run(["git","read-tree","--empty"],check=True,env=env)
    for p in sorted((SN/"development/android").rglob("*")):
        if p.is_file():
            rel=p.relative_to(SN).as_posix(); mode="100755" if os.access(p,os.X_OK) else "100644"
            blob=cmd(["git","hash-object","-w",str(p)])
            subprocess.run(["git","update-index","--add","--cacheinfo",mode+","+blob+","+rel],check=True,env=env)
    tree=cmd(["git","write-tree"],env)
files=[p for p in (SN/"development/android").rglob("*") if p.is_file()]
need(len(files)==138,"unexpected source file count "+str(len(files)))
shutil.copy2(A,R/AR); shutil.copy2(S,R/SR)
need(hashlib.sha256((R/AR).read_bytes()).hexdigest()==(R/SR).read_text().split()[0],"repository sidecar mismatch")
run=int(E["RUN_ID"]); url=E["RUN_URL"]; passed=counts[0]-sum(counts[1:])
(SN/"README.md").write_text("# Android-AI-Access 0.2.0 正式验证源码快照\n\n对应测试版：0.0.22（同一功能版本，仅版本元数据不同）\n\n功能源码基线 commit："+BASE+"\n\n正式晋升 commit："+E["SOURCE_COMMIT"]+"\n\nAndroid tree SHA："+tree+"（138 个文件）\n\nAPK：insurance/"+APK+"（"+str(size)+" bytes）\n\nSHA-256："+digest+"\n\nGitHub Actions Run "+str(run)+"："+url+"\n\n仅 versionName/versionCode 与 0.0.22 不同；快照不可直接修改。\n")
mfile=R/"release/manifest.json"; m=json.loads(mfile.read_text())
m["groups"]=[x for x in m.get("groups",[]) if x.get("app_version")!="0.2.0"]
m["source_archives"]=[x for x in m.get("source_archives",[]) if x.get("app_version")!="0.2.0"]
m["version_classification"]=[x for x in m.get("version_classification",[]) if x.get("app_version")!="0.2.0"]
m.setdefault("archive_verification",{}).pop("0.2.0",None)
status="apk-built-version-metadata-verified;bridge-tests-not-run;jvm-tests-not-run;lint-not-run;instrumentation-not-run;emulator-not-run;physical-device-pending;archive-complete"
group={"id":"app-version-0.2.0","app_version":"0.2.0","path":str(SN)+"/","label":"内部正式验证版，与 0.0.22 同一功能版本；独立归档","archive_status":"apk-sha256-and-exact-source-snapshot-archived-in-git-repository","classification":"official","promotion_status":"promoted-from-0.0.22","source":{"platform":"GitHub Actions","source_branch":E["SOURCE_BRANCH"],"source_commit":BASE,"promotion_commit":E["SOURCE_COMMIT"],"build_run_id":run,"build_run_url":url,"version_name_from_apk":"0.2.0","version_code_from_apk":19,"android_tree_sha":tree,"android_file_count":138,"paired_test_version":"0.0.22"},"test_status":status,"notes":"与 0.0.22 同一功能版本，仅版本元数据不同；本次仅构建并核验 APK 版本身份，未执行完整测试，设备待测。","repository_archive_status":"verified-in-repository-git-tree","repository_apk_path":str(AR),"sha256":digest,"sha256_sidecar":str(SR),"source_snapshot_path":str(SN)+"/","files":[{"id":"app-0.2.0-apk","path":str(AR),"filename":APK,"size_bytes":size,"sha256":digest},{"id":"app-0.2.0-sha","path":str(SR),"filename":SHA,"sha256":digest}],"latest_validation":{"platform":"GitHub Actions","run_id":run,"run_url":url,"bridge_tests":{"status":"not-run"},"android_unit_tests":{"status":"not-run"},"instrumentation_tests":"not-run","lint":{"status":"not-run"},"debug_apk":{"package":"dev.feiyu.faar","version_name":"0.2.0","version_code":19,"size_bytes":size,"sha256":digest},"emulator_matrix":{"status":"not-run"},"physical_device":{"status":"pending","device":"Redmi K80 / Android 16"}}}
m["groups"].append(group)
m.setdefault("source_archives",[]).append({"id":"app-version-0.2.0-source","app_version":"0.2.0","path":str(SN)+"/","source_commit":BASE,"promotion_commit":E["SOURCE_COMMIT"],"android_tree_sha":tree,"file_count":138,"path_count":139,"paired_test_version":"0.0.22"})
m.setdefault("version_classification",[]).append({"app_version":"0.2.0","track":"official","label":group["label"],"status":status,"version_code_from_source":19,"test_record":"fixes/0.2.0_TEST_RECORD.md","development_record":"fixes/0.2.0_DEVELOPMENT_RECORD.md","source_branch":E["SOURCE_BRANCH"],"apk_version_name":"0.2.0","apk_version_code":19,"apk_binary_metadata_verified":True,"source_commit":BASE,"promotion_commit":E["SOURCE_COMMIT"],"android_tree_sha":tree,"source_archive":str(SN)+"/","source_file_count":138,"apk_sha256":digest,"apk_size_bytes":size,"apk_repository_path":str(AR),"sha256_sidecar":str(SR),"paired_test_version":"0.0.22","emulator_matrix_status":"not-run","physical_device_retest":"Redmi K80 / Android 16 pending"})
m.setdefault("archive_verification",{})["0.2.0"]={"result":"canonical-apk-sha256-and-exact-source-snapshot-archived","run_id":run,"run_url":url,"apk_sha256":digest,"apk_size_bytes":size,"android_tree_sha":tree,"android_file_count":138,"paired_test_version":"0.0.22","emulator_matrix_status":"not-run","physical_device_retest":"pending"}
mfile.write_text(json.dumps(m,ensure_ascii=False,indent=2)+"\n")
def row(path,prefix,value):
    p=R/path; ls=p.read_text().splitlines(); ix=[i for i,x in enumerate(ls) if x.startswith(prefix)]
    need(len(ix)==1,"row mismatch "+path); ls[ix[0]]=value; p.write_text("\n".join(ls).rstrip()+"\n")
row("release/INDEX.md","| **0.2.0** |","| **0.2.0** | [内部正式验证 APK](../insurance/Android-AI-Access-0.2.0-internal.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.0-internal.sha256)（"+format(size,",")+" bytes；SHA-256 "+digest[:16]+"…） | [正式验证源码快照](source-code/formal-validation/0.2.0/README.md) | 与 0.0.22 同一功能版本，仅版本标识由 0.0.22/18 转为 0.2.0/19；仅构建并校验 APK，其他测试未执行，设备待测。详见 [0.2.0 验证记录](../fixes/0.2.0_TEST_RECORD.md)。 |")
row("release/source-code/README.md","| 0.2.0 |","| 0.2.0 | "+BASE+"（仅版本元数据晋升） | "+tree+" | 138 |")
p=R/"insurance/README.md"; s=p.read_text().replace("- 0.2.0：内部正式验证版，对应测试版 0.0.22；两版功能相同，仅版本标识不同，APK/SHA/源码快照分别保存。","- 0.2.0：内部正式验证版，对应测试版 0.0.22；APK "+format(size,",")+" bytes；SHA-256 "+digest+"；APK/SHA-256/源码快照独立归档。"); p.write_text(s)
p=R/"fixes/0.2.0_TEST_RECORD.md"; p.write_text(p.read_text()+"\n## CI 构建与仓库归档\n\n- Run "+str(run)+"："+url+"。\n- 仅执行 Debug APK 构建与 package/versionName/versionCode、SHA-256 校验；桥接/JVM/Lint/Instrumentation 均未执行。\n- APK "+format(size,",")+" bytes；SHA-256 "+digest+"。\n- 功能源码基线 "+BASE+"；晋升 commit "+E["SOURCE_COMMIT"]+"；Android tree SHA "+tree+"；138 个文件。\n- 仅 Gradle versionName/versionCode 不同；0.0.22 原归档未修改。\n- APK、SHA-256 sidecar、完整源码快照、manifest 与索引均已写入仓库 Git tree。\n- Instrumentation runner 未执行；模拟器未运行；Redmi K80 / Android 16 实机待测。\n")
p=R/"fixes/0.2.0_DEVELOPMENT_RECORD.md"; p.write_text(p.read_text()+"\n## CI 构建与精确归档\n\n- Run "+str(run)+"："+url+"。\n- 仅执行 Debug APK 构建和 APK 身份/哈希校验；桥接/JVM/Lint/Instrumentation 均未执行。\n- 功能源码基线 "+BASE+"；晋升 commit "+E["SOURCE_COMMIT"]+"；Android tree SHA "+tree+"；138 个文件。\n- APK 0.2.0 / versionCode 19；"+format(size,",")+" bytes；SHA-256 "+digest+"。\n- 源码差异校验仅 Gradle versionName/versionCode；原测试版归档未覆盖。\n- 仅执行 Debug APK 构建与身份校验；桥接/JVM/Lint/Instrumentation、模拟器与实机均未执行。\n")
p=R/"index/IMPLEMENTATION_STATUS.md"; p.write_text("## 0.2.0 internal formal validation (paired with 0.0.22)\n\n- 0.2.0/versionCode 19 与 0.0.22/versionCode 18 是同一功能版本，仅版本元数据不同。\n- Run "+str(run)+": Debug APK build and identity verification completed; tests not run; APK SHA-256 "+digest+".\n- APK、SHA-256 与精确源码快照独立归档；0.0.22 原归档未修改。\n- Instrumentation runner/emulator not run; Redmi K80 / Android 16 pending.\n\n"+p.read_text())
p=R/"index/FILE-CATALOG.md"; p.write_text(p.read_text()+"\n- .github/workflows/android-0.2.0-validation.yml — 0.2.0 独立正式验证构建与归档。\n- .github/scripts/archive-0.2.0.py — 校验版本对应关系并归档 APK、SHA-256、精确源码快照及索引。\n- insurance/Android-AI-Access-0.2.0-internal.apk 与对应 SHA-256 — 正式验证 APK。\n- release/source-code/formal-validation/0.2.0/ — 0.2.0 精确源码快照。\n")
p=R/"fixes/README.md"; s=p.read_text(); s=s.replace("| 0.0.22 联网搜索与统一 AI 接入管理总面板 | [测试记录](0.0.22_TEST_RECORD.md) · [开发记录](0.0.22_DEVELOPMENT_RECORD.md) |","| 0.0.22 联网搜索与统一 AI 接入管理总面板 | [测试记录](0.0.22_TEST_RECORD.md) · [开发记录](0.0.22_DEVELOPMENT_RECORD.md) |\n| 0.2.0 内部正式验证（基于 0.0.22） | [验证记录](0.2.0_TEST_RECORD.md) · [开发记录](0.2.0_DEVELOPMENT_RECORD.md) |"); s=s.replace("- [0.1.0 验证记录](0.1.0_TEST_RECORD.md)","- [0.1.0 验证记录](0.1.0_TEST_RECORD.md)\n- [0.2.0 验证记录](0.2.0_TEST_RECORD.md)：与 0.0.22 同一功能版本，按 0.0.21/0.1.0 相同方式晋升。"); p.write_text(s)
wl=R/"WORK-LOG.md"
lines=wl.read_text().splitlines()
entry="- **2027-01-01｜完成 Android-AI-Access 0.2.0 版本元数据晋升与归档** — Run "+str(run)+"；仅构建 Debug APK 并核验 0.2.0/versionCode 19 与 SHA-256；桥接/JVM/Lint/Instrumentation/模拟器/实机均未执行；0.0.22 原归档保留。"
if entry not in lines: lines.insert(1,entry)
positions=[i for i,x in enumerate(lines) if x.startswith("- **")]
if len(positions)>20:
    old=lines.pop(positions[-1])
    hist=R/"index/history/work-logs/WORK-LOG-2026.md"
    hist.write_text(hist.read_text().rstrip()+"\n"+old+"\n")
wl.write_text("\n".join(lines).rstrip()+"\n")
subprocess.run(["git","add","--",str(AR),str(SR),str(SN),"release/manifest.json","release/INDEX.md","release/source-code/README.md","insurance/README.md","fixes/README.md","fixes/0.2.0_TEST_RECORD.md","fixes/0.2.0_DEVELOPMENT_RECORD.md","index/IMPLEMENTATION_STATUS.md","WORK-LOG.md","index/history/work-logs/WORK-LOG-2026.md","index/FILE-CATALOG.md"],check=True)
subprocess.run(["git","commit","-m","Archive Android AI Access 0.2.0 formal validation"],check=True)
subprocess.run(["git","push","origin",E["SOURCE_BRANCH"]],check=True)
