# Build #70 实机反馈与界面改进需求

- 日期：2026-12-21
- 对应应用：Android AI Access
- 应用版本：0.2.2（versionCode 4）
- 构建：Buildkite #70
- 构建源码提交：`4a4cfb64fa94c14370eaf2f86310b421a2534f58`
- APK 原始文件名：`app-debug.apk`
- 实测结论来源：维护者在真实设备上的安装反馈；未取得设备日志或截图，不扩展推断。

## 一、实测结果

- **可以正常打开。**
- **未观察到闪退。**
- 应用名称显示错误。
- UI 卡片/容器的圆角区域存在贴图越界、内容溢出。
- 屏幕识别仍无法使用；打开相关功能后会出现其他错误面板。
- “等待连接/启动”与“已就绪”面板挤压、压缩在一起，信息层级和布局不正确。

本次反馈只证明该安装包能够启动且本轮测试未观察到闪退；不代表屏幕识别、连接、授权或 AI 操作链路已经可用。

## 二、本轮修复进展与剩余事项

### 1. 应用身份与视觉

- **已修改：** Manifest 启动器标签改为引用 app_name，应用内主标题统一显示 **Android AI Access**。
- **已修改：** 新安装默认使用纯黑 OLED 风格；保留用户已明确选择的主题设置。
- **已修改：** 控制中心及主界面圆角卡片/按钮启用背景轮廓裁切；仍需实机确认所有材质效果。

### 2. 首页与运行状态

- **已修改：** 首页运行状态收拢为单一综合面板，只显示运行总开关、原生能力服务、屏幕采集和模型配置状态。
- **部分修改：** 屏幕采集不再提前显示“启动成功”；新增启动状态检查及 MediaProjection/画面解码错误展示。底层识屏不可用的根因仍需 Buildkite 验证和 Redmi K80 实机复测，不能据此宣称已修复。
- **已修改：** 首页状态面板不再承担权限管理；权限入口单独放入“更多权限”。

### 3. 权限入口与设置层级

- **已修改：** 设置首页新增“更多权限”入口。
- **已修改：** 更多权限二级页集中列出应用权限、无障碍、通知、后台运行、屏幕采集单次会话和蓝牙入口；不将 AI 操作授权混入其中。
- **已修改：** 设置首页不再铺开具体权限开关，先进入“更多权限”二级页。
- **已修改：** AI 操作授权单独进入二级页；运行状态、系统授权和 AI 操作同意仍分别表达。

### 4. AI 模型接入

- 用户原始要求：**“一次性取模型，不要每一次添加，只能添加1个模型，把其他的模型也要添加上来。”**
- **已修改：** 服务商模型目录按连接持久缓存 24 小时并分页读取；一次读取该服务商可用模型目录，每次添加操作只加入一个模型，同一服务商可多次操作逐个添加。
- **语义已确认：** 每次添加操作只能添加一个模型；服务商目录读取后，可多次选择不同模型逐个添加。同一服务商可保留多个模型，聊天列表逐项选择。旧版单模型配置迁移为一项列表。
- 将其他已支持服务商及其模型目录补齐；目录必须来自服务商真实 API/官方资料，不虚构模型 ID。保留用户自定义兼容端点能力。


### 本轮测试构建

- 目标版本：0.2.3（versionCode=6）。Buildkite #96 的 versionCode=5 候选失败，产物是否已上传未核实，因此不复用该编号。
- Buildkite #96 对应代码提交 2d620b7dbc4a0edb37f30af1bb6aa009055c6165，已失败（3 分 22 秒）；Buildkite #100 已启动，对应最终模型目录持久缓存、密钥复用修正与 UI 说明提交 1b30b44475fffd667f66db24a34b2e6c29cafcdb；尚未取得构建结果或 APK Artifact。
- 本轮未执行本地 Android 构建、单测、Lint 或实机复测。

## 三、Build #70 安装包定位地址

本次实测对应 Buildkite #70 的 `app-debug.apk` Artifact（Artifact ID：`01a298b2-fcf0-4334-9b78-a130036f5a9b`）。

- **稳定的 Artifact 页面地址：** https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b
- **稳定的 Artifact 列表 API：** https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/70/artifacts
- **指定 Artifact API 地址：** https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b

以上是 Buildkite 构建产物定位/查询地址，仍受登录/API 权限及 Artifact 保留策略约束；临时签名下载 URL 不应写入仓库。后续已从该 Artifact 下载 APK，并核对 Buildkite 显示摘要、BUILD-INFO 与 SHA256SUMS 三方一致；文件已归档至 [Build #70 APK 直接下载](https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/3bc64d9e033ad5cf18221a12ea9da64cfd29fe9a/insurance/Build-070-app-debug.apk)，SHA-256 为 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`。也可使用 [Raw 直链下载](https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/feature/0.2.5-ui-permissions-chat/insurance/Build-070-app-debug.apk)。

## 四、关联记录

- APK 来源与校验：[Build #70 Artifact 记录](../release/repair-version/Build-070-app-debug.apk.link.json)
- 发布索引：[release/INDEX.md](../release/INDEX.md)
- Build #70 源码快照：[release/source-code/repair-version/build-070/](../release/source-code/repair-version/build-070/)
- 设备验证状态：本文件记录用户实测；CI 构建验证与实机功能验证分别记录。
