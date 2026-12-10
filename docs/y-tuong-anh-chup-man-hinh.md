# Ý tưởng: dán ảnh chụp màn hình từ bàn phím (làm sau)

Trạng thái: **chưa làm**, ghi lại để triển khai sau phần mã hóa clipboard.

## Vấn đề
Máy của Chiến (Xiaomi) không có nút "Sao chép" sau khi chụp màn hình, nên ảnh chụp không vào clipboard
và bàn phím không bắt được. Cử chỉ 3 ngón do hệ điều hành xử lý, bàn phím không nhận được sự kiện.

## Hướng làm: theo yêu cầu (đã chọn)
Panel clipboard có mục **"Ảnh chụp gần đây"**:
- Khi mở mục này, hỏi `MediaStore.Images` lấy khoảng 20 ảnh mới nhất trong thư mục có `RELATIVE_PATH` chứa `Screenshots`,
  sắp theo `DATE_ADDED` giảm dần, hiện thumbnail (tái dùng `ThumbnailCache`/`thumbnailSampleSize`).
- Chạm một ảnh thì dán bằng `InputConnectionCompat.commitContent` (URI của MediaStore, cấp `FLAG_GRANT_READ_URI_PERMISSION`).
- Không chạy nền, không lưu bản sao, nên không cần mã hóa lại (ảnh vốn nằm sẵn trong thư viện).

## Quyền
- Android 13+: `READ_MEDIA_IMAGES`; Android 12 trở xuống: `READ_EXTERNAL_STORAGE` (`minSdk` là 28).
- Bàn phím không tự hiện hộp xin quyền được: xin ở `MainActivity` (màn Cài đặt), mục chưa có quyền thì hiện nút dẫn về app.
- Android 14 có thể chỉ cấp quyền một phần ảnh: xử lý trường hợp danh sách rỗng.

## Phương án đã loại
- Tự động bắt ảnh mới bằng `ContentObserver`: phải chạy nền liên tục, Xiaomi dọn tiến trình nên sót ảnh, lại giữ thêm bản sao.
- `Activity.ScreenCaptureCallback` (Android 14): chỉ báo cho activity của chính app, không dùng được từ bàn phím.

## Cần kiểm khi làm
- Thư mục ảnh chụp thật trên máy Xiaomi của Chiến (`DCIM/Screenshots` hay `Pictures/Screenshots`): chưa kiểm.
- Ảnh chụp trang dài vượt giới hạn 5 MB của clip thường: mục này đọc thẳng từ thư viện nên không bị giới hạn đó.
