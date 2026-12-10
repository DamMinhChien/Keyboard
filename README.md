# Keyboard

Ứng dụng Android (bàn phím). Kotlin + Jetpack Compose (Compose Multiplatform), module `androidApp` (app) và `shared` (code dùng chung, chỉ target Android).

- Build debug: `./gradlew :androidApp:assembleDebug`
- Test: `./gradlew :shared:testDebugUnitTest :androidApp:testDebugUnitTest`

## Tính năng v1

- Bàn phím Android (`InputMethodService`) gõ tiếng Việt Telex/VNI (engine từ [tenextractor/VietIME](https://github.com/tenextractor/VietIME), MIT), có chế độ English.
- 8 theme vẽ bằng Compose (Black, White, Midnight RGB, RGB Circle, CyberGlow, RGB Smoke, Frost Ice, RGB Ninja) kèm hiệu ứng viền/phát sáng/khói.
- Hàng số, phím đặc biệt, thanh công cụ, âm thanh, rung, cách hai lần thành dấu chấm, tự viết hoa.
- App cấu hình: hướng dẫn bật/chọn bàn phím, lưới theme, cài đặt.
- Chưa có: phông chữ, nhãn dán, GIF, giọng nói, clipboard, emoji, gõ vuốt, gợi ý từ.

Bật bàn phím: mở app, làm theo hai bước, hoặc `adb shell ime enable com.damminhchien.keyboard/.ime.KeyboardService` rồi `adb shell ime set ...`.
