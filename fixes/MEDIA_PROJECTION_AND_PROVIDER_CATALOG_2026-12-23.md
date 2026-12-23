# MediaProjection 屏幕采集与 AI 服务目录修复｜2026-12-23

## 结论

Build 639（`v0.2.8-test-build-639-public`）的 API 35 模拟器 Run #27 绿色结果并未证明屏幕采集成功。复核系统诊断发现，点击首层 Start 后仍进入 Android 单应用选择页；`dumpsys media_projection` 为 null，ActivityManager 中没有应用的 ProjectionService。旧测试脚本因宽泛匹配字符串 `projection`，把 `Media Projection: null` 误判为会话存在。

**Run #27 的原始证据与 Run #24–#28 完整测试时间线统一记录在 [0.2.9 测试追踪与故障台账](0.2.9_TEST_TRACKING_2026-12-23.md)。** 本文只维护应用端技术修复和 Run #27 的关键诊断依据，避免在多个文件重复维护测试时间线。

## 本次应用端修复

### 1. 屏幕采集入口

- Android 14（API 34）及以上，调用 `MediaProjectionManager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())`，明确请求默认显示屏。
- Android 13 及以下保留原有 `createScreenCaptureIntent()` 路径。
- 主界面的“授权并启动视频”按钮与控制中心入口统一走同一个 `requestScreenCapture()`，避免入口绕过运行总开关和统一授权配置。
- 仍由 Android 系统弹窗决定是否授权；应用不会绕过或伪造系统授权。

### 2. AI 服务商与模型配置

- 新增 `AiProviderCatalog.kt`，集中维护服务商 ID、显示名称、区域、默认 API 地址、协议说明和控制台入口。
- AI 接入页、聊天页、首页状态和控制中心状态统一读取同一目录。
- 修正百度千帆 `baidu` 已存在于接入页和聊天页，却被首页/控制中心“已配置”状态漏掉的问题。
- 百度千帆仍需用户填写与当前账号/产品版本匹配的端点；当前聊天路径按 OpenAI 兼容格式发送，不将其描述为已实现独立的千帆原生鉴权协议。
- 新增目录一致性单元测试，检查服务商 ID 唯一性、名称覆盖和千帆条目。

### 3. 模拟器测试判定修正（测试仓库）

- 不再把“点击系统 Start”视为采集成功。
- 必须同时确认 `dumpsys media_projection` 中存在归属 `dev.feiyu.faar` 的非 null 会话，以及 ActivityManager 中正在运行的 `ProjectionService`。
- 若仍停留在 `MediaProjectionAppSelectorActivity` 或会话不存在，测试必须失败并保留最终 UI 树、截图和系统状态。
- 测试脚本修正提交：`f46bac3`，位于独立仓库 `ywyh9742/APK-Test-Warning`，不属于 Android 主仓库提交。

## Run #27 关键诊断证据

- Workflow Run：`51269487412`；提交：`1923f24e35aa0d9580bbf0635e2beedb40a02bb1`。
- Artifact：`android-emulator-diagnostics-27`；Artifact ID：`17635347832`。
- 授权弹窗：`projection-prompt.xml` 显示模式为 A single app，按钮为 Start。
- 点击后：系统进入 `com.android.systemui/.mediaprojection.appselector.MediaProjectionAppSelectorActivity`。
- `media-projection.txt`：`Media Projection: null`。
- `activity-services.txt`：`(nothing)`。
- `app-pid.txt` 非空只证明应用进程仍存活，不证明屏幕采集已启动。

## 验证边界

- 应用端修复已提交；源码是否完成编译、单测、Lint 和 APK 打包，以后续 Buildkite 原始结果为准。
- Run #28 使用旧版 Build 639，严格断言检测到没有活动 MediaProjection 会话并失败；这验证了测试能识别旧流程问题，不是新修复 APK 的验证。
- API 35 模拟器完整会话验证必须使用本轮新构建 APK。
- Redmi K80 / Android 16 实机仍需用户安装新 APK 验收。
