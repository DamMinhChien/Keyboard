# Bàn phím iOS (iosApp)

Ngày: 2026-12-10. Nối tiếp v1 và v2 (`2026-12-10-keyboard-v1-design.md`, `2026-12-10-keyboard-v2-design.md`). Chiến đồng ý cứ **viết code, chưa build, chưa test** vì máy Windows không có Xcode. Mọi thứ trong `iosApp/` là code chưa từng được biên dịch.

## Mục tiêu

Một bản bàn phím iOS tương đương bản Android ở mức iOS cho phép: gõ Telex/VNI/English, bố cục QWERTY/AZERTY/Dvorak, theme, trang ký tự, emoji, bảng tạm, sửa văn bản (bản rút gọn), cài đặt nhanh, và một app chính để chọn theme, chỉnh cài đặt, hướng dẫn bật bàn phím.

## Hướng đã chốt

| Việc | Quyết định | Lý do |
|---|---|---|
| Bàn phím | **Keyboard Extension** (`UIInputViewController`) viết bằng **SwiftUI** nhúng qua `UIHostingController` | Extension bị giới hạn bộ nhớ rất thấp (cỡ 48 MB), Compose Multiplatform chưa ổn định ở đây. SwiftUI nhẹ, dựng bàn phím ~40 phím không đáng kể |
| App chính | SwiftUI thuần (iOS 16+), 3 tab: Giao diện, Cài đặt, Hướng dẫn | Tương ứng Home/Cài đặt/Setup của Android |
| Chia sẻ dữ liệu app ↔ extension | **App Group** `group.com.damminhchien.keyboard`, `UserDefaults(suiteName:)`, cài đặt lưu một JSON (`Codable`) | Cách duy nhất Apple cho hai tiến trình dùng chung dữ liệu |
| Mã dùng chung | Thư mục `Shared/` biên dịch thẳng vào cả hai target (không làm framework) | Tránh rủi ro nhúng framework vào extension khi chưa chạy thử được. `Shared/Core` không import UI nên target test nhận luôn không cần host app |
| Sinh project | **XcodeGen** (`project.yml`) | Viết tay `.pbxproj` rất dễ sai; trên Mac chỉ cần `brew install xcodegen && xcodegen` |
| Bộ gõ | Port nguyên logic `vietime/` (Telex, VNI, ToneMark, Common) và `ime/Composer.kt` sang Swift | Cùng quy tắc, dùng lại hai file CSV làm bộ test |
| Phạm vi iOS tối thiểu | iOS 16.0 | `Layout` chưa cần, nhưng `TimelineView`, `scrollContentBackground`, `Grid` có sẵn |
| Mã định danh | App `com.damminhchien.keyboard`, extension `com.damminhchien.keyboard.KeyboardExtension` | Khớp package Android; tiền tố bundle id extension bắt buộc phải là bundle id của app |

## Khác biệt nền tảng (ảnh hưởng thiết kế)

1. **Không có composing text.** `UITextDocumentProxy` chỉ có `insertText`, `deleteBackward`. Mỗi lần gõ chữ ghép, ta xoá phần chữ đang hiển thị khác với bản mới rồi chèn phần còn lại (so tiền tố chung để ít nháy nhất). `Composer` giữ chuỗi phím thô như Android. Extension nhận `textWillChange/textDidChange` và bỏ trạng thái ghép khi văn bản trước con trỏ không còn kết thúc bằng chữ đang ghép (người dùng chạm sang chỗ khác).
2. **Không có `performEditorAction`.** Enter chỉ chèn `"\n"`; iOS tự hiểu là Return/Search/Go... của ô nhập. Chữ trên phím lấy từ `textDocumentProxy.returnKeyType`.
3. **Không có chọn vùng văn bản** cho extension (không đặt được selection, không có lên/xuống dòng). Bảng Sửa văn bản chỉ giữ: ← →, Đầu dòng, Cuối dòng, Dán, Xoá. **Chưa làm**: Chọn, Chọn tất cả, Sao chép, Cắt, ↑ ↓.
4. **Không có micro/giọng nói.** Apple cấm extension bàn phím truy cập micro. **Bỏ** ô giọng nói khỏi thanh công cụ và không viết VoicePanel.
5. **Không theo dõi được clipboard nền.** Extension chỉ đọc `UIPasteboard` khi người dùng thao tác và cần Full Access. Bảng tạm iOS: nút "Lưu clipboard hiện tại" thêm mục từ `UIPasteboard.general.string`; chạm mục để chèn; ghim/xoá được. Chỉ lưu chữ, **chưa làm ảnh**. Lưu ở App Group. Từ iOS 16 hệ thống hiện hộp hỏi "Cho phép dán" mỗi lần đọc clipboard của app khác.
6. **Không mở được app từ extension** một cách chính thức (`UIApplication.shared` không dùng được; `extensionContext.open` không hỗ trợ cho bàn phím). Vì vậy: ô "Chủ đề" ở thanh công cụ mở **bảng chọn theme ngay trong bàn phím** thay vì mở app; ô "Khác" của cài đặt nhanh bỏ.
7. **Nút chuyển bàn phím.** Khi `needsInputModeSwitchKey == true` (máy có nút Home hoặc không có quả địa cầu hệ thống) bàn phím **bắt buộc** có nút quả địa cầu: chạm = `advanceToNextInputMode`, giữ = `handleInputModeList(from:with:)`. Trên máy có địa cầu hệ thống thì nút này ẩn. Nút ngôn ngữ riêng (Tiếng Việt ↔ English) hiện chữ `VI`/`EN` và luôn có.
8. **Chiều cao bàn phím** đặt qua ràng buộc chiều cao của `view`, tính theo cùng công thức Android (`52pt × % × 0.72 nếu ngang`, 5 hàng phím + hàng trên 40pt + đệm 8pt).
9. **Haptic cần Full Access** (`UIImpactFeedbackGenerator`). **Âm thanh** dùng `UIDevice.playInputClick()` (theo công tắc "Keyboard Clicks" của hệ thống; không cần Full Access). Bàn phím vẫn gõ được khi không có Full Access: chỉ mất rung và nút dán/lưu clipboard.
10. **Ô nhập an toàn** (mật khẩu): iOS tự chuyển sang bàn phím hệ thống, không cần xử lý.

## Full Access (`RequestsOpenAccess = true`)

Dùng cho: rung (haptic) và đọc/ghi `UIPasteboard` (nút Dán, "Lưu clipboard hiện tại" của Bảng tạm, ô Dán của Sửa văn bản). Ghi trong App Store: bàn phím **không gửi dữ liệu ra mạng**, không có mã mạng nào. Extension không cần Full Access để đọc cài đặt trong App Group (App Group dùng được khi không có Full Access). Extension ghi cờ `hasFullAccess` vào App Group mỗi lần hiện để app biết và nhắc người dùng.

## Cấu trúc thư mục

```
iosApp/
  project.yml                  XcodeGen: 3 target (Keyboard, KeyboardExtension, KeyboardTests)
  README.md                    Các bước làm trên máy Mac
  Shared/Core/                 Swift thuần (Foundation), có test
    Vietime/ Common, ToneMark, Telex, VNI
    Ime/     InputMode, Composer, EnterKind, BackspaceRepeat, TextRules
    Keyboard/ Key, Layouts, KeyboardLayoutType, KeyboardState
    Settings/ KeyboardSettings, SettingsStore, ClipRetention
    Theme/   KeyboardTheme, Themes
    Emoji/   EmojiData
    Clipboard/ ClipboardHistory
  Shared/UI/                   SwiftUI dùng chung app + extension
    ThemeStyle, KeyView, KeyboardView, panels (Emoji, Clipboard, Edit, QuickSettings, Themes)
  App/                         App chính
  KeyboardExtension/           KeyboardViewController, Info.plist, entitlements
  Tests/                       XCTest: Telex/VNI (CSV), Composer, Layouts, Settings, ClipboardHistory
```

## Port logic

- `Telex.kt`/`VNI.kt`/`Common.kt`/`ToneMark.kt` chuyển nguyên từng dòng sang Swift trên mảng `[Character]` (chữ Việt dựng sẵn NFC nên mỗi chữ là một `Character`), giữ cả cạnh lỗi ("uwow", "gija", "oeo"...). Giữ thông báo MIT của VietIME ở đầu file.
- `Composer.kt` giữ nguyên hành vi, kể cả `backspace()` ưu tiên bỏ ký tự thô cho ra chữ ngắn đi một ký tự.
- `KeyboardSettings`: cùng tên trường với Android; bỏ các trường chỉ Android dùng (`showSuggestions`, `swipeTyping`, `clipboardImages`) — gợi ý/gõ vuốt vốn đã hoãn ở Android. Giữ `settingsFromMap` dưới dạng `normalized()` + `init(from:)` mặc định theo từng trường.
- Theme: toàn bộ 14 theme của `Themes.kt` (6 cơ bản + 8 hiệu ứng). Hiệu ứng KEY_GLOW, RGB_BORDER, SMOKE, PRESS_BADGE vẽ bằng SwiftUI, hoạt ảnh bằng `TimelineView` chỉ ở lớp viền/khói (giữ pin).

## Việc chưa làm trong phạm vi này (ghi rõ)

- Giọng nói, ảnh trong Bảng tạm, chọn/sao chép/cắt/↑↓ của Sửa văn bản, gợi ý từ và gõ vuốt (đã hoãn cả ở Android).
- Ô "Khác" mở app từ bàn phím.
- Dữ liệu emoji dùng lại đúng danh sách Android (tối đa Emoji 12); chưa lọc theo phiên bản iOS.
- Icon app, `Assets.xcassets` chỉ có khung rỗng (AppIcon trống). Chưa có chữ ký, chưa có Team.
- Chưa build, chưa chạy XCTest, chưa thử trên máy thật hay simulator. Các giả định chưa kiểm ghi ở `iosApp/README.md`.

## Kiểm chứng (khi có Mac)

1. `xcodegen` rồi mở `Keyboard.xcodeproj`, chọn Team, bật App Group cho cả hai target.
2. `⌘U`: `TelexAllSyllablesTests` và `VniAllSyllablesTests` đọc hai CSV của Android (~24k dòng mỗi file) phải xanh.
3. Chạy app lên simulator, bật bàn phím (Settings → General → Keyboard → Keyboards → Add New Keyboard), gõ thử "Tiếng Việt" bằng Telex ở Notes, Safari, ô mật khẩu.
4. Kiểm: Enter đổi nhãn theo `returnKeyType`, giữ Backspace xoá liên tục rồi xoá từ, Shift đúp = Caps, nút địa cầu, xoay ngang, chế độ một tay, đổi theme từ app thì bàn phím cập nhật khi hiện lại.
