# Đóng góp cho Keyboard

Cảm ơn bạn đã quan tâm. Dự án là bàn phím Android viết bằng Kotlin và Jetpack Compose.

Khi tham gia, bạn đồng ý tuân theo [Quy tắc ứng xử](CODE_OF_CONDUCT.md).

## Trước khi bắt đầu

- Lỗi nhỏ, sai chính tả: mở thẳng PR.
- Tính năng mới hoặc thay đổi lớn: mở [issue](https://github.com/DamMinhChien/Keyboard/issues/new/choose) bàn trước để khỏi mất công.

## Quy trình

1. Fork repo, tạo nhánh từ `dev`.
2. Sửa, chạy các lệnh kiểm tra bên dưới.
3. Mở PR vào **`dev`**. `main` chỉ nhận merge từ `dev`, tag phát hành chỉ đánh từ `main`.

## Môi trường

Cần JDK 21 và Android SDK (compileSdk theo `gradle/libs.versions.toml`).
Phiên bản thư viện khai ở `gradle/libs.versions.toml`, không ghi cứng trong `build.gradle.kts`.

```powershell
git config core.hooksPath .githooks   # bật kiểm tra commit và phân tích tĩnh
./gradlew :androidApp:assembleDebug
./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest
./gradlew detekt
```

## Quy ước commit

Tiếng Việt, tiền tố Conventional Commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `build:`, `ci:`, `chore:`.
Hook `.githooks/commit-msg` sẽ từ chối commit sai chuẩn.

## Cấu trúc

| Module | Vai trò |
|---|---|
| `core/` | Logic thuần Kotlin (Telex/VNI, bố cục, cài đặt, clipboard). Có unit test. |
| `shared/` | Giao diện Compose dùng chung. |
| `androidApp/` | Ứng dụng Android, `InputMethodService`. |
| `site/` | Trang giới thiệu (HTML thuần), tự đăng lên GitHub Pages từ `main`. |

## Đừng commit

Secret, keystore, `.env`, `local.properties`.
