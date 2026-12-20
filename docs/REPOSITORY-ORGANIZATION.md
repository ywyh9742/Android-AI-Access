# 仓库分支与配置规范

本文件中的五类前缀**只用于 Git 工作分支命名**，不代表仓库目录分类。仓库文件的七类目录归属和查找入口见 [索引总导航](../索引/导航/总索引.md)；`main` 是唯一正式开发主线。

| 管理区 | 分支前缀 | 内容 |
|---|---|---|
| 说明区 | `docs/` | 项目说明、架构、开发规范 |
| 发行区 | `release/` | 正式版本与发布记录；正式版本以 Git Tag 为准 |
| 试验区 | `experiment/` | 新功能试验、技术验证 |
| 修复区 | `fix/` | 缺陷、稳定性和兼容性修复 |
| 配置区 | `config/` | 设置结构、视觉配置及工程配置 |

## 固定规则

1. `main` 是唯一正式开发主线，长期保留。
2. 新工作分支必须使用以上前缀，不再创建新的分类。
3. 新任务原则上从 `main` 创建分支；依赖尚未合并的任务时，必须明确记录依赖关系。
4. 发行版本使用不可随意移动的版本 Tag 标识；`release/` 用于发布维护工作和发布说明，不代替版本 Tag。
5. 合并后保留 Git 提交历史；未经明确授权，不删除分支、Tag、构建记录或历史证据。
6. 同一任务只保留一个活动工作分支，避免重复开发。
7. 历史分支改名或迁移时，先保留原提交 SHA，并核对新旧引用指向一致。

## 分支用途映射（不是目录分类）

- `main`：正式主线。
- `docs/repository-guide`：仓库规范说明。
- `release/version-records`：发行记录管理入口。
- `experiment/android-runtime-apk`：Android Runtime APK 试验/开发线。
- `fix/faar-projection-startup-guard`：Projection 启动修复线。
- `config/settings-hierarchy`：设置层级配置。
- `config/visual-system`：视觉系统与外观配置。

## 配置与工作流用途登记

仓库中的配置不能只记录版本号或配置值。新增、调整配置时，必须在本文件或对应模块说明中写清楚：

1. **用途**：配置解决什么问题、控制什么行为。
2. **生效位置**：具体文件路径、工作流名称、模块或运行入口。
3. **影响范围**：影响 Android Runtime、构建发布、测试，还是兼容性连接器。
4. **验证状态**：已通过何种检查；未验证时明确标注，不得写成已完成。
5. **处置结果**：有明确用途且验证通过的改动整合进 `main`；重复、无实际用途或验证失败且非必要的改动删除。不得长期保留无人说明的临时分支。

### 当前重要配置位置

| 配置/文件 | 用在哪里 | 作用与影响范围 |
|---|---|---|
| `android-runtime/build.gradle.kts` | Android Runtime Gradle 项目配置 | Android Gradle 插件、Kotlin 插件版本；影响 Android 应用编译。 |
| `android-runtime/gradle/wrapper/gradle-wrapper.properties` | Android Runtime Gradle Wrapper | 指定构建使用的 Gradle 发行版及 SHA-256；影响所有通过 Wrapper 启动的 Android 构建。 |
| `android-runtime/gradlew` | Android Runtime 构建入口 | 启动 Gradle Wrapper。当前脚本包含面向受限环境/Termux 的定制引导逻辑；替换为上游标准脚本可能改变 Android/Termux 构建行为，未经验证不得直接升级覆盖。 |
| `android-runtime/app/build.gradle.kts` | Android Runtime 应用模块 | 声明应用依赖及测试依赖；其中 JUnit、org.json、Robolectric 等条目用于 JVM/Android 测试。 |
| `.github/workflows/dsh-plugin.yml` | GitHub Actions 中的 DSH 兼容性插件打包与校验工作流 | 使用 checkout、setup-node 准备源码和 Node 环境，执行插件校验/打包，并使用 upload-artifact 上传 `dsh-plugin/*.tgz`。它服务于仓库内的 DSH 兼容性连接器，不是 Android Runtime 的构建入口。 |

### Dependabot 升级审查记录

以下 PR 均指向 `main`，改动位置和用途如下。版本升级本身不等于功能实现，也不代表已经验证：

| PR | 升级项 | 实际修改位置 | 用途/影响 | 当前审查结论 |
|---|---|---|---|---|
| #9 | `actions/upload-artifact` v4 → v7 | `.github/workflows/dsh-plugin.yml` | 上传 DSH 插件打包产物 `dsh-plugin/*.tgz` | 自动 pack 检查失败；不合并，删除该升级分支/PR。 |
| #10 | `actions/setup-node` v4 → v7 | `.github/workflows/dsh-plugin.yml` | 为 DSH 插件校验和打包任务配置 Node.js 22 | 自动 pack 检查失败；不合并，删除该升级分支/PR。 |
| #11 | `actions/checkout` v4 → v7 | `.github/workflows/dsh-plugin.yml` | 检出仓库源码供 DSH 插件工作流使用 | 自动 pack 检查失败；不合并，删除该升级分支/PR。 |
| #12 | Robolectric 4.14.1 → 4.18.1 | `android-runtime/app/build.gradle.kts` | Android 应用 JVM 单元测试环境 | 尚无检查结果；不合并，删除未验证升级分支/PR。需要时重新提出并完成测试。 |
| #13 | Gradle Wrapper 8.11.1 → 9.9.4 | `android-runtime/gradle/wrapper/gradle-wrapper.properties`、`android-runtime/gradlew` | Android Runtime 构建工具链；同时会把当前定制的 Termux 引导脚本替换为标准 Wrapper 脚本 | 尚无检查结果且影响构建入口；不合并，删除未验证升级分支/PR。 |
| #14 | org.json 20240303 → 20261213 | `android-runtime/app/build.gradle.kts` | Android 应用 JVM 测试依赖 | 尚无检查结果；不合并，删除未验证升级分支/PR。需要时重新提出并完成测试。 |
| #15 | Kotlin Android 插件 2.1.20 → 2.5.0 | `android-runtime/build.gradle.kts` | Android Runtime Kotlin 编译插件版本 | 尚无检查结果；不合并，删除未验证升级分支/PR。 |

以上结论是本轮仓库清理的处置决定：当前版本继续使用 `main` 中已经存在并可追溯的配置；不把未经验证的升级混入主线。若未来确有升级需求，应重新创建单一升级任务，说明用途、修改文件和兼容性影响，并在 Android 构建/测试通过后整合；否则关闭并删除对应 PR/分支。历史审查记录保留在本文件中，删除分支不等于删除这份说明。

## 整理状态

- `main` 是唯一正式开发主线。
- 此前的六个旧工作分支已完成整合并删除；其代码历史已包含在 `main`。
- 当前分支管理不再保留已完成任务的旧分类分支。后续工作分支在任务完成后，必须二选一：**有价值且验证通过则整合进 `main`；无价值、重复或验证不通过且非必要则删除**。
- 删除分支前必须先确认其独有提交和文件已整合或明确不再需要；不得删除 `main`，不得把分支清理扩大到 Tag、构建记录或其他历史证据。
- 分支删除后，本文件中的用途映射和处置记录继续保留，避免以后无法判断某项配置原本用在哪里。
