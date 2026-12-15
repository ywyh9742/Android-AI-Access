#!/bin/sh
set -eu

REPO_URL="https://github.com/ywyh9742/SkyPilot.git"
REPO_BRANCH="feature/faar-game-autopilot-bundle"
PROFILE="${DSH_PROFILE:-web}"
DSH_HOME="${DSH_HOME:-/root/.dsh}"
WORKSPACE="${DSH_WORKSPACE:-/root/Documents/deepseek-harness/default-workspace}"
PROFILE_DIR="$DSH_HOME/profiles/$PROFILE"
PROFILE_PACKAGE="$PROFILE_DIR/package.json"
ANDROID_PLUGIN="$PROFILE_DIR/node_modules/dsha-computer-use-android"
DAFEIYU_PLUGIN="$PROFILE_DIR/node_modules/dsh-dafeiyu-evolve"
SKILL_TARGET="$WORKSPACE/skills/game-autopilot"

fail() { printf '停止：%s\n' "$1" >&2; exit 1; }

[ -f "$PROFILE_PACKAGE" ] || fail "找不到 DSH profile：$PROFILE_DIR"
[ -d "$ANDROID_PLUGIN" ] || fail "当前 profile 没有 dsha-computer-use-android；不会安装替代品或修改 profile。"
[ -f "$ANDROID_PLUGIN/package.json" ] || fail "Android 控制插件缺少 package.json。"
[ -d "$DAFEIYU_PLUGIN" ] || fail "当前 profile 没有原有 dsh-dafeiyu-evolve；为避免装错 profile，停止。"
[ -d "$WORKSPACE" ] || fail "找不到工作区：$WORKSPACE"
command -v git >/dev/null 2>&1 || fail "缺少 git。"
command -v npm >/dev/null 2>&1 || fail "缺少 npm。"
command -v dsh >/dev/null 2>&1 || fail "找不到 dsh 命令。"

ANDROID_NAME=$(node -p "require('$ANDROID_PLUGIN/package.json').name")
DAFEIYU_NAME=$(node -p "require('$DAFEIYU_PLUGIN/package.json').name")
[ "$ANDROID_NAME" = "dsha-computer-use-android" ] || fail "Android 控制目录实际包名不匹配：$ANDROID_NAME"
[ "$DAFEIYU_NAME" = "dsh-dafeiyu-evolve" ] || fail "大肥鱼插件目录实际包名不匹配：$DAFEIYU_NAME"

if [ -e "$SKILL_TARGET" ]; then
  [ -f "$SKILL_TARGET/SKILL.md" ] || fail "技能目录已存在但结构不完整：$SKILL_TARGET"
  cmp -s "$SKILL_TARGET/SKILL.md" "$(dirname "$0")/skills/game-autopilot/SKILL.md" 2>/dev/null || \
    fail "现有 game-autopilot 技能与本版本不同；为保留原编辑内容，未覆盖。"
fi

TMP=$(mktemp -d "${TMPDIR:-/tmp}/faar-install.XXXXXX")
trap 'rm -rf "$TMP"' EXIT HUP INT TERM
git clone --depth 1 --branch "$REPO_BRANCH" "$REPO_URL" "$TMP/SkyPilot"
cd "$TMP/SkyPilot/dsh-plugin"
npm pack --silent
ARCHIVE=$(find . -maxdepth 1 -type f -name 'feiyu-android-agent-runtime-*.tgz' -print -quit)
[ -n "$ARCHIVE" ] || fail "npm pack 未生成插件包。"

printf '\n正在安装 FAAR 到 DSH profile：%s\n' "$PROFILE"
dsh plugin --profile "$PROFILE" add "$PWD/$ARCHIVE"

node - "$PROFILE_PACKAGE" <<'NODE'
const fs = require('node:fs');
const p = JSON.parse(fs.readFileSync(process.argv[2], 'utf8'));
const deps = p.dependencies || {};
if (!deps['feiyu-android-agent-runtime']) {
  console.error('安装后未在 profile package.json 中发现 FAAR 依赖。');
  process.exit(1);
}
NODE

if [ ! -e "$SKILL_TARGET" ]; then
  mkdir -p "$WORKSPACE/skills"
  cp -R "$TMP/SkyPilot/dsh-plugin/skills/game-autopilot" "$SKILL_TARGET"
fi
mkdir -p "$SKILL_TARGET/scripts"
if [ -e "$SKILL_TARGET/scripts/say.mjs" ]; then
  cmp -s "$SKILL_TARGET/scripts/say.mjs" "$TMP/SkyPilot/dsh-plugin/scripts/say.mjs" || \\
    fail "现有 say.mjs 与本版本不同；为保留原编辑内容，未覆盖。"
else
  cp "$TMP/SkyPilot/dsh-plugin/scripts/say.mjs" "$SKILL_TARGET/scripts/say.mjs"
fi
node --check "$SKILL_TARGET/scripts/say.mjs"

printf '\n安装完成。原有 dsh-dafeiyu-evolve 与 dsha-computer-use-android 均保留。\n'
printf '请重启 DSH profile：%s\n' "$PROFILE"
printf '重启后先检查工具是否出现，再做截图与一次可逆点击测试。\n'
printf '本脚本没有修改原有 cordis.patch.yml、人设、数据目录或账号配置。\n'
