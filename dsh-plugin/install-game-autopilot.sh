#!/bin/sh
set -eu
SRC=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WORKSPACE=${DSH_WORKSPACE:-/root/Documents/deepseek-harness/default-workspace}
TARGET="$WORKSPACE/skills/game-autopilot"
if [ ! -d "$WORKSPACE" ]; then
  echo "错误：找不到 DSH 工作区：$WORKSPACE" >&2
  echo "可通过 DSH_WORKSPACE 指定实际工作区；本脚本未修改任何文件。" >&2
  exit 1
fi
if [ -e "$TARGET" ]; then
  echo "为避免覆盖已有内容，安装已停止：$TARGET 已存在。" >&2
  echo "本脚本不会删除或覆盖任何文件。" >&2
  exit 2
fi
mkdir -p "$WORKSPACE/skills"
cp -R "$SRC/skills/game-autopilot" "$TARGET"
mkdir -p "$TARGET/scripts"
cp "$SRC/scripts/say.mjs" "$TARGET/scripts/say.mjs"
node --check "$TARGET/scripts/say.mjs"
printf '\n安装完成：%s\n' "$TARGET"
printf '下一步：在 DSH 会话中读取并遵循 %s/SKILL.md\n' "$TARGET"
