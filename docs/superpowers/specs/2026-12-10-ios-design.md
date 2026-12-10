# Bàn phím iOS (iosApp)

Ngày: 2026-12-10. Nối tiếp v1 và v2 (`2026-12-10-keyboard-v1-design.md`, `2026-12-10-keyboard-v2-design.md`). Chiến đồng ý cứ **viết code, chưa build, chưa test** vì máy Windows không có Xcode. Mọi thứ trong `iosApp/` là code chưa từng được biên dịch.

## Mục tiêu

Một bản bàn phím iOS tương đương bản Android ở mức iOS cho phép: gõ Telex/VNI/English, bố cục QWERTY/AZERTY/Dvorak, theme, trang ký tự, emoji, bảng tạm, sửa văn bản (bản rút gọn), cài đặt nhanh, và một app chính để chọn theme, chỉnh cài đặt, hướng dẫn bật bàn phím.

## Hướng đã chốt

| Việc | Quyết định | Lý do |
|---|---|---|
| Bàn phím | **Keyboard Extension** (`UIInputViewController`) viết bằng **SwiftUI** nhúng qua `UIHostingController` | Extension bị giới hạn bộ nhớ rất thấp (cỡ 48 MB), Compose Multiplatform chưa ổn định ở đây. SwiftUI nhẹ, dựng bàn phím ~40 phím không đáng kể |
| App chính | SwiftUI thuần (iOS 16+), 3 tab: Giao diện, Cài đặt, Hướng dẫn | Tương ứng Home/Cài đặt/Setup của Android |
| Chia sẻ dữ liệu app ↔ extension | **App Group** `group.com.damminhchien.keyboard`, `UserDefaults(suiteName:)`; cài đặt lưu thành một từ điển (Bool/Int/String) dưới khoá `keyboard_settings_v2` | Cách duy nhất Apple cho hai tiến trình dùng chung dữ liệu. Xem mục "Lưu cài đặt" |
| Lõi logic | **Dùng chung bản Kotlin** `core/` (KMP, framework tĩnh `KeyboardCore`), Swift chỉ viết UI | Một nguồn sự thật cho Telex/VNI, bố cục, cài đặt, theme, bảng tạm, emoji (284 test ở `core/`). Bản Swift port ban đầu đã bị bỏ |
| Mã Swift dùng chung | `Shared/Bridge` (cầu nối Kotlin) và `Shared/UI` (SwiftUI) biên dịch thẳng vào cả hai target; `KeyboardCore` link tĩnh vào từng target | Framework tĩnh nên không cần nhúng/ký lại trong extension |
| Sinh project | **XcodeGen** (`project.yml`) | Viết tay `.pbxproj` rất dễ sai; trên Mac chỉ cần `brew install xcodegen && xcodegen` |
| Bộ gõ | Gọi `KeyboardCore.Composer` (Telex/VNI/English) qua `ComposerAdapter` | Không còn bản Swift riêng |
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
  scripts/build-core.sh        Gradle: dựng framework KeyboardCore từ core/ (chạy trước mỗi lần build)
  README.md                    Các bước làm trên máy Mac
  Shared/Bridge/               Cầu nối Swift <-> Kotlin; mọi `import KeyboardCore` nằm ở đây
    Core, Enums, Settings, Theme, Emoji, Clipboard
    Keyboard/ Key, Layouts (+ KeyboardState, KeyboardMetrics, ShiftDisplay)
    Ime/      ComposerAdapter (+ quy tắc văn bản, BackspaceRepeat), EnterKind
  Shared/UI/                   SwiftUI dùng chung app + extension
    ThemeStyle, KeyView, KeyboardView, panels (Emoji, Clipboard, Edit, QuickSettings, Themes)
  App/                         App chính
  KeyboardExtension/           KeyboardViewController, Info.plist, entitlements
  Tests/                       BridgeTests: kiểm việc chuyển kiểu qua Kotlin/Native
```

## Dùng lõi Kotlin

- **Framework**: `core/build.gradle.kts` khai `iosArm64`, `iosSimulatorArm64`, `iosX64` với framework tĩnh `KeyboardCore`. `scripts/build-core.sh` chạy `./gradlew :core:link{Debug|Release}Framework{IosArm64|IosSimulatorArm64}` tuỳ SDK; `project.yml` thêm đường dẫn `core/build/bin/<arch>/<debugFramework|releaseFramework>` vào `FRAMEWORK_SEARCH_PATHS` và `-framework KeyboardCore`. Mac Intel (simulator x86_64) chưa được cấu hình.
- **Kiểu Swift trùng tên Kotlin**: các kiểu Swift (`InputMode`, `KeyboardSettings`, `KeyboardTheme`, `Key`, `ClipboardHistory`...) che kiểu Kotlin cùng tên trong module; mã gọi Kotlin luôn viết `KeyboardCore.X`. Chúng chỉ là bản chỉ-dữ-liệu cho SwiftUI (enum có `switch`, struct sửa từng trường); mọi quy tắc (chuẩn hoá cài đặt, đổi ngôn ngữ, chuyển trạng thái Shift, thêm/ghim/hết hạn bảng tạm, bố cục phím, danh sách theme và emoji, Composer) chạy ở Kotlin.
- **Enum**: chuyển qua lại bằng `name` của enum Kotlin (`coreEnum(_:named:)`), nên không phụ thuộc cách Kotlin/Native đặt tên case.
- **Số**: `Int` Kotlin là `Int32`, `Long` là `Int64`, `Char` là `UInt16`; chuyển rõ ràng ở lớp cầu nối.
- **Ngoại lệ Kotlin** (như `require` trong `Composer.append`) làm crash app khi lọt sang Swift, nên `ComposerAdapter` kiểm `accepts` trước.
- **Xoá theo từ**: Kotlin `wordDeleteLength` đếm đơn vị UTF-16, còn `deleteBackward()` xoá từng `Character`, nên `wordDeleteLength` bên Swift đổi lại thành số `Character`.
- Phần chỉ có ở iOS và giữ bằng Swift: `EnterKind` (theo `returnKeyType`, không có `performEditorAction`), phím `nextKeyboard`, biểu tượng SF Symbol của ô cài đặt nhanh, `tabIcon` emoji, các hằng `topRowHeight`/`verticalPadding`.

### Lưu cài đặt

`SettingsStoreImpl` của Kotlin cần `Settings` của multiplatform-settings, mà `core/` không `export` thư viện này nên Swift không dựng được `NSUserDefaultsSettings`. Thay vào đó Swift lưu cài đặt vào `UserDefaults(suiteName: "group.com.damminhchien.keyboard")` dưới dạng từ điển cùng tên trường với Kotlin, rồi dựng lại bằng `settingsFromMap` (chuẩn hoá ở Kotlin). Số nguyên được ép bằng `KotlinInt` vì `NSNumber` trần có thể thành `Long` bên Kotlin và bị `as? Int` loại. Nếu muốn dùng thẳng `SettingsStoreImpl` (đồng bộ khoá với Android) thì cần thêm vào `core/` một hàm `iosMain` kiểu `fun settingsStore(suite: String): SettingsStore`; việc đó thuộc nhánh dev.

Bảng tạm lưu chuỗi của `ClipboardCodec` (khoá `clipboard_history_v2`); emoji gần đây là mảng chuỗi.

## Port logic

- Theme: toàn bộ 14 theme của `Themes.kt` (6 cơ bản + 8 hiệu ứng). Hiệu ứng KEY_GLOW, RGB_BORDER, SMOKE, PRESS_BADGE vẽ bằng SwiftUI, hoạt ảnh bằng `TimelineView` chỉ ở lớp viền/khói (giữ pin).
- Bỏ phần Swift trùng với `core/`: Telex/VNI/ToneMark/Common, `Composer`, `Layouts`, `KeyboardState`, `KeyboardSettings`, `Themes`, `ClipboardHistory`, `EmojiData`, `TextRules` và toàn bộ XCTest của chúng.

## Việc chưa làm trong phạm vi này (ghi rõ)

- Giọng nói, ảnh trong Bảng tạm, chọn/sao chép/cắt/↑↓ của Sửa văn bản, gợi ý từ và gõ vuốt (đã hoãn cả ở Android).
- Ô "Khác" mở app từ bàn phím.
- Dữ liệu emoji dùng lại đúng danh sách Android (tối đa Emoji 12); chưa lọc theo phiên bản iOS.
- Icon app, `Assets.xcassets` chỉ có khung rỗng (AppIcon trống). Chưa có chữ ký, chưa có Team.
- Chưa build framework KeyboardCore cho iOS (Windows không biên dịch được target iOS), chưa chạy XCTest, chưa thử trên máy thật hay simulator. Các giả định chưa kiểm ghi ở `iosApp/README.md`.

## Kiểm chứng (khi có Mac)

1. `xcodegen` rồi mở `Keyboard.xcodeproj`, chọn Team, bật App Group cho cả hai target.
2. `⌘U`: `BridgeTests` phải xanh (Telex/VNI qua Composer, cài đặt qua UserDefaults, bố cục, Shift đúp, bảng tạm). Test logic đầy đủ ở `./gradlew :core:allTests` (hoặc `:core:testDebugUnitTest` trên Android).
3. Chạy app lên simulator, bật bàn phím (Settings → General → Keyboard → Keyboards → Add New Keyboard), gõ thử "Tiếng Việt" bằng Telex ở Notes, Safari, ô mật khẩu.
4. Kiểm: Enter đổi nhãn theo `returnKeyType`, giữ Backspace xoá liên tục rồi xoá từ, Shift đúp = Caps, nút địa cầu, xoay ngang, chế độ một tay, đổi theme từ app thì bàn phím cập nhật khi hiện lại.
