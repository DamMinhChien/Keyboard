---
description: Thông tin riêng dự án Keyboard - stack, cấu trúc, CodeGraph, verify
---

# Dự án Keyboard

## Tổng quan
- Tên: Keyboard — ứng dụng Android (bàn phím).
- Stack: Kotlin + Jetpack Compose, Gradle Kotlin DSL, version catalog `gradle/libs.versions.toml`.
- Dựng từ template Kotlin Multiplatform (`androidApp`, `shared`, `desktopApp`, `iosApp`); mục tiêu chính là Android.
- Quy ước chi tiết: `CLAUDE.md` ở gốc repo. Tài liệu: `docs/`.

## CodeGraphContext
- Chỉ dùng `codegraphcontext` (`find_code`, `analyze_code_relationships`…).
- Đồ thị rỗng → kiểm tra lại `repo_path` (`D:\Project\Keyboard`) trước khi kết luận code không tồn tại.

## Verify
- Build: `./gradlew :androidApp:assembleDebug`
- Test: `./gradlew :shared:testDebugUnitTest` (và test của module khác nếu có).
- Chưa có CI → xanh ở máy là bằng chứng duy nhất; báo rõ phần chưa kiểm.

## Commit
- Tiếng Việt, tiền tố Conventional Commits (`feat:`, `fix:`…); hook `.githooks/commit-msg` kiểm tra.
