# 仓库配置索引

> 本目录只放仓库级配置，不放 Android App 的完整 Gradle 工程或应用源码。

## 分类导航

| 路径 | 用途 |
|---|---|
| `.buildkite/pipeline.yml` | Buildkite 测试、Lint、Debug APK 构建及构件备份上传流程 |
| `.buildkite/Dockerfile.android` | Android CI 构建容器环境 |
| `.github/` | GitHub Actions / 仓库自动化配置（如存在） |

## 维护边界

- Android 工程及其模块配置统一位于 [development/android](../development/android/)。
- CI 配置修改后，核对测试、APK 构建、SHA-256 生成和构件上传步骤是否仍完整。
- Buildkite 构件是构建过程备份，不等于软件版本归档；版本 APK 的长期仓库内备份见 [insurance](../insurance/README.md)。
- 变更配置后同步 [完整文件目录](../index/FILE-CATALOG.md) 和 [工作日志](../WORK-LOG.md)。
