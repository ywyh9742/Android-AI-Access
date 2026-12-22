# AI 工作总入口｜Android AI Access

> **唯一首要入口。** 每次接手先读本文、核对目标分支（默认 `main`；在功能分支工作时以用户指定分支为准）；再按任务打开专项文档。不要依赖聊天记录、旧记忆或猜测。

## 1. 项目与架构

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
- **移动先检查：** 核对依赖、引用、构建/CI 路径和文档链接；移动、改名后修复引用及索引。
- **不猜、不伪报：** 未核实标为未知/待验证；只报告实际执行的测试、构建、模拟器或实机验证。
- **分类准确：** 完整 Android Gradle 工程归 `development/android/`；仓库级配置归 `config/`；独立辅助工具归 `tools/`。工程含配置文件不等于工程属于配置目录。区分源码、测试、构建产物、来源记录、实验、修复和索引；APK≠源码，Buildkite 编号≠应用版本。
- **实现状态有证据：** 研究/规划不能证明已实现；以当前源码、测试和可复核运行结果判定。状态区分：已实现、部分实现、需配置、需权限、运行中、不可用、计划中。类名、界面标签、设计稿和路线图不能单独作为证据。
- **安全优先：** 不绕过 Android 权限、沙箱、蓝牙配对/加密或厂商限制；屏幕采集、数据外发和高影响操作遵守授权/确认机制。密钥、令牌、凭据和个人数据不得进入仓库、日志或报告；本地配对桥接端口不得暴露公网/局域网；协议变更同时检查 Android 端与客户端；失败、超时或结果未知的操作不可盲目重放。
- **持续维护：** 工作时检查相关文档、索引、死链、过期说明和目录归属；确认问题后小范围修正，不制造无意义分类或重构。
- **每次工作留痕：** 每次实际仓库工作结束，在根目录 `WORK-LOG.md` 末尾追加日期、目标、改动路径、验证结果、待办/风险和提交 SHA。只追加、不覆盖；未执行的验证写明“未执行”。纯问答且无仓库操作不必记录。发现重要待办可记录，但不可写成已修复。
- **任务收尾必须整理，不只是追加：** 每次任务完成后，检查日志是否重复/含糊，更新受影响的权威文档与索引，清理过期状态但保留必要历史；记录写短、写事实，不复制整段聊天或大段命令输出。当前状态只保留一份权威来源，其他文档链接过去。
- **日志防膨胀：** `WORK-LOG.md` 只保留最近 20 条任务记录；超过 20 条时，将更早记录原样迁入 `index/history/work-logs/WORK-LOG-YYYY.md`（按年份归档），并在主日志保留归档链接。归档只移动、不丢弃、不改写事实。按主题合并重复说明，不能合并掉不同任务的提交号或验证证据。

## 3. 仓库目录

| 路径 | 用途 |
|---|---|
| `development/android/` | 完整 Android 工程：源码、资源、Manifest、Gradle、测试、脚本、文档 |
| `config/` | 仓库级构建、CI、维护配置 |
| `tools/` | 独立开发、分析、客户端工具 |
| `experiments/` | 研究与实验方案（不代表已实现） |
| `fixes/` | 审计、缺陷分析与修复记录 |
| `index/` | 入口、架构、状态、规则、文件索引 |
| `insurance/` | 重要产物与完整性证据 |
| `release/` | 构建来源、版本和发行追溯 |


测试先统一视为“测试”类；确有需要再细分，不为图示改动真实目录。

## 4. 专项文档导航

- **APK 安装包自动发布/归档流程：** [Release 归档索引](release/INDEX.md)（日常自动流程、手动补档入口、校验标准与下载路径）。

- 全仓库工作指南：[index/WORKING-GUIDE.md](index/WORKING-GUIDE.md)
- 架构、页面归属与权限：[系统地图](index/ANDROID_AI_ACCESS_SYSTEM_MAP.md)
- 功能实现情况：[实现状态](index/IMPLEMENTATION_STATUS.md)
- 产品目标：[产品定义](index/PRODUCT_VISION.md)
- Android 工程结构与测试：[STRUCTURE.md](development/android/STRUCTURE.md)
- 构建、测试、CI：[BUILDING.md](development/android/BUILDING.md)
- 本地视频、帧与命令桥：[PROTOCOL.md](development/android/PROTOCOL.md)
- 文件用途与路径：[文件目录](index/FILE-CATALOG.md)
- 目录、分支、配置约定：[仓库组织规范](index/history/docs/REPOSITORY-ORGANIZATION.md)
- 研究与工具：[experiments](experiments/README.md)、[tools](tools/README.md)
- APK 与构建追溯：[release](release/INDEX.md)
- 每次工作记录：[WORK-LOG.md](WORK-LOG.md)

历史快照仅供追溯；与当前内容冲突时，以当前 `main` 的文件树、源码和配置为准。

## 5. 标准工作流程

1. 阅读本文，明确任务范围和不可触碰边界。
2. 核对目标分支（默认 `main`）、文件树和目标路径。
3. 阅读目标文件及其依赖、调用方、测试、协议和配置。
4. 定位根因，确定最小修改与验证方案。
5. 只改必要内容，保留无关且正常工作的代码。
6. 执行匹配的测试；检查差异、路径、链接、索引、敏感信息和意外变更。
7. 追加 `WORK-LOG.md`；新增/移动/改名文件时同步更新两个索引。
8. 提交后核对 commit SHA、分支 HEAD 和实际文件内容。
9. 汇报改动、未改内容、实际验证及未验证事项。

## 6. 验证入口

在仓库根目录执行完整验证：

```sh
./development/android/ci/run-local-validation.sh
```

脚本覆盖 Python 分析桥测试、Android JVM 单测、Lint 和 Debug APK 组装。也可在 `development/android/` 下按需运行：

```sh
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

构建/单测/Lint不等于实机验证。蓝牙外设、MediaProjection、无障碍交互、OEM 兼容性及端到端 AI 控制仍需相应环境实测。

## 7. 信息可信顺序

## 8. APK 安装包自动上传与归档

- **默认全自动：** 只需将应用源码提交到 `main`、`fix/android-theme-resource-linking` 或 `feature/0.2.5-ui-permissions-chat`。Buildkite 完成 Python 单测、Android 单测、Lint 和 Debug APK 构建后，成功构建会自动创建独立不可变的 `v版本-test-build-构建编号` Release，上传 APK、`BUILD-INFO.txt`、`SHA256SUMS`，再将同一 APK 镜像到 `insurance/Build-NNN-app-debug.apk` 并更新 manifest；镜像提交必须基于最新目标分支 rebase，避免并发构建 push 冲突。纯文档/索引提交会跳过 Android 构建和 APK 发布；只有 Android 工程、分析桥或 Buildkite CI 配置变更才触发该流程。日常不需要手动下载、上传或重新触发归档。新增长期发布分支时，应同步把该分支加入 `config/.buildkite/pipeline.yml` 的发布分支条件；未加入的临时分支不会自动发布测试 Release。
- **失败不冒充成功：** 测试/构建失败时不发布；上传、摘要核验或镜像失败时 Buildkite 应失败，检查日志后再处理。Buildkite Artifact、Release asset、Git tree 普通文件是不同存储位置。禁止多个 Buildkite 构建共用可变的 `v版本-test` tag；Release 资产只能在 Build 编号、提交和 SHA-256 全部一致时幂等复用，禁止删除或替换旧附件。
- **手动补档：** 只有历史构建、既有 Release 或自动通道异常时才用 Buildkite 的 archive-only 环境变量入口；它在 Docker/Gradle 之前退出，不重新编译。当前历史 Buildkite 下载脚本仅内置已核实的 #70、#187；Release 镜像脚本按 tag 读取既有测试 Release。所需 Secret 由 Buildkite 管理，禁止写进仓库或聊天。
- **安装与上传分离：** 归档不等于安装，不会自动把 APK 安装到手机。APK 字节只有在 SHA-256 校验并进入 Git tree 后才算归档；同名不同摘要必须拒绝覆盖。详见 [Release 归档索引](release/INDEX.md) 与 [insurance 归档说明](insurance/README.md)。


目标分支源码/配置与文件树 → 可重复测试、构建日志和运行证据 → [实现状态](index/IMPLEMENTATION_STATUS.md) → 架构、协议、构建文档 → 产品愿景、实验、历史快照和聊天记录。

**原则：先核验再判断；最小修改；持续记录；不以整理为由破坏工程。**
