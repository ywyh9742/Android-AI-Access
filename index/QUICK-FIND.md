# 快速查找｜按任务分类

> 不确定文件名时先从本页按任务进入；需要精确路径时再查 [完整文件目录](FILE-CATALOG.md)。当前状态只在对应权威文档维护，本文只做导航。

## 1. 项目与工作规则

| 要找的内容 | 权威入口 |
|---|---|
| 项目定位、架构边界、AI 工作规则 | [AI 工作总入口](../AI-START-HERE.md) |
| 仓库目录与维护约定 | [仓库组织规范](history/docs/REPOSITORY-ORGANIZATION.md) |
| 配置项及配置文件 | [配置索引](history/docs/CONFIGURATION-INDEX.md) |
| 当前工作进度与历史操作 | [工作日志](../WORK-LOG.md) |
| 全仓库文件路径和用途 | [完整文件目录](FILE-CATALOG.md) |

## 2. 产品、架构与功能

| 要找的内容 | 权威入口 |
|---|---|
| 产品目标与范围 | [产品定义](PRODUCT_VISION.md) |
| 模块、页面、权限与数据流 | [系统地图](ANDROID_AI_ACCESS_SYSTEM_MAP.md) |
| 功能是否实现、当前限制 | [实现状态](IMPLEMENTATION_STATUS.md) |
| Android 工程结构 | [工程结构](../development/android/STRUCTURE.md) |
| Android 工程说明 | [Android README](../development/android/README.md) |
| 本地客户端通信协议 | [通信协议](../development/android/PROTOCOL.md) |

## 3. 版本、APK 与源码归档

| 要找的内容 | 权威入口 |
|---|---|
| 当前所有软件版本、APK、实测结论 | [版本总表](../release/INDEX.md) |
| 机器可读版本数据 | [版本 manifest](../release/manifest.json) |
| APK 文件与 SHA-256 | [保险归档目录](../insurance/README.md) |
| 对应版本的不可变源码 | [源码快照导航](../release/source-code/README.md) |
| 版本编号（内外双轨） | [版本编号规范](../release/VERSIONING.md) |
| 版本身份、来源和归档规则 | [版本溯源规范](../release/TRACEABILITY.md) |

## 4. 开发、构建与验证

| 要找的内容 | 权威入口 |
|---|---|
| 构建、单测、Lint、Debug APK | [构建与验证](../development/android/BUILDING.md) |
| Android JVM / instrumentation 测试 | [工程结构与测试分类](../development/android/STRUCTURE.md) |
| 当前 GitHub Actions 验证 workflow | [0.0.23 validation](../.github/workflows/android-0.0.23-validation.yml) |
| 正式发行签名构建 | [公开发行签名 workflow](../.github/workflows/android-public-release.yml) |
| 历史 Buildkite/Docker 配置 | [CI 配置索引](../config/README.md) |
| APK 静态分析工具 | [工具索引](../tools/README.md) |
| 实验、技术研究和未落地方案 | [实验索引](../experiments/README.md) |

## 5. 缺陷、修复与历史实测

| 要找的内容 | 权威入口 |
|---|---|
| 缺陷调查、修复方案、版本实测专题 | [修复记录索引](../fixes/README.md) |
| 版本级用户实测 | [版本总表](../release/INDEX.md)及其关联专题记录 |
| 某文件属于哪里、由谁引用 | [完整文件目录](FILE-CATALOG.md) |

## 6. 查找建议

1. 先按任务选择上表入口，不要从仓库根目录逐层猜文件名。
2. 需要精确路径或确认文件是否存在，查 [完整文件目录](FILE-CATALOG.md)。
3. 当前状态以对应权威文档为准；日志只记录变更经过，不覆盖当前状态。
4. 历史构建编号只用于版本来源追溯，不作为版本分类或查找主键。

当前活动验证 workflow：[0.0.23 validation](../.github/workflows/android-0.0.23-validation.yml)。

当前活动验证 workflow：[0.0.24 validation](../.github/workflows/android-0.0.24-validation.yml)。
