package com.damminhchien.keyboard.ui.app

import androidx.compose.runtime.compositionLocalOf

/** Việc chỉ Activity làm được (xin quyền), đưa xuống màn hình qua [LocalAppActions]. */
data class AppActions(
    val micGranted: Boolean = false,
    val onRequestMic: () -> Unit = {},
    /** Mở bộ chọn ảnh của hệ thống; gọi lại với tên tệp ảnh đã chép vào app, hoặc null nếu hủy hay lỗi. */
    val pickBackgroundImage: ((String?) -> Unit) -> Unit = { it(null) },
)

val LocalAppActions = compositionLocalOf { AppActions() }
