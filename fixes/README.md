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
| 0.0.12 实机测试记录 | [0.0.12 测试记录](0.0.12_TEST_RECORD.md) |
| 0.0.13 用户实测反馈 | [0.0.13 测试记录](0.0.13_TEST_RECORD.md) |
| 0.0.14 UI 修复与验证 | [0.0.14 测试记录](0.0.14_TEST_RECORD.md) |
| 0.0.15 开发、模拟器与实机验证 | [开发记录](0.0.15_DEVELOPMENT_RECORD.md) · [测试记录](0.0.15_TEST_RECORD.md) |
| 0.0.16 实机反馈与开发/构建记录 | [测试记录](0.0.16_TEST_RECORD.md) · [开发记录](0.0.16_DEVELOPMENT_RECORD.md) |
| 0.0.17 开发与实测 | [测试记录](0.0.17_TEST_RECORD.md) · [开发记录](0.0.17_DEVELOPMENT_RECORD.md) |
| 0.0.18 开发与实测 | [测试记录](0.0.18_TEST_RECORD.md) · [开发记录](0.0.18_DEVELOPMENT_RECORD.md) |
| 0.0.19 开发、构建、归档与实测状态 | [测试记录](0.0.19_TEST_RECORD.md) · [开发记录](0.0.19_DEVELOPMENT_RECORD.md) |
| 0.0.20 屏幕识别可靠性修复 | [测试记录](0.0.20_TEST_RECORD.md) · [开发记录](0.0.20_DEVELOPMENT_RECORD.md) |
| 0.0.21 大厅、模型思考强度、AI 配置删除与设置导航 | [测试记录](0.0.21_TEST_RECORD.md) · [开发记录](0.0.21_DEVELOPMENT_RECORD.md) |
| 0.0.22 联网搜索与统一 AI 接入管理总面板 | [测试记录](0.0.22_TEST_RECORD.md) · [开发记录](0.0.22_DEVELOPMENT_RECORD.md) |
| 0.0.23 视觉通道资格修复 | [测试记录](0.0.23_TEST_RECORD.md) · [开发记录](0.0.23_DEVELOPMENT_RECORD.md) |
| 0.0.24 图像优先链路 | [测试记录](0.0.24_TEST_RECORD.md) · [开发记录](0.0.24_DEVELOPMENT_RECORD.md) |
| 0.2.0 内部正式验证（基于 0.0.22） | [验证记录](0.2.0_TEST_RECORD.md) · [开发记录](0.2.0_DEVELOPMENT_RECORD.md) |
| 0.2.0 内部正式验证（基于 0.0.22） | [验证记录](0.2.0_TEST_RECORD.md) · [开发记录](0.2.0_DEVELOPMENT_RECORD.md) |


## 0.0.21 开发与实测

- [0.0.21 开发记录](0.0.21_DEVELOPMENT_RECORD.md) · [测试记录](0.0.21_TEST_RECORD.md)：第21版功能实现与自动化/实机验证状态。

## 记录规则

- 一份专题记录只维护一个主题；版本总表只保留摘要并链接专题。
- 用户实测反馈按原意记录；CI、模拟器、实机结果分开，不互相代替。
- 不按 CI 构建编号创建独立版本或重复记录。
- 新增、移动或改名记录后，同步更新 [完整文件目录](../index/FILE-CATALOG.md) 和 [工作日志](../WORK-LOG.md)。
- 不删除历史证据；纠正错误时保留可追溯事实。


## 0.0.17–0.0.19 开发与实测

- [0.0.17 测试记录](0.0.17_TEST_RECORD.md) · [开发记录](0.0.17_DEVELOPMENT_RECORD.md)。
- [0.0.18 测试记录](0.0.18_TEST_RECORD.md) · [开发记录](0.0.18_DEVELOPMENT_RECORD.md)。
- [0.0.19 测试记录](0.0.19_TEST_RECORD.md) · [开发记录](0.0.19_DEVELOPMENT_RECORD.md)：APK、SHA-256 sidecar 与精确源码快照已归档；桥接/JVM/Lint/构建通过；模拟器诊断失败，Redmi K80 实机待测。
- [0.0.20 测试记录](0.0.20_TEST_RECORD.md) · [开发记录](0.0.20_DEVELOPMENT_RECORD.md)：APK/SHA-256/源码快照已归档；CI 通过、模拟器矩阵失败；Redmi K80 实测反馈界面仍有一些优化问题（具体项待补充）。

## 内部正式验证版本

- [0.1.0 开发记录](0.1.0_DEVELOPMENT_RECORD.md)
- [0.1.0 验证记录](0.1.0_TEST_RECORD.md)
- [0.2.0 验证记录](0.2.0_TEST_RECORD.md)：与 0.0.22 同一功能版本，按 0.0.21/0.1.0 相同方式晋升。
- [0.2.0 验证记录](0.2.0_TEST_RECORD.md)：与 0.0.22 同一功能版本，按 0.0.21/0.1.0 相同方式晋升。
