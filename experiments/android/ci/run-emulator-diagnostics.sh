#!/usr/bin/env bash
set +e
mkdir -p experiments/android/diagnostics
TEST_EXIT=0

INSTALL_EXIT=99
adb devices -l > experiments/android/diagnostics/emulator-devices.txt 2>&1
echo "device=$(adb shell getprop ro.product.model | tr -d '\r')" > experiments/android/diagnostics/device-profile.txt
echo "android_release=$(adb shell getprop ro.build.version.release | tr -d '\r')" >> experiments/android/diagnostics/device-profile.txt
echo "sdk=$(adb shell getprop ro.build.version.sdk | tr -d '\r')" >> experiments/android/diagnostics/device-profile.txt
echo "screen_size=$(adb shell wm size | tr -d '\r')" >> experiments/android/diagnostics/device-profile.txt
echo "screen_density=$(adb shell wm density | tr -d '\r')" >> experiments/android/diagnostics/device-profile.txt

(cd experiments/android && ./gradlew --no-daemon --stacktrace :app:connectedDebugAndroidTest)
TEST_EXIT=$?

adb install -r experiments/android/app/build/outputs/apk/debug/app-debug.apk > experiments/android/diagnostics/install.txt 2>&1
INSTALL_EXIT=$?
echo "install_exit=$INSTALL_EXIT" >> experiments/android/diagnostics/summary.txt

if [ "$INSTALL_EXIT" -eq 0 ]; then
  adb shell monkey -p dev.feiyu.faar 1 > experiments/android/diagnostics/launch.txt 2>&1
  sleep 5

  # Read and tap visible Android UI nodes by their displayed text.
  # This walks the first-run agreement flow without bypassing consent.
  python3 - <<'PY'
import subprocess, time, xml.etree.ElementTree as ET, re, pathlib
out = pathlib.Path("experiments/android/diagnostics")
def dump():
    subprocess.run(["adb","shell","uiautomator","dump","/sdcard/window.xml"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=20)
    r = subprocess.run(["adb","shell","cat","/sdcard/window.xml"], capture_output=True, text=True, timeout=10)
    try: return ET.fromstring(r.stdout)
    except Exception: return None
def tap_text(needles, timeout=18):
    if isinstance(needles, str): needles=[needles]
    end=time.time()+timeout
    while time.time()<end:
        root=dump()
        if root is not None:
            for node in root.iter("node"):
                value=(node.attrib.get("text","")+" "+node.attrib.get("content-desc","")).strip().lower()
                if any(n.lower() in value for n in needles):
                    m=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds",""))
                    if m:
                        x1,y1,x2,y2=map(int,m.groups())
                        subprocess.run(["adb","shell","input","tap",str((x1+x2)//2),str((y1+y2)//2)], timeout=10)
                        time.sleep(2)
                        return True
        time.sleep(1)
    return False
steps=[]
for label in ["用户协议（含免责声明）","阅读完毕，返回","隐私说明","阅读完毕，返回","我已阅读并同意用户协议与隐私说明","同意并进入"]:
    ok=tap_text(label, 22)
    steps.append((label,ok))
    if not ok: break
# Save the first post-consent control-center hierarchy.
root=dump()
if root is not None: ET.ElementTree(root).write(out/"control-center.xml", encoding="utf-8", xml_declaration=True)
# Enable only the app's own runtime master switch; no AI or paired-agent privileges are granted.
if all(ok for _,ok in steps):
    master=tap_text(["FAAR 运行总开关","FAAR 运行总开关"], 12)
    steps.append(("runtime_master_switch",master))
(out/"ui-automation.txt").write_text("\n".join(f"{k}: {'PASS' if v else 'NOT FOUND'}" for k,v in steps)+"\n", encoding="utf-8")
PY
  # Open the real screen-session page and attempt the Android system MediaProjection consent.
  adb shell am start -n dev.feiyu.faar/.MainActivity --ez open_screen_capture true > experiments/android/diagnostics/screen-session-launch.txt 2>&1
  sleep 5
  python3 - <<'PY'
import subprocess, time, xml.etree.ElementTree as ET, re, pathlib
p=pathlib.Path("experiments/android/diagnostics")
def tap(labels, timeout=12):
    end=time.time()+timeout
    while time.time()<end:
        subprocess.run(["adb","shell","uiautomator","dump","/sdcard/projection.xml"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=20)
        x=subprocess.run(["adb","shell","cat","/sdcard/projection.xml"],capture_output=True,text=True,timeout=10).stdout
        try: root=ET.fromstring(x)
        except Exception: root=None
        if root is not None:
            for n in root.iter("node"):
                text=(n.attrib.get("text","")+" "+n.attrib.get("content-desc","")).lower()
                if any(k.lower() in text for k in labels):
                    m=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",n.attrib.get("bounds",""))
                    if m:
                        a,b,c,d=map(int,m.groups())
                        subprocess.run(["adb","shell","input","tap",str((a+c)//2),str((b+d)//2)],timeout=10)
                        time.sleep(3); return True
        time.sleep(1)
    return False
accepted=tap(["Start now","Start recording","立即开始","开始录制","开始投屏"],18)
(p/"mediaprojection-consent.txt").write_text("system_consent_tapped="+str(accepted)+"\n",encoding="utf-8")
time.sleep(18)
subprocess.run(["adb","shell","uiautomator","dump","/sdcard/final.xml"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=20)
x=subprocess.run(["adb","shell","cat","/sdcard/final.xml"],capture_output=True,text=True,timeout=10).stdout
(p/"final-ui.xml").write_text(x,encoding="utf-8")
PY
  adb shell screencap -p /sdcard/final-screen.png
  adb pull /sdcard/final-screen.png experiments/android/diagnostics/final-screen.png
  adb shell dumpsys media_projection > experiments/android/diagnostics/media-projection.txt 2>&1
  adb shell dumpsys activity services dev.feiyu.faar > experiments/android/diagnostics/app-services.txt 2>&1
  adb shell dumpsys accessibility > experiments/android/diagnostics/accessibility.txt 2>&1
fi

adb logcat -d -v threadtime > experiments/android/diagnostics/logcat.txt 2>&1
adb logcat -d -b crash -v threadtime > experiments/android/diagnostics/crash-buffer.txt 2>&1
adb shell dumpsys activity activities > experiments/android/diagnostics/activities.txt 2>&1
echo "instrumentation_exit=$TEST_EXIT" >> experiments/android/diagnostics/summary.txt
echo "install_exit=$INSTALL_EXIT" >> experiments/android/diagnostics/summary.txt
echo "workflow_commit=$GITHUB_SHA" >> experiments/android/diagnostics/summary.txt
if [ "$TEST_EXIT" -ne 0 ]; then exit "$TEST_EXIT"; fi
if [ "$INSTALL_EXIT" -ne 0 ]; then exit "$INSTALL_EXIT"; fi
