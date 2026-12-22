# Android AI Access 0.2.8 设计与实现记录

状态：源码改动已提交到独立测试分支；等待用户确认启动 CI。尚未完成构建验证或实机验收。

## 目标与边界

- 目标版本：0.2.8 / versionCode 11。
- 基线：`feature/0.2.7-field-fixes`，保留 Build #627、#600、#428 及其历史源码/APK，不覆盖、不删除。
- 只处理 Build #627 实测反馈涉及的配置目录、原生授权、屏幕采集稳定性和 AI 聊天 UI。
- 用户实测反馈原文归档在 [Build #627 实测记录](DEVICE-FIELD-TEST-2026-12-23-BUILD-627-NEXT-0.2.8.md)。

## 1. 可配置项统一设计

### 唯一展示入口
- 大厅和原生数据页都调用 `FaarControlCenterActivity.configurationCataloguePanel()`，不再各自维护独立的项目清单。
- 目录固定先列 AI 模型服务、MCP 连接器、AI 聊天、协作和 AI 操作权限，再列 Native Capability Bus 当前注册的全部原生能力。
- 原生能力服务未初始化时，显示完整静态入口与“待检测”状态；运行总开关关闭时不隐藏配置目录。
- 已配置、已授权、未授权、未连接、不支持、待检测均作为可见状态，不通过只筛选 `NEEDS_PERMISSION` 来决定是否显示。
- 原生数据页保留设备快照读取职责，并将标题明确为“原生数据”；配置目录和授权目录放在其下方。

### 授权目录
- `authorizationCataloguePanel()` 在原生数据页和兼容授权入口复用。
- 静态列出无障碍、通知、电池优化、屏幕采集单次授权、附近设备/蓝牙权限和应用权限管理。
- 同时从已注册原生能力的 `permissionRequirements` 补充其他系统授权，按 permission ID 去重；已授权状态也保留显示。
- Bluetooth/定位权限跳转蓝牙探索；无障碍跳转系统无障碍设置；屏幕采集跳转系统单次授权流程；其余特殊权限进入应用/系统设置。
- AI 操作权限仍独立在 AI 操作权限页，不混入 Android 系统授权。

## 2. 屏幕识别连接稳定性

- `MainActivity` 的预览线程提交增加 `RejectedExecutionException` 处理，避免 Activity 销毁与预览任务提交并发时把辅助预览任务异常抛回主线程。
- `FrameSnapshotBridge` 的 ImageReader 回调将图像处理及 `Image.close()` 周边的可恢复运行时异常限制在回调线程内，记录错误而不让 JPEG 辅助帧链路直接终止进程；解码器保持可恢复状态，后续成功帧可恢复可用标记。
- H.264 主视频链路与 JPEG 单帧辅助链路继续隔离；辅助 JPEG 解码异常不应关闭主视频会话。
- 当前没有用户提供的崩溃堆栈或 Logcat，因此以上是针对可见竞态/异常边界的稳定性加固，不宣称已锁定原始闪退根因。
- 必须通过 CI 后再在 Redmi K80 / Android 16 实测：授权、启动、连接 18765/18767、收到首帧、识别、拒绝授权、重复启动/停止、连接中断和返回/退出。

## 3. AI 聊天界面

- 顶栏改为明确的“AI 对话”标题和轻量辅助标识，保留返回、新对话、历史会话、模型接入入口。
- 模型与思考强度改为并排的紧凑选择区，减少占用；Spinner 主视图与下拉列表显式设置前景/背景对比色，仍保留模型切换和强度持久化。
- 消息区继续使用独立的用户/助手消息层级，调整圆角、内边距和行距，限制消息宽度以提升长文本阅读体验。
- 输入区保持固定在底部，附件、发送、键盘发送、文件暂存与外发确认功能不删减。
- 用户与助手气泡根据真实绘制背景的颜色样本计算文字颜色，目标至少 4.5:1；普通标签仍由全局布局后对比度校正处理。
- 保留加密会话历史、会话新建/切换/删除、模型/强度、附件、发送/停止、工具逐次确认和请求错误反馈。

## 4. 参考依据

- [Android Developers：移动端无障碍设计](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility) — 正文文字建议至少 4.5:1 对比度，并支持可调整字体尺寸。
- [Android Accessibility：颜色对比](https://support.google.com/accessibility/android/answer/7158390) — 说明文本与背景实际叠加后的对比度评估方式。
- [Android Authority：Gemini Android UI redesign](https://www.androidauthority.com/gemini-app-android-redesign-3668250/) — 参考模型入口、侧边栏/历史会话和输入区收敛；同时避免把关键功能过度隐藏在菜单中。
- 本项目继续采用现有原生 View 与 FaarAppearance 主题系统，不引入新的 UI 框架或额外依赖。

## 5. CI 前静态检查与验收

- [ ] 运行前：在 `ARTIFACTS_READ_TOKEN` 与 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 两个 Restricted Secret 中保留 0.2.7 分支规则，并追加 `feature/0.2.8-unified-config-chat-ui`（Pipeline ID `01a295d1-1898-4f03-854f-6c505b248388`）。不要更换 Token value。
- [ ] Kotlin 编译、Python 分析桥测试、Android JVM 单测、Lint、Debug APK 全部通过。
- [ ] 大厅与原生数据页可配置项面板在相同运行状态下的项目 ID、顺序、名称、状态、说明完全一致。
- [ ] 总开关关闭、能力服务未初始化、刷新失败时，配置和授权入口仍完整可见。
- [ ] 每项 Android 系统授权均显示真实状态，并能打开正确的系统授权/设置流程。
- [ ] 深色/浅色和全部界面材质下，聊天消息、标签、模型选择、输入框、按钮和弹窗可读；普通文本对比度目标 4.5:1。
- [ ] 屏幕采集在目标实机上完成从系统授权到连接和首帧识别的闭环；CI 通过不能替代此项。

## 6. 当前状态

- 已完成：实机反馈归档、统一目录/授权面板实现、原生数据页职责调整、聊天 UI 第一轮重排与气泡对比度加固、屏幕预览异常边界加固、版本号更新。
- 未完成：CI 构建验证、完整主题截图/对比度实测、屏幕识别实机闭环、Buildkite APK 归档。
- 不得将当前代码状态写成“屏幕识别已实机修复”或“0.2.8 已通过”。