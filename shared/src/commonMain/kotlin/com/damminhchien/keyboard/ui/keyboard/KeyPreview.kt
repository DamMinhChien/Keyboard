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
import com.damminhchien.keyboard.presentation.PreviewRect
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.FontSize
import kotlin.math.roundToInt

/** Phím đang được nhấn: nhãn và vùng của phím theo toạ độ root. */
internal data class KeyPreviewState(val label: String, val bounds: Rect)

/** Vẽ bong bóng trong khung (không dùng Popup để tránh lệ thuộc cửa sổ của IME). */
@Composable
internal fun KeyPreviewBubble(theme: KeyboardTheme, label: String, rect: PreviewRect) {
    val density = LocalDensity.current
    val shape = RoundedCornerShape(Corner.md)
    Box(
        Modifier
            .offset { IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) }
            .size(with(density) { rect.width.toDp() }, with(density) { rect.height.toDp() })
            .shadow(6.dp, shape)
            .background(Color(theme.keyColor), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color(theme.keyTextColor), fontSize = FontSize.display, maxLines = 1)
    }
}
