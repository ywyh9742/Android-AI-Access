# 仓库配置说明

本页说明仓库内保留的配置文件，不是独立文档入口。统一导航见[项目文档总入口](../README.md)，配置项历史清单见[配置总索引](../history/docs/CONFIGURATION-INDEX.md)。

## 实际目录内容

| 路径 | 内容与边界 |
|---|---|
| .github/workflows/android-validation.yml | 当前 GitHub Actions Android 验证流程；只响应 main 相关工程变更和手动触发，使用标准 Ubuntu Runner，不读取仓库密钥 |
| .github/dependabot.yml | GitHub 依赖更新配置 |
| config/.buildkite/pipeline.yml | 历史流水线定义，仅作历史参考，不作为当前构建入口 |
| config/.buildkite/Dockerfile.android | 与历史流水线配套的 Android 构建容器定义，仅作历史参考 |

## 目录职责

- .github/ 保存 GitHub 平台实际读取的工作流和依赖更新配置。
- config/ 只放仓库级配置，不存放 Android 应用完整工程或应用源码。
- Android 应用工程位于 [experiments/android](../../experiments/android/)。
- 独立开发测试工具位于 [experiments/development-and-testing](../../experiments/development-and-testing/)。
- 当前 GitHub Actions 工作流只负责自动化验证与短期 APK 构件；APK 长期备份仍按项目归档规则处理，不自动创建 Release。

## 验证流程边界

- 触发条件：main 上 Android 工程或分析桥接工具发生变更，或维护者手动触发。
- 执行内容：Python 分析桥接单元测试、Android 单元测试、Android 测试 APK 编译、Lint 和 Debug APK 构建。
- 构件：成功构建时上传 APK、SHA-256 和构建信息；验证报告即使失败也会尝试上传。
- 安全：工作流仅授予 contents: read，不使用仓库密钥、不响应外部 Pull Request、不执行发布或归档写入。
- 存储：构件保留 1 天，避免把短期验证产物当作长期备份。
- 费用：仅使用标准 ubuntu-latest Runner；公开仓库的标准 Runner 使用免费。构件存储仍受账户额度和 GitHub 平台限制。

## 维护边界

- 修改配置前，先核对该文件是否仍被实际流程引用。
- 修改后检查调用路径、权限、凭据引用、测试和构件归档逻辑。
- 保留历史配置不代表继续启用它；实际运行状态以 GitHub Actions 工作流记录为准。
- 变更后同步[完整文件目录](../FILE-CATALOG.md)与[持续工作日志](../../WORK-LOG.md)。
