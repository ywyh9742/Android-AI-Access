# 仓库配置说明

本页是配置专题说明，不是独立文档入口。统一导航见[项目文档总入口](../index/README.md)，配置项完整清单见[配置总索引](../index/history/docs/CONFIGURATION-INDEX.md)。

## 当前配置目录

| 路径 | 用途 |
|---|---|
| `.buildkite/pipeline.yml` | 历史流水线配置文件；当前是否仍在使用须以实际 CI 平台设置为准 |
| `.buildkite/Dockerfile.android` | 对应历史 Android 构建容器环境 |

## 维护边界

- Android 应用工程统一位于 [experiments/android](../experiments/android/)。
- 本目录只保存仓库级配置，不存放 Android App 完整工程或应用源码。
- 修改配置后，检查调用路径、凭据引用、测试和构件归档逻辑。
- 变更后同步[完整文件目录](../index/FILE-CATALOG.md)与[持续工作日志](../WORK-LOG.md)。
