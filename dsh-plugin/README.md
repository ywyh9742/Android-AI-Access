# DSH FAAR Android Runtime

A native DeepSeek Harness plugin that exposes FAAR Android screen status and AccessibilityService gestures as model-callable tools. The connector runs in the DSH Node process on the **same Android device**. FAAR binds to loopback only (127.0.0.1); this is not a LAN or remote connector.

## Tools exposed to the agent

- `faar_status`: capture state, AccessibilityService state, paired-automation authorization, H.264 socket state, and received-frame counters.
- `faar_look`: fetch the newest frame decoded from the continuous H.264 stream and attach it as a durable image for an image-capable model.
- `faar_tap`: tap physical screen coordinates through Android AccessibilityService.
- `faar_swipe`: swipe physical screen coordinates through Android AccessibilityService.

Tools are registered through the native DSH `ctx.tools.register(defineTool(...))` API. They are model-callable; control gestures should only be invoked when the agent has a grounded reason to interact. A successful Android gesture callback does not prove that the target app accepted the action.

## Install and configure

The package includes a `dsh.bundle.patch` manifest pointing to `cordis.patch.yml`. Install it into the intended profile with the normal DSH plugin manager. The bundle patch inserts the plugin and its default ports.

Before using gesture tools, open **设置 → AI 操作权限** in FAAR and enable **允许 Agent 自动点击与滑动**. It is off by default; without this explicit opt-in, `faar_tap` and `faar_swipe` are rejected with `user_consent_required`. This is a session-wide consent switch, not per-gesture approval. Replace the empty `token` value in that profile's `cordis.patch.yml` with the per-install 48-character pairing token shown in the FAAR dashboard. The connector sends this token as a newline-terminated handshake before opening either video or JPEG data, and includes it in every command. Keep the token local; do not commit it, paste it into public chat, or expose the bridge ports outside loopback.

Configuration fields:

- `token`: required FAAR pairing token
- `videoPort`: default `18765`
- `commandPort`: default `18766`
- `framePort`: default `18767`
- `commandTimeoutMs`: default `5000`

## Bluetooth research: specialist parser first, AI second

Bluetooth transport remains a native Android FAAR capability. The DSH connector adds a separate, offline analysis stage; it does not replace Android's Bluetooth stack or silently connect to nearby devices.

Available tools:
- `faar_bt_native_snapshot`: retrieve the Android-native user's existing GATT inventory and up to 20 recent read/notify observations through the authenticated loopback bridge, then normalize the evidence locally before model interpretation. Requires FAAR master switch, high-privilege mode, and the explicit "允许配对 Agent 读取蓝牙观察数据" permission. It does not start any radio operation.
- `faar_bt_toolchain_status`: detect `rardex`, `tshark`, JADX, apktool, binwalk, Ghidra and btmon on the DSH host.
- `faar_bt_analyze_capture`: run `rardex` first against a user-supplied Android HCI btsnoop capture, then run `tshark` as an optional independent pass. AI handoff is marked ready only after at least one specialist rardex report succeeds.
- `faar_bt_gatt_inventory`: normalize a supplied native GATT inventory before model interpretation.
- `faar_bt_compare_gatt` and `faar_bt_payload_diff`: compare two observations or payload samples without inventing command meanings.
- `faar_bt_observation_plan`: propose read/notify experiments; writable characteristics are marked manual-review-only.

Primary parser: [orbitratechnology/rardex](https://github.com/orbitratechnology/rardex) (MIT, Python 3.11+, no mandatory dependencies). It runs on the DSH host, not inside the Android APK. On a Linux DSH host, install it in an isolated virtual environment from its upstream repository:

```sh
git clone https://github.com/orbitratechnology/rardex.git
cd rardex
python3 -m venv .venv
. .venv/bin/activate
pip install -e .
```

Then ensure the virtual environment's bin directory is on the DSH process PATH so `which rardex` can find it.

Place captures in the dedicated directory before analysis:

```sh
mkdir -p ~/.dsh/faar/bluetooth-captures
cp /path/to/your/capture.btsnoop ~/.dsh/faar/bluetooth-captures/
```

The analyzer refuses paths outside this directory (including symlinks escaping it). Set `FAAR_BT_CAPTURE_DIR` only if you deliberately want another dedicated folder. This prevents an AI tool call from reading arbitrary files elsewhere on the DSH host.

The plugin never installs external tools automatically. Missing `rardex` is reported as unavailable; it is not replaced by an LLM guess. Capture analysis is offline and read-only. It does not scan, pair, connect, write, clone, spoof, or MITM a device. Only analyze captures and devices you own or are authorized to inspect.

## Video transport boundary

The plugin consumes FAAR's original framed H.264 access units from TCP 18765 and counts incoming frames. It emits each original frame on the DSH context as `faar/video-frame` with `{ ptsUs, flags, data }`, where `data` is a Node Buffer. The APK also decodes the same H.264 stream with Android MediaCodec and exposes the newest decoded JPEG frame on loopback TCP 18767. `faar_look` stores that frame through `ctx.attachments` and returns a native image content block to the model.

**Important:** the continuous source remains H.264 video, not a screenshot sequence. `faar_look` samples the newest decoded frame from that stream because current model routes generally accept image blocks rather than a native live-video block. The selected model route must support image input; generic text-only models cannot inspect the frame.

## Build

GitHub Actions runs syntax checks, transport tests, DSH tool-registration tests, npm packaging, and artifact upload. Each `.tgz` artifact is accompanied by a SHA-256 checksum for transfer-integrity verification. The checksum detects accidental corruption; it is not an official certification or publisher signature. FAAR does not operate an official plugin catalogue or signing hierarchy. DSH plugins execute in the DSH host environment, so install only packages and code you personally trust.


The command bridge is started by FAAR independently of screen projection. This means native BLE observation export does not require the user to start screen recording; video streaming remains a separate, user-authorized session. If the BLE export permission is disabled, the native snapshot tool is denied by FAAR itself.
