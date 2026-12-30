#!/usr/bin/env bash
set -uo pipefail
D="${ANDROID_DIAGNOSTICS_DIR:-experiments/android/diagnostics}"
mkdir -p "$D"
TEST_EXIT=0
INSTALL_EXIT=99
adb devices -l > "$D/emulator-devices.txt" 2>&1
echo "device=$(adb shell getprop ro.product.model | tr -d '\r')" > "$D/device-profile.txt"
echo "android_release=$(adb shell getprop ro.build.version.release | tr -d '\r')" >> "$D/device-profile.txt"
echo "sdk=$(adb shell getprop ro.build.version.sdk | tr -d '\r')" >> "$D/device-profile.txt"
echo "screen_size=$(adb shell wm size | tr -d '\r')" >> "$D/device-profile.txt"
echo "screen_density=$(adb shell wm density | tr -d '\r')" >> "$D/device-profile.txt"

APK_PATH="${APK_PATH:-development/android/app/build/outputs/apk/debug/app-debug.apk}"
if [ ! -f "$APK_PATH" ]; then echo "APK not found: $APK_PATH" >&2; exit 98; fi
adb install -r "$APK_PATH" > "$D/install.txt" 2>&1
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

def tap_scrolling(labels, attempts=12):
    # Swipe inside the actual ScrollView viewport, not at a percentage of the
    # whole display (which can land on the fixed bottom navigation on short screens).
    for _ in range(attempts):
        if tap(labels, 1):
            return True
        root=hierarchy()
        scroll=next((n for n in root.iter("node")
            if n.attrib.get("scrollable")=="true"),None) if root is not None else None
        bounds=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",
            scroll.attrib.get("bounds","")) if scroll is not None else None
        if bounds:
            left,top,right,bottom=map(int,bounds.groups())
            x=(left+right)//2
            y1=top+int((bottom-top)*.82)
            y2=top+int((bottom-top)*.22)
        else:
            size_text=subprocess.run(["adb","shell","wm","size"],capture_output=True,text=True,timeout=5).stdout
            match=re.search(r"(\d+)x(\d+)",size_text)
            width,height=(map(int,match.groups()) if match else (1080,1920))
            x=width//2
            y1=int(height*.70)
            y2=int(height*.30)
        subprocess.run(
            ["adb", "shell", "input", "swipe", str(x), str(y1), str(x), str(y2), "450"],
            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=10
        )
        time.sleep(.7)
    return tap(labels, 3)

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
        # The Control Center keeps the session page open and waits for an explicit
        # user action before Android's one-time screen-sharing consent appears.
        consent_labels=["Share screen","Start now","Start recording","立即开始","开始录制","开始投屏"]
        consent=tap(consent_labels,3)
        if consent:
            steps.append(("start_capture_button",True))
        else:
            start=tap(["授权并启动屏幕采集","授权并启动视频","开始屏幕采集","开始共享屏幕","启动屏幕采集"],18)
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
# Capture the active projection and foreground-service state before the UI test
# turns the master switch off.
adb shell dumpsys media_projection > "$D/media-projection-after-ocr.txt" 2>&1
adb shell dumpsys activity services dev.feiyu.faar > "$D/app-services-after-ocr.txt" 2>&1

# Verify control-center page ownership, native-panel gating and switch reachability.
UI_LAYOUT_OK=0
python3 - <<'PY'
import subprocess,time,xml.etree.ElementTree as ET,re,pathlib
out=pathlib.Path("experiments/android/diagnostics")
metrics=[]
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
            nodes.sort(key=lambda n: 0 if "Switch" in n.attrib.get("class","") else 1)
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
display_size=subprocess.run(["adb","shell","wm","size"],capture_output=True,text=True,timeout=5).stdout
display_density=subprocess.run(["adb","shell","wm","density"],capture_output=True,text=True,timeout=5).stdout
size_match=re.search(r"(\d+)x(\d+)",display_size)
density_match=re.search(r"(\d+)",display_density)
display_w,display_h=(map(int,size_match.groups()) if size_match else (1440,3120))
density_scale=(int(density_match.group(1))/160.0 if density_match else 1.0)
min_switch_w=int(80*density_scale)
min_switch_h=int(48*density_scale)
def switch_visible(node):
    m=re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",node.attrib.get("bounds",""))
    if not m or node.attrib.get("visible-to-user","true")!="true": return False
    x1,y1,x2,y2=map(int,m.groups())
    return (x1>=0 and y1>=0 and x2<=display_w and y2<=display_h and
        x2-x1>=min_switch_w and y2-y1>=min_switch_h)
def report_switches(page,nodes):
    for i,node in enumerate(nodes):
        metrics.append(f"{page}[{i}] class={node.attrib.get('class','')} bounds={node.attrib.get('bounds','')} visible={node.attrib.get('visible-to-user','')} enabled={node.attrib.get('enabled','')} checked={node.attrib.get('checked','')} desc={node.attrib.get('content-desc','')}")
def swipe_down_page():
    subprocess.run(["adb","shell","input","swipe",str(display_w//2),str(int(display_h*.78)),str(display_w//2),str(int(display_h*.28)),"450"],
        stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=10)
    time.sleep(.6)
def swipe_up_page():
    subprocess.run(["adb","shell","input","swipe",str(display_w//2),str(int(display_h*.28)),str(display_w//2),str(int(display_h*.78)),"450"],
        stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=10)
    time.sleep(.6)
steps=[]
# Return from the screen-session workspace to the native page in Control Center.
subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
time.sleep(2)
root=hierarchy()
native_nav_tap=False
if "原生数据状态" not in set(values(root)):
    native_nav_tap=tap("原生",8)
for _ in range(5):
    root=hierarchy(); v=values(root); unique=set(v)
    if "原生数据状态" in unique and "可配置项状态" in unique: break
    swipe_up_page()
native_deadline=time.time()+5
while time.time()<native_deadline:
    root=hierarchy(); v=values(root); unique=set(v)
    if "原生数据状态" in unique and "可配置项状态" in unique: break
    time.sleep(.5)
metrics.append("native_visible_headings="+",".join(sorted(x for x in unique if x in ("原生数据状态","可配置项状态","可配置项授权","原生能力","授权目录"))))
steps.append(("native_navigation_reached","原生数据状态" in unique or native_nav_tap))
steps.append(("native_data_section_present","原生数据状态" in unique))
steps.append(("configurable_items_section_present","可配置项状态" in unique))
# Confirm the foreground service survives while MainActivity is backgrounded.
media_after_return=subprocess.run(["adb","shell","dumpsys","media_projection"],capture_output=True,text=True).stdout
services_after_return=subprocess.run(["adb","shell","dumpsys","activity","services","dev.feiyu.faar"],capture_output=True,text=True).stdout
(out/"media-projection-after-return.txt").write_text(media_after_return,encoding="utf-8")
(out/"app-services-after-return.txt").write_text(services_after_return,encoding="utf-8")
steps.append(("projection_service_persists_when_screen_page_backgrounds",
    "(dev.feiyu.faar" in media_after_return and "ProjectionService" in services_after_return and "isForeground=true" in services_after_return))
steps.append(("native_two_categories",
    "原生数据状态" in unique and "可配置项状态" in unique))
steps.append(("native_has_no_third_category",
    not any(x in unique for x in ("可配置项授权","原生能力","授权目录"))))
# The Hall restores the earlier direct composer; full chat remains a separate page.
tap("大厅",8); root=hierarchy(); v=values(root)
steps.append(("hall_has_direct_chat_composer",
    "AI 聊天" in v and "发送" in v and ("完整聊天" in v or "配置模型" in v) and "多 AI 协作实验" not in v))
tap("聊天",8); root=hierarchy(); v=values(root)
steps.append(("chat_page_shows_only_ordinary_chat",
    "AI 聊天" in v and "多 AI 协作实验" not in v))
# Android system permissions must not duplicate the one-time screen-session entry.
tap("设置",8); root=hierarchy(); v=values(root)
# Reproduce the feedback-share round trip and verify the settings hierarchy returns.
feedback_entry=tap_scrolling(["反馈与问题报告"],6)
feedback_cancel=tap(["取消"],8) if feedback_entry else False
time.sleep(1)
root=hierarchy(); v=values(root)
feedback_cancel_return=("反馈与问题报告" in v and "应用信息" in v)
feedback_reopen=tap_scrolling(["反馈与问题报告"],6) if feedback_cancel_return else False
feedback_share=tap(["分享"],8) if feedback_reopen else False
if feedback_share:
    subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
    time.sleep(2)
root=hierarchy(); v=values(root)
steps.append(("feedback_cancel_restores_settings_and_entry",
    feedback_entry and feedback_cancel and feedback_cancel_return and feedback_reopen and "反馈与问题报告" in v))
steps.append(("feedback_share_return_restores_settings",
    feedback_reopen and feedback_share and "反馈与问题报告" in v and "应用信息" in v))
tap("设置",8); root=hierarchy(); v=values(root)
steps.append(("no_more_permissions_entry",not any("更多权限" in x for x in v)))
tap("Android 系统权限",8); root=hierarchy(); v=values(root)
steps.append(("no_duplicate_screen_session_entry",not any("屏幕采集单次授权" in x for x in v)))
# Four AI authorization switches must be individually labelled and reachable by scrolling.
subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
time.sleep(1)
tap("AI 操作权限",8)
found=set()
for _ in range(8):
    root=hierarchy(); sw=switch_nodes(root); report_switches("ai",sw)
    for node in sw:
        desc=node.attrib.get("content-desc","").strip()
        if desc and switch_visible(node) and node.attrib.get("enabled","true")=="true":
            found.add(desc)
    if len(found)>=4: break
    swipe_down_page()
steps.append(("ai_permission_switches_reachable",len(found)==4 and all(x.endswith("开关") for x in found)))
steps.append(("no_standalone_tts_test_panel",
    not any("TTS 测试" in x or "原生语音输出测试" in x for x in values(root))))
# The full-screen preference may be lower in Settings; scroll until its switch is visible.
subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
time.sleep(1)
fullscreen_visible=False
for _ in range(6):
    root=hierarchy(); sw=switch_nodes(root); report_switches("fullscreen",sw)
    if len(sw)==1 and switch_visible(sw[0]) and sw[0].attrib.get("enabled","true")=="true":
        fullscreen_visible=True
        break
    swipe_down_page()
steps.append(("fullscreen_switch_visible",fullscreen_visible))
# Confirm the Hall master switch survives a redraw, then turn it off.
tap("大厅",8); root=hierarchy()
master=next((n for n in switch_nodes(root)
    if n.attrib.get("content-desc","").strip()=="FAAR 运行总开关" or n.attrib.get("text","").strip()=="运行"),None)
report_switches("master_before",switch_nodes(root))
master_ok=master is not None and switch_visible(master) and master.attrib.get("enabled","true")=="true"
steps.append(("hall_master_switch_visible",master_ok))
if master_ok and master.attrib.get("checked")=="true" and tap("FAAR 运行总开关",5):
    time.sleep(1.5)
    root=hierarchy()
    master=next((n for n in switch_nodes(root)
        if n.attrib.get("content-desc","").strip()=="FAAR 运行总开关" or n.attrib.get("text","").strip()=="运行"),None)
    report_switches("master_after",switch_nodes(root))
    steps.append(("master_switch_stays_visible_after_redraw",
        master is not None and switch_visible(master) and master.attrib.get("checked")=="false"))
else:
    steps.append(("master_switch_stays_visible_after_redraw",False))
tap("原生",8); root=hierarchy(); v=values(root); unique=set(v)
steps.append(("native_master_off_shows_only_pause_notice",
    any("运行总开关尚未开启，原生能力暂不运行" in x for x in v) and
    "原生数据状态" not in unique and "可配置项状态" not in unique and
    not any(x in unique for x in ("无障碍服务","屏幕采集与识别","蓝牙 BLE 设备与 GATT 数据","设备状态"))))
steps.append(("native_master_off_does_not_start_device_telemetry",
    "原生数据状态" not in unique and "设备状态" not in unique))
steps.append(("screen_capture_entry_hidden_while_master_off",
    "屏幕采集与识别" not in unique))
subprocess.run(["adb","shell","input","keyevent","4"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
time.sleep(1)
(out/"control-center-ui.txt").write_text("\n".join(
    f"{name}: {'PASS' if ok else 'FAIL'}" for name,ok in steps)+"\n",encoding="utf-8")
(out/"control-center-switch-metrics.txt").write_text("\n".join(metrics)+"\n",encoding="utf-8")
PY

# Verify that turning the master switch off ends the projection session and FGS.
adb shell dumpsys media_projection > "$D/media-projection-after-master-off.txt" 2>&1
adb shell dumpsys activity services dev.feiyu.faar > "$D/app-services-after-master-off.txt" 2>&1
python3 - <<'PY'
from pathlib import Path
out=Path("experiments/android/diagnostics")
projection= (out/"media-projection-after-master-off.txt").read_text(errors="ignore")
services= (out/"app-services-after-master-off.txt").read_text(errors="ignore")
checks=[
    ("projection_stops_when_master_off", "Media Projection:" in projection and "null" in projection),
    ("projection_service_stops_when_master_off", "ProjectionService" not in services),
]
(out/"projection-lifecycle.txt").write_text("\n".join(
    f"{name}: {'PASS' if ok else 'FAIL'}" for name,ok in checks)+"\n",encoding="utf-8")
PY
UI_LAYOUT_OK=$(python3 -c 'from pathlib import Path; files=[Path("experiments/android/diagnostics/control-center-ui.txt"),Path("experiments/android/diagnostics/projection-lifecycle.txt")]; lines=[line for p in files if p.exists() for line in p.read_text(encoding="utf-8").splitlines()]; print("1" if len(lines)>=10 and all(line.endswith(": PASS") for line in lines) else "0")')
echo "ui_layout_success=$UI_LAYOUT_OK" >> "$D/summary.txt"
echo "screen_recording_acceptance=projection_session_and_fresh_jpeg_preview" >> "$D/summary.txt"

# Avoid storing a post-OCR screenshot that may contain private recognized text.
adb shell dumpsys accessibility > "$D/accessibility.txt" 2>&1
adb logcat -d -v threadtime > "$D/logcat.txt" 2>&1
adb logcat -d -b crash -v threadtime > "$D/crash-buffer.txt" 2>&1
adb shell dumpsys activity activities > "$D/activities.txt" 2>&1
echo "workflow_commit=$GITHUB_SHA" >> "$D/summary.txt"
if [ "$UI_LAYOUT_OK" -ne 1 ]; then exit 26; fi
if [ "$OCR_OK" -ne 1 ]; then exit 27; fi
exit 0
