#!/usr/bin/env python3
"""Regenerate the machine- and human-readable APK catalog from archived manifests."""
import glob, json, os

records = []
for path in sorted(glob.glob("insurance/Build-*-manifest.json")):
    with open(path, encoding="utf-8") as f:
        m = json.load(f)
    # Strict opt-in: only explicitly classified, installable APK manifests
    # may enter the catalog. Missing/ambiguous metadata defaults to exclusion.
    if (
        m.get("catalog_visibility") is not True
        or m.get("artifact_kind") != "installable_apk"
        or m.get("release_channel") not in ("official", "test")
    ):
        continue
    source = m.get("source", {})
    file = m.get("file", {})
    build = source.get("build_number") or m.get("build_number")
    if not build:
        import re
        match = re.search(r"Build-(\d+)-manifest", path)
        build = int(match.group(1)) if match else None
    if not build:
        continue
    archived_path = file.get("repository_path") or f"insurance/Build-{int(build):03d}-app-debug.apk"
    binary_exists = os.path.isfile(archived_path)
    recorded_status = file.get("mirror_status") or m.get("archive_status") or "unknown"
    status = recorded_status if binary_exists else "manifest-only; APK binary missing"
    records.append({
        "build": int(build),
        "app_version": source.get("application_version") or source.get("app_version") or (m.get("application") or {}).get("version_name") or m.get("app_version") or "unknown",
        "version_code": source.get("version_code") or (m.get("application") or {}).get("version_code"),
        "branch": source.get("branch"),
        "commit": source.get("source_commit") or source.get("commit") or m.get("source_commit"),
        "path": archived_path,
        "size_bytes": file.get("size_bytes"),
        "sha256": file.get("sha256"),
        "status": status,
        "download_url": m.get("download_url") or m.get("raw_download_url") or file.get("download_url"),
        "release_url": (m.get("release") or {}).get("url"),
        "manifest": path,
    })
records.sort(key=lambda x: x["build"])
with open("insurance/APK-CATALOG.json", "w", encoding="utf-8") as f:
    json.dump({"schema_version":"1.0.0","repository":"ywyh9742/Android-AI-Access","generated_from":"insurance/Build-*-manifest.json","count":len(records),"apks":records}, f, ensure_ascii=False, indent=2)
    f.write("\n")
lines = [
    "# APK 自动归档目录",
    "",
    "> 本文件由 `config/.buildkite/update-apk-catalog.py` 根据逐版本 manifest 自动生成。只有本地 Git 工作树中存在对应 APK 二进制时才显示为已归档；manifest 单独存在不代表 APK 已入库。",
    "",
    "| Build | 应用版本 | Version code | 文件 | 大小（bytes） | SHA-256 | 下载 | 来源提交 | 状态 |",
    "|---:|---|---:|---|---:|---|---|---|---|",
]
for r in records:
    download = f"[APK]({r['download_url']})" if r["download_url"] and os.path.isfile(r["path"]) else "待归档/核验"
    size = str(r["size_bytes"]) if r["size_bytes"] is not None else "未知"
    digest = r["sha256"] or "待核验"
    commit = (r["commit"] or "待核实")
    lines.append(f"| #{r['build']} | {r['app_version']} | {r['version_code'] if r['version_code'] is not None else '未知'} | `{os.path.basename(r['path'])}` | {size} | `{digest}` | {download} | `{commit}` | {r['status']} |")
lines += ["", "逐版本来源与校验详情见对应 manifest。未归档的 Buildkite Artifact/Release asset 不会被误列为已入库 APK。", ""]
with open("insurance/APK-CATALOG.md", "w", encoding="utf-8") as f:
    f.write("\n".join(lines))
print(f"Generated APK catalog for {len(records)} manifest records.")
