# 仓库分支与配置规范

> 本文件记录 Git 分支治理和配置管理规则。分支前缀不代表目录分类。当前目录结构以 GitHub `main` 的实际文件树为准。

## 当前目录分类

| 目录 | 职责 | 当前内容边界 |
|---|---|---|
| `development/android/` | 完整 Android 应用开发工程 | Kotlin 源码、资源、Manifest、Gradle、应用测试、Android instrumentation tests、本地构建脚本和工程文档 |
| `config/` | 仓库级构建与维护配置 | Buildkite、CI Dockerfile、Dependabot 参考副本、Git 忽略规则参考副本 |
| `tools/` | 独立开发、分析和测试工具 | 当前仅有分类索引；迁移候选见 `tools/README.md` |
| `experiments/` | 技术研究、实验方案和探索性资料 | 原生能力总线研究、研究工具差异化；另有一个待迁出的独立 APK 分析工具 |
| `fixes/` | 工程审计、可靠性问题和修复记录 | 按日期记录的审计及可靠性分析 |
| `index/` | 项目入口、状态、架构和管理文档 | 当前导航、系统地图、实现状态、历史索引 |
| `insurance/` | 重要原始产物及完整性证据 | 已归档 APK、机器校验清单、第三方声明 |
| `release/` | 版本与构建追溯资料 | Buildkite 来源查询 JSON、构建清单、发布追溯说明；不把查询记录当作 APK 本体 |
| `trash/` | 暂存保留区 | 不擅自清空，不推断其中内容可删除 |

**分类边界：** Android 工程内部包含 Gradle、Manifest 等配置文件，但完整工程仍属于开发工程，不属于 `config/`。独立辅助工具即使服务于 Android，也不等于 Android App 源码。

## 已识别的路径错位（尚未移动）

1. `experiments/development-and-testing/androguard-mcp-bridge/`：Python MCP APK 静态分析服务，含依赖、许可证和测试。职责属于 `tools/android-analysis/`。当前被 `development/android/ci/run-local-validation.sh` 与 `config/.buildkite/pipeline.yml` 调用，移动前必须同步更新这两处及所有文档引用。
2. `development/android/adapters/faar-local-client.mjs`：Node.js 外部客户端，连接 Android App 的 loopback 视频/帧/命令接口；它不是 Android Gradle 源码，职责更接近 `tools/client-integrations/`。移动前必须核对所有引用和发布/打包入口。

以上只确定目标分类，不代表目标路径已经存在，也不代表文件已经移动。

## 分支命名

以下前缀只用于 Git 工作分支：

| 前缀 | 用途 |
|---|---|
| `docs/` | 项目说明、架构和开发规范 |
| `release/` | 发布维护和版本记录 |
| `experiment/` | 新功能试验和技术验证 |
| `fix/` | 缺陷、稳定性和兼容性修复 |
| `config/` | 配置结构和构建配置调整 |

## 固定规则

1. `main` 是正式开发主线。
2. 新任务原则上从 `main` 创建工作分支；存在依赖时记录依赖关系。
3. 发布版本使用 Git Tag 标识；`release/` 目录不代替 Tag。
4. 保留 Git 提交历史；未经用户明确同意，不删除分支、Tag、构建记录或历史证据。
5. 分支清理前核对独有提交及其文件是否已整合。
6. 配置修改必须记录用途、生效位置、影响范围和验证状态。
7. 移动文件前核对依赖、引用、构建上下文和 CI 路径，并同步更新文档。
8. 不把 Buildkite build number 当作应用版本号，也不把 APK 归档当作源码备份。
9. 目录迁移不得改变工具行为；迁移后必须验证本地脚本、CI 调用和工具测试。

## 当前重要配置位置

| 文件 | 用途 |
|---|---|
| `config/.buildkite/pipeline.yml` | Buildkite Android 构建、测试、Lint 和 APK Artifact 上传步骤 |
| `config/.buildkite/Dockerfile.android` | CI 容器中的 JDK、Android SDK 和 Build Tools 环境 |
| `.github/dependabot.yml` | GitHub 实际读取的 Dependabot 配置 |
| `.gitignore` | Git 实际读取的忽略规则 |
| `development/android/build.gradle.kts` | Android Gradle 插件和工程级构建配置 |
| `development/android/gradle/wrapper/gradle-wrapper.properties` | Gradle Wrapper 版本和校验 |
| `development/android/gradlew` | Android 工程构建入口 |
| `development/android/app/build.gradle.kts` | Android 应用模块、SDK、依赖和测试配置 |
| `development/android/app/src/main/AndroidManifest.xml` | Android 权限、组件和应用声明 |

应用内运行时设置、权限策略和 AI Provider 配置由 Android 工程中的 Kotlin 实现管理；详见 [配置总索引](CONFIGURATION-INDEX.md)。

## 变更与验证要求

- 先确认配置实际被哪个工具或工作流读取。
- 修改 CI 时同时核对 YAML 路径、Dockerfile 路径、Docker build context 和工作目录。
- 修改 Android 工程路径时，检查 Gradle、脚本、文档和外部 CI 配置。
- 只有实际执行并通过的检查才标记为通过；未执行的构建必须标注为待验证。
- 不以目录整理为由改动无关运行代码。
