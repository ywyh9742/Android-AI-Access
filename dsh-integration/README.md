# DSH 现有环境整合与验收

本目录提供在**已有 DSH 环境上增量安装 FAAR** 的脚本。它不是一份全新 DSH，也不会替换大肥鱼。

## 它会保留什么

脚本会先检查当前 profile 已经存在：

- `dsha-computer-use-android`：原有实体屏 Android 控制插件。
- `dsh-dafeiyu-evolve`：原有大肥鱼插件。

两者包名核对通过后，才下载本仓库分支、打包并通过 DSH 插件管理器安装 `feiyu-android-agent-runtime`，最后把游戏技能和语音脚本放进现有默认工作区。

默认使用 `web` profile 和 `/root/Documents/deepseek-harness/default-workspace`。可用环境变量 `DSH_PROFILE`、`DSH_HOME`、`DSH_WORKSPACE` 指定实际路径。

## 执行

在 DSH 主机终端运行：

```sh
sh dsh-integration/install-on-dsh.sh
```

也可以先下载本仓库分支，再从仓库根目录执行。脚本会自行克隆固定分支到临时目录并打包插件。

## 安装后验收

1. 重启对应 DSH profile。
2. 确认 FAAR 的 `skypilot_*` 工具已经注册。
3. 确认原有 `mcp__dsha-android__*` 工具仍然注册。
4. 先只读调用 Android 状态、语义树和截图。
5. 只有截图和语义树都正常，再由用户明确授权做一次可逆的普通点击；随后立即复查画面。
6. 最后测试一次短滑动，并调用结束控制任务。
7. 在不直播时通过后，再开启抖音直播伴侣采集，重复只读截图验收。出现采集冲突立即停止，不启用虚拟屏绕过。
8. 另行测试 `simple-live` 语音接口。语音失败不得影响手机控制。

## 安全边界

- 不覆盖已有的 game-autopilot 技能；发现内容不同就停止。
- 不编辑或替换原有 `dsh-dafeiyu-evolve`、`dsha-computer-use-android`、`cordis.patch.yml`、人设、账号、密钥和数据目录。
- 不删除文件，不清理缓存，不改权限，不解锁 ADB 输入。
- 安装过程只新增 FAAR 插件依赖和技能文件；由 DSH 自己的插件管理器维护 profile。
- 脚本会清理自己创建的临时下载目录，不触碰其他临时文件。

## 当前整合边界

FAAR 的 `auto` 后端会优先使用当前 DSH Agent 会话中已注册的原生 `dsha-computer-use-android` 工具；不可用时才按现有实现回退到 ADB。**这不是把原生 Android MCP 服务源码复制进 FAAR 包**，而是在原 DSH 环境中保留原服务并让 FAAR 调用它。

本仓库当前没有原生 `dsha-computer-use-android` 源码。因此必须在真实 DSH 主机上验证它的工具注册、截图和输入能力，不能仅凭依赖路径或 CI 通过宣称真机成功。
