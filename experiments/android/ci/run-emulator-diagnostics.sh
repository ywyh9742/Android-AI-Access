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

# Do not launch instrumentation after granting MediaProjection: Android force-stops
# the target package before instrumentation, which destroys the authorized session.
# Trigger the OCR from the already-running app process through its real UI instead.
PREVIEW_OK=0
for i in $(seq 1 30); do
  adb shell uiautomator dump /sdcard/ocr-preview.xml >/dev/null 2>&1
  adb shell cat /sdcard/ocr-preview.xml > "$D/ocr-preview-ui.xml" 2>/dev/null
  if grep -q "实时画面预览" "$D/ocr-preview-ui.xml"; then PREVIEW_OK=1; break; fi
  if grep -q "画面帧初始化失败" "$D/ocr-preview-ui.xml"; then break; fi
  sleep 1
done
echo "jpeg_preview=$PREVIEW_OK" >> "$D/summary.txt"
if [ "$PREVIEW_OK" -eq 1 ]; then
  adb logcat -c
  python3 - <<'PY'
import subprocess,time,xml.etree.ElementTree as ET,re,pathlib
out=pathlib.Path("experiments/android/diagnostics")
def hierarchy():
    subprocess.run(["adb","shell","uiautomator","dump","/sdcard/ocr-action.xml"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=20)
    raw=subprocess.run(["adb","shell","cat","/sdcard/ocr-action.xml"],capture_output=True,text=True,timeout=10).stdout
    try: return ET.fromstring(raw)
    except Exception: return None
def texts(root):
    if root is None: return []
    return [v.strip() for n in root.iter("node") for v in (n.attrib.get("text",""),n.attrib.get("content-desc","")) if v.strip()]
def tap_button(label,timeout):
    end=time.time()+timeout
    while time.time()<end:
        root=hierarchy()
        if root is not None:
            n=next((n for n in root.iter("node") if n.attrib.get("class","").endswith("Button") and n.attrib.get("clickable")=="true" and n.attrib.get("enabled")=="true" and n.attrib.get("text","").strip()==label),None)
            if n is not None:
                m=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",n.attrib.get("bounds",""))
                if m:
                    x1,y1,x2,y2=map(int,m.groups())
                    p=subprocess.run(["adb","shell","input","tap",str((x1+x2)//2),str((y1+y2)//2)],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=10)
                    if p.returncode==0: return True
        time.sleep(.5)
    return False
button=tap_button("本机识别屏幕文字",15)
dialog=False
if button:
    end=time.time()+10
    while time.time()<end:
        t=texts(hierarchy())
        if "识别当前屏幕文字" in t and "仅本次允许" in t: dialog=True; break
        time.sleep(.5)
confirmed=tap_button("仅本次允许",10) if dialog else False
dismissed=rendered=failed=False
if confirmed:
    end=time.time()+75
    while time.time()<end:
        t=texts(hierarchy())
        present="识别当前屏幕文字" in t and "仅本次允许" in t
        rendered=any("屏幕文字识别成功（本机处理）" in v for v in t)
        failed=any("屏幕识别失败：" in v for v in t)
        if not present and (rendered or failed): dismissed=True; break
        time.sleep(1)
(out/"ocr-ui-automation.txt").write_text("\n".join([
 f"ocr_button: {'PASS' if button else 'FAIL'}",
 f"confirmation_dialog_seen: {'PASS' if dialog else 'FAIL'}",
 f"one_time_confirmation: {'PASS' if confirmed else 'FAIL'}",
 f"confirmation_dialog_dismissed: {'PASS' if dismissed else 'FAIL'}",
 f"ocr_result_rendered: {'PASS' if rendered else 'FAIL'}",
 f"ocr_result_failed: {'YES' if failed else 'NO'}"])+"\n",encoding="utf-8")
PY
  adb logcat -d -s FAAR_SCREEN_OCR:I '*:S' > "$D/ocr-result.txt" 2>&1
  OCR_AVAILABLE=0
  OCR_BLOCKS=0
  if grep -q "available=true" "$D/ocr-result.txt"; then
    OCR_AVAILABLE=1
    OCR_BLOCKS=$(sed -n 's/.*blockCount=\([0-9][0-9]*\).*/\1/p' "$D/ocr-result.txt" | tail -n 1)
  fi
  OCR_UI_OK=0
  if grep -q '^confirmation_dialog_dismissed: PASS$' "$D/ocr-ui-automation.txt" && grep -q '^ocr_result_rendered: PASS$' "$D/ocr-ui-automation.txt"; then OCR_UI_OK=1; fi
  if [ "$OCR_AVAILABLE" -eq 1 ] && [ "${OCR_BLOCKS:-0}" -gt 0 ] && [ "$OCR_UI_OK" -eq 1 ]; then OCR_OK=1; else OCR_OK=0; fi
else
  OCR_OK=0
  echo "JPEG preview unavailable; OCR not attempted." > "$D/ocr-result.txt"
  echo "ocr_button: FAIL" > "$D/ocr-ui-automation.txt"
fi
echo "ocr_success=$OCR_OK" >> "$D/summary.txt"

# Verify the control-center layout, switch visibility and page ownership after OCR.
UI_LAYOUT_OK=0
python3 - <<'PY'
import subprocess,time,xml.etree.ElementTree as ET,re,pathlib
out=pathlib.Path("experiments/android/diagnostics")
def hierarchy(name="control-center-ui"):
    subprocess.run(["adb","shell","uiautomator","dump",f"/sdcard/{name}.xml"],
        stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=20)
    raw=subprocess.run(["adb","shell","cat",f"/sdcard/{name}.xml"],
        capture_output=True,text=True,timeout=10).stdout
    try: return ET.fromstring(raw)
    except Exception: return None
def values(root):
    if root is None: return []
    return [v.strip() for n in root.iter("node")
        for v in (n.attrib.get("text",""),n.attrib.get("content-desc","")) if v.strip()]
def tap(labels,timeout=10):
    if isinstance(labels,str): labels=[labels]
    end=time.time()+timeout
    while time.time()<end:
        root=hierarchy()
        if root is not None:
            nodes=list(root.iter("node"))
            for exact in (True,False):
                for node in nodes:
                    text=node.attrib.get("text","").strip()
                    desc=node.attrib.get("content-desc","").strip()
                    matched=any((v in labels if exact else any(k.lower() in v.lower() for k in labels))
                        for v in (text,desc) if v)
                    if not matched: continue
                    m=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",node.attrib.get("bounds",""))
                    if m:
                        x1,y1,x2,y2=map(int,m.groups())
                        if x2>x1 and y2>y1:
                            subprocess.run(["adb","shell","input","tap",str((x1+x2)//2),str((y1+y2)//2)],
                                stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=10)
                            time.sleep(1.2)
                            return True
        time.sleep(.5)
    return False
def switch_nodes(root):
    if root is None: return []
    return [n for n in root.iter("node") if "Switch" in n.attrib.get("class","")]
def switch_visible(node):
    m=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",node.attrib.get("bounds",""))
    if not m or node.attrib.get("visible-to-user","true")!="true": return False
    x1,y1,x2,y2=map(int,m.groups())
    size=subprocess.run(["adb","shell","wm","size"],capture_output=True,text=True).stdout
    dims=re.search(r"(\d+)x(\d+)",size)
    return x2>x1 and y2>y1 and (not dims or (x1>=0 and y1>=0 and x2<=int(dims.group(1)) and y2<=int(dims.group(2))))
steps=[]
# Return from the dedicated screen-session workspace to the control center.
subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
time.sleep(2)
root=hierarchy()
if "原生数据状态" not in values(root): tap("原生",8)
root=hierarchy()
v=values(root)
steps.append(("native_two_categories",
    sum(x=="原生数据状态" for x in v)==1 and sum(x=="可配置项状态" for x in v)==1))
# The Hall contains runtime status only; chat and multi-model collaboration belong to Chat.
tap("大厅",8); root=hierarchy(); v=values(root)
steps.append(("hall_has_no_chat_panel",not any(x in v for x in ("AI 聊天","多 AI 协作实验"))))
tap("聊天",8); root=hierarchy(); v=values(root)
steps.append(("chat_page_owns_collaboration","多 AI 协作实验" in v))
# Android system permissions must not duplicate the one-time screen-session entry.
tap("设置",8); root=hierarchy(); v=values(root)
steps.append(("no_more_permissions_entry",not any("更多权限" in x for x in v)))
tap("Android 系统权限",8); root=hierarchy(); v=values(root)
steps.append(("no_duplicate_screen_session_entry",not any("屏幕采集单次授权" in x for x in v)))
# Four independently authorized AI switches must all be visible and enabled.
subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
time.sleep(1)
tap("AI 操作权限",8); root=hierarchy()
sw=switch_nodes(root)
steps.append(("ai_permission_switches_visible",
    len(sw)==4 and all(switch_visible(n) and n.attrib.get("enabled","true")=="true" for n in sw)))
# The full-screen preference is a separate, visible settings switch.
subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
time.sleep(1)
root=hierarchy(); sw=switch_nodes(root)
steps.append(("fullscreen_switch_visible",
    len(sw)==1 and switch_visible(sw[0]) and sw[0].attrib.get("enabled","true")=="true"))
# Confirm the Hall master switch survives a redraw, then turn it off and verify
# that the native page exposes no data, permission or configuration rows.
tap("大厅",8); root=hierarchy()
master=next((n for n in switch_nodes(root)
    if n.attrib.get("content-desc","").strip()=="FAAR 运行总开关" or n.attrib.get("text","").strip()=="运行"),None)
master_ok=master is not None and switch_visible(master) and master.attrib.get("enabled","true")=="true"
steps.append(("hall_master_switch_visible",master_ok))
if master_ok and master.attrib.get("checked")=="true":
    tap("FAAR 运行总开关",5)
    time.sleep(1.5)
    root=hierarchy()
    master=next((n for n in switch_nodes(root)
        if n.attrib.get("content-desc","").strip()=="FAAR 运行总开关" or n.attrib.get("text","").strip()=="运行"),None)
    steps.append(("master_switch_stays_visible_after_redraw",
        master is not None and switch_visible(master) and master.attrib.get("checked")=="false"))
else:
    steps.append(("master_switch_stays_visible_after_redraw",False))
tap("原生",8); root=hierarchy(); v=values(root)
hidden=("原生数据状态","可配置项状态","无障碍服务","屏幕采集与识别","蓝牙能力","设备状态")
steps.append(("native_page_empty_when_master_off",not any(any(term in x for term in hidden) for x in v)))
(out/"control-center-ui.txt").write_text("\n".join(
    f"{name}: {'PASS' if ok else 'FAIL'}" for name,ok in steps)+"\n",encoding="utf-8")
PY
if grep -qv ': PASS
adb shell dumpsys media_projection > "$D/media-projection-after-ocr.txt" 2>&1
adb shell dumpsys activity services dev.feiyu.faar > "$D/app-services.txt" 2>&1
adb shell dumpsys accessibility > "$D/accessibility.txt" 2>&1
adb logcat -d -v threadtime > "$D/logcat.txt" 2>&1
adb logcat -d -b crash -v threadtime > "$D/crash-buffer.txt" 2>&1
adb shell dumpsys activity activities > "$D/activities.txt" 2>&1
echo "workflow_commit=$GITHUB_SHA" >> "$D/summary.txt"
if [ "$OCR_OK" -ne 1 ]; then exit 25; fi
if [ "$UI_LAYOUT_OK" -ne 1 ]; then exit 26; fi
exit 0
 "$D/control-center-ui.txt"; then UI_LAYOUT_OK=0; else UI_LAYOUT_OK=1; fi
echo "ui_layout_success=$UI_LAYOUT_OK" >> "$D/summary.txt"

# Avoid storing a post-OCR screenshot that may contain private recognized text.
adb shell dumpsys media_projection > "$D/media-projection-after-ocr.txt" 2>&1
adb shell dumpsys activity services dev.feiyu.faar > "$D/app-services.txt" 2>&1
adb shell dumpsys accessibility > "$D/accessibility.txt" 2>&1
adb logcat -d -v threadtime > "$D/logcat.txt" 2>&1
adb logcat -d -b crash -v threadtime > "$D/crash-buffer.txt" 2>&1
adb shell dumpsys activity activities > "$D/activities.txt" 2>&1
echo "workflow_commit=$GITHUB_SHA" >> "$D/summary.txt"
if [ "$OCR_OK" -eq 1 ]; then exit 0; else exit 25; fi
