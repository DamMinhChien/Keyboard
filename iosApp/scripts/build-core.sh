#!/bin/sh
# Build framework KeyboardCore (module core/ của repo, Kotlin Multiplatform) cho SDK đang build.
# Chạy từ Xcode (preBuildScripts trong project.yml) hoặc tay. Cần JDK và Gradle wrapper của repo.
set -e
[ -f "$HOME/.zprofile" ] && . "$HOME/.zprofile" || true
cd "$(dirname "$0")/../.."

case "$PLATFORM_NAME" in
  iphoneos) ARCH=IosArm64 ;;
  *) ARCH=IosSimulatorArm64 ;; # simulator Apple Silicon; Mac Intel cần thêm IosX64
esac
case "$CONFIGURATION" in
  Release) CONF=Release ;;
  *) CONF=Debug ;;
esac

./gradlew ":core:link${CONF}Framework${ARCH}"
