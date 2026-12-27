# 仓库配置索引

> 本目录保存仓库级维护配置和历史构建环境资料。当前 Android CI 工作流由 Bitrise 项目管理。

## 当前 CI 入口

- **Bitrise 项目：** [Android-AI-Access](https://app.bitrise.io/app/27f62bf5-43b3-4eb0-990a-cea5a58f0001)。
- 工作流、触发条件、环境变量和构建产物由 Bitrise 项目设置管理；仓库内的历史容器文件不代表当前活动工作流配置。
- 触发构建前，确认目标分支为用户授权的版本开发分支；一次只运行一个构建，等待结果并分析后再决定是否运行下一次。

## 维护边界

- Android 工程及其模块配置统一位于 [experiments/android](../experiments/android/)。
- CI 结果、APK 构件、单元测试、Lint 和设备实测必须分别记录，不得互相替代。
- CI 构件是临时构建输出，不自动成为软件版本归档；APK 的长期备份和版本索引按软件版本管理。
- 变更配置后同步 [完整文件目录](../index/FILE-CATALOG.md) 和 [工作日志](../WORK-LOG.md)。
