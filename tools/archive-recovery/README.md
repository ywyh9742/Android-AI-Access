# 0.0.12 单版本 APK 恢复

本工具只恢复 Buildkite #1497 的 Android-AI-Access 0.0.12 APK。旧批量脚本 `run-buildkite-recovery.sh` 保留作历史追溯，禁止执行。

## 执行方式

在 `recovery/0.0.12-only` 分支手动启动 `android-ai-access` Pipeline，并设置唯一环境变量 `RECOVER_0_0_12_ONLY=1`。Pipeline 使用现有 Secret：`ARTIFACTS_READ_TOKEN` 与 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。不需要下载或上传文件。

## 固定来源与校验

- Buildkite #1497 必须为 Passed，分支 `test/0.0.12-panel-logic-rebuild`，commit `c7537ca5883a3f87295b18f195443a66f42298df`。
- 只接受精确 APK Artifact `01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1`、SHA256SUMS Artifact `01a2ae3b-4f36-42d0-b7cd-14ce7c321f84` 和 Job `01a2ae30-716e-4d8e-8908-621ee6d94b24`。
- 校验 Artifact path/state、SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`、APK versionName `0.0.12`、versionCode `7`，以及 main 中已归档源码 tree SHA `d5af494cf0243d365d987b56f6df0805a46685f7`。
- 只写入 `insurance/Android-AI-Access-0.0.12-test.apk` 与同版本 `.sha256`，并同步版本索引、manifest、文件目录和工作日志；不处理任何其他软件版本，不覆盖现有文件。
- 归档脚本执行完毕后提交到 main。任何验证失败立即停止，不会替换来源或修改其他版本。
