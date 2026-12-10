package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Tab "Của tôi" trong bảng emoji: sticker và GIF người dùng tự thêm. Android cấp phần vẽ ảnh và thao tác
 * vì commonMain không giải mã được ảnh.
 *
 * @param content vẽ một sticker theo tên.
 * @param onSend chèn sticker vào ô nhập.
 * @param onAdd mở màn chọn ảnh để thêm sticker.
 * @param onRemove xóa sticker.
 */
class StickerTab(
    val content: @Composable (name: String, modifier: Modifier) -> Unit,
    val onSend: (name: String) -> Unit,
    val onAdd: () -> Unit,
    val onRemove: (name: String) -> Unit,
)
