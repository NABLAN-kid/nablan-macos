#!/bin/zsh
set -euo pipefail
cd "$(dirname "$0")/.."
xcodebuild \
  -project Nablan.xcodeproj \
  -scheme Nablan \
  -configuration Debug \
  -destination 'platform=macOS' \
  -derivedDataPath build/DerivedData \
  build
echo "构建完成：build/DerivedData/Build/Products/Debug/纳布兰.app"
