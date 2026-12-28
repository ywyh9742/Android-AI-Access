

### 0.0.15 Android 16 MediaProjection 授权弹窗诊断（2026-12-28）
- 最新模拟器截图与 SystemUI 无障碍层级已定位：屏幕会话入口成功打开系统共享授权弹窗，实际确认按钮为英文 `Share screen`；诊断脚本遗漏该标签，因此授权未确认，Media Projection 仍为 null。
- 已修正脚本优先检测/点击系统授权弹窗，并兼容应用内启动按钮路径。真实投屏、JPEG 帧与 OCR 仍待下一轮模拟器验收。
