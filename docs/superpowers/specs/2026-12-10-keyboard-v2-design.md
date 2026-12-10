# Bàn phím v2: emoji, bảng tạm, sửa văn bản, tiếng Anh có gợi ý, gõ vuốt, giọng nói

Nối tiếp v1 (`2026-12-10-keyboard-v1-design.md`). Chiến yêu cầu: emoji; trang ?123 theo ảnh mẫu mới (`docs/1796878886999_…806bd…jpg`); chuyển bàn phím nhanh bằng quả địa cầu; kéo phím cách để dời con trỏ; chọn/cắt/dán; bảng tạm; tiếng Anh có gợi ý; bố cục Dvorak/AZERTY; chế độ một tay; đổi chiều cao; gõ vuốt; giọng nói; thanh công cụ có chức năng thật.

## Ngoài phạm vi

GIF, nhãn dán, phông chữ đẹp, tạo chủ đề, tự động sửa, gợi ý emoji, cửa sổ phóng to phím khi nhấn, gợi ý/gõ vuốt cho Tiếng Việt, tìm emoji, màu da emoji. App vẫn không dùng mạng.

## Quyết định (Claude chốt, chờ Chiến duyệt)

- **Thanh công cụ** (7 ô, theo ảnh mẫu nhưng bỏ hai ô cần mạng): Cài đặt nhanh ⚙, Sửa văn bản ◁I▷, Bảng tạm 📋, Một tay ✋ (thay GIF), Giọng nói 🎤, Emoji 😊, Chủ đề 🎨 (thay nhãn dán). Ô ⚙ mở **bảng cài đặt nhanh ngay trong bàn phím** như ảnh mẫu, ô "Khác" trong bảng đó mới mở app.
- **Quả địa cầu**: chạm = đổi Tiếng Việt ↔ English (giữ kiểu gõ Telex/VNI đã chọn). Chỉ bật một ngôn ngữ thì chạm = sang bàn phím kế tiếp của hệ thống. Giữ quả địa cầu hoặc giữ phím cách = mở bộ chọn bàn phím hệ thống.
- **Tiếng Anh ghép từ** (composing) như Gboard để gợi ý và gõ vuốt thay được cả từ. Ô mật khẩu/số/email/URL vẫn không ghép.
- **Gợi ý và gõ vuốt chỉ cho tiếng Anh**. Từ điển ~10k từ do Claude tự soạn theo bậc tần suất (không tải về, không vướng giấy phép); chất lượng ở mức khá, có thể thay bằng danh sách có giấy phép (vd. từ điển AOSP LatinIME, Apache-2.0) nếu Chiến đồng ý tải.
- **Không tự sửa**: dấu cách giữ nguyên từ đã gõ; chỉ đổi khi người dùng chạm gợi ý.
- **Bảng tạm**: mục thường chỉ trong bộ nhớ (tối đa 20, mất khi tiến trình chết), mục đã ghim được lưu. Bỏ qua mục hệ thống đánh dấu nhạy cảm (Android 13+). Tắt được trong cài đặt.
- **Giọng nói** dùng dịch vụ nhận giọng nói của hệ thống (`SpeechRecognizer`), cần quyền micro xin qua app. Âm thanh do dịch vụ đó xử lý (có thể gửi lên máy chủ của nhà cung cấp): ghi rõ trong chính sách quyền riêng tư.
- **Icon** dùng `material-icons-extended` (1.7.3) để tô màu theo theme.
- **Phím phẩy** có hint 😊: giữ phím phẩy mở bảng emoji (theo ảnh mẫu).

## Trang ký tự (theo ảnh mẫu)

Hàng số luôn ở trên (nếu bật). Trang 1 (`?123`):

```
~ ` | • √ π ÷ × ¶ Δ          (tắt hàng số thì hàng này là 1 2 3 4 5 6 7 8 9 0)
@ # ₫ % & - + ( )
[=\<] * " ' : ; ! ? [⌫]
[ABC] [, 😊] [_] [   Tiếng Việt   ] [/] [.] [↵]
```

Trang 2 (`=\<`): `£ € ¥ ¢ ^ ° = { } \` / `© ® ™ ✓ [ ] < > §` / `[?123] ¿ ¡ « » ‰ … ¬ [⌫]` / hàng dưới như trang 1. Tắt hàng số thì hàng đầu trang 2 là `~ ` | • √ π ÷ × ¶ Δ` và bỏ hàng `¿ ¡ …` để số hàng không đổi.

## Bố cục chữ

- QWERTY như v1.
- AZERTY: `a z e r t y u i o p` / `q s d f g h j k l m` / `⇧ w x c v b n ' ⌫`.
- Dvorak: `' , . p y f g c r l` / `a o e u i d h t n s` / `⇧ q j k x b m w v z ⌫`.
- Hint (giữ phím ra số/ký tự) theo vị trí như QWERTY.

## Bảng trong bàn phím

Bảng thay cho hàng trên cùng + vùng phím, cùng chiều cao để bàn phím không nhảy.

- **Cài đặt nhanh** (lưới 4 cột như ảnh mẫu): Chủ đề (mở app), Âm thanh, Rung, Vuốt để nhập, Hàng số, Ký tự đặc biệt, Bố cục phím (QWERTY→AZERTY→Dvorak), Ngôn ngữ (như quả địa cầu), Một tay (tắt→phải→trái), Chiều cao (80→90→100→110→120%), Gợi ý từ, Khác (mở Cài đặt của app). Ô đang bật tô màu nhấn.
- **Sửa văn bản** (như ảnh mẫu): ← (cao), ↑ / CHỌN / ↓, → (cao), CHỌN TẤT CẢ / SAO CHÉP / DÁN; hàng dưới |◁ ▷| CẮT ⌫. CHỌN bật thì mũi tên/đầu/cuối mở rộng vùng chọn.
- **Bảng tạm** (như ảnh mẫu): tiêu đề "Bảng tạm", nút xóa hết mục thường; mỗi dòng: chữ (1 dòng), ghim, xóa. Chạm dòng = dán.
- **Emoji** (như ảnh mẫu): hàng tab (Gần đây, Mặt cười, Con người, Thiên nhiên, Đồ ăn, Du lịch, Hoạt động, Đồ vật, Ký hiệu, Cờ, Biểu tượng chữ), lưới 7–8 cột, hàng dưới ABC và ⌫. Emoji máy không vẽ được bị lọc bỏ.
- **Giọng nói**: mic nhấp nháy theo âm lượng, chữ tạm thời, nút Xong/Hủy; thiếu quyền thì nút "Cấp quyền" mở app.

## Gợi ý và gõ vuốt (tiếng Anh)

- Đang ghép từ tiếng Anh thì hàng trên cùng là dải gợi ý 3 ô: giữa (đậm) là gợi ý tốt nhất, trái là đúng chữ đã gõ, phải là gợi ý kế. Chạm = thay từ + dấu cách. Viết hoa theo chữ đã gõ ("Hel" → "Hello").
- Gõ vuốt: bắt đầu trên phím chữ, rời phím đầu quá nửa bề rộng phím thì thành nét vuốt (phím không nhận chạm), vẽ vệt theo màu nhấn. Nhả tay: giải mã theo hình dạng nét so với đường lý tưởng qua tâm phím của từng từ, cộng tần suất. Từ tốt nhất được ghép (gạch chân), các từ khác hiện ở dải gợi ý. Trước từ vuốt tự thêm dấu cách nếu ngay trước là chữ.

## Một tay, chiều cao, màn hình ngang

- Một tay: vùng phím rộng ~82%, dạt về một bên; cột còn lại có nút đổi bên và nút thoát.
- Chiều cao phím = 52dp × phần trăm (70–130%) × 0.72 khi màn hình ngang.

## Cài đặt trong app

- BÀN PHÍM: Bố cục (QWERTY/AZERTY/Dvorak), Hàng số, Phím ký tự đặc biệt, Thanh công cụ, Chiều cao (thanh trượt 70–130%), Chế độ một tay (Tắt/Trái/Phải).
- PHƯƠNG PHÁP NHẬP: Ngôn ngữ bàn phím (Tiếng Việt, English (US), ít nhất một), Kiểu gõ Tiếng Việt (Telex/VNI), Âm thanh, Rung, Nhấn cách hai lần thành dấu chấm.
- BÀN PHÍM THÔNG MINH: Tự động viết hoa, Gợi ý từ (tiếng Anh), Nhập bằng cử chỉ (vuốt, tiếng Anh), Lịch sử bảng tạm.
- GIỌNG NÓI: trạng thái quyền micro + nút cấp quyền.
- HỖ TRỢ: Chính sách quyền riêng tư (cập nhật nội dung bảng tạm và giọng nói).

## Hợp đồng chung (đã có trong code, các phần khác viết theo)

- `ui/keyboard/KeyAction.kt` (mọi thao tác, `KeyboardPanel`, `EditCommand`, `ClipOp`), `ui/keyboard/KeyboardUiState.kt`, `ui/keyboard/VoiceUiState.kt`, `ui/keyboard/PanelHeader.kt` (`PanelHeader`, `TopRowHeight`, `KeyboardTheme.accentColor()`).
- `settings/KeyboardSettings.kt` (trường mới), `settings/LanguageSwitch.kt`, `settings/OneHandedMode.kt`, `keyboard/KeyboardLayoutType.kt`.
- `gesture/GesturePoint.kt`, `suggest/WordEntry.kt`, `clipboard/ClipItem.kt`, `emoji/EmojiCategory.kt`.
- `androidApp/…/AppIntents.kt` (extra mở tab, xin micro, đường dẫn từ điển).
- `Composer`: tiếng Anh ghép chữ và dấu nháy trong từ; `setText()` thay cả từ.

## Kiểm thử

- Logic thuần có unit test: bố cục, từ điển/gợi ý, giải mã vuốt, bảng tạm, emoji gần đây, mã hóa danh sách, ô cài đặt nhanh, cài đặt/ngôn ngữ, Composer.
- Trên máy ảo: từng bảng, gợi ý "hel"→"hello", vuốt bằng `adb shell input motionevent`, kéo phím cách, AZERTY/Dvorak, một tay, chiều cao, xoay ngang. Giọng nói chỉ kiểm được giao diện và luồng quyền (máy ảo không có micro thật).

## Bổ sung đợt 2 (Chiến yêu cầu 2026-12-10)

**Hoãn lại:** gợi ý từ tiếng Anh, từ điển, gõ vuốt (swipe). Mã `suggest/` và `gesture/` đã viết giữ nguyên nhưng KHÔNG nối vào service; ẩn hai công tắc này khỏi màn Cài đặt; không có thanh gợi ý.

**Thêm mới:**
1. **Phím Enter theo ngữ cảnh**: đọc `imeOptions` của ô nhập. Hành động Tìm kiếm/Gửi/Đi/Tiếp/Xong thì phím Enter đổi biểu tượng và gọi `performEditorAction`, không xuống dòng. Ô nhiều dòng hoặc `IME_FLAG_NO_ENTER_ACTION` thì xuống dòng.
2. **Giữ Backspace**: xoá lặp từng ký tự, giữ lâu hơn (sau 10 lần lặp) thì xoá theo từ.
3. **Bấm đúp Shift = Caps Lock** (đúp trong 350 ms; bấm Shift lần nữa để tắt; có dấu hiệu nhìn thấy).
4. **Bong bóng phóng to phím** khi chạm (chỉ phím chữ/ký tự), tắt được trong Cài đặt (`keyPreview`, mặc định bật).
5. **Theme cơ bản**: thêm theme phẳng đơn giản (Sáng, Tối, Xanh dương, Hồng, Xanh lá, Be) ngoài các theme hiệu ứng; app (Home/Cài đặt) theo sáng/tối của hệ thống.
6. **Bảng tạm theo ảnh mẫu** (tiêu đề "Bảng tạm", mỗi dòng có nút ghim và thùng rác, nút ghim ở góc phải tiêu đề lọc mục đã ghim):
   - Thời gian lưu mục chưa ghim cấu hình được: 15 phút / 1 giờ / 1 ngày / 1 tuần / **1 tháng (mặc định)**. Mục đã ghim không hết hạn. Hết hạn thì xoá cả tệp ảnh.
   - Có lưu ảnh hay không cấu hình được (`clipboardImages`, mặc định bật). Ảnh chép vào thư mục riêng của app, tối đa 10 ảnh; chạm ảnh thì chèn bằng `commitContent` nếu ô nhập hỗ trợ, nếu không thì đặt lại vào clipboard hệ thống và báo "Dán thủ công".
   - Mục chưa ghim giờ cũng được lưu xuống đĩa (kèm thời điểm) để thời gian lưu có nghĩa qua các lần tắt bật. Mục nhạy cảm (Android 13+) vẫn bỏ qua.
