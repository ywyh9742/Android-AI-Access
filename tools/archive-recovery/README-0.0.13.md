# 0.0.13 单版本 APK 恢复

本任务只恢复 Buildkite #1660 的 Android-AI-Access 0.0.13，不执行 Android 编译，也不处理其他版本。

## 启动方式

在 `recovery/0.0.13-only` 分支手动启动 `android-ai-access` Pipeline，并设置唯一环境变量：

```text
RECOVER_0_0_13_ONLY=1
```

使用已有 Buildkite secrets：`ARTIFACTS_READ_TOKEN`、`ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。恢复成功后，脚本会把唯一 APK、SHA-256、精确源码快照及索引提交到 main。

## 固定来源

- Buildkite #1660：Passed
- 分支：`test/0.0.13-ui-hierarchy-gradient`
- commit：`70fecf0b37822a2ef44085b6c5a272636eddec42`
- Job：`01a2b0ea-f3e8-4422-9156-82da69485fe9`
- APK Artifact：`01a2b0f3-867f-4173-9293-3eeca53dcdc7`
- SHA256SUMS Artifact：`01a2b0f3-8a43-4317-8f2f-7cd6b8014ebc`
- Android tree：`212d819daea81553dc91fa190ab116542966378d`（108 文件）

脚本固定校验构建状态、分支、commit、Job/Artifact ID、SHA256SUMS、APK 字节摘要、APK versionName/versionCode 和源码 tree。目标文件已存在时拒绝覆盖。不会触发普通 Android 构建。
