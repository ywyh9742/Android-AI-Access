#!/usr/bin/env python3
"""Update human-facing archive indexes after a verified APK mirror."""
import json, re, sys
m = json.load(open(sys.argv[1], encoding="utf-8"))
src, file, rel, app = m["source"], m["file"], m["release"], m["application"]
build, version, code = int(src["build_number"]), app["version_name"], int(app["version_code"])
tag, digest, size = rel["tag"], file["sha256"], int(file["size_bytes"])
apk, manifest_name, release_url, raw_url = file["filename"], sys.argv[1].split("/")[-1], rel["url"], m["raw_download_url"]
row = f"| #{build} | {version} / code {code} | [Release 下载]({release_url}) | [manifest]({manifest_name}) | 已归档；实机验收待确认 |"

p = "insurance/README.md"
s = open(p, encoding="utf-8").read()
s = re.sub(r"\n?## Build #\d+ · [^\n]*\n.*?(?=\n## )", "", s, flags=re.S)
if f"| #{build} |" not in s:
    anchor = re.search(r"(?m)^\| #\d+ \|.*$", s)
    if anchor:
        end = anchor.end()
        while end < len(s) and s[end:end+1] == "\n": end += 1
        s = s[:end] + row + "\n" + s[end:]
s += f"\n\n## 最近自动归档：Build #{build} · {version} / versionCode {code}\n\n- [GitHub Release 下载 APK]({release_url})；[Raw 备用下载]({raw_url})。\n- 文件：{apk}，大小 {size:,} bytes。\n- SHA-256：{digest}。\n- [逐版本 manifest]({manifest_name})；Release tag：{tag}。\n- Release 资产下载、摘要校验、insurance/ 镜像提交和目录更新均已完成；实机安装/启动验收待确认。\n"
open(p, "w", encoding="utf-8").write(s)

p = "release/INDEX.md"
s = open(p, encoding="utf-8").read()
s = re.sub(r"<badge color=\"success\">最新已归档：Build #\d+ · [^<]+</badge>",
           f"<badge color=\"success\">最新已归档：Build #{build} · {version}</badge>", s, count=1)
s = re.sub(r"### 最新候选：Build #\d+ · [^\n]*\n.*?(?=\n## )",
           f"### 最新已归档：Build #{build} · {version} / versionCode {code}\n\n- [直接下载 APK]({release_url})；[Raw 备用下载]({raw_url})。\n- [来源与 SHA-256 清单](../insurance/{manifest_name})。\n- 文件：{size:,} bytes；SHA-256：{digest}。\n- Release 与 insurance/ 镜像均已核验；实机安装/启动验收待确认。\n",
           s, flags=re.S, count=1)
if f"| **Build #{build}**" not in s:
    anchors = list(re.finditer(r"(?m)^\| — \| \*\*Build #\d+\*\*.*$", s))
    if anchors:
        anchor = anchors[-1]
        s = s[:anchor.end()] + f"\n| — | **Build #{build}**：{version} / code {code}；[下载 APK]({release_url})；已归档，实机验收待确认。 |" + s[anchor.end():]
open(p, "w", encoding="utf-8").write(s)

p = "index/IMPLEMENTATION_STATUS.md"
s = open(p, encoding="utf-8").read()
s = s.replace("Release 已发布；`insurance/` 二进制镜像、manifest 与总目录待完成，实机安装/启动待确认。", f"Release 与 `insurance/` 二进制镜像、manifest、总目录均已完成；实机安装/启动待确认。")
marker = f"## APK archive automation result — Build #{build}"
if marker not in s:
    s += f"\n\n{marker} ({tag})\n\n- Application: {version}, versionCode {code}.\n- GitHub Release asset and insurance/ binary mirror verified; manifest and APK catalog regenerated.\n- APK size: {size:,} bytes; SHA-256: {digest}.\n- [Release]({release_url}) · [Raw APK]({raw_url}) · [manifest](../insurance/{manifest_name}).\n- Device installation/startup acceptance remains pending.\n"
open(p, "w", encoding="utf-8").write(s)

p = "WORK-LOG.md"
s = open(p, encoding="utf-8").read()
entry = f"- **自动归档｜Build #{build} · {version} / code {code}** — Release {tag} 已校验并镜像至 insurance/{apk}；manifest、APK-CATALOG.json/.md、insurance/README.md、release/INDEX.md 与实现状态已自动更新。大小 {size:,} bytes；SHA-256 {digest}。实机安装/启动验收待确认。\n"
if f"Build #{build} · {version} / code {code}" not in s:
    marker = "## 最近记录\n"
    s = s.replace(marker, marker + "\n" + entry, 1) if marker in s else entry + s
open(p, "w", encoding="utf-8").write(s)
print(f"Updated archive documentation for Build #{build}.")
