#!/bin/bash
# 把用户提供的 1024x1024 PNG 落到项目里:
#   1. 复制成 desktopMain/resources/app-icon.png (运行时窗口/侧栏 logo)
#   2. 用 macOS 自带 sips + iconutil 生成 composeApp/icon.icns (DMG 包用)
#
# 用法:
#   ./scripts/install-icon.sh ~/Downloads/diskzen.png
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "用法: $0 <path-to-1024x1024.png>"
  exit 1
fi

SRC="$1"
if [[ ! -f "$SRC" ]]; then
  echo "源文件不存在: $SRC"
  exit 1
fi

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
RES_PNG="$ROOT/composeApp/src/desktopMain/resources/app-icon.png"
ICNS_OUT="$ROOT/composeApp/icon.icns"
TMP_ICONSET="$(mktemp -d)/diskzen.iconset"

mkdir -p "$(dirname "$RES_PNG")" "$TMP_ICONSET"

echo "▸ 复制运行时 PNG → $RES_PNG"
cp "$SRC" "$RES_PNG"

echo "▸ 生成多分辨率 iconset (16/32/64/128/256/512/1024)"
declare -a SIZES=(16 32 64 128 256 512 1024)
for s in "${SIZES[@]}"; do
  sips -z "$s" "$s" "$SRC" --out "$TMP_ICONSET/icon_${s}x${s}.png" >/dev/null
  if [[ "$s" -lt 1024 ]]; then
    s2=$((s * 2))
    sips -z "$s2" "$s2" "$SRC" --out "$TMP_ICONSET/icon_${s}x${s}@2x.png" >/dev/null
  fi
done

echo "▸ iconutil → $ICNS_OUT"
iconutil -c icns "$TMP_ICONSET" -o "$ICNS_OUT"
rm -rf "$(dirname "$TMP_ICONSET")"

echo "✅ 完成. 现在跑:"
echo "   ./gradlew :composeApp:run            # 运行时看新 logo"
echo "   ./gradlew :composeApp:packageDmg     # 打 DMG (使用 .icns)"
