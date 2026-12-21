# 修复登记总账（Repair Ledger）

> 本文件是每次修复的永久索引。每项独立修复必须有唯一编号、问题/原因、改动文件、代码提交、验证证据和状态。不得只写“本轮修复”而省略具体项目。
>
> 规则：一次修复一个编号；同一问题的后续补丁追加到原编号并列出新 Commit；不同问题分别编号。代码提交与验证记录分开。未执行的构建、测试、Lint、模拟器或实机验证必须明确标记“未执行”。修复未验证前不得标为完成，不因提交成功而自动升级版本号。

## 2026-12-21｜屏幕接入与视觉回归

### R-20261221-001｜屏幕采集服务状态与启动反馈

- **问题**：界面在调用 `startForegroundService` 后即显示采集成功；服务启动失败、运行状态缺少可靠回传。
- **处理**：为采集服务增加 starting/running/failed/stopped 状态和错误原因持久化；服务已运行时重复启动保留 running 状态；发起页面轮询服务确认结果，失败时展示错误原因。
- **涉及文件**：
  - `development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt`
  - `development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt`
- **代码提交**：
  - `017bd9bb61e863f8bf357436cad0caf4834c3ffe` — 初始服务状态/失败反馈
  - `2a6da761b4fa9b92d9983244b0eb482404b725c7` — 运行与失败状态持久化
  - `ba8a5bf1a5f28e6462488950c8f7e152a17f17ae` — 重复启动状态保护
  - `115e04adb33c28d5528b92f9a7dacc1960a389cb` — 保存启动失败详情
  - `2365c41aadcd2586615e53b57096248262f851ce` — 页面轮询服务确认状态
  - `6077ee4b638a5651a1ec4bf26cf5b4cad90ef572` — 移除“启动调用返回即成功”的误报
- **源码核对**：已回读服务状态写入、失败原因和页面轮询代码。
- **验证**：Android 构建/单测/Lint/模拟器/实机均未执行。
- **状态**：代码已提交；运行效果待验证。服务 running 只证明初始化路径走完，不代表客户端已经收到视频帧。

### R-20261221-002｜统一视觉材质与主题行为

- **问题**：8 套视觉家族导致页面材质、风格和排版语言分裂。
- **处理**：统一为同一视觉家族；原 8 个主题入口保留为强调色预设，统一背景、卡片材质和圆角等基础视觉属性。
- **涉及文件**：
  - `development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt`
  - `development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt`
- **代码提交**：
  - `f80efb3531545494e0b96616df089203b7cef40f` — 统一视觉材质与字体体系
  - `1bb958f4bfe54ca7f5b8af6e2441848f0f97b685` — 修正控制中心主题说明
  - `1fc9768e6b725299038f238afa02f96a98f238a8` — 统一外观说明文案
  - `43b0f5d1aa67d9e82c5f8ed3e822bff303430f35` — 更新视觉系统说明
- **源码核对**：已回读主题定义与相关页面文案。
- **验证**：尚未运行 UI 截图对比、Android 构建或实机视觉验收。
- **状态**：代码已提交；视觉验收待完成。当前统一方案是第一阶段收敛，不代表所有页面已逐页验收。

### R-20261221-003｜JPEG 快照解码错误可观测性

- **问题**：辅助 JPEG 解码器配置或运行失败时，用户只能看到等待首帧，难以区分解码错误与无帧。
- **处理**：记录解码器配置/运行时错误；将错误传递到服务状态，并在控制中心状态与实时预览区域显示。
- **涉及文件**：
  - `development/android/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt`
  - `development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt`
  - `development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt`
- **代码提交**：
  - `30d5f6af4760d3713feae8eeb0429f954cffa696` — 保留解码器失败原因
  - `15135f3e6f1a31ee27c3a6d77f79a4afdd5d9286` — 暴露快照桥失败信息
  - `7e429f4472870c6a3b7f91397839fb9a4fc47eed` — 暴露快照就绪/失败状态
  - `c8b513ed80d9536c4f27b465a9fee28f02923768` — 记录解码器配置错误
  - `a3e412d0d0a56349763730fae36a9f7a6f6c4fd7` — 传递解码器运行时错误
  - `8020ba4cbec51f0e455669dee6d5568b11e50100` — 在实时预览显示 JPEG 解码错误
- **源码核对**：已回读解码器错误赋值、服务透传与预览展示。
- **验证**：未在真实设备触发/验证解码错误场景；Android 构建/测试未执行。
- **状态**：诊断代码已提交；真实设备验证待完成。JPEG 辅助链路状态不能替代 H.264 主流状态。

### R-20261221-004｜视觉一致性回归测试

- **问题**：统一视觉家族后缺少自动约束，后续改动可能重新引入多套材质。
- **处理**：增加断言，检查主题共享同一视觉家族、背景/表面/圆角一致且强调色仍有 8 个不同值；调整测试名称与描述断言。
- **涉及文件**：`development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt`
- **代码提交**：
  - `c5919da141697b52379eb052506ecc6b83712dfa` — 统一视觉家族测试约束
  - `1b886642556f35360aac35f4fc3c8ac3c6b6a6b5` — 测试名称调整
  - `21de1c3a8ad838fddcd0e0e8bdb57cbcdc4470f8` — 增加背景/表面/圆角/强调色一致性断言
- **验证**：测试代码已回读；JUnit/Robolectric 未执行。
- **状态**：测试已编写；测试运行结果待确认。

### R-20261221-005｜屏幕状态代码格式整理

- **处理**：统一采集状态更新代码块缩进，不改变功能逻辑。
- **涉及文件**：`development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt`
- **代码提交**：`22d274c71e4cdebc4c9b6463eb0a15d26072a6eb`
- **验证**：源码回读；未执行编译。
- **状态**：格式整理已提交。


### R-20261221-006｜修复 Android Manifest 中不存在的主题资源引用

- **问题**：Buildkite 新仓库 Build #3 在 `:app:processDebugResources` 阶段失败，AAPT 报告 Manifest 引用的 `@style/Theme.Android AI Access` 不存在。
- **根因**：`AndroidManifest.xml` 将应用主题写成带空格的资源名；实际 `styles.xml` 中定义的主题资源为 `Theme.FAAR`。
- **处理**：仅将 Manifest 的主题引用改为现存的 `@style/Theme.FAAR`，不改主题实现和其他运行逻辑。
- **涉及文件**：`development/android/app/src/main/AndroidManifest.xml`
- **代码提交**：`be80519289a410356e9ac6dd352107948d180728`
- **初始验证记录**：提交代码时已对照 Manifest 与 `res/values/styles.xml` 确认资源名一致；当时修复后的构建与 APK 尚待执行。
- **后续验证（Buildkite #14）**：Build #14（Commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`）显示 Passed，耗时 3m 24s；执行 Python bridge 单测、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`。APK Artifact `app-debug.apk` 已生成，页面显示 64.5 MB，SHA-256 `af972e504b7da8f35d6f7cb914c7c0f9fdaf993f3932909a455599ceafa186a9`。固定下载入口登记于 `release/repair-version/build-014/Build-014-app-debug.apk.link.json`；Buildkite Job `01a295de-dcc5-458e-8241-69c9363b21c1`，Artifact `01a295e1-eaff-4206-9645-454e77e0872e`。
- **验证边界**：CI 构建/单测/Lint 通过；模拟器、Redmi K80 实机、屏幕采集连续帧及 DSH 客户端端到端验证仍待执行。Build #14 是构建编号，不是 Android app version。
- **用户反馈追加（2026-12-21）**：用户报告 Build #14 APK **无法打开**。已将该问题标记为“用户报告、待诊断”；具体设备、失败阶段（安装失败/安装后无法启动）及根因尚未确认。原始 APK Artifact、固定下载链接、SHA-256 和 Buildkite #13/#14 原始修复记录全部保留，不覆盖、不删除。
- **状态**：CI 构建/单测/Lint 通过，但 APK 可用性未通过用户实际使用反馈；当前不可作为可正常使用的维修版推荐。需要收集设备报错/安装与启动阶段证据后另行定位。

## 本轮总体验证边界

- Buildkite #14 已执行 Android Gradle 构建、JVM/Robolectric 单测和 Lint，并全部通过。
- 未执行模拟器测试或 Redmi K80 / Android 16 实机测试。
- 未验证 H.264 连续帧、JPEG 首帧、配对认证和 DSH 客户端消费。
- 因此当前状态是**CI 构建/单测/Lint 通过，但用户反馈 Build #14 APK 无法打开，运行可用性未通过**；真实设备与端到端验证未完成，不得将 Build #14 标记为可用版本。

## 后续登记要求

1. 每个独立修复必须先分配唯一 Repair ID。
2. 每个代码补丁都必须关联 Repair ID 和 Git Commit SHA。
3. 同一 Repair ID 的后续补丁追加提交，不覆盖旧记录。
4. 每项修复单独记录验证命令/环境/结果；没有执行就写“未执行”。
5. 每轮任务结束时同步更新本文件和 `WORK-LOG.md`。
6. 未经用户明确同意，不删除、覆盖或清理旧修复记录。
