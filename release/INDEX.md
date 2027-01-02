# 软件版本归档索引

> 本目录保存软件版本台账、机器可读 manifest 和不可变源码快照；APK 本体位于 `insurance/`。内部测试版使用 `0.0.x`，内部正式验证版使用 `0.x.0`，公开发行版使用 `vX.Y.Z`。`0.0.22`、`0.2.0` 与 `v1.0.0` 是同一功能版本的测试、内部正式验证和公开发行阶段身份。v1.0.0 已完成正式签名 Release 构建，APK、SHA-256 和精确源码快照已在本仓库归档；GitHub Releases 页面状态以实际 Release/Tag 为准。当前最新内部测试迭代为 `0.0.24`，它基于 `0.0.23`，是独立测试迭代，不改变 `0.0.22` / `0.2.0` / `v1.0.0` 的阶段映射。详见 [版本编号规范](VERSIONING.md)。

## 版本身份关系与发行状态

| 阶段 | 版本标识 | 功能关系 | 当前归档/发行状态 |
|---|---|---|---|
| 内部测试（基线） | `0.0.22` | 与 0.2.0 / v1.0.0 同一功能基线 | APK、SHA-256、138 文件源码快照及测试记录已归档 |
| 内部测试（最新迭代） | `0.0.24` | 基于 0.0.23 的独立测试迭代 | APK、SHA-256、139 文件源码快照及测试记录已归档；真实模型图片请求、模拟器和实机未执行 |
| 内部正式验证 | `0.2.0` | 与 0.0.22 同一功能基线 | APK、SHA-256、138 文件源码快照已归档；仅构建并核验 APK 身份，其他测试未执行 |
| 公开发行 | `v1.0.0` | 与 0.0.22 / 0.2.0 同一功能基线 | 正式签名 Release APK 已构建并归档；CI 与签名验证通过；Instrumentation runner、模拟器和实机未执行；GitHub Release/Tag 待创建 |

0.0.22 与 0.2.0 的内部阶段记录独立保留，不覆盖旧 APK 或历史测试结论。未来公开发行必须重新构建，使用正式发行签名，并将 APK 内 `versionName` 设置为对应公开版本号；不得将内部 APK 复制改名作为公开发行包。目前尚未创建公开发行 Release/Tag，也未公开分发。

### v1.0.0 公开发行归档

- APK：[`Android-AI-Access-1.0.0-public.apk`](../insurance/Android-AI-Access-1.0.0-public.apk)；65,088,595 bytes。
- SHA-256：`86c15110e644df44d9969bda1b7e5e5a38d66b340a408bb86bd81ef007a0502f`；[sidecar](../insurance/Android-AI-Access-1.0.0-public.sha256)。
- APK 身份：package `dev.feiyu.faar`；versionName `1.0.0`；versionCode `20`。
- 签名：alias `aa-release`；RSA 3072；APK Signature Scheme v2 验证通过；证书 SHA-256 `08edb82047684e2e20052b4445f8a442bb4be638ee386ffcadabb3f9629670cd`。
- 源码：[`public-release/1.0.0/`](source-code/public-release/1.0.0/README.md)；138 文件；功能基线 commit `99f8b0430805072ccec95a7e36eeb1c9e84a4d2a`，基线 Android tree SHA `5bd66031c2721bcd7816a9b11c18447a99c7e855`；发行快照 Android tree SHA `4547811602d56e05fb2e93792143a78bfeaf2fb4`。
- CI：[Run 53110611234](https://github.com/ywyh9742/Android-AI-Access/actions/runs/53110611234)，Attempt 4；Release 构建、JVM 单测、Release Lint、Instrumentation APK 编译及签名验证通过。Instrumentation runner、模拟器和 Redmi K80 / Android 16 实机未执行。
- 仓库归档提交：`922cdfc8ca900a1fc1f324d40fa5d5eb8fb533fb`。GitHub Release/Tag 仍待创建；不得将仓库归档误写为 Releases 已发布。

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
| **0.0.15** | [唯一归档 APK](../insurance/Android-AI-Access-0.0.15-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.15-test.sha256)（67,675,860 bytes；2dd15c77…） | [精确源码快照](source-code/test-version/0.0.15/README.md) | 已完成 Redmi K80 / Android 16 实机测试：部分面板内容缺失，Android 无障碍无法正常使用；实机验收未通过。自动化与 Android 16 模拟器检查通过项见 [测试记录](../fixes/0.0.15_TEST_RECORD.md)。 |
| **0.0.16** | [唯一 APK](../insurance/Android-AI-Access-0.0.16-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.16-test.sha256)（67,692,244 bytes） | [精确源码快照](source-code/test-version/0.0.16/README.md) | Run 52450310315 自动化验证通过；Redmi K80 / Android 16 实机反馈：板块错误、特定情况下 UI 消失、屏幕识别不可用，实机验收未通过。详见 [测试记录](../fixes/0.0.16_TEST_RECORD.md)。 |
| **0.0.17** | [唯一归档 APK](../insurance/Android-AI-Access-0.0.17-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.17-test.sha256)（67,757,816 bytes；a599b49c…） | [精确源码快照](source-code/test-version/0.0.17/README.md) | Run 52489435086：171 项 JVM 测试、Lint 与 APK 构建通过；模拟器矩阵未执行；Redmi K80 / Android 16 用户实测未通过：屏幕识别无法打开，诊断/复制/反馈/状态面板存在问题。详见 [测试记录](../fixes/0.0.17_TEST_RECORD.md)。 |
| **0.0.18** | [唯一 APK](../insurance/Android-AI-Access-0.0.18-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.18-test.sha256)（67,790,588 bytes；3e23beeb…） | [精确源码快照](source-code/test-version/0.0.18/README.md) | Run 52502313052：桥接 9 项、JVM 176 项、Lint 与 APK 构建通过；模拟器矩阵失败；Redmi K80 / Android 16 实测反馈界面仍有错误、屏幕识别不可用。详见 [测试记录](../fixes/0.0.18_TEST_RECORD.md)。 |
| **0.0.19** | [唯一 APK](../insurance/Android-AI-Access-0.0.19-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.19-test.sha256)（67790588 bytes；0b303b9bf253…） | [精确源码快照](source-code/test-version/0.0.19/README.md) | Run 52528902665：桥接 9 项、JVM 177 项、Lint 与 APK 构建通过；模拟器诊断失败（uiautomator dump 超时）；Redmi K80 实机待测。详见 [测试记录](../fixes/0.0.19_TEST_RECORD.md)。 |
| **0.0.20** | [唯一 APK](../insurance/Android-AI-Access-0.0.20-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.20-test.sha256)（67,806,972 bytes；72275fcc0060…） | [精确源码快照](source-code/test-version/0.0.20/README.md) | Run 52680098560：桥接 9 项、JVM 182 项、Lint 与 APK 构建通过；API 29/34/36 模拟器矩阵失败；Redmi K80 / Android 16 用户实测反馈界面仍有一些优化问题（具体项待补充）。详见 [测试记录](../fixes/0.0.20_TEST_RECORD.md)。 |
| **0.0.21** | [原始测试 APK](../insurance/Android-AI-Access-0.0.21-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.21-test.sha256)（67,823,356 bytes） | [原始源码快照](source-code/test-version/0.0.21/README.md) | 与 0.1.0 为同一功能版本；本行保留原始测试阶段编号、构建和反馈证据。详见 [0.0.21 测试记录](../fixes/0.0.21_TEST_RECORD.md)。 |
| **0.1.0** | [内部正式验证 APK](../insurance/Android-AI-Access-0.1.0-internal.apk) · [SHA-256](../insurance/Android-AI-Access-0.1.0-internal.sha256)（67,823,352 bytes；SHA-256 `bbe7512623e90c04…`） | [正式验证源码快照](source-code/formal-validation/0.1.0/README.md) | 与 0.0.21 是同一功能版本，仅版本标识由 `0.0.21`/16 转为 `0.1.0`/17；不是独立功能迭代。正式验证结果见 [0.1.0 测试记录](../fixes/0.1.0_TEST_RECORD.md)，原始测试证据见 [0.0.21 测试记录](../fixes/0.0.21_TEST_RECORD.md)。 |
| **0.0.22** | [唯一 APK](../insurance/Android-AI-Access-0.0.22-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.22-test.sha256)（67,954,428 bytes） | [精确源码快照](source-code/test-version/0.0.22/README.md) | Run 53075628620：桥接 9 项、JVM 236 项、Lint 与 Debug APK 构建通过；Instrumentation/模拟器/实机状态见 [测试记录](../fixes/0.0.22_TEST_RECORD.md)。 |
| **0.0.23** | [唯一 APK](../insurance/Android-AI-Access-0.0.23-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.23-test.sha256)（67,954,424 bytes） | [精确源码快照](source-code/test-version/0.0.23/README.md) | Run 53256126213：桥接 9 项、JVM 239 项、Lint、Instrumentation APK 编译、Debug APK 构建与测试签名验证通过；真实模型图片请求/模拟器/实机未执行。详见 [测试记录](../fixes/0.0.23_TEST_RECORD.md)。 |
| **0.0.24** | [唯一 APK](../insurance/Android-AI-Access-0.0.24-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.24-test.sha256)（67,954,428 bytes） | [精确源码快照](source-code/test-version/0.0.24/README.md) | Run 53279581605：桥接 9 项、JVM 240 项、Lint、Instrumentation APK 编译、Debug APK 构建与测试签名验证通过；真实模型图片请求/模拟器/实机未执行。详见 [测试记录](../fixes/0.0.24_TEST_RECORD.md)。 |
| **0.2.0** | [内部正式验证 APK](../insurance/Android-AI-Access-0.2.0-internal.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.0-internal.sha256)（67,954,424 bytes；SHA-256 9c70e59489b8c4f3…） | [正式验证源码快照](source-code/formal-validation/0.2.0/README.md) | 与 0.0.22 同一功能版本，仅版本标识由 0.0.22/18 转为 0.2.0/19；仅构建并校验 APK，其他测试未执行，设备待测。详见 [0.2.0 验证记录](../fixes/0.2.0_TEST_RECORD.md)。 |


### 0.0.19 构建与归档状态（2026-12-30）

- **归档状态：** APK、SHA-256 sidecar、120 文件精确 Android 源码快照均已实际进入本仓库文件树。
- **唯一 APK：** `insurance/Android-AI-Access-0.0.19-test.apk`；67,790,588 bytes；SHA-256 `0b303b9bf2539c9822d9e6e80098b82be8dfb831dbf74c91765e2c0f33a273dd`。
- **SHA-256 sidecar：** `insurance/Android-AI-Access-0.0.19-test.sha256`；内容与 APK SHA-256 一致。
- **精确源码快照：** `release/source-code/test-version/0.0.19/`；来源 commit `b17e7f18f8ac2fac596744a32a49e09bcaed8515`；Android tree SHA `1e8f0871ed62b8b25444a91b407aa692e5232aca`；120 个文件。
- **APK 身份：** package `dev.feiyu.faar`；versionName `0.0.19`；versionCode `14`。
- **构建来源：** GitHub Actions [Run 52528902665](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52528902665)；桥接 9 项、JVM 177 项、Lint、Instrumentation APK 编译与 Debug APK 构建通过；Instrumentation runner 未执行。
- **模拟器：** Pixel 2/API 29、Pixel 6/API 34、Pixel 8/API 36 诊断均因 `uiautomator dump` 超时失败；这不构成应用功能通过或失败的证据。
- **实机：** Redmi K80 / Android 16 待用户安装实测；屏幕识别等设备能力尚未验收。
- **归档流程：** GitHub Actions [归档任务](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52629603046)完成；文件路径、APK 大小、sidecar、源码快照和版本文档已在目标工作区复核。

## 设计继承关系

- **0.0.12 面板结构基线：** 历史测试版 0.2.8。
- **0.0.12 视觉与交互参考：** 历史测试版 0.0.11。
- 版本身份、APK、源码快照和测试反馈均按原软件版本保存，不互相覆盖。

## 归档规则

- 每个软件版本只保留一个 APK；APK、SHA-256 sidecar、完整源码快照和测试记录均须在本仓库中可查。
- 同版本重复构建不新增 APK 或源码副本；Build/Job/Artifact 只作为来源字段。
- 仓库内归档与 GitHub Releases 发布是两个独立状态。v1.0.0 的正式签名 APK、SHA-256 和源码快照已在仓库内归档；只有创建并核实 `v1.0.0` GitHub Release/Tag 后，才标记为 Releases 已发布。
- 版本来源和机器可读状态以 [manifest.json](manifest.json) 为准；源码目录以 [源码快照导航](source-code/README.md) 为准；具体反馈以对应 `fixes/*_TEST_RECORD.md` 为准。

### 0.0.14 归档与最新验证状态（更新于 2026-12-28）

唯一测试 APK 与 SHA-256 sidecar 已保存至 `insurance/`，SHA-256 校验通过，来源为 Bitrise Build #6。已从构建日志提取并核验精确源码提交 `713c03c3b73c9e1246485ed491c579e550f5d3e6`，Android tree SHA `fa2830e5fe45676cb7017e0b2456a58552fd7203`（108 个文件）已按原始 Git tree 归档；实机安装结果待确认。


GitHub Actions [Run #3](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52192976419) 已对 `main` 完成整体验证：桥接工具 9 项测试通过；Android 单元测试 141 项全部通过（0 失败、0 错误、0 跳过）；Android Instrumentation 测试 APK 成功编译（未在设备/模拟器执行）；Lint 0 error、187 warning；Debug APK 构建成功。构建 APK 二进制元数据已读取，确认包名 `dev.feiyu.faar`、versionName `0.0.14`、versionCode `9`。本次运行产物 SHA-256 为 `0bce759a824cb10299d3788e3968c6df48f2ea82b92021c1b47c7ca75ada0f89`，仅为 1 天保留期的验证 artifact；为遵守每个软件版本只保留一个 APK 的规则，继续保留已在仓库长期归档、校验通过的 Bitrise Build #6 唯一 APK（SHA-256 `4d322b4dcf496cee7c50eef004aefb6484cdcef3f399ad444f778095c1efa417`），不另存第二份 APK。对比来源后，应用运行时代码与 0.0.14 已归档源码快照一致；本次来源只在测试源码注释/说明及工程路径整理方面有变化。实机安装仍待确认。


### 0.0.15 唯一 APK 归档与验证状态（2026-12-29）

- 当前唯一归档 APK：`insurance/Android-AI-Access-0.0.15-test.apk`，大小 67,675,860 bytes；SHA-256 `2dd15c773a90e37c04db5b3f231463e0085bedd14d23b539b045c383b976155e`，与 sidecar、构建元数据一致。
- 精确源码来源：提交 `6433459bdd3172280f9c50a347b002a8aa635636`；Android tree SHA `4c7b1c68b1e694598cd55fe81f6ba045e2a79c9d`，118 个文件；快照位于 `release/source-code/test-version/0.0.15/`。
- GitHub Actions Run 52384012340：166 项 JVM 单元测试通过，Lint 0 errors / 150 warnings，Debug APK 构建与 Artifact 上传成功。
- 同一 APK/源码来源的 Android 16 模拟器验收：安装启动、控制中心 16 项 UI 检查、MediaProjection 授权与实时 JPEG 预览、中文 OCR（17 个文字块）通过。
- Redmi K80 / Android 16 实机已测试：部分面板内容缺失，Android 无障碍无法正常使用；实机验收未通过。真实 AI 模型工具端到端调用、MediaCodec 故障注入和长时间采集稳定性仍未验证。
- 详细证据见 [0.0.15 测试记录](../fixes/0.0.15_TEST_RECORD.md) 与 [开发/模拟器记录](../fixes/0.0.15_DEVELOPMENT_RECORD.md)。历史候选包及不同来源的模拟器运行记录保留在日志中，不替代当前唯一归档 APK 的身份。


### 0.0.16 构建与归档状态（更新于 2026-12-29）

- 唯一 APK：`insurance/Android-AI-Access-0.0.16-test.apk`，67,692,244 bytes；SHA-256 `710184b441c6df7482056de8d9d0f0e004ae9f03627825a2c0a032e06a738cd7`，sidecar 已归档。
- 精确源码快照：`release/source-code/test-version/0.0.16/`，来源 `3e0e164a12a53de57109f6d93f0ccad3c62a5bb8`，Android tree SHA `d9e7df8d26db0ffdfe37c97f67cef833150c2a2a`，118 个源码文件；Gradle/build 生成产物已清除。
- GitHub Actions [Run 52450310315](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52450310315)：168 项 JVM 单元测试通过，Lint 通过，Instrumentation 测试 APK 编译通过（未在设备执行），Debug APK 构建和归档成功。
- Redmi K80 / Android 16 实机已完成用户测试：板块错误、特定情况下 UI 消失、屏幕识别无法使用；实机验收未通过。具体复现步骤和根因仍待调查；不得将 CI 结果视为实机通过。
- 详见 [开发记录](../fixes/0.0.16_DEVELOPMENT_RECORD.md) 与 [测试记录](../fixes/0.0.16_TEST_RECORD.md)。


### 0.0.17 开发状态（更新于 2026-12-29）

- 内部测试版本：0.0.17；versionCode 12；基于 0.0.16 唯一源码快照继续开发。
- 主要改动：恢复大厅 AI 直聊面板和原生关闭总开关提示；修复反馈分享返回后的页面重建；屏幕识别改为控制中心内页，并增加 AVC 软件解码与 JPEG 直采降级路径。
- 自动化构建与 Pixel 2/API 29、Pixel 6/API 34、Pixel 8/API 36 多机型模拟器验证尚未执行；Redmi K80 / Android 16 后续实机复测未通过，问题与反馈详见测试记录。
- 详见 [开发记录](../fixes/0.0.17_DEVELOPMENT_RECORD.md) 与 [测试记录](../fixes/0.0.17_TEST_RECORD.md)。


### 0.0.17 构建与归档状态（最终归档核验）

- 唯一 APK：`insurance/Android-AI-Access-0.0.17-test.apk`，67,757,816 bytes；SHA-256 `a599b49c8de6e0347bbe1a82c4360545411ce8140fa830fb6dd3f397c634b0f5`。
- 精确源码快照：`release/source-code/test-version/0.0.17/`；来源 commit `dfc70ad80c52f15564dddaa294bc1c1c7376af01`；Android tree SHA `abcaa24bdfa7f4d2de71045f0d99c8e7e0d31dc2`；119 个文件。
- GitHub Actions [Run 52489435086](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52489435086)：171 项 JVM 测试通过、Lint 与 Debug APK 构建通过；Instrumentation APK 仅编译，未执行。
- Pixel 2 / Pixel 6 / Pixel 8 模拟器矩阵当时未执行；Redmi K80 / Android 16 后续用户实测未通过，问题详见 [0.0.17 测试记录](../fixes/0.0.17_TEST_RECORD.md)。上述自动化结果不等同于实机通过。

### 0.0.18 构建、归档与实机复测状态

- APK：`insurance/Android-AI-Access-0.0.18-test.apk`；67,790,588 bytes；SHA-256：`3e23beeb5e36cea329281180c846636786819b1a8e2956017cb33413fa9544c9`。
- 精确源码快照：`release/source-code/test-version/0.0.18/`；来源 commit：`0f1d68a2c25fa2626a7a65adf700586b13a5bf83`；Android tree SHA：`ceed3d01739eeebe6cd4dbec84ebb37fa61bdf3c`；120 个文件。
- GitHub Actions [Run 52502313052](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52502313052)：桥接 9 项、JVM 176 项、Lint 通过；Instrumentation APK 仅编译，未执行。
- Pixel 2/API 29、Pixel 6/API 34、Pixel 8/API 36 模拟器任务均失败；Pixel 2/6 的 UI 层级读取超时，Pixel 8 诊断脚本退出码为 1，具体原因未确认。
- Redmi K80 / Android 16 实测：界面内容仍有一些错误，屏幕识别仍不可用；日志在屏幕采集与 H.264 服务报告启动成功约 4.6 秒后再次出现应用进程启动，退出原因未确认。实机问题与日志证据见 [0.0.18 测试记录](../fixes/0.0.18_TEST_RECORD.md)。



### 0.0.20 构建与归档状态（更新于 2026-12-30）

- 唯一 APK：`insurance/Android-AI-Access-0.0.20-test.apk`；67,806,972 bytes；SHA-256 `72275fcc006029d843c6d66d4984d33ebc15d774d1fce2246f340d7b6e7e148a`。
- SHA-256 sidecar：`insurance/Android-AI-Access-0.0.20-test.sha256`。
- 精确源码快照：`release/source-code/test-version/0.0.20/`；来源 commit `936e60d7f86ae32c25cd929f66f42b85b22b0774`；Android tree SHA `3b1557cd3f0c4e98a908ecc8f2ecdf6cbcd051c6`；120 个文件。
- GitHub Actions Run 52680098560：桥接工具 9 项、JVM 182 项测试通过，Lint 与 Debug APK 构建通过；Instrumentation APK 已编译、未由 instrumentation runner 执行。
- Pixel 2/API 29、Pixel 6/API 34、Pixel 8/API 36 模拟器矩阵失败；模拟器诊断不替代实机验收。
- Redmi K80 / Android 16 用户实测反馈：界面仍有一些需要优化的问题；具体页面和复现步骤尚未提供，不推断其他功能结论。详见 [0.0.20 测试记录](../fixes/0.0.20_TEST_RECORD.md)。
