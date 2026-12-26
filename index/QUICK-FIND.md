# 快速查找｜按任务分类

> 本页只负责导航；当前状态由对应权威文档维护。需要确认路径是否存在时，以 `trunk` 当前 Git tree 为准。

## 1. 项目与工作规则

| 要找的内容 | 权威入口 |
|---|---|
| 项目定位、架构边界、AI 工作规则 | [项目总入口](../README.md) |
| AI 工作执行清单 | [AI 工作规则](AGENTS.md) |
| 仓库目录与维护约定 | [仓库组织规范](history/docs/REPOSITORY-ORGANIZATION.md) |
| 当前 Git 分支结构盘点 | [分支树](BRANCH-TREE.md) |
| 配置项及配置文件 | [配置索引](history/docs/CONFIGURATION-INDEX.md) |
| 当前工作进度与历史操作 | [工作日志](../WORK-LOG.md) |
| 关键文件路径和用途 | [文件目录](FILE-CATALOG.md) |

## 2. 产品、架构与功能

| 要找的内容 | 权威入口 |
|---|---|
| 产品目标与范围 | [产品定义](PRODUCT_VISION.md) |
| 模块、页面、权限与数据流 | [系统地图](ANDROID_AI_ACCESS_SYSTEM_MAP.md) |
| 历史实现能力盘点 | [实现状态](IMPLEMENTATION_STATUS.md) |
| Android 工程结构 | [工程结构](../experiments/android/STRUCTURE.md) |
| Android 工程说明 | [Android README](../experiments/android/README.md) |
| 本地客户端通信协议 | [通信协议](../experiments/android/PROTOCOL.md) |

## 3. 版本、APK 与源码归档

| 要找的内容 | 权威入口 |
|---|---|
| 当前软件版本、APK、实测结论 | [版本总表](../release/INDEX.md) |
| 机器可读版本数据 | [版本 manifest](../release/manifest.json) |
| APK 文件与 SHA-256 | [保险归档目录](../insurance/README.md) |
| 对应版本的不可变源码 | [源码快照导航](../release/source-code/README.md) |
| 内部测试与外部发行编号 | [版本编号规范](../release/VERSIONING.md) |
| 版本身份、来源和归档规则 | [版本溯源规范](../release/TRACEABILITY.md) |

## 4. 开发、构建与验证

| 要找的内容 | 权威入口 |
|---|---|
| 构建、单测、Lint、Debug APK | [构建与验证](../experiments/android/BUILDING.md) |
| Android JVM / instrumentation 测试 | [工程结构与测试分类](../experiments/android/STRUCTURE.md) |
| Buildkite Pipeline 与 Docker 环境 | [CI 配置索引](../config/README.md) |
| APK 静态分析工具与实验资料 | [研发工作区索引](../experiments/README.md) |

## 5. 缺陷、修复与历史实测

| 要找的内容 | 权威入口 |
|---|---|
| 缺陷调查、修复方案、版本实测专题 | [修复记录索引](../fixes/README.md) |
| 版本级用户实测 | [版本总表](../release/INDEX.md)及其关联专题记录 |
| 某文件用途与归属 | [文件目录](FILE-CATALOG.md) |

## 查找原则

1. 先按任务选择上表入口。
2. 当前版本状态以 `release/INDEX.md` 为准；版本细节以 manifest 和对应专题记录为准。
3. 工作日志记录变更经过，不覆盖当前状态。
4. Build/Job/Artifact 编号仅用于版本来源追溯，不作为软件版本分类或查找主键。
