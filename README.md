# Android AI Access

## 一款将 AI 接入 Android 设备的软件

让 AI 不只停留在聊天，也能理解手机界面，并在权限允许的范围内协助处理日常任务。

- **它是什么：** 一个连接 AI 与 Android 设备的软件。
- **能做什么：** 帮助 AI 获取界面信息、理解当前场景，并辅助进行操作。
- **项目状态：** 仍在开发和测试中，实际能力以对应软件版本及实测记录为准。

## 仓库入口

- [AI 工作总入口与维护规则](AI-START-HERE.md)
- [按任务快速查找](index/QUICK-FIND.md)
- [版本总表、APK 与实测记录](release/INDEX.md)
- [机器可读版本清单](release/manifest.json)
- [源码快照导航](release/source-code/README.md)
- [缺陷、修复与实测记录](fixes/README.md)
- [仓库工作日志](WORK-LOG.md)

## 目录结构

| 路径 | 用途 |
|---|---|
| `development/android/` | 当前 Android 应用工程 |
| `config/` | 仓库级构建与维护配置 |
| `tools/` | 独立开发、分析和客户端工具 |
| `experiments/` | 研究与实验资料 |
| `fixes/` | 缺陷、修复和版本实测记录 |
| `index/` | 项目导航、架构和文件索引 |
| `insurance/` | APK 与 SHA-256 备份 |
| `release/` | 软件版本清单和不可变源码快照 |

## 归档说明

APK 归档用于备份、还原和查找，不等于公开发行。内部测试版使用 `0.0.x`，内部正式验证版使用 `0.x.0`；只有真正对外发行时才使用独立的 `vX.Y.Z` 版本号。当前最新测试版为 0.0.23，视觉通道工具申请机制已完成 CI 构建与归档；真实模型图片请求、模拟器和实机验证仍待完成。状态以版本总表为准。
