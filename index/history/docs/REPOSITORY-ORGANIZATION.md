# 仓库分支与配置规范

> 本文件记录 Git 分支治理和配置管理规则。分支前缀不代表目录分类。当前目录结构以 GitHub `main` 的实际文件树为准。

## 当前目录分类

| 目录 | 职责 |
|---|---|
| `development/android/` | 完整 Android 应用开发工程：源码、资源、Gradle、测试和本地验证脚本 |
| `config/` | 仓库级构建、CI、依赖更新和忽略规则配置 |
| `experiments/` | 研究材料、实验方案及尚未纳入正式应用工程的辅助研究工具 |
| `fixes/` | 工程审计、可靠性问题和修复记录 |
| `index/` | 项目入口、状态、架构和管理文档 |
| `insurance/` | 重要构建产物及其校验、第三方声明 |
| `release/` | 构建来源记录、版本清单和发布追溯资料 |
| `trash/` | 暂存保留区；不得擅自清空 |

**分类边界：** Android 工程内部包含 Gradle、Manifest 等配置文件，但完整工程仍属于开发工程，不属于 `config/`。独立辅助工具按其实际用途归入开发、测试或研究工具，不与应用源码混为一谈。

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

## 当前重要配置位置

| 文件 | 用途 |
|---|---|
| `config/.buildkite/pipeline.yml` | Buildkite Android 构建、测试、Lint 和 APK Artifact 上传步骤 |
| `config/.buildkite/Dockerfile.android` | CI 容器中的 JDK、Android SDK 和 Build Tools 环境 |
| `config/.github/dependabot.yml` | GitHub 依赖更新策略 |
| `config/.gitignore` | 仓库忽略规则 |
| `development/android/build.gradle.kts` | Android Gradle 插件和工程级构建配置 |
| `development/android/gradle/wrapper/gradle-wrapper.properties` | Gradle Wrapper 版本和校验 |
| `development/android/gradlew` | Android 工程构建入口，含受限环境适配逻辑 |
| `development/android/app/build.gradle.kts` | Android 应用模块、SDK、依赖和测试配置 |
| `development/android/app/src/main/AndroidManifest.xml` | Android 权限、组件和应用声明 |

应用内运行时设置、权限策略和 AI Provider 配置由 Android 工程中的 Kotlin 实现管理；详见 [配置总索引](CONFIGURATION-INDEX.md)。

## 历史分支记录

本节只保留历史审查中出现过的分支名称，不表示这些分支当前仍存在或处于活动状态：

- `docs/repository-guide`
- `release/version-records`
- `experiment/android-runtime-apk`
- `fix/faar-projection-startup-guard`
- `config/settings-hierarchy`
- `config/visual-system`

核对活动分支必须读取 GitHub 当前 refs，不能依据本历史列表推断。

## 变更与验证要求

- 先确认配置实际被哪个工具或工作流读取。
- 修改 CI 时同时核对 YAML 路径、Dockerfile 路径、Docker build context 和工作目录。
- 修改 Android 工程路径时，检查 Gradle、脚本、文档和外部 CI 配置。
- 只有实际执行并通过的检查才标记为通过；未执行的构建必须标注为待验证。
- 不以目录整理为由改动无关运行代码。
