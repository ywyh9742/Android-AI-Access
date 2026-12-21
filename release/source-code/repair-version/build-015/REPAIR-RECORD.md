# Build 015 修复与测试记录

## 版本定位

- 修复版本标识：Build 015
- Android 应用版本：0.2.2
- versionCode：4
- 仓库：`ywyh9742/Android-AI-Access`
- 源码提交：`694713a39ff3d9a32af61928231248d897131955`
- 修复分支：`fixes/build-015-gradient-drawable-startup-crash`
- Buildkite 构建编号、Job、Artifact：待产生并核验

Build 015 是本次修复版本的项目归档标识；在 Buildkite 实际构建记录出现前，不将其写成已完成的 Buildkite #15。

## 问题来源

Build 014 的测试运行 #7（50793584438）和 #8（50797779442）均出现相同的启动渲染崩溃。异常为：

`IllegalArgumentException: needs >= 2 number of colors`

堆栈涉及 `LinearGradient`、`GradientDrawable.ensureValidRect` 与 `GradientDrawable.draw`。

## 根因与修复

单色主题错误地进入 Android 多色渐变构造路径；该构造路径至少需要两个颜色。

修复策略：
- 两个或更多颜色：保留原多色渐变行为。
- 一个颜色：使用纯色 Drawable。
- 空颜色列表：回退到主题填充色。

修改文件：
- `FaarAppearance.kt`
- `FaarAppearanceStyleTest.kt`
- `app/build.gradle.kts`

提交：
- `8bb13a48e19d7163cd3644c89d83faef84381ae9`
- `2ada4d9c806a595fefd20107741df38e56d770a1`
- `694713a39ff3d9a32af61928231248d897131955`

## 测试矩阵

| 项目 | 结果 | 证据 |
|---|---|---|
| 回归测试源码已提交 | 是 | `FaarAppearanceStyleTest.kt` |
| 回归测试实际执行 | 待执行 | 尚无 Build 015 测试日志 |
| Python bridge tests | 待执行 | 尚无 Build 015 测试日志 |
| Android JVM tests | 待执行 | 尚无 Build 015 测试日志 |
| Android lint | 待执行 | 尚无 Build 015 测试日志 |
| Debug APK assembly | 待执行 | 尚无 Build 015 APK |
| APK 哈希与构建元数据 | 待生成 | 尚无 Build 015 Artifact |
| 模拟器/真机启动验证 | 待执行 | 尚无 Build 015 运行证据 |

## 构建流程依据

仓库定义的 Buildkite 步骤位于 `config/.buildkite/pipeline.yml`，包含：
1. Python bridge 单元测试；
2. `:app:testDebugUnitTest`；
3. `:app:lintDebug`；
4. `:app:assembleDebug`；
5. 若 APK 存在，上传 APK、`SHA256SUMS`、`BUILD-INFO.txt` 和测试报告。

本仓库的 `development/android/BUILDING.md` 明确要求确认 Buildkite 网页端实际配置的 YAML 路径。当前记录尚未确认 Buildkite 网页端 pipeline 配置，也没有对应的 Build 015 构建运行，因此不登记构建链接或产物链接。

本流水线不包含 Android 模拟器启动测试；模拟器/真机验证必须另行执行并单独记录。

## 状态规则

只有在取得实际构建日志、Artifact、SHA-256 和对应测试证据后，才更新相应状态为通过或已归档。未执行项目继续保持“待执行”，不得推定通过。
