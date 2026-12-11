---
description: Thông tin riêng dự án Keyboard - stack, cấu trúc, CodeGraph, verify
---

# Dự án Keyboard

## Tổng quan
- Tên: Keyboard — ứng dụng Android (bàn phím).
- Stack: Kotlin + Jetpack Compose, Gradle Kotlin DSL, version catalog `gradle/libs.versions.toml`.
- Package `com.damminhchien.keyboard`. Module `androidApp` (app) và `shared` (code dùng chung, chỉ target Android; đã bỏ desktop và iOS).
- Quy ước chi tiết: `CLAUDE.md` ở gốc repo. Tài liệu: `docs/`.

## CodeGraphContext
- Chỉ dùng `codegraphcontext` (`find_code`, `analyze_code_relationships`…).
- Đồ thị rỗng → kiểm tra lại `repo_path` (`D:\Project\Keyboard`) trước khi kết luận code không tồn tại.

## Verify
- Build: `./gradlew :androidApp:assembleDebug`
- Test: `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest`.
- Có CI (`.github/workflows/ci.yml`: detekt, test, build debug trên push/PR vào `main`/`dev`). Vẫn chạy xanh ở máy trước khi đẩy; báo rõ phần chưa kiểm.

## Commit
- Tiếng Việt, tiền tố Conventional Commits (`feat:`, `fix:`…); hook `.githooks/commit-msg` kiểm tra.

## Máy ảo để chạy thử
- AVD nhẹ `Keyboard_Pixel` (Pixel 6, Android 36.1 Google Play, 2 GB RAM, 2 core), tạo bằng `avdmanager` ở `%USERPROFILE%\.android\avd`, không phụ thuộc Android Studio.
- `cmdline-tools` (`avdmanager`, `sdkmanager`) ở `%LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest\bin`; cần `ANDROID_HOME` trỏ tới SDK khi chạy.
- Bật: `& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Keyboard_Pixel -no-snapshot-save -no-audio` (chạy nền). Chờ `adb shell getprop sys.boot_completed` = 1.
- `adb` ở `%LOCALAPPDATA%\Android\Sdk\platform-tools` (chưa có trong PATH). mobile-mcp dùng thiết bị này; chưa có thiết bị trong `adb devices` thì tự bật máy ảo trước khi kiểm UI.

## Bật bàn phím trên máy ảo bằng adb
- `adb shell ime enable com.damminhchien.keyboard/.ime.KeyboardService` rồi `adb shell ime set com.damminhchien.keyboard/.ime.KeyboardService`. Cài lại APK thì hệ thống có thể trả về bàn phím Google, chạy lại hai lệnh này.
