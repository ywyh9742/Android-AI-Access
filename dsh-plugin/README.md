# Feiyu Android Agent Runtime (FAAR)

**Android device control, visual perception, and agent-driven task automation for DSH.**

Feiyu Android Agent Runtime connects DSH to an Android device over an already-authorized ADB Wireless debugging connection. It does not install an APK.

## Autonomous mode (0.7.0)

The current DSH root Agent can be driven through the public `ctx.agents.currentInitiator()` and `agent.followup()` APIs. `skypilot_autopilot_start` captures that exact live Agent and schedules bounded follow-up turns. The selected backend determines which Android control tools are used and whether Feiyu Android Agent Runtime's own touch input is unlocked. Each turn is instructed to inspect recent buffered frames, perform at most one small reversible action, and verify the result. The default is 20 cycles with a 6-second pause; limits are 1–120 cycles and 3–30 seconds. The loop stops and relocks touch input on a stop request, iteration limit, plugin error, or unload. Use `skypilot_autopilot_status` to inspect it and `skypilot_autopilot_stop` as an emergency stop.

## Unified Android backend (0.7.0)

`skypilot_autopilot_start` accepts `controlBackend`:

- `auto` (default): prefer the already-installed `dsha-computer-use-android` MCP tools for the physical main display; fall back to Feiyu Android Agent Runtime's own ADB observer and input tools only when those DSH tools are unavailable in the active Agent session.
- `dsha`: use the existing DSH Android tools only. Feiyu Android Agent Runtime's own ADB touch input remains locked.
- `adb`: use the standalone Feiyu Android Agent Runtime ADB implementation.

The DSH-native route asks the Agent to use the registered `mcp__dsha-android__android_screenshot`, `android_get_state`, `android_node`, `android_click`, and `android_swipe` tools with their live schemas. It deliberately does not use `dsh-tool-vscreen`, because the current game workflow is defined around the physical main display. No private DSHA HTTP endpoint is guessed or called by this integration. The DSH-native route depends on those tools being loaded into the same Agent session; it is not yet a merged package containing the Android-control plugin itself.

The stop tool halts future Feiyu Android Agent Runtime cycles and locks Feiyu Android Agent Runtime's own ADB input. It cannot revoke a separate DSHA MCP tool call already running inside the current Agent turn. The DSH-native path therefore asks the Agent to close its phone-control task after the current turn becomes idle; do not treat this as a hard interrupt for an in-flight DSHA action.


This is a bounded agent loop, not a guarantee of unattended success: the selected DSH model must support vision and have the Feiyu Android Agent Runtime tools available. The model decides whether to act. Keep the phone awake and ADB connected. Stop immediately if the UI enters an unexpected or sensitive state.

## Full engineering diagnostic (0.7.0)\n\nRun `skypilot_full_diagnostic` before relying on screen capture. It checks ADB binary availability, authorized device state, actual screenshot capture, PNG validation and bounds, DSH `saveImages` normalization, and the actual returned attachment media type. It never assumes the requested MIME type is the stored MIME type. The report labels unsupported DSHA entity-screen and MediaProjection routes explicitly instead of guessing private endpoints or silently pretending they work. A `POLICY_BLOCKED` response is reported as a platform restriction and is never bypassed. The diagnostic is read-only and leaves touch locked. Passing simulated CI tests is not a substitute for this on-device diagnostic. This diagnostic does not certify Agent API semantics, Android background survival, game compatibility, or long-duration stability; those require host integration and real-device soak tests.\n\n## Expanded engineering checks (0.7.0)\n\nThe read-only `skypilot_full_diagnostic` now additionally checks the Node runtime/platform, PNG decoder and encoder availability, worker file presence, temporary-directory write/read/delete capability, memory telemetry, touch pre-unlock environment, and explicit device-selection configuration. Screenshot and rolling-frame attachment paths validate the actual returned MIME type and dimensions rather than trusting the requested input metadata. The diagnostic is deliberately non-destructive: it does not clear old cache directories, change Android permissions, kill unrelated processes, or unlock touch. Checks that depend on an actual device or DSH host are reported as skipped/unavailable when they cannot be verified.\n\n## Main workflow

1. `skypilot_connect` — connect to the paired Android device endpoint.
2. `skypilot_device_status` — verify the device is online.
3. `skypilot_watch_start` — start a detached background screen observer.
4. `skypilot_watch_analyze` — attach the newest sampled frames in chronological order for vision analysis.
5. For one-shot assistance, the vision model interprets frames and may call `skypilot_tap` or `skypilot_swipe`. For bounded autonomous operation, call `skypilot_autopilot_start`; inspect with `skypilot_autopilot_status` and stop with `skypilot_autopilot_stop`.
6. `skypilot_watch_status` — inspect capture health and buffered frame count.
7. `skypilot_watch_stop` — stop capture; the last frames remain available for analysis.

Screenshot attachments are converted to clean RGB PNG (without an alpha channel) and bounded to 3.8 megapixels, 8192 pixels per side, and 3.5 MiB. This keeps the PNG eligible for DSH's pass-through normalization path instead of letting the attachment store convert opaque screenshots to JPEG or alpha screenshots to WebP, which conflicts with DSH tool image-output validation that requires PNG. Larger screenshots are proportionally downscaled with bilinear sampling before storage. Source decoding is capped at 16 megapixels to avoid excessive memory use. Observer process checks verify the actual worker command line before reporting or terminating a PID, preventing stale PID files from targeting an unrelated process. Plugin unload also stops its background observer. The observer defaults to one screenshot per second and a rolling buffer of 12 frames. The interval can be set from 500 to 5000 ms and the buffer from 3 to 30 frames. It runs as a detached Node child process, so it continues after the start tool returns. Capture is sampled PNG screenshots, not a native real-time video stream.

## Touch control and safety

Touch input starts locked unless `SKYPILOT_ALLOW_INPUT=1` is present in the DSH process environment. Alternatively, call `skypilot_input_unlock` after the user explicitly requests device control; this unlock lasts only for the current plugin process. Call `skypilot_input_lock` to lock it immediately. Tap and swipe coordinates are validated against current screen dimensions. Always analyze recent frames before acting, use short bounded gestures, and re-check the screen after each action.

Feiyu Android Agent Runtime does not run a separate model process. Autonomous mode repeatedly wakes the existing DSH Agent through its public Agent API; each turn is still executed by the configured DSH model and tool loop.

## Android setup

1. Enable Developer options and Wireless debugging on Android.
2. Pair using `adb pair HOST:PAIR_PORT PAIRING_CODE` in the environment where DSH can reach ADB.
3. Connect with `skypilot_connect` using the separate device connection endpoint (not the pairing port).
4. Verify with `skypilot_device_status`.

Set `SKYPILOT_ADB` if ADB is not on PATH. Set `SKYPILOT_DEVICE_SERIAL` when multiple devices are connected.

## Limitations

- Wireless debugging can disconnect; Android may suspend or restrict capture when the screen is locked.
- ADB screenshot sampling is not full-motion video and may be too slow for fast game scenes.
- This plugin does not request Accessibility or MediaProjection permissions.
- Some games restrict automation; check their current rules. No ban-safety guarantee is made.
- Do not use unattended control where an incorrect touch could cause purchases, deletion, account changes, or other irreversible actions.

## Install

The GitHub Actions workflow tests, packs, and publishes a versioned `.tgz` release when plugin files change. Download the newest release asset and install it into the intended DSH profile:

```sh
dsh plugin --profile <your-profile> add /absolute/path/to/feiyu-android-agent-runtime-<version>.tgz
```

Restart that DSH profile after updating.

Engineering release: `0.7.0` adds selectable DSH-native/ADB control backends for gameplay and general Android tasks, while retaining read-only diagnostics and standalone ADB control. Existing `skypilot_*` tool IDs and `SKYPILOT_*` environment variables remain unchanged for compatibility.

## 大肥鱼游戏自动化模块（随包提供）

本版本把游戏自动化技能和 simple-live 语音提交脚本一并放入 npm 安装包：

- `skills/game-autopilot/SKILL.md`：实体主屏游戏观察与操作流程、风险禁区、直播采集兼容性验收和低 Token 工作方式。
- `scripts/say.mjs`：向本机 `simple-live` 的 `/api/say` 提交不超过 80 字的解说。
- `install-game-autopilot.sh`：将技能复制到 DSH 工作区。默认工作区为 `/root/Documents/deepseek-harness/default-workspace`，可通过 `DSH_WORKSPACE` 指定其他路径。目标目录已存在时脚本会停止，不覆盖、不删除已有内容。

安装插件包后，在解压出的包目录运行：

```sh
sh install-game-autopilot.sh
```

随后在 DSH 会话中读取并遵循 `skills/game-autopilot/SKILL.md`。该技能只在用户明确要求后操作手机；首次只做短验收。

## Android 原生控制组件的打包边界

当前 `dsh-plugin` 已支持优先调用 DSH 会话中已有的 `mcp__dsha-android__*` 工具，并保留 ADB 后备路径。但本仓库本次尚未包含 `dsha-computer-use-android` 的完整源码，也没有把它变成同一个 npm 包内的原生 MCP server。原因是当前可读取的项目归档没有找到该组件源码目录；仅凭工具名称和接口盘点不能安全复原实现。

因此，当前包会带上 FAAR 插件、游戏技能和语音脚本，但实体屏 DSHA 控制服务仍需由 DSH 环境原先提供。拿到 `dsha-computer-use-android` 的真实源码后，才能继续完成单包物理合并；在此之前不会伪称已合并，也不会用另一个插件冒充合并结果。

## 首次真机验收

CI 通过只说明包可构建、自动化测试通过，不代表 Redmi K80 已实测。首次验收应依次验证实体屏语义树、截图、一次可逆操作、结束控制任务，再验证抖音直播伴侣采集期间是否仍可读取画面。若采集冲突，立即停止坐标控制，不创建虚拟屏绕过。

