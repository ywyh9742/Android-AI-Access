# Android AI Access Local APK Analysis MCP Bridge

A standalone, loopback-only development and analysis tool. It exposes bounded, read-only APK/DEX inspection, JADX source analysis and offline Bluetooth-capture analysis through an MCP endpoint that Android AI Access can connect to. Androguard, JADX and rardex are external tools; they are not bundled into the Android application.

## Capabilities

- `list_apks`: list APK files from the configured input directory.
- `inspect_apk`: parse package/version/SDK/permissions/activities/DEX metadata with Androguard 4.1.4.
- `decompile_apk`: use JADX CLI to create a new Java/XML output directory. Existing output directories are never overwritten.
- `list_decompiled_projects`: list generated project folders.
- `search_bluetooth_source`: search decompiled Java/Kotlin/Smali/XML for BLE APIs, UUIDs or other text.
- `read_decompiled_source`: read a bounded source excerpt from a project.
- `list_bluetooth_captures`: list local Android HCI btsnoop/log files.
- `inspect_bluetooth_capture`: run rardex offline `snoop info/gatt/timeline/features` parsing.
- `infer_bluetooth_protocol`: export one captured GATT handle/direction and run rardex's local frame/checksum/command inference.

The bridge does not install, launch, patch, re-sign, modify or execute the target APK. It does not accept shell commands, arbitrary executable paths or arbitrary filesystem paths from MCP arguments. APK names are restricted to the configured input folder; source reads are restricted to generated project folders.

## Setup in Termux / Ubuntu proot

1. Make the APK input folder accessible. In Termux, run `termux-setup-storage` once if shared storage has not been granted.
2. Install Python 3.11+, Java 17+ and Git (rardex is pinned to a reviewed Git commit).
3. Install Androguard:

```bash
cd experiments/development-and-testing/androguard-mcp-bridge
python3 -m venv .venv
. .venv/bin/activate
python -m pip install --upgrade pip
python -m pip install -r requirements.txt

PyPI currently lists the Androguard 4.1.4 wheel without build provenance. Before installing it on a production device, download the wheel separately and verify its SHA-256 against the PyPI release file metadata: `6265a6d4007401cf5a62a98fa99a1c2994644d4311da031a5398efe3bcaa63b0`. If the checksum differs, stop and do not install.
```

4. Install the official Apache-2.0 JADX release separately and put its `jadx` launcher on `PATH`. Verify with `jadx --version`. The pinned MIT rardex package is installed by `requirements.txt`; its optional `[ble]` extra is deliberately not installed.
5. Run the standard-library safety tests: `python -m unittest -v`.
6. Start the bridge:

```bash
export FAAR_APK_ROOT="/storage/emulated/0/Download"
export FAAR_DECOMPILED_ROOT="$HOME/faar-apk-lab"
python server.py
```

The server prints a random bearer token once. Keep the process running while FAAR connects. It binds only to `127.0.0.1:18768`; it does not listen on Wi-Fi/LAN interfaces. Optional environment variables: `FAAR_MCP_PORT`, `FAAR_MCP_TOKEN`, `FAAR_APK_ROOT`, `FAAR_DECOMPILED_ROOT`.

## Connect from Android AI Access

Open **Plugins & Extensions → MCP External Connector** and enter:

- Connector ID: `androguard`
- Display name: `Local APK Lab`
- MCP URL: `http://127.0.0.1:18768/mcp`
- Bearer Token: the token printed by the bridge

Tap **Test connection and discover tools**. The discovered tools become available in AI chat and multi-model collaboration. Each tool call requires a separate FAAR confirmation.

## Bluetooth capture flow

Place an Android HCI snoop capture (`.log`, `.btsnoop`, `.snoop` or `.cfa`) in the configured input folder. Use `list_bluetooth_captures`, then `inspect_bluetooth_capture` with `info`, `gatt`, `timeline` or `features`; for a characteristic handle, use `infer_bluetooth_protocol` with `tx` or `rx`. rardex runs only offline capture parsing and protocol inference. Peer MAC addresses are redacted before results reach the model. FAAR does not expose rardex's live `scan`, `gatt ADDR` or `ctl` commands, does not install its optional `bleak` radio dependency, and does not let the analyzer compete with FAAR's native Android GATT session owner.

## APK source flow

1. AI calls `list_apks`.
2. AI calls `inspect_apk` to collect manifest and DEX facts locally.
3. If source-level inspection is needed, AI requests `decompile_apk`; JADX writes to a new project folder.
4. AI calls `search_bluetooth_source` for BluetoothGatt, BluetoothDevice, UUIDs, vendor protocol classes or user-specified strings.
5. AI reads only relevant excerpts with `read_decompiled_source`.
6. Unknown protocol semantics remain hypotheses until corroborated by captured BLE/GATT evidence and user-authorized device testing. No write command is replayed.


## Limits and safety

- APK input and HCI capture input are each capped at 256 MiB. JADX is capped at 120 seconds; rardex commands are capped at 60 seconds each and protocol frame exports at 16 MiB; source search is capped at 1,500 files / 32 MiB / 100 matches; source reads are capped at 128 KiB / 200 lines.
- A decompile timeout can leave partial output. The tool returns `UNKNOWN_OUTCOME`; inspect existing projects before retrying.
- The bridge binds to loopback and requires a bearer token. Do not change the bind address to `0.0.0.0` or expose this endpoint to a network.
- MCP tool arguments go to the local bridge; tool results are returned to the configured AI model. A localhost bridge does **not** make hosted inference local. To keep source excerpts on-device, use a local model endpoint such as Ollama and verify the model's commercial-use license.
- Analyze only applications you own or are authorized to inspect. Decompiled source, vendor protocol details, trademarks and firmware may remain subject to third-party rights.
