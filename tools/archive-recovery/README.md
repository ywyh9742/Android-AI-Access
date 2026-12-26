# 历史 APK 恢复工具

> 本目录保存历史恢复脚本及其维护边界。它不是日常构建入口；任何恢复都必须先按软件版本核对来源、目标文件和 SHA-256。

## 当前状态

- `0.0.11` 与 `0.2.1–0.2.10` 的唯一 APK、SHA-256 sidecar 已在仓库 `insurance/`。
- `0.0.12` 的源码快照已在仓库；唯一 APK 已由 Buildkite [#1595](https://buildkite.com/ywyh9742/android-ai-access/builds/1595) 恢复并提交到 main。
- `0.0.12` APK SHA-256：`4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`；恢复过程验证 APK 字节与来源 #1497 的 SHA256SUMS 一致。
- #1595 未独立读取 APK 内 `versionName/versionCode`；不要把源码 Gradle 配置当成二进制身份核验。
- 当前没有待执行的历史 APK 恢复任务。

## 脚本边界

- `run-buildkite-recovery.sh`：历史批量恢复脚本，**禁止执行**。它可能重复处理已经归档的版本。
- `recover-0.2.9-0.2.10.sh`：对应历史版本已归档，仅保留追溯，不再执行。
- 0.0.12 单版本恢复脚本曾在临时恢复分支执行；它不属于 main 的常规工具入口，任务已完成，不要重复触发。

## 后续如需恢复新版本

1. 先读 [总入口规则](../../AI-START-HERE.md) 和 [版本溯源规范](../../release/TRACEABILITY.md)。
2. 只针对一个明确的软件版本工作；先确认来源 commit、Android tree、Buildkite Job/Artifact。
3. 下载后先校验来源 SHA256SUMS，再核对 APK 内版本身份；未知项明确标注。
4. 每个软件版本只归档一个 APK 和 sidecar，不按 Buildkite 编号建立档案。
5. 同步 [版本总表](../../release/INDEX.md)、[机器清单](../../release/manifest.json)、[保险目录说明](../../insurance/README.md)、[完整文件目录](../../index/FILE-CATALOG.md) 和 [工作日志](../../WORK-LOG.md)。
6. 不创建 GitHub Release/Tag；不把 Buildkite Artifact 或外部链接当作仓库内归档。
