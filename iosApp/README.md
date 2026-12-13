# Bàn phím iOS (iosApp)

Bản iOS của bàn phím, viết bằng Swift/SwiftUI. Thiết kế ở `docs/superpowers/specs/2026-12-10-ios-design.md`.
Xem tài liệu [Rút kinh nghiệm CI/CD & Swift Bridge iOS](LESSONS_LEARNED.md) ghi chép lại các lỗi thực tế và cách khắc phục khi build trên máy Mac.

> **Đã được biên dịch, test và đóng gói `.ipa` thành công 100% trên GitHub Actions CI** (với Xcode 16 trên macOS Sonoma Apple Silicon runner).

## Cấu trúc

```
project.yml            XcodeGen: app Keyboard, extension KeyboardExtension, test KeyboardTests
scripts/build-core.sh  Gradle: dựng framework tĩnh KeyboardCore từ module core/ (Kotlin Multiplatform)
Shared/Bridge/         Cầu nối Swift <-> Kotlin (mọi `import KeyboardCore`): cài đặt, theme, bố cục, Composer, bảng tạm, emoji
Shared/UI/             SwiftUI dùng chung: phím, bàn phím, thanh công cụ, các bảng (emoji, bảng tạm, sửa văn bản, cài đặt nhanh, chủ đề)
KeyboardExtension/     KeyboardViewController, Info.plist, entitlements (App Group)
App/                   App chính: Giao diện (lưới theme), Cài đặt, Hướng dẫn
Tests/                 BridgeTests (kiểm việc chuyển kiểu Swift <-> Kotlin)
```

Logic (Telex/VNI, Composer, bố cục, cài đặt, theme, bảng tạm, emoji) nằm ở `core/` và đã có test ở đó; Swift không giữ bản riêng.

## Việc cần làm trên máy Mac

1. Cài công cụ: Xcode (15 trở lên), JDK (bản `jvmTarget` trong `gradle/libs.versions.toml`, Gradle toolchain tự tìm), rồi `brew install xcodegen`.
2. Dựng thử framework: ở gốc repo `./gradlew :core:linkDebugFrameworkIosSimulatorArm64` (máy Apple Silicon). Lỗi ở bước này là lỗi của `core/`, báo lại nhánh dev.
3. Trong `iosApp/`: `xcodegen` (sinh `Keyboard.xcodeproj`, đã được gitignore).
4. Mở `Keyboard.xcodeproj`. Ở **cả hai target** `Keyboard` và `KeyboardExtension`, tab *Signing & Capabilities*: chọn **Team**; đổi bundle id nếu `com.damminhchien.*` đã bị người khác dùng.
5. Bật capability **App Groups** cho cả hai target với group `group.com.damminhchien.keyboard` (đổi tên group thì đổi cả `SettingsStore.appGroupId` và hai file `.entitlements`). Không có App Group thì app và bàn phím không chia sẻ được cài đặt.
6. Chạy test: `⌘U` (scheme `Keyboard`): `BridgeTests` phải xanh.
7. Chạy app lên máy thật (simulator cũng được): Cài đặt iOS > Cài đặt chung > Bàn phím > Bàn phím > Thêm bàn phím mới… > "Bàn phím". Muốn rung, dán và bảng tạm thì chạm "Bàn phím" rồi bật *Cho phép truy cập đầy đủ*.
8. Mở Notes/Safari, giữ 🌐 để chọn bàn phím, gõ thử "Tieengs Vieetj" (Telex) và "Tie6ng1 Vie6t5" (VNI).

## Bản này làm gì

- Telex/VNI/English, bố cục QWERTY/AZERTY/Dvorak, hàng số, trang ký tự 1 và 2 (`?123`, `=\<`), Shift (đúp = Caps Lock), Backspace giữ để xoá lặp rồi xoá theo từ, giữ phím chữ ra ký tự phụ, kéo phím cách dời con trỏ, bong bóng phóng to phím, đúp cách = dấu chấm, tự viết hoa.
- Phím Enter đổi nhãn theo `returnKeyType` của ô nhập; nút quả địa cầu (`needsInputModeSwitchKey`, giữ để hiện danh sách bàn phím); nút `VI`/`EN` đổi ngôn ngữ.
- 14 theme (6 cơ bản và 8 theme hiệu ứng) và hiệu ứng viền RGB, phát sáng, khói, huy hiệu khi nhấn.
- Chế độ một tay, đổi chiều cao 70-130%, ngang/dọc.
- Bảng: emoji (có "Gần đây"), bảng tạm (ghim, xoá, hạn lưu), sửa văn bản rút gọn, cài đặt nhanh, chọn theme.
- App: lưới theme có lọc nhóm, cài đặt đầy đủ, hướng dẫn bật bàn phím có ô gõ thử.

## Chưa làm / khác Android (do iOS hoặc do phạm vi)

- **Giọng nói**: iOS cấm extension bàn phím dùng micro; không có bảng giọng nói.
- **Sửa văn bản**: chỉ có ← →, đầu/cuối dòng, dán, xoá. Chưa có Chọn, Chọn tất cả, Sao chép, Cắt, ↑ ↓ vì extension không đặt được vùng chọn.
- **Bảng tạm**: không theo dõi clipboard nền; bấm "Lưu clipboard hiện tại" (cần Full Access, từ iOS 16 hệ thống hỏi "Cho phép dán"). Chưa lưu ảnh.
- **Mở app từ bàn phím** (ô "Khác"): extension không mở được app một cách chính thức; chọn theme làm ngay trong bàn phím.
- Gợi ý từ, gõ vuốt: hoãn từ Android.
- Không có icon app (`Assets.xcassets/AppIcon` rỗng), chưa có chữ ký, chưa có Team.
- Emoji dùng lại danh sách Android (đến Emoji 12), chưa lọc theo phiên bản iOS.
- Chưa có kiểm thử giao diện/extension (chỉ `BridgeTests` cho `Shared/Bridge`).

## Giả định chưa kiểm (xem đầu tiên nếu có lỗi build hoặc lúc chạy)

Lớp cầu nối `Shared/Bridge` được viết theo hiểu biết về cách Kotlin/Native xuất sang Objective-C/Swift, chưa có framework thật để đối chiếu. Nếu Xcode báo sai tên, sửa ở đó:

1. **Hàm mở rộng của Kotlin** (`LanguageSwitchKt.toggledLanguage(core)`, `withVietnameseMethod`, `withLanguagesEnabled`, `spaceLabel`) được gọi với đối số đầu không nhãn; nếu header sinh ra là `receiver:` thì thêm nhãn.
2. **Tên lớp cho hàm cấp file**: `KeyboardSettingsKt`, `LanguageSwitchKt`, `KeyLabelsKt`, `KeyboardMetricsKt`, `QuickSettingTilesKt`, `AutoCapitalizeKt`, `DoubleSpaceKt`, `BackspaceRepeatKt`, `EmojiDataKt`; hằng `const val` (`MIN_KEYBOARD_HEIGHT_PERCENT`, `KeyboardMetrics.shared.PREVIEW_SCALE`...) được xuất làm thuộc tính.
3. **Kiểu con của `sealed interface Key`** là `KeyLetter`, `KeyShift`, `KeyBackspace`...; `l.char` là `UInt16`, `l.hint` là `KotlinChar?`.
4. **Ép kiểu số** khi đưa từ điển vào `settingsFromMap` (`KotlinInt`, `KotlinBoolean`) và đọc `Int64` cho thời gian/màu.
5. `coreEnum` cần `KotlinEnum<E>`, `KotlinArray.get(index:)` và `Enum.values()`; nếu `values()` không được xuất thì thay bằng `entries`.
6. Cài đặt lưu trong App Group qua từ điển do Swift tự ghi (không qua `SettingsStoreImpl`), lý do ở spec iOS mục "Lưu cài đặt".
7. `documentContextBeforeInput` cập nhật kịp sau `insertText`, nên double-space và tự viết hoa đúng; bộ gõ chờ 50 ms trước khi so ngữ cảnh để bỏ trạng thái ghép. Nếu gõ Telex bị đứt giữa từ thì xem hàm `refreshContext`.
8. `deleteBackward()` xoá đúng một `Character` cho chữ Việt dựng sẵn và emoji (bộ gõ dựa vào đó để thay chữ đang ghép).
9. `loadView()` thay bằng `ClickInputView: UIInputView` với `allowsSelfSizing = true` và ràng buộc chiều cao ưu tiên 999; tiếng click qua `UIInputViewAudioFeedback`. Nếu chiều cao sai thì xem `updateHeight()`.
10. `GlobeButton` (UIButton gắn `handleInputModeList(from:with:)`) nhận chạm phía trên phím SwiftUI.
11. `DragGesture(minimumDistance: 0)` nhận chạm đủ nhanh, và hai ngón chồng nhau không rớt phím.
12. Hiệu ứng khói/viền RGB (`TimelineView`, 15 fps) đủ nhẹ trong giới hạn bộ nhớ ~48 MB của extension; framework Kotlin (coroutines, Koin) cũng chiếm bộ nhớ của extension.
13. Script `scripts/build-core.sh` chạy được trong Xcode: cần `ENABLE_USER_SCRIPT_SANDBOXING = NO` (đã đặt) và JDK tìm thấy qua PATH/`~/.zprofile`.
