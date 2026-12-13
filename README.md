<div align="center">

**Tiếng Việt** | [English](README.en.md)

# Keyboard

**Bàn phím Android & iOS gõ tiếng Việt, giao diện LED phát sáng, chạy ngoại tuyến.**

[![Tải APK Android](https://img.shields.io/badge/%E2%AC%87%20T%E1%BA%A2I%20APK%20(ANDROID)-28a745?style=for-the-badge&logo=android&logoColor=white)](https://github.com/DamMinhChien/Keyboard/releases/latest)
[![Tải IPA iOS](https://img.shields.io/badge/%EF%A3%BF%20T%E1%BA%A2I%20IPA%20(iOS)-000000?style=for-the-badge&logo=apple&logoColor=white)](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml)

Bấm nút **Tải APK** cho Android (mục Assets tệp `.apk`) hoặc nút **Tải IPA** cho iOS (mục Artifacts tệp `.ipa`). Xem [hướng dẫn cài](#cài-đặt) bên dưới.

[![Android CI](https://github.com/DamMinhChien/Keyboard/actions/workflows/ci.yml/badge.svg)](https://github.com/DamMinhChien/Keyboard/actions/workflows/ci.yml)
[![iOS CI](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml/badge.svg)](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml)
[![Bản phát hành](https://img.shields.io/github/v/release/DamMinhChien/Keyboard?sort=semver&color=28a745)](https://github.com/DamMinhChien/Keyboard/releases/latest)
[![Giấy phép: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3DDC84?logo=android&logoColor=white)
![iOS 16+](https://img.shields.io/badge/iOS-16%2B-000000?logo=apple&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)

[Trang web](https://keyboard.devtoools.tech/) ·
[Tính năng](#tính-năng) ·
[Cài đặt](#cài-đặt) ·
[Liên hệ](https://keyboard.devtoools.tech/#lien-he) ·
[Tự build](#tự-build-từ-mã-nguồn) ·
[Đóng góp](#đóng-góp)

</div>

Keyboard là bàn phím mã nguồn mở đa nền tảng cho Android & iOS, viết bằng Kotlin Multiplatform, Jetpack Compose và Swift.
Gõ Telex/VNI mượt, tự giữ nguyên từ tiếng Anh (gõ `android` không bị thành `anđoi`),
kèm nhiều giao diện LED phát sáng, emoji, nhãn dán, bảng tạm mã hóa và gõ vuốt.
Không quảng cáo, không tài khoản, không thu thập nội dung bạn gõ.

## Tính năng

**Gõ tiếng Việt**
- Telex và VNI, chuyển nhanh sang tiếng Anh bằng nút quả địa cầu.
- Tự phát hiện từ không phải âm tiết tiếng Việt và giữ nguyên, tắt được trong Cài đặt.
- Engine dựa trên [VietIME](https://github.com/tenextractor/VietIME) (MIT).

**Giao diện**
- 8 giao diện dựng sẵn (Black, White, Midnight RGB, RGB Circle, CyberGlow, RGB Smoke, Frost Ice, RGB Ninja)
  với hiệu ứng viền, phát sáng, khói.
- Giao diện riêng: tự chọn màu, ảnh nền.
- Phông chữ Unicode cho chữ gõ ra, thay đổi chiều cao bàn phím, chế độ một tay, ba bố cục QWERTY, AZERTY, Dvorak.

**Tiện ích**
- Emoji có tìm kiếm, nhãn dán và GIF "Của tôi".
- Bảng tạm có ghim, thời gian lưu tùy chọn, mã hóa AES-256-GCM ngay trên máy, tự động nhận diện ảnh chụp màn hình (screenshot).
- Gõ vuốt và gợi ý từ tiếng Anh, nhập giọng nói qua dịch vụ của hệ thống.
- Âm thanh, rung, bong bóng phóng to phím, cách hai lần thành dấu chấm, tự viết hoa.
- Kiểm tra cập nhật ngay trong ứng dụng (xem [Cập nhật](#cập-nhật)).

## Cài đặt

### Android
1. Tải tệp `keyboard-<phiên bản>.apk` ở trang [Releases](https://github.com/DamMinhChien/Keyboard/releases/latest).
2. Mở tệp vừa tải và cho phép cài ứng dụng từ nguồn này nếu Android hỏi.
3. Mở ứng dụng Keyboard, làm theo hai bước: **Bật bàn phím**, rồi **Chọn làm bàn phím chính**.

Yêu cầu Android 9 (API 28) trở lên.

### iOS
1. Tải tệp **`Keyboard.ipa`** ở mục **Artifacts** của [lượt build iOS CI mới nhất](https://github.com/DamMinhChien/Keyboard/actions/workflows/ios-ci.yml).
2. Sideload vào iPhone qua AltStore, SideStore hoặc Sideloadly.
3. Mở **Cài đặt iOS > Cài đặt chung > Bàn phím > Bàn phím > Thêm bàn phím mới… > Keyboard**.

Yêu cầu iOS 16.0 trở lên.

### Kiểm tra tệp tải về

Mỗi bản phát hành kèm tệp `.sha256`. Có thể kiểm tra tệp và chữ ký bằng `apksigner`
(đi kèm Android SDK build-tools):

```powershell
Get-FileHash keyboard-1.0.0.apk -Algorithm SHA256
apksigner verify --print-certs keyboard-1.0.0.apk
```

Mã băm SHA-256 của chứng chỉ ký (khớp với mọi bản phát hành):

```
6A:C1:1B:AE:D4:70:5F:12:CC:7B:2F:7B:19:1A:0A:C0:BA:5E:3F:17:47:B4:E7:63:F2:5B:FB:F5:45:BC:C5:1C
```

### Cập nhật

Ứng dụng tự hỏi GitHub Releases xem có bản mới không khi bạn mở app (tối đa mỗi ngày một lần),
hoặc bấm **Cài đặt, Cập nhật, Kiểm tra cập nhật**. Có bản mới thì hộp thoại hiện ghi chú và nút **Tải về**.
Tắt kiểm tra tự động ở cùng mục. Bật thêm **Thông báo khi có bản mới** (mặc định tắt) thì ứng dụng còn
kiểm tra ngầm khoảng 12 giờ một lần và báo bằng thông báo. Bàn phím không bao giờ dùng mạng; chỉ phần ứng dụng gọi
`api.github.com`, không gửi dữ liệu cá nhân.

## Quyền riêng tư

Bản đầy đủ: [trang chính sách quyền riêng tư](https://keyboard.devtoools.tech/privacy.html).

- Không thu thập, không lưu, không gửi nội dung bạn gõ.
- Quyền mạng chỉ dùng để kiểm tra bản phát hành mới (xem trên), không có thống kê hay quảng cáo. Quyền thông báo chỉ dùng để báo có bản mới, và chỉ khi bạn bật.
- Bảng tạm lưu trên máy, mã hóa, mục chưa ghim tự xóa theo thời gian bạn chọn.
- Quyền micro chỉ dùng khi bạn bấm nhập giọng nói; âm thanh do dịch vụ nhận dạng giọng nói của hệ thống xử lý.

## Tự build từ mã nguồn

Cần JDK 21 và Android SDK (compileSdk theo `gradle/libs.versions.toml`).

```powershell
./gradlew :androidApp:assembleDebug
```

APK nằm ở `androidApp/build/outputs/apk/debug/`. Bật bàn phím bằng adb:

```powershell
adb shell ime enable com.damminhchien.keyboard/.ime.KeyboardService
adb shell ime set com.damminhchien.keyboard/.ime.KeyboardService
```

| Việc | Lệnh |
|---|---|
| Unit test | `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest` |
| Phân tích tĩnh | `./gradlew detekt` |
| Build bản ký | `./gradlew :androidApp:assembleRelease` (cần `.env`, xem dưới) |

### Cấu trúc dự án

| Module | Vai trò |
|---|---|
| `core/` | Logic thuần Kotlin Multiplatform: Telex/VNI, kiểm tra âm tiết, bố cục phím, cài đặt, theme, clipboard, kiểm tra phiên bản. Có unit test. |
| `shared/` | Giao diện Compose dùng chung: bàn phím, panel emoji, màn hình cài đặt. |
| `androidApp/` | Ứng dụng Android: `InputMethodService`, Activity, quyền, kiểm tra cập nhật. |
| `iosApp/` | Bàn phím iOS (Swift/SwiftUI + KMP Bridge), xem [hướng dẫn triển khai iOS](iosApp/README.md) và [rút kinh nghiệm CI/CD iOS](iosApp/LESSONS_LEARNED.md). |

### Ký bản release

Sao chép `.env.example` thành `.env` rồi điền thông tin keystore (`.env` và `keystore/` đã nằm trong `.gitignore`).
Không có `.env` thì bản release không được ký.

## Phát hành phiên bản mới

Phát hành chạy tự động bằng GitHub Actions khi đánh tag:

Quy ước nhánh: làm trên `dev`, `main` chỉ nhận merge từ `dev`, tag chỉ đánh từ `main`.

1. Trên `dev`, sửa `android-versionName` (và tăng `android-versionCode`) trong `gradle/libs.versions.toml`, ví dụ `1.0.1`, rồi commit.
2. Merge `dev` vào `main`, chuyển sang `main`, đánh tag trùng phiên bản và đẩy lên:

   ```powershell
   git checkout main
   git merge dev
   git push origin main
   git tag v1.0.1
   git push origin v1.0.1
   ```
3. Workflow [`release.yml`](.github/workflows/release.yml) kiểm tra commit của tag đã nằm trên `main` và tag khớp `versionName`, chạy detekt và test,
   build APK, ký bằng keystore trong secrets, rồi tạo GitHub Release kèm APK, mã SHA-256 và ghi chú tự sinh.
   Tag có hậu tố (`v1.1.0-beta.1`) được đánh dấu là bản tiền phát hành.

Cần đặt bốn secret ở **Settings, Secrets and variables, Actions** của repo:
`KEYSTORE_BASE64` (nội dung keystore mã hóa base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Workflow [`ci.yml`](.github/workflows/ci.yml) chạy detekt, test và build debug cho mỗi push và pull request.

## Đóng góp

Rất hoan nghênh issue và pull request.

1. Fork, tạo nhánh từ `dev`.
2. Giữ `./gradlew detekt` và test xanh (hook `.githooks/pre-commit` tự chạy detekt khi commit).
3. Commit bằng tiếng Việt theo Conventional Commits (`feat:`, `fix:`, `chore:`...). Bật hook bằng
   `git config core.hooksPath .githooks`.
4. Mở pull request vào `dev`.

## Giấy phép và ghi công

Phát hành theo giấy phép [MIT](LICENSE), bản quyền 2026 Đàm Minh Chiến.

Cảm ơn các dự án mã nguồn mở đã làm nên Keyboard:
[VietIME](https://github.com/tenextractor/VietIME) (engine gõ tiếng Việt),
[Jetpack Compose](https://developer.android.com/jetpack/compose),
[Koin](https://insert-koin.io/), [Voyager](https://github.com/adrielcafe/voyager),
[kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization),
[multiplatform-settings](https://github.com/russhwolf/multiplatform-settings).
