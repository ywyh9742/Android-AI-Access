#!/usr/bin/env python3
"""Loopback-only MCP bridge for local APK analysis with Androguard and JADX.

No shell command is accepted from MCP arguments. APK paths and decompiled paths
are constrained to configured roots. The target APK is parsed, never installed
or executed.
"""
from __future__ import annotations

import base64
import hmac
import json
import os
import re
import secrets
import shutil
import subprocess
import sys
import threading
import uuid
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Any

PROTOCOL_VERSION = "2026-07-28"
HOST = "127.0.0.1"
PORT = int(os.environ.get("FAAR_MCP_PORT", "18768"))
TOKEN = os.environ.get("FAAR_MCP_TOKEN") or secrets.token_urlsafe(32)
APK_ROOT = Path(os.environ.get("FAAR_APK_ROOT", "/storage/emulated/0/Download")).expanduser().resolve()
OUTPUT_ROOT = Path(os.environ.get("FAAR_DECOMPILED_ROOT", str(Path.home() / "faar-apk-lab"))).expanduser().resolve()
MAX_REQUEST_BYTES = 512 * 1024
MAX_APK_BYTES = 256 * 1024 * 1024
MAX_CAPTURE_BYTES = 256 * 1024 * 1024
MAX_SOURCE_BYTES = 1024 * 1024
MAX_TOTAL_SEARCH_BYTES = 32 * 1024 * 1024
MAX_READ_BYTES = 128 * 1024
MAX_SEARCH_FILES = 1500
MAX_SEARCH_MATCHES = 100
ALLOWED_SOURCE_SUFFIXES = {".java", ".kt", ".smali", ".xml", ".txt"}
CALL_GATE = threading.BoundedSemaphore(2)

TOOLS = [
    {
        "name": "list_apks",
        "description": "列出配置下载目录中的 APK 文件名和大小。只读，不安装、不运行 APK。",
        "inputSchema": {"type": "object", "properties": {}, "additionalProperties": False},
    },
    {
    {
        "name": "list_bluetooth_captures",
        "description": "列出下载目录中的 Android HCI btsnoop/log 捕获文件。只读，不连接或控制蓝牙设备。",
        "inputSchema": {"type": "object", "properties": {}, "additionalProperties": False},
    },
    {
        "name": "inspect_bluetooth_capture",
        "description": "使用 MIT rardex 离线解析 HCI→L2CAP→ATT/GATT、RFCOMM/SPP 和耳机 HFP/AVRCP/A2DP 证据。仅解析本地捕获文件，不操作蓝牙硬件。",
        "inputSchema": {
            "type": "object",
            "properties": {
                "capture_name": {"type": "string"},
                "view": {"type": "string", "enum": ["info", "gatt", "timeline", "features"]},
                "gap": {"type": "integer", "minimum": 0, "maximum": 30},
            },
            "required": ["capture_name", "view"],
            "additionalProperties": False,
        },
    },
    {
        "name": "infer_bluetooth_protocol",
        "description": "从本地 HCI 捕获中导出指定 GATT handle 和方向的帧，并用 rardex 机器推断前缀、长度、校验和、命令 ID 与参数字段；不会发送任何蓝牙写入。",
        "inputSchema": {
            "type": "object",
            "properties": {
                "capture_name": {"type": "string"},
                "handle": {"type": "string", "description": "例如 0x0012"},
                "direction": {"type": "string", "enum": ["tx", "rx"]},
            },
            "required": ["capture_name", "handle", "direction"],
            "additionalProperties": False,
        },
    },
        "name": "inspect_apk",
        "description": "使用 Androguard 本地解析 APK Manifest、包名、版本、权限、Activity 和 DEX 数量；不会执行 APK。",
        "inputSchema": {
            "type": "object",
            "properties": {"apk_name": {"type": "string", "description": "list_apks 返回的文件名"}},
            "required": ["apk_name"],
            "additionalProperties": False,
        },
    },
    {
        "name": "decompile_apk",
        "description": "使用本机 JADX CLI 将 APK 静态反编译为 Java/XML/资源文件。只写入独立的新项目目录，不覆盖已有目录、不执行目标 APK。",
        "inputSchema": {
            "type": "object",
            "properties": {
                "apk_name": {"type": "string", "description": "list_apks 返回的文件名"},
                "project_id": {"type": "string", "description": "可选项目目录 ID；必须不存在，省略时自动生成"},
            },
            "required": ["apk_name"],
            "additionalProperties": False,
        },
    },
    {
        "name": "list_decompiled_projects",
        "description": "列出本机已经生成的 JADX 反编译项目。只读。",
        "inputSchema": {"type": "object", "properties": {}, "additionalProperties": False},
    },
    {
        "name": "search_bluetooth_source",
        "description": "在指定反编译项目的 Java/Kotlin/Smali/XML 中按普通文本搜索蓝牙 API、UUID 或协议线索；不执行代码。",
        "inputSchema": {
            "type": "object",
            "properties": {
                "project_id": {"type": "string"},
                "query": {"type": "string", "description": "普通文本，例如 BluetoothGatt、BluetoothDevice、2A19 或 UUID"},
            },
            "required": ["project_id", "query"],
            "additionalProperties": False,
        },
    },
    {
        "name": "read_decompiled_source",
        "description": "读取反编译项目中的有限源码行。路径必须位于项目目录内；最多 200 行、128 KiB。",
        "inputSchema": {
            "type": "object",
            "properties": {
                "project_id": {"type": "string"},
                "relative_path": {"type": "string"},
                "start_line": {"type": "integer", "minimum": 1},
                "max_lines": {"type": "integer", "minimum": 1, "maximum": 200},
            },
            "required": ["project_id", "relative_path"],
            "additionalProperties": False,
        },
    },
]


def _text_result(text: str, structured: dict[str, Any] | None = None, is_error: bool = False) -> dict[str, Any]:
    result: dict[str, Any] = {"content": [{"type": "text", "text": text[:12000]}], "isError": is_error}
    if structured is not None:
        result["structuredContent"] = structured
    return result


def _safe_apk(apk_name: str) -> Path:
    if not isinstance(apk_name, str) or not apk_name or len(apk_name) > 180:
        raise ValueError("APK 文件名无效。")
    if Path(apk_name).name != apk_name or apk_name in {".", ".."} or "/" in apk_name or "\\" in apk_name:
        raise ValueError("只允许使用 list_apks 返回的 APK 文件名，不接受路径。")
    if Path(apk_name).suffix.lower() != ".apk":
        raise ValueError("只支持 .apk 文件。")
    candidate = (APK_ROOT / apk_name).resolve()
    if candidate.parent != APK_ROOT or not candidate.is_file() or candidate.is_symlink():
        raise FileNotFoundError("APK 不存在于配置的下载目录。")
    if candidate.stat().st_size > MAX_APK_BYTES:
        raise ValueError("APK 超过 512 MiB 上限。")
    return candidate


def _project_root(project_id: str) -> Path:
    if not isinstance(project_id, str) or not re.fullmatch(r"[A-Za-z0-9_-]{1,48}", project_id):
        raise ValueError("项目 ID 无效。")
    root = (OUTPUT_ROOT / project_id).resolve()
    if not root.is_relative_to(OUTPUT_ROOT) or not root.is_dir():
        raise FileNotFoundError("反编译项目不存在。")
    return root


def _list_apks(_: dict[str, Any]) -> dict[str, Any]:
    APK_ROOT.mkdir(parents=True, exist_ok=True)
    items = []
    for path in sorted((p for p in APK_ROOT.iterdir() if p.suffix.lower() == ".apk"), key=lambda p: p.name.lower(), reverse=True)[:100]:
        try:
            if path.is_file() and not path.is_symlink() and path.suffix.lower() == ".apk" and path.stat().st_size <= MAX_APK_BYTES:
                items.append({"name": path.name, "sizeBytes": path.stat().st_size})
        except OSError:
            continue
    return _text_result(
        json.dumps({"apkRoot": str(APK_ROOT), "count": len(items), "items": items}, ensure_ascii=False),
        {"status": "COMPLETED", "items": items},
    )


def _inspect_apk(args: dict[str, Any]) -> dict[str, Any]:
    apk_path = _safe_apk(args.get("apk_name"))
    script = r'''
import json, sys
from androguard.misc import AnalyzeAPK
apk, dex_list, analysis = AnalyzeAPK(sys.argv[1])
def safe_call(name):
    fn = getattr(apk, name, None)
    if not callable(fn):
        return None
    try:
        value = fn()
        if isinstance(value, (list, tuple, set)):
            return [str(x) for x in list(value)[:100]]
        return None if value is None else str(value)
    except Exception as exc:
        return "unavailable: " + type(exc).__name__
print(json.dumps({
  "package": safe_call("get_package"),
  "versionName": safe_call("get_androidversion_name"),
  "versionCode": safe_call("get_androidversion_code"),
  "minSdk": safe_call("get_min_sdk_version"),
  "targetSdk": safe_call("get_target_sdk_version"),
  "permissions": safe_call("get_permissions") or [],
  "activities": safe_call("get_activities") or [],
  "dexCount": len(dex_list)
}, ensure_ascii=False))
'''
    completed = subprocess.run(
        [sys.executable, "-c", script, str(apk_path)],
        capture_output=True, text=True, timeout=90, check=False,
    )
    if completed.returncode != 0:
        raise RuntimeError((completed.stderr or completed.stdout or "Androguard 解析失败")[-2500:])
    try:
        data = json.loads(completed.stdout.strip().splitlines()[-1])
    except Exception as exc:
        raise RuntimeError("Androguard 输出无法解析：" + str(exc)) from exc
    return _text_result(json.dumps(data, ensure_ascii=False, indent=2), {"status": "COMPLETED", **data})


def _decompile_apk(args: dict[str, Any]) -> dict[str, Any]:
    apk_path = _safe_apk(args.get("apk_name"))
    jadx = shutil.which("jadx")
    if not jadx:
        raise RuntimeError("未找到 JADX CLI。请安装 Apache-2.0 许可的官方 JADX，并确保 jadx 位于 PATH。")
    project_id = args.get("project_id") or ("apk_" + uuid.uuid4().hex[:12])
    if not isinstance(project_id, str) or not re.fullmatch(r"[A-Za-z0-9_-]{1,48}", project_id):
        raise ValueError("项目 ID 仅允许字母、数字、下划线和连字符。")
    OUTPUT_ROOT.mkdir(parents=True, exist_ok=True)
    destination = (OUTPUT_ROOT / project_id).resolve()
    if not destination.is_relative_to(OUTPUT_ROOT) or destination.exists():
        raise FileExistsError("项目目录已存在或路径无效；为避免覆盖旧结果，请使用新的 project_id。")
    destination.mkdir(parents=True, exist_ok=False)
    try:
        completed = subprocess.run(
            [jadx, "-d", str(destination), str(apk_path)],
            capture_output=True, text=True, timeout=120, check=False,
        )
    except subprocess.TimeoutExpired:
        files = sum(1 for _ in destination.rglob("*") if _.is_file())
        return _text_result(
            "JADX 超过 120 秒执行上限。可能留下部分输出；请先调用 list_decompiled_projects 检查，不要盲目重复反编译。",
            {"status": "UNKNOWN_OUTCOME", "projectId": project_id, "partialFiles": files},
            is_error=True,
        )
    files = [p for p in destination.rglob("*") if p.is_file()]
    if completed.returncode != 0:
        detail = (completed.stderr or completed.stdout or "JADX 反编译失败")[-2500:]
        state = "UNKNOWN_OUTCOME" if files else "FAILED"
        return _text_result(
            "JADX 返回非零状态：" + detail + "\n项目目录保留在 " + str(destination),
            {"status": state, "projectId": project_id, "fileCount": len(files)},
            is_error=True,
        )
    summary = {
        "status": "COMPLETED",
        "projectId": project_id,
        "fileCount": len(files),
        "outputFolder": project_id,
        "stdout": (completed.stdout or "")[-1000:],
        "stderr": (completed.stderr or "")[-1000:],
    }
    return _text_result(json.dumps(summary, ensure_ascii=False, indent=2), summary)


def _list_projects(_: dict[str, Any]) -> dict[str, Any]:
    OUTPUT_ROOT.mkdir(parents=True, exist_ok=True)
    projects = []
    for path in sorted(OUTPUT_ROOT.iterdir(), key=lambda p: p.name.lower(), reverse=True)[:100]:
            if path.name == "rardex_exports":
                continue
        if path.is_dir() and not path.is_symlink():
            try:
                count = 0
                for item in path.rglob("*"):
                    if item.is_file():
                        count += 1
                    if count >= 5000:
                        break
                projects.append({"projectId": path.name, "fileCount": count, "countCapped": count >= 5000})
            except OSError:
                continue
    return _text_result(json.dumps(projects, ensure_ascii=False), {"status": "COMPLETED", "projects": projects})


def _search_bluetooth_source(args: dict[str, Any]) -> dict[str, Any]:
    root = _project_root(args.get("project_id"))
    query = args.get("query")
    if not isinstance(query, str) or not query.strip() or len(query) > 120:
        raise ValueError("搜索词必须为 1 到 120 个字符。")
    needle = query.casefold()
    matches = []
    bytes_scanned = 0
    truncated = False
    scanned = 0
    for path in root.rglob("*"):
        if not path.is_file() or path.is_symlink() or path.suffix.lower() not in ALLOWED_SOURCE_SUFFIXES:
            continue
        scanned += 1
        if scanned > MAX_SEARCH_FILES:
            truncated = True
            break
        try:
            size = path.stat().st_size
            if size > MAX_SOURCE_BYTES:
                truncated = True
                continue
            if bytes_scanned + size > MAX_TOTAL_SEARCH_BYTES:
                truncated = True
                break
            bytes_scanned += size
            with path.open("r", encoding="utf-8", errors="replace") as stream:
                for line_no, line in enumerate(stream, 1):
                    if needle in line.casefold():
                        relative = path.relative_to(root).as_posix()
                        matches.append({"path": relative, "line": line_no, "text": line.strip()[:240]})
                        if len(matches) >= MAX_SEARCH_MATCHES:
                            truncated = True
                            break
        except (OSError, UnicodeError):
            continue
        if len(matches) >= MAX_SEARCH_MATCHES:
            truncated = True
            break
    text = "\n".join(f'{m["path"]}:{m["line"]}: {m["text"]}' for m in matches)
    if not text:
        text = "未找到匹配项。"
    return _text_result(
        f"扫描文件数：{scanned}；匹配数：{len(matches)}；读取字节：{bytes_scanned}；结果截断：{truncated}\n{text}",
        {"status": "COMPLETED", "scannedFiles": scanned, "matches": matches, "bytesScanned": bytes_scanned, "truncated": truncated},
    )


def _read_source(args: dict[str, Any]) -> dict[str, Any]:
    root = _project_root(args.get("project_id"))
    relative = args.get("relative_path")
    if not isinstance(relative, str) or not relative or len(relative) > 500:
        raise ValueError("相对路径无效。")
    target = (root / relative).resolve()
    if not target.is_relative_to(root) or not target.is_file() or target.is_symlink():
        raise ValueError("只能读取项目目录中的普通文件。")
    if target.suffix.lower() not in ALLOWED_SOURCE_SUFFIXES:
        raise ValueError("只允许读取 Java/Kotlin/Smali/XML/TXT 文件。")
    if target.stat().st_size > MAX_READ_BYTES:
        raise ValueError("源码文件超过 128 KiB 读取上限。")
    start = max(1, min(int(args.get("start_line", 1)), 1_000_000))
    count = max(1, min(int(args.get("max_lines", 120)), 200))
    lines = target.read_text(encoding="utf-8", errors="replace").splitlines()
    selected = lines[start - 1:start - 1 + count]
    text = "\n".join(f"{start + index}: {line}" for index, line in enumerate(selected))
    return _text_result(
        text or "指定范围没有内容。",
        {"status": "COMPLETED", "path": target.relative_to(root).as_posix(), "startLine": start, "lineCount": len(selected)},
    )


def _safe_capture(capture_name: str) -> Path:
    if not isinstance(capture_name, str) or not capture_name or len(capture_name) > 180:
        raise ValueError("捕获文件名无效。")
    if Path(capture_name).name != capture_name or capture_name in {".", ".."} or "/" in capture_name or "\\" in capture_name:
        raise ValueError("只允许使用 list_bluetooth_captures 返回的文件名，不接受路径。")
    if Path(capture_name).suffix.lower() not in {".log", ".btsnoop", ".snoop"}:
        raise ValueError("只支持 Android HCI btsnoop/log 文件。")
    candidate = APK_ROOT / capture_name
    if candidate.is_symlink():
        raise ValueError("不允许通过符号链接读取捕获文件。")
    resolved = candidate.resolve()
    if resolved.parent != APK_ROOT or not resolved.is_file():
        raise FileNotFoundError("捕获文件不存在于配置的下载目录。")
    if resolved.stat().st_size > MAX_CAPTURE_BYTES:
        raise ValueError("HCI 捕获文件超过 256 MiB 上限。")
    return resolved


def _list_bluetooth_captures(_: dict[str, Any]) -> dict[str, Any]:
    APK_ROOT.mkdir(parents=True, exist_ok=True)
    items = []
    for path in sorted(APK_ROOT.iterdir(), key=lambda p: p.name.lower(), reverse=True):
        try:
            if path.is_file() and not path.is_symlink() and path.suffix.lower() in {".log", ".btsnoop", ".snoop"} and path.stat().st_size <= MAX_CAPTURE_BYTES:
                items.append({"name": path.name, "sizeBytes": path.stat().st_size})
                if len(items) >= 100:
                    break
        except OSError:
            continue
    return _text_result(json.dumps({"captureRoot": str(APK_ROOT), "count": len(items), "items": items}, ensure_ascii=False),
                        {"status": "COMPLETED", "items": items})


def _redact_capture_addresses(value: str) -> str:
    return re.sub(r"(?i)\b(?:[0-9a-f]{2}:){5}[0-9a-f]{2}\b", "[peer-address]", value)


def _inspect_bluetooth_capture(args: dict[str, Any]) -> dict[str, Any]:
    capture = _safe_capture(args.get("capture_name"))
    view = args.get("view")
    if view not in {"info", "gatt", "timeline", "features"}:
        raise ValueError("view 必须是 info、gatt、timeline 或 features。")
    executable = shutil.which("rardex")
    if not executable:
        raise RuntimeError("未找到 rardex CLI；请按 tools/androguard-mcp-bridge/README.md 安装 MIT 许可的离线分析器。")
    command = [executable, "snoop", view, str(capture)]
    if view == "timeline":
        gap = int(args.get("gap", 2))
        if gap not in range(0, 31):
            raise ValueError("timeline gap 必须在 0 到 30 之间。")
        command.extend(["--gap", str(gap)])
    env = os.environ.copy()
    env["NO_COLOR"] = "1"
    try:
        completed = subprocess.run(command, capture_output=True, text=True, timeout=60, check=False, env=env)
    except subprocess.TimeoutExpired:
        return _text_result("rardex 离线解析超过 60 秒；未对蓝牙设备执行任何操作。",
                            {"status": "UNKNOWN_OUTCOME", "view": view}, is_error=True)
    output = (completed.stdout or completed.stderr or "(rardex 没有输出)").strip()
    output = _redact_capture_addresses(output)
    if completed.returncode != 0:
        return _text_result("rardex 解析失败：" + output[-2500:],
                            {"status": "FAILED", "exitCode": completed.returncode}, is_error=True)
    return _text_result(output, {"status": "COMPLETED", "view": view, "capture": capture.name})


def _infer_bluetooth_protocol(args: dict[str, Any]) -> dict[str, Any]:
    capture = _safe_capture(args.get("capture_name"))
    handle = args.get("handle")
    direction = args.get("direction")
    if not isinstance(handle, str) or not re.fullmatch(r"0x[0-9A-Fa-f]{1,4}", handle):
        raise ValueError("GATT handle 必须使用十六进制格式，例如 0x0012。")
    if direction not in {"tx", "rx"}:
        raise ValueError("direction 必须是 tx 或 rx。")
    executable = shutil.which("rardex")
    if not executable:
        raise RuntimeError("未找到 rardex CLI；请按 tools/androguard-mcp-bridge/README.md 安装。")
    export_root = OUTPUT_ROOT / "rardex_exports"
    export_root.mkdir(parents=True, exist_ok=True)
    export_path = export_root / (uuid.uuid4().hex[:12] + "_frames.txt")
    env = os.environ.copy()
    env["NO_COLOR"] = "1"
    export_command = [executable, "snoop", "export", str(capture), "--handle", handle, "--direction", direction, "-o", str(export_path)]
    try:
        exported = subprocess.run(export_command, capture_output=True, text=True, timeout=60, check=False, env=env)
    except subprocess.TimeoutExpired:
        return _text_result("rardex frame export timed out; no Bluetooth write was sent.",
                            {"status": "UNKNOWN_OUTCOME", "partialExport": export_path.exists()}, is_error=True)
    if exported.returncode != 0 or not export_path.is_file():
        detail = _redact_capture_addresses((exported.stderr or exported.stdout or "frame export failed")[-2500:])
        return _text_result("rardex frame export failed: " + detail,
                            {"status": "FAILED", "exitCode": exported.returncode}, is_error=True)
    if export_path.stat().st_size > 16 * 1024 * 1024:
        return _text_result("导出的帧数据超过 16 MiB 分析上限；文件已保留在本地输出目录。",
                            {"status": "FAILED", "exportFile": export_path.name, "sizeBytes": export_path.stat().st_size}, is_error=True)
    frame_count = sum(1 for line in export_path.read_text(encoding="utf-8", errors="replace").splitlines() if line.strip())
    try:
        analyzed = subprocess.run([executable, "analyze", str(export_path)], capture_output=True, text=True, timeout=60, check=False, env=env)
    except subprocess.TimeoutExpired:
        return _text_result("帧已导出但 rardex analyze 超时。导出文件保留；请检查后再决定是否重试。",
                            {"status": "UNKNOWN_OUTCOME", "frameCount": frame_count, "exportFile": export_path.name}, is_error=True)
    detail = (analyzed.stdout or analyzed.stderr or "(rardex analyze 没有输出)").strip()
    detail = _redact_capture_addresses(detail)
    if analyzed.returncode != 0:
        return _text_result("rardex 协议推断失败：" + detail[-2500:],
                            {"status": "FAILED", "frameCount": frame_count, "exportFile": export_path.name}, is_error=True)
    summary = f"Capture: {capture.name}\nHandle: {handle} / {direction}\nExported frames: {frame_count}\nExport file: {export_path.name}\n\n{detail}"
    return _text_result(summary, {"status": "COMPLETED", "frameCount": frame_count, "handle": handle,
                              "direction": direction, "exportFile": export_path.name})


HANDLERS = {
    "list_apks": _list_apks,
    "list_bluetooth_captures": _list_bluetooth_captures,
    "inspect_bluetooth_capture": _inspect_bluetooth_capture,
    "infer_bluetooth_protocol": _infer_bluetooth_protocol,
    "inspect_apk": _inspect_apk,
    "decompile_apk": _decompile_apk,
    "list_decompiled_projects": _list_projects,
    "search_bluetooth_source": _search_bluetooth_source,
    "read_decompiled_source": _read_source,
}


def _decode_name(value: str) -> str:
    prefix, suffix = "=?base64?", "?="
    if value.startswith(prefix) and value.endswith(suffix):
        return base64.b64decode(value[len(prefix):-len(suffix)]).decode("utf-8")
    return value


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def log_message(self, fmt: str, *args: Any) -> None:
        # Never log Authorization headers or request bodies.
        super().log_message(fmt, *args)

    def _send(self, status: int, payload: dict[str, Any]) -> None:
        raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(raw)

    def do_GET(self) -> None:
        if self.path == "/health":
            self._send(200, {"status": "ok", "protocol": PROTOCOL_VERSION, "bind": HOST, "port": PORT})
        else:
            self._send(404, {"error": "not found"})

    def do_POST(self) -> None:
        if self.path != "/mcp":
            self._send(404, {"error": "not found"})
            return
        supplied = self.headers.get("Authorization", "")
        expected = "Bearer " + TOKEN
        if not hmac.compare_digest(supplied, expected):
            self._send(401, {"error": "unauthorized"})
            return
        if self.headers.get("MCP-Protocol-Version") != PROTOCOL_VERSION:
            self._send(400, {"error": "unsupported MCP protocol version"})
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if length < 1 or length > MAX_REQUEST_BYTES:
                self._send(413, {"error": "request body too large or empty"})
                return
            request = json.loads(self.rfile.read(length))
            if not isinstance(request, dict) or request.get("jsonrpc") != "2.0" or "id" not in request:
                self._send(400, {"error": "invalid JSON-RPC request"})
                return
            method = request.get("method")
            params = request.get("params") or {}
            if not isinstance(params, dict):
                self._send(400, {"error": "invalid MCP params"})
                return
            metadata = params.get("_meta") or {}
            if metadata.get("io.modelcontextprotocol/protocolVersion") != PROTOCOL_VERSION:
                self._send(400, {"error": "MCP protocol version metadata mismatch"})
                return
            if self.headers.get("Mcp-Method") != method:
                self._send(400, {"error": "Mcp-Method header mismatch"})
                return
            request_id = request.get("id")
            if method == "tools/list":
                result = {"tools": TOOLS}
            elif method == "tools/call":
                name = params.get("name", "")
                header_name = _decode_name(self.headers.get("Mcp-Name", ""))
                if not name or header_name != name:
                    self._send(400, {"error": "Mcp-Name header mismatch"})
                    return
                handler = HANDLERS.get(name)
                if handler is None:
                    result = _text_result("未知工具。", {"status": "FAILED"}, is_error=True)
                elif not CALL_GATE.acquire(timeout=2):
                    result = _text_result("本地分析器正忙，请稍后再试。", {"status": "FAILED"}, is_error=True)
                else:
                    try:
                        args = params.get("arguments") or {}
                        result = handler(args)
                    except Exception as exc:
                        result = _text_result(
                            f"{type(exc).__name__}: {str(exc)[:1500]}",
                            {"status": "FAILED", "errorType": type(exc).__name__},
                            is_error=True,
                        )
                    finally:
                        CALL_GATE.release()
            else:
                self._send(400, {"jsonrpc": "2.0", "id": request.get("id"), "error": {"code": -32601, "message": "Method not found"}})
                return
            self._send(200, {"jsonrpc": "2.0", "id": request_id, "result": result})
        except Exception as exc:
            self._send(400, {"jsonrpc": "2.0", "id": None, "error": {"code": -32600, "message": str(exc)[:500]}})


class LocalServer(ThreadingHTTPServer):
    daemon_threads = True
    allow_reuse_address = True


def main() -> None:
    APK_ROOT.mkdir(parents=True, exist_ok=True)
    OUTPUT_ROOT.mkdir(parents=True, exist_ok=True)
    server = LocalServer((HOST, PORT), Handler)
    print("FAAR Android APK analysis MCP bridge")
    print(f"URL: http://{HOST}:{PORT}/mcp")
    print(f"APK root: {APK_ROOT}")
    print(f"Decompiled output: {OUTPUT_ROOT}")
    print(f"Bearer token: {TOKEN}")
    print("Bind is loopback-only. Keep this process running while FAAR connects.")
    try:
        server.serve_forever(poll_interval=0.5)
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
