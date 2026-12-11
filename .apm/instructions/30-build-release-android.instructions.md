---
description: Luật build và phát hành bản release Android (R8, resources, kiểm APK), rút từ các lỗi thật của Keyboard
applyTo: "**/*.gradle.kts,gradle/libs.versions.toml,**/proguard-rules.pro,.github/workflows/*.yml"
---

# Build và phát hành Android

## Bản release
1. **Bật R8 và shrink resources** cho `release` (`isMinifyEnabled = true`, `isShrinkResources = true` trong `androidApp/build.gradle.kts`). Keyboard: APK 55,3 MB xuống 4,8 MB (mã dex 52,9 MB xuống 3,1 MB). Không tắt lại để "cho chắc"; có lỗi thì thêm rule giữ lại.
2. **Lỗi chỉ có ở release thì nghi R8 trước**: reflection, serialization, class tìm theo tên. Sửa bằng `-keep` hẹp trong `androidApp/proguard-rules.pro`, mỗi rule một dòng chú thích vì sao. Không `-keep class **` hay tắt R8.
3. Thư viện tự mang consumer rule thì không chép lại rule của nó vào `proguard-rules.pro`.
4. Giữ `mapping.txt` của đúng bản đã phát hành để dịch ngược stacktrace; log crash từ máy người dùng sẽ bị làm rối tên.

## Compose Resources (module KMP dùng plugin `com.android.kotlin.multiplatform.library`)
1. Module `shared` phải có `androidResources { enable = true }` trong khối `kotlin { android { } }`. Thiếu thì APK không có `assets/composeResources`, app crash `MissingResourceException` lúc đọc chuỗi, trong khi build vẫn xanh (đã dính ở 1.0.3).
2. Thêm chuỗi, hình, phông vào `composeResources` xong thì kiểm trong APK có file tương ứng, không chỉ thấy `Res.string.xxx` biên dịch được.

## Kiểm trước khi báo xong
1. **Build xanh không chứng minh app chạy.** Đổi cấu hình build (R8, shrink, plugin Android, đóng gói resources, phiên bản thư viện lớn) thì phải cài APK lên máy ảo `Keyboard_Pixel`, mở app, bật bàn phím, gõ thử. Không có thiết bị thì nói rõ là chưa kiểm.
2. Kiểm APK **release** chứ không chỉ debug khi đổi gì liên quan R8 hoặc resources.
3. Kiểm nhanh nội dung APK:
   ```
   unzip -l androidApp/build/outputs/apk/release/androidApp-release.apk | grep -E "composeResources.*\.cvr"
   ```
   Phải có `strings.commonMain.cvr`. Không có `unzip` thì dùng `System.IO.Compression.ZipFile` trong PowerShell.
4. Báo cáo ghi kích thước APK trước và sau khi đổi gì ảnh hưởng đóng gói.

## Phát hành
1. Tag `vX.Y.Z` chỉ đánh từ `main` sau khi merge `dev`; chạy theo skill `phat-hanh-keyboard`.
2. Mỗi lần nâng phiên bản đủ ba thứ cùng lúc: `android-versionCode` (tăng 1) và `android-versionName` ở `gradle/libs.versions.toml`, ghi chú Có gì mới (hai ngôn ngữ + `WhatsNewCatalog.kt`).
3. Không đè hay xóa tag đã đẩy. Bản lỗi thì phát hành bản vá mới, ghi cảnh báo ở release cũ.
4. Hook `.githooks/pre-commit` chỉ chạy detekt khi commit đụng `.kt`, `.kts`, `config/detekt/` hoặc `libs.versions.toml`; commit riêng `site/` hay docs không bị chạy.
