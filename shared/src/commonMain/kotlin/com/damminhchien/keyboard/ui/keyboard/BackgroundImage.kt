package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/** Ảnh nền của theme tự tạo, đọc từ tệp [name] trong bộ nhớ riêng của app; null khi chưa đọc xong hoặc tệp hỏng. */
@Composable
expect fun rememberBackgroundImage(name: String): ImageBitmap?
