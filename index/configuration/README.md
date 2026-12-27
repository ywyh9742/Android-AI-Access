# 仓库配置说明

本页说明仓库内保留的配置文件，不是独立文档入口。统一导航见[项目文档总入口](../README.md)，配置项历史清单见[配置总索引](../history/docs/CONFIGURATION-INDEX.md)。

## 实际目录内容

| 路径 | 内容与边界 |
|---|---|
| `config/.buildkite/pipeline.yml` | 仓库内保留的历史流水线定义，包含 Android 验证和历史归档逻辑；文件存在不代表它仍是当前线上构建配置 |
| `config/.buildkite/Dockerfile.android` | 与上述历史流水线配套的 Android 构建容器环境 |

## 目录职责

- `config/` 只放仓库级配置，不存放 Android 应用完整工程或应用源码。
- Android 应用工程位于 [experiments/android](../../experiments/android/)。
- 独立开发测试工具位于 [experiments/development-and-testing](../../experiments/development-and-testing/)。
- 当前构建平台的实际启用状态应以平台侧配置为准，不能仅凭仓库内留存文件判断。

## 维护边界

- 修改配置前，先核对该文件是否仍被实际流程引用。
- 修改后检查调用路径、凭据引用、测试和构件归档逻辑。
- 变更后同步[完整文件目录](../FILE-CATALOG.md)与[持续工作日志](../../WORK-LOG.md)。
