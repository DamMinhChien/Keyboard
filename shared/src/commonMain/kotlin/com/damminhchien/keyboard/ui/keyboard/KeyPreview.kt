package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.keyboard.theme.KeyboardTheme
import kotlin.math.roundToInt

/** Phím đang được nhấn: nhãn và vùng của phím theo toạ độ root. */
internal data class KeyPreviewState(val label: String, val bounds: Rect)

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

/** Vẽ bong bóng trong khung (không dùng Popup để tránh lệ thuộc cửa sổ của IME). */
@Composable
internal fun KeyPreviewBubble(theme: KeyboardTheme, label: String, rect: PreviewRect) {
    val density = LocalDensity.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .offset { IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) }
            .size(with(density) { rect.width.toDp() }, with(density) { rect.height.toDp() })
            .shadow(6.dp, shape)
            .background(Color(theme.keyColor), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color(theme.keyTextColor), fontSize = 30.sp, maxLines = 1)
    }
}
