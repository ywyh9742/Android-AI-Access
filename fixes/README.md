# 缺陷、修复与实测记录索引

> 本目录只保存有长期追溯价值的缺陷调查、修复说明和版本专题实测记录。当前软件版本状态以 [版本总表](../release/INDEX.md) 为准；本页只负责按主题找到专题资料。

## 按主题查找

| 主题 | 入口 |
|---|---|
| 版本级实测、界面回退与归档专题 | [版本总表](../release/INDEX.md) 中的对应版本链接 |
| 0.2.3–0.2.6 历史版本归档与反馈 | [0.2.3–0.2.6 版本归档记录](0.2.3-0.2.6_VERSION_ARCHIVE.md) |
| 0.2.7 / 0.2.8 实测记录 | [版本实测记录](VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md) |
| 0.2.9 实测记录 | [0.2.9 测试记录](0.2.9_TEST_RECORD.md) |
| 0.2.10 实测记录 | [0.2.10 测试记录](0.2.10_TEST_RECORD.md) |


## 0.0.11

- [Consolidated Android CI diagnostics](0.0.11_ANDROID-CI-DIAGNOSTICS.md) — one text artifact aggregates JVM JUnit failures, Lint issues, Python failures and Gradle/build diagnostics.

- [Maven Central rate-limit and Gradle memory hardening](0.0.11_ANDROID-CI-DEPENDENCY-RESILIENCE.md) — #1274 HTTP 429 dependency-resolution failure, mirror-first repository ordering and Metaspace adjustment.

- [Android instrumentation-test compilation coverage](0.0.11_ANDROIDTEST-CI-COVERAGE.md) — CI now compiles the androidTest APK so instrumentation test sources cannot silently escape compilation checks.

- [Buildkite test-report collection reliability](0.0.11_BUILDKITE-ARTIFACT-COLLECTION-FIX.md) — required Docker output copies and HTML/JUnit artifact uploads must not fail silently.

- [Buildkite #1266 shell-variable expansion fix](0.0.11_BUILDKITE-1266-SHELL-EXPANSION-FIX.md) — move nested validation logic into a checked-in script so Buildkite interpolation cannot erase local Bash variables.

- [Buildkite #1220 Pipeline 修复记录](0.0.11_BUILDKITE-1220-PIPELINE-FIX.md) — Docker shell 续行与 ARM64 架构不匹配导致的 CI 启动失败。
- [Buildkite #1227 AAPT2 架构修复记录](0.0.11_BUILDKITE-1227-AAPT2-ARM64-FIX.md) — ARM64 上 AAPT2 架构兼容、远程 Docker 工作区问题，以及 #1246 后改用原生 ARM64 AAPT2 的 CI 修复记录。

## 记录规则

- 一份专题记录只维护一个主题；版本总表只保留摘要并链接专题。
- 用户实测反馈按原意记录；CI、模拟器、实机结果分开，不互相代替。
- 不按 CI 构建编号创建独立版本或重复记录。
- 新增、移动或改名记录后，同步更新 [完整文件目录](../index/FILE-CATALOG.md) 和 [工作日志](../WORK-LOG.md)。
- 不删除历史证据；纠正错误时保留可追溯事实。
