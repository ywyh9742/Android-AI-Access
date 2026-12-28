
- **2026-12-28｜0.0.15 Android 16 投屏授权弹窗自动化修正** — 最新截图和无障碍层级确认系统已显示 Android 16 屏幕共享授权弹窗，按钮实际为英文 `Share screen`；脚本遗漏该按钮导致未完成用户授权，MediaProjection 仍为 null。现调整为先检测并点击系统授权弹窗，若未出现再点击应用内启动按钮；待下一轮完整模拟器验证，OCR 尚未通过。

- **2026-12-28｜0.0.15 授权会话内 OCR 验证改造** — Android instrumentation 启动会 force-stop 目标应用，破坏已授权的 MediaProjection 服务。新增应用内一次性确认的本机 OCR 按钮，改为授权后直接在原应用进程执行；模拟器脚本不再启动 instrumentation，分别记录 JPEG 预览与 OCR 结果。等待整体模拟器验证。
