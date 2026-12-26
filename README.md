# Android AI Access

一款将 AI 接入 Android 设备的软件，让 AI 在用户授权范围内理解手机界面并调用受控的 Android 原生能力。项目仍在开发与测试中，实际能力以当前源码、版本总表和实测记录为准。

---

# 项目总入口与工作规范

> **唯一项目入口。** 每次接手先读本文，核对 `trunk` 的 HEAD 和文件树，再按任务打开专项文档。仓库状态、版本身份、源码来源、测试证据和待办必须保存在仓库文件中；不要依赖聊天记录或猜测。

本文是仓库唯一项目入口，也是 AI 接手项目时必须首先阅读的工作规范。持续工作记录见 [WORK-LOG.md](WORK-LOG.md)，详细执行清单见 [AI 工作规则](index/AGENTS.md)。

## 1. 项目与架构

> 当前唯一活动开发主线为 `trunk`。GitHub 默认分支仍为 `main`；`main` 与 `trunk` 应保持同一提交，不得独立开发。未经用户明确要求，不得切换默认分支、移动或删除任何分支。原始旧主干保存在 `archive/mainline-pre-unification-2026-12-26`。

Android AI Access 将经过选择、授权和限制的 Android 原生能力提供给 AI。AI 负责理解与推理；本项目负责能力适配、权限检查、授权、执行和反馈。它不是无限制远控工具，也不依赖特定 Agent 平台。

```text
Android API → Kotlin 能力适配器 → 原生能力总线/运行策略
           → AI 运行时或授权客户端 → 权限、确认、审计、撤销
```

模型连接≠设备授权；系统权限≠功能正在运行；设计文档≠功能已实现。外部客户端不能自行授予 Android 权限。用户授权、数据外发同意、操作确认和撤销是不同边界。

## 2. 不可违反的工作规则

- **先核验：** 检查当前分支、Git 文件树、目标文件、依赖、调用方、测试及相关配置；以当前仓库为准。
- **保护可运行代码：** 只做必要修改；不做无关重构、批量改名、包名/Gradle source set 调整或行为变更。
- **禁止擅自删除：** 删除文件、目录、代码、功能、页面、分支、标签、发布/构建记录或历史证据前，先列明对象与原因并取得维护者明确同意。
- **禁止擅自操作分支：** 未经用户明确要求，不得创建、删除、重命名、切换或重分类任何分支；不得以隔离工作、方便操作或自动化为由新建分支。默认只在现有 `trunk` 工作。
- **移动先检查：** 核对依赖、引用、构建/CI 路径和文档链接；移动、改名后修复引用及索引。
- **不猜、不伪报：** 未核实标为未知/待验证；只报告实际执行的测试、构建、模拟器或实机验证。
- **用户实测反馈口径：** 用户实际使用后给出的内容就是该版本实测结果；按原意记录，不扩大或弱化结论。CI、模拟器和用户实测分别记录。
- **仓库内完整归档：** 每个保留版本的唯一 APK、SHA-256、对应完整源码快照和测试记录必须实际存放在本仓库 Git 文件树中。Release 资产、CI Artifact、外部链接或 commit 引用仅作来源证据，不算仓库内归档本体。
- **版本号规则：** 所有内部版本统一按测试版管理，新测试序列使用 `0.0.x`；`0.1.0`、`0.2.0` 仅为历史测试编号占位。真正对外发行才使用带小写 `v` 前缀的独立编号。详见 [版本编号规范](release/VERSIONING.md)。
- **不建立构建档案：** 归档只按软件版本组织；不得为 CI Build、Job、Artifact 或流水线运行建立独立版本目录、文件或台账。
- **分类准确：** 活动 Android 工程位于 `experiments/android/`；仓库级配置位于 `config/`；独立工具位于 `experiments/development-and-testing/`。
- **安全优先：** 不绕过 Android 权限、沙箱、蓝牙配对/加密或厂商限制；密钥、令牌、凭据和个人数据不得进入仓库或日志；失败、超时或结果未知的操作不可盲目重放。
- **文档闭环：** 修改后检查权威来源、重复说明、过期状态、相对链接和索引；同一事实只维护一份权威记录，其他文档链接过去。
- **每次工作留痕：** 每次实际仓库工作结束，在 `WORK-LOG.md` 记录目标、改动、实际验证、未完成事项和提交 SHA。未执行的验证必须写明“未执行”。
- **日志防膨胀：** 主日志只保留最近 20 条任务记录；更早记录按年份原样迁入 `index/history/work-logs/`。

## 3. 固定仓库目录

以下七个顶层业务目录名称、数量和位置固定，不得新增、删除、改名或挪动：

| 路径 | 用途 |
|---|---|
| `config/` | 仓库级配置、CI 与构建环境 |
| `experiments/` | Android 工程、独立开发测试工具、研究与实验资料 |
| `fixes/` | 审计、缺陷调查、修复与实测记录 |
| `index/` | 项目导航、架构、状态、规则与索引 |
| `insurance/` | APK 备份、校验、恢复与证据 |
| `release/` | 软件版本、版本清单与不可变源码快照 |
| `trash/` | 经确认无效、废弃或待清理的内容 |

根目录唯一项目入口为 `README.md`；`WORK-LOG.md` 仅是持续工作日志。`.github/` 是 GitHub 平台配置，不属于业务目录。

## 4. 专项文档导航

- AI 工作规则：[index/AGENTS.md](index/AGENTS.md)
- 按任务快速查找：[index/QUICK-FIND.md](index/QUICK-FIND.md)
- 文件目录与关键路径：[index/FILE-CATALOG.md](index/FILE-CATALOG.md)
- 仓库组织规范：[index/history/docs/REPOSITORY-ORGANIZATION.md](index/history/docs/REPOSITORY-ORGANIZATION.md)
- 产品目标：[index/PRODUCT_VISION.md](index/PRODUCT_VISION.md)
- 架构、页面归属与权限：[index/ANDROID_AI_ACCESS_SYSTEM_MAP.md](index/ANDROID_AI_ACCESS_SYSTEM_MAP.md)
- 实现状态盘点：[index/IMPLEMENTATION_STATUS.md](index/IMPLEMENTATION_STATUS.md)（历史工程快照，不替代当前版本验证）
- Android 工程结构：[experiments/android/STRUCTURE.md](experiments/android/STRUCTURE.md)
- 构建与验证：[experiments/android/BUILDING.md](experiments/android/BUILDING.md)
- 本地客户端协议：[experiments/android/PROTOCOL.md](experiments/android/PROTOCOL.md)
- 版本总表与 APK 状态：[release/INDEX.md](release/INDEX.md)
- 版本编号规范：[release/VERSIONING.md](release/VERSIONING.md)
- APK 备份与校验：[insurance/README.md](insurance/README.md)
- 缺陷与实测专题：[fixes/README.md](fixes/README.md)
- 研究与独立工具：[experiments/README.md](experiments/README.md)
- 工作日志：[WORK-LOG.md](WORK-LOG.md)

历史源码快照仅供追溯；与当前内容冲突时，以 `trunk` 当前源码、配置和版本权威记录为准。

## 5. 标准工作流程

1. 阅读本文及 [AI 工作规则](index/AGENTS.md)，核对 `trunk` 当前 HEAD 和文件树。
2. 阅读目标文件及其依赖、调用方、测试、协议和配置。
3. 定位根因，确定最小修改与验证方案。
4. 只改必要内容，保留无关且正常工作的代码。
5. 执行匹配的验证；检查差异、路径、链接、索引、敏感信息和意外变更。
6. 重新读取每个修改过的文件，核对内容与实际仓库一致。
7. 追加工作日志；新增/移动/改名文件时同步更新文件目录和快速查找。
8. 提交后核对 commit SHA、分支 HEAD 和实际文件内容。
9. 汇报改动、未改内容、实际验证及未验证事项。

## 6. 验证入口

在仓库根目录执行完整验证：

```sh
./experiments/android/ci/run-local-validation.sh
```

脚本覆盖 Python 分析桥测试、Android JVM 单测、Lint 和 Debug APK 组装。也可在 `experiments/android/` 下按需运行：

```sh
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

构建/单测/Lint 不等于实机验证。蓝牙外设、MediaProjection、无障碍交互、OEM 兼容性及端到端 AI 控制仍需相应环境实测。

**原则：先核验再判断；最小修改；修改后复读；持续记录；不以整理为由破坏工程。**
