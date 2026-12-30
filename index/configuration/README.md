# 仓库配置说明

本页说明仓库内保留的配置文件，不是独立文档入口。统一导航见[项目文档总入口](../README.md)，配置项历史清单见[配置总索引](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/history/docs/CONFIGURATION-INDEX.md)。

## 实际目录内容

| 路径 | 内容与边界 |
|---|---|
| config/.buildkite/pipeline.yml | 历史流水线定义，仅作历史参考，不是当前验证入口 |
| config/.buildkite/Dockerfile.android | 与历史流水线配套的 Android 构建容器定义，仅作历史参考 |
| config/platform/github/workflows/android-validation.yml | 已迁入仓库配置区的历史工作流文件；GitHub Actions 不会从该路径自动识别或运行 |
| config/platform/github/dependabot.yml | 已迁入仓库配置区的历史依赖更新配置；Dependabot 不会从该路径自动识别或运行 |

## 目录职责

- config/ 只放仓库级配置，不存放 Android 应用完整工程或应用源码。
- config/platform/github/ 保存迁移归档的平台配置副本；由于不在平台要求的根目录 .github/ 下，不代表当前生效配置。
- Android 应用完整源码按软件版本保存在[不可变源码快照](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/source-code/README.md)。
- 独立开发测试工具位于 [experiments/development-and-testing](../../experiments/development-and-testing/)。

## 验证流程边界

仓库内保留的配置文件不应被视为当前活动验证流程。是否存在正在运行的验证流程、其触发条件和执行结果，必须以平台当前设置及对应运行记录为准；不得仅凭仓库中存在历史 YAML 文件推断其已启用。

## 维护边界

- 修改配置前，先核对该文件是否仍被实际流程引用。
- 修改后检查调用路径、权限、凭据引用、测试和构件归档逻辑。
- 保留历史配置不代表继续启用它。
- 变更后同步[完整文件目录](../FILE-CATALOG.md)与[持续工作日志](../../WORK-LOG.md)。
