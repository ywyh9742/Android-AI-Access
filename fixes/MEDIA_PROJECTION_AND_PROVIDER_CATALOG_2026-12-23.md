# MediaProjection 屏幕采集与 AI 服务目录修复｜2026-12-23

## 结论

Build 639（v0.2.8-test-build-639-public）的 Run #27 并未证明屏幕采集成功。GitHub Actions 的绿色结果是测试脚本误判：脚本只点击了 Android 首次授权弹窗中的 Start，但 Android 15 随后仍停留在第二层 MediaProjectionAppSelectorActivity（单应用选择页）；最终 dumpsys media_projection 返回 null，dumpsys activity services dev.feiyu.faar 也显示 (nothing)。因此当时没有有效的 MediaProjection 会话，也没有运行中的 ProjectionService。

误判原因是旧脚本用 grep -E 'ProjectionService|projection' 同时搜索服务和 dumpsys 文本。Media Projection: null 本身就包含 projection，导致无会话也被判为通过。Run #27 的 result.txt 虽然写了 PASS，但证据文件与之矛盾；应以原始系统状态为准。

## 本次修复

### 1. 屏幕采集入口

- Android 14（API 34）及以上，调用 MediaProjectionManager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())，明确请求默认显示屏，而不是让系统默认为单应用分享流程。
- Android 13 及以下保留原有 createScreenCaptureIntent() 路径。
- 主界面的“授权并启动视频”按钮与控制中心入口统一走同一个 requestScreenCapture()，避免一条入口绕过运行总开关和统一授权配置。
- 仍由 Android 系统弹窗决定是否授权；应用不会绕过或伪造系统授权。

### 2. AI 服务商与模型配置

- 新增 AiProviderCatalog.kt，将服务商 ID、显示名称、区域、默认 API 地址、协议说明和控制台入口集中维护。
- AI 接入页、聊天页、首页状态和控制中心状态统一读取同一目录，避免各处各自维护服务商 ID 列表。
- 修正百度千帆 baidu 已存在于接入页和聊天页，却被首页/控制中心“已配置”状态漏掉的问题。
- 百度千帆仍需用户填写与当前账号/产品版本匹配的端点；当前聊天路径按 OpenAI 兼容格式发送，不把它描述为已实现独立的千帆原生鉴权协议。
- 新增目录一致性单元测试，检查服务商 ID 唯一性、名称覆盖和千帆条目。

### 3. 模拟器测试判定

- 不再把“点击系统 Start”视为采集成功。
- 必须同时看到 dumpsys media_projection 中属于 dev.feiyu.faar 的非 null 会话，以及 ActivityManager 中正在运行的 ProjectionService。
- 若仍停留在 MediaProjectionAppSelectorActivity，测试必须失败并保留最终 UI 树、截图和系统状态。
- 成功文案明确为“应用持有活动 MediaProjection 会话且 ProjectionService 正在运行”。

## 故障经过（按时间）

| Run / 提交 | 实际情况 |
|---|---|
| Run #24 | 首次确认 Android 系统 MediaProjection 授权弹窗确实出现；旧脚本只识别 Start now，没有识别实际按钮 Start，未完成授权点击。 |
| ddf8574 | 加入 Start 按钮识别；后续又补齐另一处 accepted 集合。 |
| Run #25 | 仍未包含全部按钮识别修复，测试失败。 |
| Run #26 | 已识别 Start 并解析出按钮坐标，但坐标解析 Python 片段引用 sys.argv 时没有导入 sys，抛出 NameError: name 'sys' is not defined。 |
| 提交 1923f24 / Run #27 | 补上 import sys 后工作流显示 Success；复核 Artifact 发现点击 Start 后进入第二层单应用选择页，MediaProjection 为 null、服务列表为空。旧 grep 把 Media Projection: null 错判为活动会话，形成假阳性。 |
| 本次提交 | 应用端明确请求默认显示屏；统一授权入口；集中 AI 服务目录并补齐千帆状态；测试端改为严格验证活动会话和前台服务。 |

## Run #27 原始证据

- Workflow Run：51269487412，提交：1923f24e35aa0d9580bbf0635e2beedb40a02bb1。
- Artifact：android-emulator-diagnostics-27，Artifact ID：17635347832。
- 授权弹窗：projection-prompt.xml 显示模式为 A single app，按钮为 Start。
- 点击后：系统进入 com.android.systemui/.mediaprojection.appselector.MediaProjectionAppSelectorActivity。
- media-projection.txt：Media Projection: null。
- activity-services.txt：(nothing)。
- app-pid.txt 非空只证明应用进程仍存活，不证明屏幕采集启动。

## 当前验证状态

- 已提交应用端修复、AI 服务目录整理和测试脚本严格断言。
- Buildkite 编译、单测、Lint 与 APK 产物：待本次提交触发并核对。
- API 35 模拟器 MediaProjection 完整会话：待修复后的 APK 重新跑公开模拟器测试。
- Redmi K80 / Android 16 实机：待用户安装新 APK 验收。
- 本记录不把历史 Run #27 的假阳性改写成成功，也不把 CI 通过等同于真机通过。
