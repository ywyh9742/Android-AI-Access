#!/usr/bin/env bash
set -uo pipefail
mkdir -p experiments/android/diagnostics
D=experiments/android/diagnostics
TEST_EXIT=0
INSTALL_EXIT=99
adb devices -l > "$D/emulator-devices.txt" 2>&1
echo "device=$(adb shell getprop ro.product.model | tr -d '\r')" > "$D/device-profile.txt"
echo "android_release=$(adb shell getprop ro.build.version.release | tr -d '\r')" >> "$D/device-profile.txt"
echo "sdk=$(adb shell getprop ro.build.version.sdk | tr -d '\r')" >> "$D/device-profile.txt"
echo "screen_size=$(adb shell wm size | tr -d '\r')" >> "$D/device-profile.txt"
echo "screen_density=$(adb shell wm density | tr -d '\r')" >> "$D/device-profile.txt"

adb install -r experiments/android/app/build/outputs/apk/debug/app-debug.apk > "$D/install.txt" 2>&1
INSTALL_EXIT=$?
echo "install_exit=$INSTALL_EXIT" >> "$D/summary.txt"
if [ "$INSTALL_EXIT" -ne 0 ]; then exit "$INSTALL_EXIT"; fi

adb shell monkey -p dev.feiyu.faar 1 > "$D/launch.txt" 2>&1
sleep 4

# Drive the real launcher and first-run agreement; never write consent preferences directly.
python3 - <<'PY'
import subprocess, time, xml.etree.ElementTree as ET, re, pathlib
out=pathlib.Path("experiments/android/diagnostics")
def hierarchy(name="window"):
    subprocess.run(["adb","shell","uiautomator","dump",f"/sdcard/{name}.xml"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=20)
    raw=subprocess.run(["adb","shell","cat",f"/sdcard/{name}.xml"],capture_output=True,text=True,timeout=10).stdout
    try: return ET.fromstring(raw)
    except Exception: return None
def tap(labels, timeout=18):
    if isinstance(labels,str): labels=[labels]
    end=time.time()+timeout
    while time.time()<end:
        root=hierarchy()
        if root is not None:
            nodes=list(root.iter("node"))
            for exact in (True,False):
                for node in nodes:
                    values=[node.attrib.get("text","").strip(),node.attrib.get("content-desc","").strip()]
                    matched=any((v in labels if exact else any(k.lower() in v.lower() for k in labels)) for v in values if v)
                    if not matched: continue
                    m=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",node.attrib.get("bounds",""))
                    if m:
                        x1,y1,x2,y2=map(int,m.groups())
                        subprocess.run(["adb","shell","input","tap",str((x1+x2)//2),str((y1+y2)//2)],timeout=10)
                        time.sleep(1.5)
                        return True
        time.sleep(.8)
    return False

def tap_scrolling(labels, attempts=8):
    # Native capability rows are below the live device-status cards. Scroll the
    # actual page between hierarchy checks instead of assuming the row is visible.
    for _ in range(attempts):
        if tap(labels, 2):
            return True
        subprocess.run(
            ["adb", "shell", "input", "swipe", "720", "2550", "720", "950", "450"],
            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=10
        )
        time.sleep(.7)
    return False

steps=[]
# Dismiss Android's one-time immersive-mode education overlay if present.
tap(["Got it","知道了"],3)
for label in ["用户协议（含免责声明）","阅读完毕，返回","隐私说明","阅读完毕，返回","我已阅读并同意用户协议与隐私说明","同意并进入"]:
    ok=tap(label,22)
    steps.append((label,ok))
    if not ok: break
if all(ok for _,ok in steps):
    tap(["Got it","知道了"],3)
    master=tap(["FAAR 运行总开关"],12)
    if not master: master=tap(["运行"],4)
    steps.append(("runtime_master_switch",master))
    native=tap(["原生"],12) if master else False
    steps.append(("native_tab",native))
    capture=tap_scrolling(["屏幕采集与识别"],8) if native else False
    steps.append(("screen_capture_entry",capture))
    if capture:
        tap(["Got it","知道了"],3)
        # Some app builds request MediaProjection as soon as the screen-session
        # row opens; others show an in-app start button first. Detect the real
        # Android SystemUI consent dialog before looking for the app button.
        consent_labels=["Share screen","Start now","Start recording","立即开始","开始录制","开始投屏"]
        consent=tap(consent_labels,6)
        if consent:
            steps.append(("start_capture_button",True))
        else:
            start=tap(["授权并启动视频","开始屏幕采集","开始共享屏幕","启动屏幕采集"],18)
            steps.append(("start_capture_button",start))
            if start:
                consent=tap(consent_labels,18)
        steps.append(("system_mediaprojection_consent",consent))
(out/"ui-automation.txt").write_text("\n".join(f"{k}: {'PASS' if v else 'NOT FOUND'}" for k,v in steps)+"\n",encoding="utf-8")
root=hierarchy("post-consent")
if root is not None: ET.ElementTree(root).write(out/"post-consent-ui.xml",encoding="utf-8",xml_declaration=True)
PY

# Confirm the actual Android projection session belongs to this package before running OCR.
PROJECTION_OK=0
for i in $(seq 1 20); do
  adb shell dumpsys media_projection > "$D/media-projection.txt" 2>&1
  if grep -q "dev.feiyu.faar" "$D/media-projection.txt" && ! grep -qi "Media Projection:.*null" "$D/media-projection.txt"; then
    PROJECTION_OK=1
    break
  fi
  sleep 1
done
echo "mediaprojection_session=$PROJECTION_OK" >> "$D/summary.txt"
adb shell dumpsys activity services dev.feiyu.faar > "$D/app-services-before-ocr.txt" 2>&1
if [ "$PROJECTION_OK" -ne 1 ]; then
  adb shell screencap -p /sdcard/final-screen.png
  adb pull /sdcard/final-screen.png "$D/final-screen.png" >/dev/null 2>&1
  adb logcat -d -v threadtime > "$D/logcat.txt" 2>&1
  exit 24
fi

(cd experiments/android && ./gradlew --no-daemon --stacktrace :app:connectedDebugAndroidTest)
TEST_EXIT=$?
echo "instrumentation_exit=$TEST_EXIT" >> "$D/summary.txt"

adb shell screencap -p /sdcard/final-screen.png
adb pull /sdcard/final-screen.png "$D/final-screen.png" >/dev/null 2>&1
adb shell dumpsys media_projection > "$D/media-projection-after-tests.txt" 2>&1
adb shell dumpsys activity services dev.feiyu.faar > "$D/app-services.txt" 2>&1
adb shell dumpsys accessibility > "$D/accessibility.txt" 2>&1
adb logcat -d -v threadtime > "$D/logcat.txt" 2>&1
adb logcat -d -b crash -v threadtime > "$D/crash-buffer.txt" 2>&1
adb shell dumpsys activity activities > "$D/activities.txt" 2>&1
echo "workflow_commit=$GITHUB_SHA" >> "$D/summary.txt"
exit "$TEST_EXIT"
