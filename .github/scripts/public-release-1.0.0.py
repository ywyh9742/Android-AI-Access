#!/usr/bin/env python3
import hashlib, os, pathlib, shutil, sys
R=pathlib.Path.cwd()
E=os.environ
SRC=R/"release/source-code/test-version/0.0.22/development/android"
WORK=pathlib.Path(E["RUNNER_TEMP"])/"aa100-source/development/android"
ARCH=pathlib.Path(E["RUNNER_TEMP"])/"aa100-archive/development/android"
SN=R/"release/source-code/public-release/1.0.0"
NAME="Android-AI-Access-1.0.0-public.apk"
APK=R/"insurance"/NAME
SHA=R/"insurance"/"Android-AI-Access-1.0.0-public.sha256"
def prepare():
    if not SRC.is_dir(): raise SystemExit("0.0.22 source snapshot missing")
    if SN.exists() or APK.exists() or SHA.exists(): raise SystemExit("1.0.0 archive already exists")
    if WORK.parent.parent.exists(): shutil.rmtree(WORK.parent.parent)
    WORK.parent.mkdir(parents=True)
    shutil.copytree(SRC,WORK)
    gp=WORK/"app/build.gradle.kts"
    s=gp.read_text()
    if 'versionCode = 18' not in s or 'versionName = "0.0.22"' not in s: raise SystemExit("0.0.22 source identity mismatch")
    s=s.replace("versionCode = 18","versionCode = 20",1)
    s=s.replace('versionName = "0.0.22" // internal test version','versionName = "1.0.0" // first public release',1)
    prefix='''val releaseKeystorePath = providers.environmentVariable("RELEASE_KEYSTORE_PATH").orNull
val releaseStorePassword = providers.environmentVariable("RELEASE_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").orNull

'''
    s=prefix+s
    s=s.replace("android {\n",'''android {
    signingConfigs {
        create("release") {
            storeFile = releaseKeystorePath?.let { rootProject.file(it) }
            storePassword = releaseStorePassword.orEmpty()
            keyAlias = releaseKeyAlias.orEmpty()
            keyPassword = releaseKeyPassword.orEmpty()
        }
    }
    buildTypes {
        getByName("release") { signingConfig = signingConfigs.getByName("release") }
    }
''',1)
    gp.write_text(s)
    ARCH.parent.mkdir(parents=True,exist_ok=True)
    shutil.copytree(WORK,ARCH)
def archive():
    if E.get("SOURCE_BRANCH")!="integration/repository-cleanup-2026-12-26": raise SystemExit("unexpected branch")
    srcapk=pathlib.Path(E["APK_PATH"])
    sig=pathlib.Path(E["SIGNATURE_REPORT"])
    if not srcapk.is_file() or srcapk.stat().st_size<60000000: raise SystemExit("release APK missing")
    sigtext=sig.read_text(errors="replace")
    if "Verified" not in sigtext: raise SystemExit("signature verification missing")
    digest=hashlib.sha256(srcapk.read_bytes()).hexdigest()
    size=srcapk.stat().st_size
    APK.parent.mkdir(exist_ok=True)
    shutil.copy2(srcapk,APK)
    SHA.write_text(digest+"  "+NAME+"\n")
    if hashlib.sha256(APK.read_bytes()).hexdigest()!=digest: raise SystemExit("SHA-256 mismatch")
    (SN/"development").mkdir(parents=True)
    shutil.copytree(ARCH,SN/"development/android")
    files=[p for p in (SN/"development/android").rglob("*") if p.is_file()]
    (SN/"SIGNATURE-VERIFICATION.txt").write_text(sigtext)
    (SN/"BUILD-INFO.txt").write_text(
        "Android-AI-Access 1.0.0 public release\n"
        "Functional source baseline: 0.0.22\n"
        "Source commit: 99f8b0430805072ccec95a7e36eb1c9e84a4d2a\n"
        "Android tree SHA: 5bd66031c2721bcd7816a9b11c18447a99c7e855\n"
        "Package: dev.feiyu.faar\nversionName: 1.0.0\nversionCode: 20\n"
        "Signing alias: aa-release\nAPK size: "+str(size)+"\nSHA-256: "+digest+"\n"
        "Source files: "+str(len(files))+"\nCI: "+E["RUN_URL"]+"\n")
    (SN/"README.md").write_text(
        "# Android-AI-Access 1.0.0 public source snapshot\n\n"
        "Based on the exact 0.0.22 functional source snapshot.\n"
        "Only versionName/versionCode were promoted to 1.0.0/20 and official signing configuration was added.\n"
        "APK: insurance/"+NAME+"\nSize: "+str(size)+" bytes\nSHA-256: "+digest+"\n"
        "Source files: "+str(len(files))+"\nCI: "+E["RUN_URL"]+"\n"
        "Signing alias: aa-release. See SIGNATURE-VERIFICATION.txt.\n")
    print("ARCHIVED 1.0.0 "+str(size)+" "+digest+" files="+str(len(files)))
if len(sys.argv)!=2: raise SystemExit("prepare|archive")
if sys.argv[1]=="prepare": prepare()
elif sys.argv[1]=="archive": archive()
else: raise SystemExit("prepare|archive")
