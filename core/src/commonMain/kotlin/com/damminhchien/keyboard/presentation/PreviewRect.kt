package com.damminhchien.keyboard.presentation

/** Hình chữ nhật bong bóng (px) trong hệ toạ độ của khung bàn phím. */
data class PreviewRect(val left: Float, val top: Float, val width: Float, val height: Float)

/**
 * Bong bóng to [scale] lần phím, đáy chạm đỉnh phím, căn giữa theo phím và kẹp trong chiều ngang.
 * Không đủ chỗ phía trên (hàng trên cùng) thì dính mép trên của khung, đè lên chính phím đó.
 */
fun previewRect(
    keyLeft: Float,
    keyTop: Float,
    keyWidth: Float,
    keyHeight: Float,
    containerWidth: Float,
    scale: Float = KeyboardMetrics.PREVIEW_SCALE,
): PreviewRect {
    val w = keyWidth * scale
    val h = keyHeight * scale
    val maxLeft = (containerWidth - w).coerceAtLeast(0f)
    val left = (keyLeft + keyWidth / 2f - w / 2f).coerceIn(0f, maxLeft)
    val top = (keyTop - h).coerceAtLeast(0f)
    return PreviewRect(left, top, w, h)
}
