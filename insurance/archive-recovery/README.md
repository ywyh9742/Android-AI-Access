# APK 归档恢复工具状态

> **本工具目录已退役。当前没有待执行的 APK 批量恢复任务。不要运行本目录中的历史脚本。**

## 当前归档状态

- 历史测试版 `0.2.1–0.2.10`：唯一 APK 与 SHA-256 sidecar 均已进入仓库；0.2.1 的 APK 内部版本身份仍待独立核验。
- 新测试版 `0.0.11–0.0.14`：唯一 APK、SHA-256 sidecar 和对应源码快照均已进入仓库。
- `0.0.14`：唯一 APK、SHA-256 sidecar 和精确源码快照已归档（Bitrise Build #6）；此前 Build #2 下载包的解析错误是历史构建问题，不代表当前唯一归档包未保存。实机安装状态仍待确认。
- `0.1.0`、`0.2.0`：历史测试编号占位，无 APK/源码，不执行恢复。

## 历史脚本与自动化

- 已从 `.github/workflows/` 删除两条旧手动恢复 workflow：它们仍可被手动触发，且 0.0.11 workflow 引用了仓库中不存在的脚本；继续保留会造成重复归档或错误写入旧 `main` 的风险。
- 本目录的 shell 脚本仅保留作历史操作追溯，不得执行。

- `run-buildkite-recovery.sh`：旧批量恢复脚本，已停用，禁止执行。
- `recover-0.2.9-0.2.10.sh`：历史单次恢复脚本，目标版本已归档，禁止重复执行。
- `.github/workflows/archive-0.0.11.yml` 与 `archive-recovery.yml`：历史 workflow，已停用。

这些脚本仅保留作历史操作追溯，不构成当前工作流程。不得重新触发批量恢复、重复下载或为同一软件版本生成第二份 APK。

## 当前权威入口

- 软件版本、APK、SHA-256 与实测状态：[版本总表](../../release/INDEX.md)
- 机器可读清单：[manifest.json](../../release/manifest.json)
- APK 文件与校验：[保险归档说明](../../index/archives/INSURANCE.md)
- 对应源码快照：[源码归档导航](../../release/source-code/README.md)
