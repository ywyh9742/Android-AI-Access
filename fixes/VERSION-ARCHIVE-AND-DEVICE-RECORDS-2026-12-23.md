# 版本实机记录补档（2026-12-23）

本记录只写已恢复的用户反馈和可核验的发行信息；没有证据的项目保持未知，不用 CI 结果代替实机结果。

## 0.2.7｜版本实机反馈

- 唯一归档包：[Android-AI-Access 0.2.7 Build #627](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.7-test-build-627/Android-AI-Access-0.2.7-test-build-627.apk)
- APK：67,708,528 bytes；SHA-256：`c61aaa19b48585e49b82f83684cd42573953dd105d84515b196fe71829ecc156`
- 分支：`feature/0.2.7-field-fixes`
- 发行目标/来源提交：`9e8e40501d20230282923ca13cebfdb81384ee46`
- Android 源码树：`9802a136a0b7727f6aa4aa11be3f71cacb2795ba`（精确 Git tree 引用）
- 用户实机反馈（历史对话恢复）：可配置项内容混乱；屏幕识别无法使用；点击相关入口后闪退；AI 聊天界面观感较差；部分主题文字与背景颜色接近，辨识困难。
- 结论：存在实机问题反馈，不是实机通过。更细复现步骤和日志未在本次恢复材料中找到。

## 0.2.8｜版本实机反馈与唯一 APK

**版本级实测结论：0.2.8 不是“未实测”。** 用户实际安装测试过 Build #639，已留下实机操作记录。Build #644 是当前唯一归档下载包，但没有单独针对 #644 的安装验收记录；两者 Android 工程 Git tree 相同。

### Build #639（已实测的历史构建）
- 历史测试包：[Build #639 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.8-test-build-639/Android-AI-Access-0.2.8-test-build-639.apk)
- APK：67,724,908 bytes；SHA-256：`8527401f6352be6476dc52d2cb68be6139628c0809771db5f8e259e098d98805`
- 用户实机反馈（按用户刚刚校正）：点击屏幕检测授权，授权成功后，随后退出授权面板。
- 结论：0.2.8 有实机操作记录。现有描述只确认授权成功后退出授权面板，不推断为整个应用闪退或退出；Build #639 保留为历史测试证据，不作为 0.2.8 唯一下载入口。

### Build #644（0.2.8 当前唯一归档下载包）
- 唯一归档包：[Android-AI-Access 0.2.8 Build #644](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.8-test-build-644/Android-AI-Access-0.2.8-test-build-644.apk)
- APK：67,724,908 bytes；SHA-256：`09f96c70232ffeca8a1f40965b0be069d4b7634bc7b4ed417dfb383c8f73d71b`
- 发行目标/来源提交：`df23224c6a822a9848be04273beef8354f6faa00`
- Android 源码树：`cfee1275f0477e72f855e205c63728dd0fca9c72`。Build #639 与 #644 的 Android 工程树相同，因此 0.2.8 只归档一份源码快照。
- 实机状态：未找到用户对 #644 的独立安装/运行验收记录；不得把 #639 的失败结果误记为 #644 的实测结果，也不得把 #644 标记为实机通过。

## 0.2.3｜Build #138 历史归档（已从 GitHub Release 恢复）

- APK：[GitHub Release v0.2.3-test](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.3-test/Android-AI-Access-0.2.3-test.apk)，67,626,608 bytes。
- Release 正文记录 SHA-256：`35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`（尚未重新下载复算）。
- Buildkite：#138；分支 `fix/android-theme-resource-linking`；来源 commit `d68e84831906c5933dd006dfeea279b74e01bfcc`。
- 精确源码：[Android 工程 commit](https://github.com/ywyh9742/Android-AI-Access/tree/d68e84831906c5933dd006dfeea279b74e01bfcc/development/android)。当前仓库未保存该版本重复源码快照，按精确 commit 追溯。
- Release 正文称自动化测试发布，设备安装/启动验证可能待完成；未找到明确实机反馈。
- 更正：此前“当前 main 未找到 APK”仅适用于旧归档路径/索引副本，不代表 GitHub Release APK 不存在。详见 [0.2.3–0.2.6 恢复记录](0.2.3-0.2.6_VERSION_ARCHIVE.md)。

## 唯一归档口径

- 0.2.7 唯一归档下载包：Build #627。
- 0.2.8 唯一归档下载包：Build #644；Build #639 作为已实测历史构建保留，版本级实机记录：屏幕检测授权成功后退出授权面板。
- 历史 Buildkite 构建和测试记录不等于同一应用版本的多个最终下载包。


## 补充源码追溯说明

- 精确源码快照：[0.2.3 源码说明](../release/source-code/test-version/0.2.3/README.md)，完整工程位于 `release/source-code/test-version/0.2.3/development/android/`。快照对应来源 commit `d68e84831906c5933dd006dfeea279b74e01bfcc` 和 Android tree SHA `24066ffe4692faca5323434811ca5fb4318e41c0`；无需再以外部 commit 链接替代仓库内快照。
