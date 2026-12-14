package com.damminhchien.keyboard.ui.app

import androidx.compose.runtime.compositionLocalOf
import com.damminhchien.keyboard.update.ReleaseInfo
import com.damminhchien.keyboard.update.UpdateResult

/** Việc chỉ Activity làm được (xin quyền), đưa xuống màn hình qua [LocalAppActions]. */
data class AppActions(
    val micGranted: Boolean = false,
    val onRequestMic: () -> Unit = {},
    val mediaGranted: Boolean = false,
    val onRequestMedia: () -> Unit = {},
    /** Mở bộ chọn ảnh của hệ thống; gọi lại với tên tệp ảnh đã chép vào app, hoặc null nếu hủy hay lỗi. */
    val pickBackgroundImage: ((String?) -> Unit) -> Unit = { it(null) },
    /** Phiên bản đang chạy, ví dụ "1.0.0". */
    val appVersion: String = "",
    /** Hỏi GitHub Releases bản mới nhất (chạy ngoài luồng chính, không ném lỗi). */
    val checkUpdate: suspend () -> UpdateResult = { UpdateResult.Failed },
    /** Bản mới do lần tự kiểm tra tìm thấy và người dùng chưa bỏ qua; null nếu không có. */
    val availableUpdate: ReleaseInfo? = null,
    val onDismissUpdate: () -> Unit = {},
    /** Phiên bản cần báo "Có gì mới" (sau khi cập nhật); null nếu không cần hiện. */
    val whatsNewVersion: String? = null,
    val onDismissWhatsNew: () -> Unit = {},
    /** Mở liên kết bằng trình duyệt (trang phát hành hoặc tệp APK). */
    val openUrl: (String) -> Unit = {},
)

val LocalAppActions = compositionLocalOf { AppActions() }
