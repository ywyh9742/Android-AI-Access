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

## 二、改进方向（待实现）

### 1. 应用身份与视觉

- 修正应用显示名称，统一使用正式名称 **Android AI Access**；同步核对 Manifest、`app_name`、启动器标签及应用内标题，避免多处定义不一致。
- 将默认画风调整为纯黑 OLED 风格；检查背景、卡片、分隔线、文字对比度及系统栏适配。
- 修复圆角容器的裁切/贴图边界，确保子视图、背景和图片不会越过圆角轮廓。

### 2. 首页与运行状态

- 将“等待连接/启动”与“已就绪”等互斥状态整合为一个综合状态面板，按当前状态展示，不并排挤压。
- 屏幕识别入口与错误反馈应在同一流程内呈现；修复屏幕识别不可用及打开后错误面板串出的根因。
- 当前状态面板只负责展示运行情况（例如连接、采集、服务、模型状态），不得让用户误认为它是权限授权面板。

### 3. 权限入口与设置层级

- 将原“权限与授权”入口改名为“更多权限”。
- 可申请/可配置的 Android 权限与能力授权集中放入“更多权限”页面；区分系统运行权限、特殊访问、无障碍授权、屏幕录制单次同意、AI 操作授权等，不将尚未实现的能力伪装成可授权项目。
- 设置中的“权限管理”改为二级入口：先进入权限管理页，再查看和调整具体权限，不在设置首页直接铺开所有开关。
- “AI 操作权限”采用相同的二级页面结构；授权、运行状态、数据外发同意和单次操作确认继续保持语义区分。

### 4. AI 模型接入

- 用户原始要求：**“一次性取模型，不要每一次添加，只能添加1个模型，把其他的模型也要添加上来。”**
- 设计目标暂记为：统一获取/缓存各服务商可用模型目录，避免每次新增模型都重复拉取；完整展示可用模型，明确当前仅允许添加/启用一个模型的限制。
- “只能添加1个模型”究竟指全局仅一个已配置模型，还是每个服务商/连接配置只允许一个模型，实施前需结合现有 Provider 数据模型确认，不擅自改变其含义。
- 将其他已支持服务商及其模型目录补齐；目录必须来自服务商真实 API/官方资料，不虚构模型 ID。保留用户自定义兼容端点能力。

## 三、Build #70 安装包定位地址

本次实测对应 Buildkite #70 的 `app-debug.apk` Artifact（Artifact ID：`01a298b2-fcf0-4334-9b78-a130036f5a9b`）。

- **稳定的 Artifact 页面地址：** https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b
- **稳定的 Artifact 列表 API：** https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/70/artifacts
- **指定 Artifact API 地址：** https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b

以上是可长期保存的构建产物定位/查询地址，不是永久直链下载承诺：访问仍受 Buildkite 登录/API 权限及 Artifact 保留策略约束；临时签名下载 URL 不应写入仓库。当前未取得 APK 二进制，因此仍未镜像到 `insurance/`，本地 SHA-256 复算也未完成。

## 四、关联记录

- APK 来源与校验：[Build #70 Artifact 记录](../release/repair-version/Build-070-app-debug.apk.link.json)
- 发布索引：[release/INDEX.md](../release/INDEX.md)
- Build #70 源码快照：[release/source-code/repair-version/build-070/](../release/source-code/repair-version/build-070/)
- 设备验证状态：本文件记录用户实测；CI 构建验证与实机功能验证分别记录。
