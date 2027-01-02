import base64
import tempfile
import subprocess
import unittest
from pathlib import Path
from unittest.mock import patch

import server


class BridgeSafetyTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name).resolve()
        self.apk_root = self.root / "apks"
        self.output_root = self.root / "projects"
        self.apk_root.mkdir()
        self.output_root.mkdir()
        self.apk = self.apk_root / "sensor.apk"
        self.apk.write_bytes(b"not-a-real-apk")

    def tearDown(self):
        self.temp.cleanup()

    def test_apk_lookup_is_confined_to_input_root(self):
        with patch.object(server, "APK_ROOT", self.apk_root):
            self.assertEqual(server._safe_apk("sensor.apk"), self.apk)
            with self.assertRaises(ValueError):
                server._safe_apk("../sensor.apk")
            with self.assertRaises(ValueError):
                server._safe_apk("sensor.txt")
            # Absolute paths are rejected by the filename-only input contract.
            with self.assertRaises(ValueError):
                server._safe_apk(str(self.apk))

    def test_bluetooth_capture_lookup_is_confined_to_input_root(self):
        capture = self.apk_root / "phone.btsnoop"
        capture.write_bytes(b"synthetic capture")
        with patch.object(server, "APK_ROOT", self.apk_root):
            self.assertEqual(server._safe_capture("phone.btsnoop"), capture)
            with self.assertRaises(ValueError):
                server._safe_capture("../phone.btsnoop")
            with self.assertRaises(ValueError):
                server._safe_capture("phone.txt")
            with self.assertRaises(ValueError):
                server._safe_capture(str(capture))
    def test_project_lookup_and_source_read_are_confined(self):
        project = self.output_root / "demo"
        project.mkdir()
        source = project / "src" / "BleDevice.java"
        source.parent.mkdir()
        source.write_text("class BleDevice { BluetoothGatt gatt; }", encoding="utf-8")
        with patch.object(server, "OUTPUT_ROOT", self.output_root):
            self.assertEqual(server._project_root("demo"), project)
            result = server._read_source({
                "project_id": "demo",
                "relative_path": "src/BleDevice.java",
                "start_line": 1,
                "max_lines": 10,
            })
            self.assertIn("BluetoothGatt", result["content"][0]["text"])
            with self.assertRaises(ValueError):
                server._project_root("../outside")
            with self.assertRaises(ValueError):
                server._read_source({"project_id": "demo", "relative_path": "../outside.txt"})

    def test_source_search_is_literal_and_bounded(self):
        project = self.output_root / "demo"
        project.mkdir()
        (project / "BleDevice.java").write_text(
            "BluetoothGatt connection;\nBluetoothDevice device;\n", encoding="utf-8"
        )
        with patch.object(server, "OUTPUT_ROOT", self.output_root):
            result = server._search_bluetooth_source({"project_id": "demo", "query": "BluetoothGatt"})
        self.assertEqual(result["structuredContent"]["matches"][0]["line"], 1)
        self.assertIn("BluetoothGatt", result["content"][0]["text"])

    def test_rardex_capture_inspection_is_offline_and_redacts_peer_addresses(self):
        capture = self.apk_root / "phone.btsnoop"
        capture.write_bytes(b"synthetic capture")
        completed = subprocess.CompletedProcess(["rardex"], 0, "Connected AA:BB:CC:DD:EE:FF; ATT/GATT", "")
        with patch.object(server, "APK_ROOT", self.apk_root), patch.object(server.shutil, "which", return_value="/usr/bin/rardex"), patch.object(server.subprocess, "run", return_value=completed) as run:
            result = server._inspect_bluetooth_capture({"capture_name": "phone.btsnoop", "view": "gatt"})
        self.assertEqual(result["structuredContent"]["status"], "COMPLETED")
        self.assertIn("[peer-address]", result["content"][0]["text"])
        self.assertEqual(run.call_args.args[0][1:3], ["snoop", "gatt"])

    def test_rardex_protocol_inference_exports_frames_then_analyzes(self):
        capture = self.apk_root / "phone.btsnoop"
        capture.write_bytes(b"synthetic capture")
        calls = []
        def fake_run(command, **kwargs):
            calls.append(command)
            if command[1:3] == ["snoop", "export"]:
                output_path = Path(command[command.index("-o") + 1])
                output_path.write_text("a55a0102\\n", encoding="utf-8")
                return subprocess.CompletedProcess(command, 0, "exported", "")
            return subprocess.CompletedProcess(command, 0, "checksum: sum8; command id: 0x02", "")
        with patch.object(server, "APK_ROOT", self.apk_root), patch.object(server, "OUTPUT_ROOT", self.output_root), patch.object(server.shutil, "which", return_value="/usr/bin/rardex"), patch.object(server.subprocess, "run", side_effect=fake_run):
            result = server._infer_bluetooth_protocol({"capture_name": "phone.btsnoop", "handle": "0x0012", "direction": "tx"})
        self.assertEqual(result["structuredContent"]["status"], "COMPLETED")
        self.assertEqual(result["structuredContent"]["frameCount"], 1)
        self.assertEqual(len(calls), 2)
        self.assertEqual(calls[1][1], "analyze")
    def test_capture_peer_addresses_are_redacted_before_model_egress(self):
        value = server._redact_capture_addresses("peer AA:BB:CC:DD:EE:FF connected")
        self.assertEqual(value, "peer [peer-address] connected")
    def test_mcp_name_header_base64_roundtrip(self):
        value = "工具/蓝牙"
        encoded = base64.b64encode(value.encode("utf-8")).decode("ascii")
        self.assertEqual(server._decode_name("=?base64?" + encoded + "?="), value)
        self.assertEqual(server._decode_name("search_bluetooth_source"), "search_bluetooth_source")

    def test_only_fixed_tools_are_advertised(self):
        names = {tool["name"] for tool in server.TOOLS}
        self.assertEqual(names, set(server.HANDLERS))


if __name__ == "__main__":
    unittest.main()
