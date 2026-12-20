# Android AI Access｜AI 工作入口

Android AI Access 将经过授权的 Android 原生能力，通过受控接口提供给 AI 使用。

## 当前仓库分类（以 main 实际目录为准）

- `development/android/`：完整 Android 应用工程，包含 Kotlin 源码、资源、Gradle、应用测试、instrumentation tests 和构建脚本。
- `config/`：仓库级构建和维护配置。
- `tools/`：独立开发、分析和测试工具；包含 `android-analysis/androguard-mcp-bridge/` 与 `client-integrations/faar-local-client.mjs`，详见 `tools/README.md`。
- `experiments/`：研究文档和实验方案；独立 APK 分析工具已迁出，详见 `experiments/README.md`。
- `fixes/`：工程审计、可靠性问题与修复记录。
- `index/`：项目入口、系统地图、实现状态和导航索引。
- `insurance/`：重要原始产物、校验清单及第三方声明；不得与普通历史查询记录混放。
- `release/`：版本/构建清单、Buildkite 来源查询记录和发行追溯资料。
- `trash/`：暂存保留区；不得擅自清空或将其视为可删除目录。

## 工作规则

1. 先检查当前 Git tree 和文件内容，再判断分类；不得只凭文件名推断用途。
2. 源码、构建产物、来源记录、实验文档、修复记录和索引必须分开标识。
3. Buildkite build number 不等于应用版本号；APK 不等于源码。
4. Build #21 是历史分界构建。其 APK 已归档于 `insurance/`；对应源码 commit 尚待 Buildkite 记录确认，不得用当前 `main` 冒充。
5. 保持能正常运行的代码稳定；不做无关重构。
6. 未经用户明确同意，不删除文件、目录、功能、分支或历史记录。
7. 移动文件前必须确认依赖、引用和构建路径，并同步更新全部索引；未经核验不得移动运行代码。
8. 修改后核验链接、路径、清单字段和 GitHub 提交结果；未验证事项明确标记 pending/unknown。
9. Android 应用工程、仓库配置和独立辅助工具必须分开归类；工程内部包含配置文件，不代表整个工程属于 `config/`。
10. 研究文档不等于已实现功能；独立工具测试不等于 Android App 实机验证。

**原则：先理解，再分类；先核验，再改动；不以整理为由破坏现有功能。**
