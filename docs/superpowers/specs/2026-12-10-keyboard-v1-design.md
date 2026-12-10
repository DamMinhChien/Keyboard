# Thiết kế Keyboard v1: lõi bàn phím + theme

Ngày: 2026-12-10. Nguồn mẫu: 9 ảnh chụp màn hình trong `docs/` (app "Bàn phím LED").

## Mục đích
Bàn phím Android tiếng Việt do Chiến tự làm, giao diện theo ảnh mẫu: gõ Telex, đổi theme đẹp, cài đặt gọn. Làm thật để dùng hằng ngày, không phải demo.

## Mục tiêu v1
- `InputMethodService` gõ được ở mọi app: QWERTY, hàng số, ?123 (số và ký tự đặc biệt), Shift/Caps, xóa, space, enter, dấu chấm/phẩy, nút đổi ngôn ngữ.
- Gõ tiếng Việt kiểu Telex hoặc VNI; chuyển được sang tiếng Anh.
- Theme bàn phím: Black, White, Midnight RGB, RGB Circle, CyberGlow, Frost Ice, RGB Smoke, RGB Ninja… dạng dữ liệu, chọn ở app là áp dụng ngay.
- App cấu hình: màn hướng dẫn bật bàn phím, tab Trang chủ (lưới theme, tab con Hot/LED/Mechanical/Gradient), tab Cài đặt.
- Cài đặt hoạt động thật: hàng phím số, thanh công cụ, ngôn ngữ, kiểu gõ, âm thanh, rung, đúp space chèn dấu chấm, tự viết hoa.

## Không làm trong v1
Phông chữ, nhãn dán/sticker, GIF, gõ giọng nói, clipboard, bảng điều khiển con trỏ, emoji, gõ cử chỉ, tự sửa/gợi ý, tạo theme riêng. Thanh công cụ trên bàn phím có chỗ cho các nút này nhưng v1 chỉ hiện nút Cài đặt. Các tab Phông chữ, Tùy chỉnh, Nhãn dán chưa hiện.

## Phản mục tiêu
- Không quảng cáo, không premium, không vương miện, không khóa theme (quyết định của Chiến).
- Không thu thập hay gửi dữ liệu gõ ra ngoài máy. Bàn phím không cần quyền Internet.
- Không để bàn phím chậm hoặc giật khi gõ nhanh vì hiệu ứng theme.

## Ràng buộc
- Kotlin + Jetpack Compose, module `androidApp` và `shared`, phiên bản khai ở `gradle/libs.versions.toml`.
- minSdk 28 (đang khai trong catalog). Test chạy bằng `./gradlew :shared:testDebugUnitTest`.
- Theme và hiệu ứng tự vẽ (màu, gradient, Canvas), không dùng ảnh hay file font ngoài. Nếu Smoke/Ninja/Frost Ice vẽ không đủ giống thì xấp xỉ bằng gradient và cho Chiến duyệt.

## Các hướng đã cân nhắc
**Engine gõ tiếng Việt**
- Tự viết từ đầu: gọn nhưng phải tự gánh quy tắc đặt dấu.
- Bind engine Rust/C++ qua JNI: chuẩn nhưng thêm NDK, UniKey còn dính GPL.
- **Đã chọn (Chiến chốt): lấy logic từ [VietIME](https://github.com/tenextractor/VietIME)** (Kotlin, MIT, dựa trên vi-rs, có test). Phải giữ nguyên thông báo bản quyền MIT khi chép.
  - VietIME có cả `Telex.kt` và `VNI.kt`, nên v1 có cả hai kiểu gõ (đã đối chiếu mã nguồn; README chỉ nhắc Telex).
  - Chép code vào `shared`, đối chiếu file thật trước khi dán, chép cả test.

**UI bàn phím**
- View/Canvas thuần: ổn định nhưng làm hai bộ UI.
- **Đã chọn (Chiến chốt): Compose trong IME.** Một bộ theme dùng cho cả app và bàn phím. Rủi ro là lifecycle của `ComposeView` trong service (cần `LifecycleOwner`, `SavedStateRegistryOwner`), sẽ kiểm trên máy ảo `Keyboard_Pixel`.

## Kiến trúc
- `shared/` (thuần Kotlin, test được): bộ máy Telex (từ VietIME), mô hình bố cục phím, mô hình theme (`KeyboardTheme`: nền, màu phím, màu chữ, bo góc, hiệu ứng), trạng thái gõ (composing text, shift, chế độ số).
- `androidApp/`: `KeyboardService : InputMethodService`, giao diện bàn phím Compose, app cấu hình (Compose + Voyager `TabNavigator` cho hai tab, Koin cấp `SettingsStore`), lưu cài đặt bằng multiplatform-settings (`SettingsStoreImpl`; Android dùng `SharedPreferencesSettings`, tên file `keyboard_settings`). *Đã chốt:* giữ Voyager/Koin/multiplatform-settings vì Chiến sẽ mở rộng sau.
- Service đọc theme và cài đặt từ cùng kho lưu với app, đổi trong app thì bàn phím cập nhật ngay.
- Gõ tiếng Việt dùng composing text (`setComposingText`/`commitText`), không gửi từng phím thô.

## Quyết định của mình (Chiến sửa được)
1. v1 có cả Telex và VNI (VietIME có sẵn cả hai).
2. App v1 có 2 tab: Trang chủ và Cài đặt, thêm màn hướng dẫn bật bàn phím lần đầu.
3. Tên mục và chữ trên UI dùng đúng tiếng Việt như ảnh mẫu.
4. Theme động (Smoke, Ninja) vẽ bằng Canvas, nhưng ưu tiên màu/gradient trước.
5. Thứ tự làm: (a) bộ máy Telex + test, (b) IME hiện bàn phím cơ bản gõ được, (c) hệ theme và các theme, (d) app cấu hình + cài đặt, (e) hoàn thiện và kiểm trên máy ảo.

## Việc để người làm quyết
Kích thước phím chính xác, thư viện icon, cách lưu theme (file JSON hay code Kotlin), độ trễ hiệu ứng.

## Kiểm chứng
Unit test bộ máy Telex (cả ca bỏ dấu đúng vần như "hoà"/"hòa", gõ lại để hủy dấu); build debug; cài lên máy ảo, gõ thử ở app thật và chụp màn hình. Chưa có CI nên báo rõ phần chưa kiểm.
