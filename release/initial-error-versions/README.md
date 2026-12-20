# 初始错误版本合集

本目录用于集中保存 Buildkite #24、#26–#32、#37、#39、#40，共 11 个历史 APK。按用户要求压缩为一个 ZIP，目标文件名：

`FAAR-Initial-Error-Versions.zip`

## 重要状态提示

“初始错误版本”是历史归档分组名称，不表示这 11 个构建均已被实机确认闪退。当前历史聊天只能证明 2026-12-15 曾有约 2.7–2.77 MB 的 FAAR Debug 安装包闪退反馈，尚未将这些反馈精确映射到本组 Buildkite 构建编号。

## ZIP 内部结构

```text
FAAR-Initial-Error-Versions.zip
├── MANIFEST.json
├── README.md
├── Build-024/
│   └── app-debug.apk
├── Build-026/
│   └── app-debug.apk
...
└── Build-040/
    └── app-debug.apk
```

实际目录只包含清单列出的 11 个构建；不应虚构不存在的构建。每个 APK 保留构建号，避免同名覆盖。

## 已知来源属性

- #24：67,593,852 字节
- #26–#32、#37、#39、#40：每个 67,610,236 字节
- 原始文件名均为 `app-debug.apk`
- SHA-256 和 ZIP 内部校验值：待取得实际文件后计算

## 溯源入口

- 总索引：`../INDEX.md`
- 机器清单：`../manifest.json`
- 字段规范：`../TRACEABILITY.md`

每个成员均须在 ZIP 内的 `MANIFEST.json` 记录来源构建、原始文件名、字节数、SHA-256、测试状态、归档成员路径和说明。