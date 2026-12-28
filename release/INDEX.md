# 软件版本归档索引

> 本目录保存软件版本台账、机器可读 manifest 和不可变源码快照；APK 备份位于 `insurance/`，不代表对外发行。所有内部软件版本统一按**测试版**管理。新测试序列使用 `0.0.x`；历史 `0.2.1–0.2.10` 保留原编号。只有真正对外发行时才使用独立的 `vX.Y.Z`。详见 [版本编号规范](../index/standards/VERSIONING.md)。

## 实测记录口径

- 用户确认历史软件版本的实测记录完整；当前索引摘要未关联到原始反馈时，应标明助手尚未正确关联，不得写成未实测或记录缺失。
- 用户实际使用后的反馈按原意记录；不得扩大或弱化用户结论。
- CI/自动化、模拟器、实机和用户实测分别记录，不能相互替代。
- APK 归档、源码归档、测试证据是三个独立检查项；Build 编号不是软件版本。

## 版本总表

| 软件版本 | APK | 源码 | 实测/当前状态 |
|---|---|---|---|
| **0.2.1** | [候选 APK](../insurance/Android-AI-Access-0.2.1-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.1-test.sha256) | [源码](source-code/test-version/0.2.1/README.md) | 已实测；历史模拟器在法律页启动阶段崩溃。APK 内版本身份待独立核验。 |
| **0.2.2** | [唯一 APK](../insurance/Android-AI-Access-0.2.2-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.2-test.sha256) | [源码](source-code/test-version/0.2.2/README.md) | 已实测：可打开、未观察闪退；应用名称、圆角贴图、屏幕识别及面板布局存在问题。 |
| **0.2.3** | [唯一 APK](../insurance/Android-AI-Access-0.2.3-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.3-test.sha256) | [源码](source-code/test-version/0.2.3/README.md) | 已实测；完整历史记录存在，助手尚未正确关联原始摘要。 |
| **0.2.4** | [唯一 APK](../insurance/Android-AI-Access-0.2.4-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.4-test.sha256) | [源码](source-code/test-version/0.2.4/README.md) | 已实测：界面无渐变、观感较差；权限面板分类错误。 |
| **0.2.5** | [唯一 APK](../insurance/Android-AI-Access-0.2.5-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.5-test.sha256) | [源码](source-code/test-version/0.2.5/README.md) | 已实测：原生界面有少量问题；AI 聊天观感差、功能不完整。 |
| **0.2.6** | [唯一 APK](../insurance/Android-AI-Access-0.2.6-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.6-test.sha256)（归档 #444） | [源码](source-code/test-version/0.2.6/README.md) | 用户实测来自 #428，归档 APK 来自 #444；二进制 SHA 不同，不推定为同一包。问题包括主开关过大、背景越界、对比不足、聊天及屏幕功能问题。 |
| **0.2.7** | [唯一 APK](../insurance/Android-AI-Access-0.2.7-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.7-test.sha256) | [源码](source-code/test-version/0.2.7/README.md) | 已实测：配置混乱、屏幕识别不可用、入口闪退、聊天观感及主题对比问题。 |
| **0.2.8** | [唯一 APK](../insurance/Android-AI-Access-0.2.8-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.8-test.sha256)（归档 #644） | [源码](source-code/test-version/0.2.8/README.md) | #639 实测：屏幕检测授权成功后退出授权面板；#644 是唯一归档 APK，未将两者视为同一二进制。 |
| **0.2.9** | [唯一 APK](../insurance/Android-AI-Access-0.2.9-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.9-test.sha256) | [源码](source-code/test-version/0.2.9/README.md) | 已实测：界面回退旧版原生控制中心。详见 [记录](../fixes/0.2.9_TEST_RECORD.md)。 |
| **0.2.10** | [唯一 APK](../insurance/Android-AI-Access-0.2.10-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.10-test.sha256) | [源码](source-code/test-version/0.2.10/README.md) | 已实测：同意协议后仍进入旧控制中心。详见 [记录](../fixes/0.2.10_TEST_RECORD.md)。 |
| **0.0.11** | [唯一 APK](../insurance/Android-AI-Access-0.0.11-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.11-test.sha256) | [源码](source-code/test-version/0.0.11/README.md) | 已实测：总开关和聊天 UI 改进明显，但整体逻辑性差；CI #1363 Passed。 |
| **0.0.12** | [唯一 APK](../insurance/Android-AI-Access-0.0.12-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.12-test.sha256) | [源码](source-code/test-version/0.0.12/README.md) | 已实测：板块嵌套重复、渐变缺失、背景越过圆角；CI #1497 Passed，#1595 恢复并核对 SHA256SUMS。APK 内版本字段尚未独立读取。详见 [记录](../fixes/0.0.12_TEST_RECORD.md)。 |
| **0.0.13** | [唯一 APK](../insurance/Android-AI-Access-0.0.13-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.13-test.sha256) | [源码](source-code/test-version/0.0.13/README.md) | CI #1660 Passed；用户实测：界面风格有问题、背景超出圆角边框。详见 [记录](../fixes/0.0.13_TEST_RECORD.md)。 |
| **0.0.14** | [唯一归档 APK](../insurance/Android-AI-Access-0.0.14-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.14-test.sha256)（Bitrise Build #6） | [精确源码快照](source-code/test-version/0.0.14/README.md) | Build #6 的 APK 与源码已归档；GitHub Actions Run #3 对同一运行时代码完成整体验证（141 项 Android 单元测试、9 项桥接工具测试、Lint、APK 构建全部通过；Lint 有 187 条 warning、无 error）。实机安装待确认。详见 [记录](../fixes/0.0.14_TEST_RECORD.md)。 |
| **0.0.15** | [唯一归档 APK](../insurance/Android-AI-Access-0.0.15-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.15-test.sha256)（67675860 bytes；2dd15c77…） | [精确源码快照](source-code/test-version/0.0.15/README.md) | Run 52384012340：166 项单测通过、Lint 0 errors, 150 warnings；同一来源 Android 16 模拟器 16 项 UI、MediaProjection/JPEG 预览和中文 OCR 通过；实机、AI 工具端到端与 MediaCodec 故障注入待验证。详见 [测试记录](../fixes/0.0.15_TEST_RECORD.md)。 |

## 设计继承关系

- **0.0.12 面板结构基线：** 历史测试版 0.2.8。
- **0.0.12 视觉与交互参考：** 历史测试版 0.0.11。
- 版本身份、APK、源码快照和测试反馈均按原软件版本保存，不互相覆盖。

## 归档规则

- 每个软件版本只保留一个 APK；APK、SHA-256 sidecar、完整源码快照和测试记录均须在本仓库中可查。
- 同版本重复构建不新增 APK 或源码副本；Build/Job/Artifact 只作为来源字段。
- APK 备份不等于公开发行；目前没有已确认的外部发行版。
- 版本来源和机器可读状态以 [manifest.json](manifest.json) 为准；源码目录以 [源码快照导航](source-code/README.md) 为准；具体反馈以对应 `fixes/*_TEST_RECORD.md` 为准。

### 0.0.14 归档与最新验证状态（更新于 2026-12-28）

唯一测试 APK 与 SHA-256 sidecar 已保存至 `insurance/`，SHA-256 校验通过，来源为 Bitrise Build #6。已从构建日志提取并核验精确源码提交 `713c03c3b73c9e1246485ed491c579e550f5d3e6`，Android tree SHA `fa2830e5fe45676cb7017e0b2456a58552fd7203`（108 个文件）已按原始 Git tree 归档；实机安装结果待确认。


GitHub Actions [Run #3](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52192976419) 已对 `main` 完成整体验证：桥接工具 9 项测试通过；Android 单元测试 141 项全部通过（0 失败、0 错误、0 跳过）；Android Instrumentation 测试 APK 成功编译（未在设备/模拟器执行）；Lint 0 error、187 warning；Debug APK 构建成功。构建 APK 二进制元数据已读取，确认包名 `dev.feiyu.faar`、versionName `0.0.14`、versionCode `9`。本次运行产物 SHA-256 为 `0bce759a824cb10299d3788e3968c6df48f2ea82b92021c1b47c7ca75ada0f89`，仅为 1 天保留期的验证 artifact；为遵守每个软件版本只保留一个 APK 的规则，继续保留已在仓库长期归档、校验通过的 Bitrise Build #6 唯一 APK（SHA-256 `4d322b4dcf496cee7c50eef004aefb6484cdcef3f399ad444f778095c1efa417`），不另存第二份 APK。对比来源后，应用运行时代码与 0.0.14 已归档源码快照一致；本次来源只在测试源码注释/说明及工程路径整理方面有变化。实机安装仍待确认。


### 0.0.15 最终 APK 归档与验证状态（2026-12-29）

- 唯一 APK 已保存至 `insurance/Android-AI-Access-0.0.15-test.apk`，SHA-256 sidecar 同目录；大小 67,724,928 bytes，SHA-256 `ba41e8fdc5315d8d9bfda06963e61f2d173c259ee981202d2c79bfaf9017d22c`。
- 最终构建来源为 `a5864935872040858daebfa33e6f0971ad89df8f`；Android tree SHA `4b63dfae98e0570665867522a3a360d1d1674cee`，109 个文件、135 个路径。
- GitHub Actions Run #5：9 项桥接测试、141 项 Android 单元测试通过；Lint 0 error、187 warning；APK 构建和 artifact 上传通过。
- Android 16 模拟器 Run #28：166 项单元测试通过；Lint 0 error、150 warning；安装/启动、MediaProjection 授权、H.264/JPEG 预览、本机 OCR（18 个文字块）、16 项控制中心 UI 检查通过，崩溃日志缓冲区为空。
- **证据边界：**Run #28 使用提交 `70a2ec09...`、Android tree SHA `efdadffb...` 和另一 APK（SHA-256 `b08a7fe7...`）。最终 APK 来自提交 `a586493...`、Android tree SHA `4b63dfae...`；两套 Android 源码有 43 个文件路径内容不同，故 Run #28 不能当作最终 APK 的同一源码/二进制验收。最终 APK 模拟器等价验证与实机验收仍待确认。
- 最终源码中的 `ProjectionService.kt` 与 0.0.14 源码快照相同；不能据 Run #28 较早源码的投屏通过结果，宣称最终 APK 已修复长时间采集退出问题。
- 归档工作流 [Run #3](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52271536591) 已成功完成最终 APK 下载和 APK/源码快照校验步骤。详见 [测试记录](../fixes/0.0.15_TEST_RECORD.md) 与 [开发/模拟器记录](../fixes/0.0.15_DEVELOPMENT_RECORD.md)。
