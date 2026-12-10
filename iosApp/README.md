# Bàn phím iOS (iosApp)

Bản iOS của bàn phím, viết bằng Swift/SwiftUI. Thiết kế ở `docs/superpowers/specs/2026-12-10-ios-design.md`.

> **Chưa từng được biên dịch hay chạy thử.** Toàn bộ code viết trên Windows (không có Xcode/Swift). Hãy coi lần build đầu tiên trên Mac là lần kiểm tra đầu tiên: có thể còn lỗi cú pháp hoặc API.

## Cấu trúc

```
project.yml            XcodeGen: app Keyboard, extension KeyboardExtension, test KeyboardTests
Shared/Core/           Swift thuần (Foundation): bộ gõ Telex/VNI, Composer, cài đặt, theme, bố cục, bảng tạm, emoji
Shared/UI/             SwiftUI dùng chung: phím, bàn phím, thanh công cụ, các bảng (emoji, bảng tạm, sửa văn bản, cài đặt nhanh, chủ đề)
KeyboardExtension/     KeyboardViewController, Info.plist, entitlements (App Group)
App/                   App chính: Giao diện (lưới theme), Cài đặt, Hướng dẫn
Tests/                 XCTest (đọc lại 2 file CSV của Android)
```

## Việc cần làm trên máy Mac

1. Cài công cụ: Xcode (15 trở lên, nên mới nhất), rồi `brew install xcodegen`.
2. Trong thư mục `iosApp/`: `xcodegen` (sinh `Keyboard.xcodeproj`, đã được gitignore). Nếu XcodeGen báo thiếu đường dẫn thì kiểm tra lại `project.yml`.
3. Mở `Keyboard.xcodeproj`. Ở **cả hai target** `Keyboard` và `KeyboardExtension`, tab *Signing & Capabilities*: chọn **Team**; đổi bundle id nếu `com.damminhchien.*` đã bị người khác dùng.
4. Bật capability **App Groups** cho cả hai target với group `group.com.damminhchien.keyboard` (đổi tên group thì đổi cả `SettingsStore.appGroupId` và hai file `.entitlements`). Không có App Group thì app và bàn phím không chia sẻ được cài đặt.
5. Chạy test: `⌘U` (scheme `Keyboard`). `VietImeTests.testTelexAllSyllables` và `testVniAllSyllables` đọc ~24k dòng mỗi file CSV từ `shared/src/androidUnitTest/resources` và phải xanh; đây là bằng chứng bản Swift đúng như bản Kotlin.
6. Chạy app lên máy thật (simulator cũng được): Cài đặt iOS > Cài đặt chung > Bàn phím > Bàn phím > Thêm bàn phím mới… > "Bàn phím". Muốn rung, dán và bảng tạm thì chạm "Bàn phím" rồi bật *Cho phép truy cập đầy đủ*.
7. Mở Notes/Safari, giữ 🌐 để chọn bàn phím, gõ thử "Tieengs Vieetj" (Telex) và "Tie6ng1 Vie6t5" (VNI).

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
- Chưa có kiểm thử giao diện/extension (chỉ XCTest cho `Shared/Core`).

## Giả định chưa kiểm (xem đầu tiên nếu có lỗi lúc chạy)

1. `documentContextBeforeInput` cập nhật kịp sau `insertText`, nên double-space và tự viết hoa đúng; bộ gõ chờ 50 ms trước khi so ngữ cảnh để bỏ trạng thái ghép (`scheduleContextCheck`). Nếu gõ Telex bị đứt giữa từ thì xem hàm `refreshContext`.
2. `deleteBackward()` xoá đúng một `Character` cho chữ Việt dựng sẵn và emoji (bộ gõ dựa vào đó để thay chữ đang ghép).
3. `loadView()` thay bằng `ClickInputView: UIInputView` với `allowsSelfSizing = true` và ràng buộc chiều cao ưu tiên 999 làm bàn phím đúng chiều cao; tiếng click qua `UIInputViewAudioFeedback`. Nếu chiều cao sai thì xem `updateHeight()`.
4. `GlobeButton` (UIButton gắn `handleInputModeList(from:with:)`) nhận chạm phía trên phím SwiftUI.
5. Nhận biết "đã thêm bàn phím" trong app dùng `UITextInputMode.activeInputModes` + KVC `identifier`; chỉ để gợi ý trạng thái. Full Access hiện theo lần gần nhất bàn phím chạy.
6. `DragGesture(minimumDistance: 0)` trong SwiftUI nhận chạm đủ nhanh để gõ nhanh không rớt phím; `GestureState` reset đúng khi bị hệ thống huỷ cử chỉ.
7. XcodeGen chấp nhận `path: ../shared/src/androidUnitTest/resources` (ngoài thư mục project) làm resource của bundle test.
8. Hiệu ứng khói/viền RGB (`TimelineView`, 15 fps) đủ nhẹ trong giới hạn bộ nhớ ~48 MB của extension.
