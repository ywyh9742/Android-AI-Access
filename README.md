# Android AI Access

一款将 AI 接入 Android 设备的软件，让 AI 在用户授权范围内理解手机界面并调用受控的 Android 原生能力。项目仍在开发与测试中，实际能力以当前源码、版本总表和实测记录为准。

---

# 唯一项目入口与完整工作规则

> **本文是仓库唯一权威规则。** 每次接手任何仓库任务，先完整阅读本文，再核对 `trunk` 当前 HEAD、Git 文件树和任务涉及的专项资料。规则不再拆分到其他规则文档；其他文档不得复制或另行解释本页规则。

持续工作经过见 [WORK-LOG.md](WORK-LOG.md)。按任务查找资料见 [快速查找](index/QUICK-FIND.md)。关键路径见 [文件目录](index/FILE-CATALOG.md)。

## 1. 项目与架构边界

当前唯一活动开发主线为 `trunk`。GitHub 默认分支仍为 `main`；原始旧主干保存在 `archive/mainline-pre-unification-2026-12-26`。**主干线及其全部分支结构属于强制不可变资产**：现有分支的数量、名称、层级/用途、指向关系及主干关系均不得更改。任何人或自动化流程均不得创建、删除、重命名、切换、移动、合并、拆分、重分类分支，不得改写分支指向、同步/替换主干或修改默认分支。不得以开发隔离、修复、整理、清理、自动化或其他理由绕过。只有用户明确撤销或修改本条保护规则后，才可重新评估相关操作；在此之前一律视为禁止。

Android AI Access 将经过选择、授权和限制的 Android 原生能力提供给 AI。AI 负责理解与推理；项目负责能力适配、权限检查、授权、执行和反馈。模型连接不等于设备授权；系统权限不等于功能正在运行；设计文档不等于功能已实现。外部客户端不能自行授予 Android 权限。

```text
Android API → Kotlin 能力适配器 → 原生能力总线/运行策略
           → AI 运行时或授权客户端 → 权限、确认、审计、撤销
```

## 2. 不可违反的工作规则

### 仓库与分支
- 固定七个顶层业务目录的名称、数量和位置，不得新增、删除、改名或挪动：`config/`、`experiments/`、`fixes/`、`index/`、`insurance/`、`release/`、`trash/`。`.github/` 是 GitHub 平台配置，不属于业务目录。
- 根目录唯一项目入口为本文件 `README.md`；`WORK-LOG.md` 只记录工作经过。
- **主干线分支结构强制锁定且不可修改**：不得改变现有分支的数量、名称、层级/用途、分支指向、主干关系或默认分支；不得创建、删除、重命名、切换、移动、合并、拆分、重分类分支，也不得同步/替换主干或改写 ref。任何任务、脚本、自动化和整理流程都不得绕过此限制。只有用户明确撤销或修改本条保护规则后，才可重新评估；在此之前一律禁止。默认只在现有 `trunk` 上工作。
- 删除文件、目录、代码、功能、页面、分支、标签、发布/构建记录或历史证据前，必须先列明对象和原因并取得用户明确同意。

### 执行与验证
- 开始前核对当前分支、HEAD、Git 文件树、目标文件、依赖、调用方、测试及相关配置；以仓库当前事实为准，不凭聊天记忆或旧索引猜测。
- 先理解现有实现和约束，只做完成任务所需的最小修改；不做无关重构、批量改名或行为变更。
- 移动或改名之前，检查所有代码引用、构建/CI 路径、脚本和文档链接；完成后修复引用。
- 不猜测、不伪报。未知内容明确标记待核实；只报告真实执行的测试、构建、模拟器或实机验证。
- 用户实测反馈按原意记录，不扩大或弱化结论。CI、模拟器、实机和用户实测分别记录，不能互相替代。
- 不绕过 Android 权限、沙箱、蓝牙配对/加密或厂商限制；密钥、令牌、凭据和个人数据不得进入仓库或日志；失败、超时或结果未知的操作不可盲目重放。

### 版本与归档
- 所有内部版本统一按测试版管理，新测试序列使用 `0.0.x`；`0.1.0`、`0.2.0` 仅为历史测试编号占位。
- 历史 APK 内嵌 versionName/versionCode 和原始身份不得因分类调整而重写。真正对外发行才使用独立的 `vX.Y.Z`。
- CI Build、Job、Artifact、commit SHA、分支名均不是软件版本号。归档按软件版本组织，同一软件版本只保留一个最终 APK。
- 每个已归档版本的 APK、SHA-256、对应完整源码快照和测试记录，必须在本仓库中可查。外部 Release 资产、CI Artifact、下载链接或 commit 引用只能作为来源证据，不能代替仓库内归档。
- APK 归档仅用于备份、还原和查找，不自动创建 GitHub Release、Tag 或额外构建档案。
- 版本状态以 [版本总表](release/INDEX.md) 为准，机器可读版本数据以 [manifest](release/manifest.json) 为准，编号细则见 [版本编号规范](release/VERSIONING.md)。

### 文档与记录
- 本 README 是唯一权威规则来源。不得另建平行规则文档，不得在其他文档复制整段规则、分支纪律、版本规则或操作流程。
- 专项文档只记录其领域独有的事实、数据、设计或操作细节；如需引用规则，只链接本 README，不重新表述规则。
- 索引只负责导航；工作日志只记录已发生的工作；版本总表只维护版本状态；manifest 只维护机器可读数据。
- 修改文档后检查事实是否过期、重复内容、相对链接和索引；重新读取每个修改过的文件，确认实际内容正确。
- 每次实际仓库工作结束，在 `WORK-LOG.md` 记录目标、改动、实际验证、未完成事项和提交 SHA。未执行的验证明确写“未执行”。
- 主工作日志最多保留最近 20 条；更早记录按年份原文迁入 `index/history/work-logs/`。

## 3. 固定目录职责

| 路径 | 用途 |
|---|---|
| `config/` | 仓库级配置、CI 与构建环境 |
| `experiments/` | 唯一活动 Android 工程、独立开发测试工具、研究与实验资料 |
| `fixes/` | 缺陷调查、审计、修复与版本实测记录 |
| `index/` | 导航、架构、状态和关键路径索引，不另设平行规则 |
| `insurance/` | APK 备份、校验、恢复与证据 |
| `release/` | 软件版本、版本清单与不可变源码快照 |
| `trash/` | 经确认无效、废弃或待清理的内容 |

活动 Android 工程位于 `experiments/android/`；独立 APK 分析工具位于 `experiments/development-and-testing/`；仓库级 CI 配置位于 `config/`。

## 4. 专项资料入口

- 产品定位：[PRODUCT_VISION.md](index/PRODUCT_VISION.md)
- 系统架构与权限边界：[ANDROID_AI_ACCESS_SYSTEM_MAP.md](index/ANDROID_AI_ACCESS_SYSTEM_MAP.md)
- 历史实现能力盘点：[IMPLEMENTATION_STATUS.md](index/IMPLEMENTATION_STATUS.md)
- Android 工程结构：[STRUCTURE.md](experiments/android/STRUCTURE.md)
- 构建与验证：[BUILDING.md](experiments/android/BUILDING.md)
- 本地客户端协议：[PROTOCOL.md](experiments/android/PROTOCOL.md)
- 版本总表：[release/INDEX.md](release/INDEX.md)
- 版本编号：[release/VERSIONING.md](release/VERSIONING.md)
- APK 保险归档：[insurance/README.md](insurance/README.md)
- 缺陷与实测专题：[fixes/README.md](fixes/README.md)
- 研发工作区：[experiments/README.md](experiments/README.md)
- 配置文件导航：[config/README.md](config/README.md)
- 工作日志：[WORK-LOG.md](WORK-LOG.md)

## 5. 标准工作闭环

1. 完整阅读本 README；核对当前 `trunk` HEAD、文件树和工作区状态。
2. 阅读任务直接涉及的专项资料、源码、调用方、测试和配置。
3. 明确根因、最小修改范围和必要验证，不扩大任务范围。
4. 修改后检查差异、依赖、路径、链接、索引、敏感信息及意外变更。
5. 重新读取所有修改过的文件，逐项确认写入内容。
6. 只执行与任务匹配且获准的验证；未执行的验证如实标注。
7. 更新必要索引和工作日志；提交后核对 SHA、分支 HEAD 与实际文件内容。
8. 汇报真实完成项、验证结果和未完成事项。

在仓库根目录执行完整 Android 验证：

```sh
./experiments/android/ci/run-local-validation.sh
```

构建、单测和 Lint 不等于实机验证。蓝牙外设、MediaProjection、无障碍交互、OEM 兼容性及端到端 AI 控制仍需相应环境实测。

**原则：规则集中在这里；专项文档只讲专项事实；先读、再改、复读、核验、留痕。**
