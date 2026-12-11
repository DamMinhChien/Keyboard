package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.theme.KeyEffect
import com.damminhchien.keyboard.theme.KeyShape
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.BorderWidth
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.Palette

/** Màu cầu vồng theo vị trí t trong [0,1) (vòng lặp). */
internal fun rainbow(t: Float): Color = Color.hsv(((t % 1f) + 1f) % 1f * 360f, 0.85f, 1f)

/**
 * Tắt hiệu ứng chạy liên tục cho các bản xem trước (lưới theme trong app): hàng chục thumbnail
 * cùng chạy vòng lặp vô hạn làm app giật khi cuộn.
 */
val LocalAnimateKeyEffects = staticCompositionLocalOf { true }

/** Pha 0..1 chạy liên tục, chỉ tạo hoạt ảnh khi hiệu ứng thật sự cần (tiết kiệm pin). */
@Composable
internal fun rememberEffectPhase(effect: KeyEffect): State<Float> {
    val animated = (effect == KeyEffect.RGB_BORDER || effect == KeyEffect.SMOKE) && LocalAnimateKeyEffects.current
    return if (animated) {
        rememberInfiniteTransition(label = "effect").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
            label = "phase",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
}

internal fun keyShapeFor(theme: KeyboardTheme): Shape = when (theme.keyShape) {
    KeyShape.FLAT -> RoundedCornerShape(Corner.xs)
    KeyShape.ROUNDED -> RoundedCornerShape(Corner.sm)
    KeyShape.MECHANICAL -> RoundedCornerShape(Corner.xs)
}

/** Nền gradient của theme, kèm khói chuyển động cho theme SMOKE (xấp xỉ, chờ Chiến duyệt). */
@Composable
internal fun Modifier.themeBackground(theme: KeyboardTheme, phase: State<Float>): Modifier {
    val colors = theme.backgroundColors.map { Color(it) }
    val brush = Brush.verticalGradient(if (colors.size == 1) listOf(colors[0], colors[0]) else colors)
    val base = this.background(brush)
    val image = theme.backgroundImage?.let { rememberBackgroundImage(it) }
    if (image != null) {
        val dim = theme.backgroundDim
        return base.drawBehind {
            drawCoverImage(image)
            if (dim > 0f) drawRect(Palette.scrim.copy(alpha = dim))
        }
    }
    if (theme.effect != KeyEffect.SMOKE || theme.accentColors.isEmpty()) return base
    return base.drawBehind {
        val p = phase.value
        theme.accentColors.forEachIndexed { i, argb ->
            val center = Offset(
                x = size.width * ((i * 0.37f + p * (0.6f + i * 0.2f)) % 1f),
                y = size.height * (0.25f + 0.25f * i),
            )
            val radius = size.width * 0.38f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(argb).copy(alpha = Alpha.GLOW), Color.Transparent), center, radius,
                ),
                radius = radius,
                center = center,
            )
        }
    }
}

/** Vẽ [image] phủ kín vùng vẽ, giữ tỉ lệ và cắt phần thừa ở giữa. */
private fun DrawScope.drawCoverImage(image: ImageBitmap) {
    val scale = maxOf(size.width / image.width, size.height / image.height)
    val srcW = (size.width / scale).toInt().coerceIn(1, image.width)
    val srcH = (size.height / scale).toInt().coerceIn(1, image.height)
    drawImage(
        image = image,
        srcOffset = IntOffset((image.width - srcW) / 2, (image.height - srcH) / 2),
        srcSize = IntSize(srcW, srcH),
        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
    )
}

internal fun keyTextColorFor(theme: KeyboardTheme, col: Float, function: Boolean): Color {
    val accents = theme.accentColors
    return if (theme.effect == KeyEffect.PRESS_BADGE && accents.size > 1 && !function) {
        Color(accents[(col * accents.size).toInt().coerceIn(0, accents.size - 1)])
    } else {
        Color(theme.keyTextColor)
    }
}

/** Nền, viền, ánh sáng của một phím theo theme; col là vị trí ngang trong hàng (0..1). */
internal fun Modifier.themedKey(
    theme: KeyboardTheme,
    pressed: Boolean,
    function: Boolean,
    col: Float,
    phase: State<Float>,
): Modifier {
    val shape = keyShapeFor(theme)
    val accents = theme.accentColors
    val badge = pressed && theme.effect == KeyEffect.PRESS_BADGE && accents.isNotEmpty()
    val filled = this.clip(shape).let { m ->
        when {
            badge -> m.background(Brush.linearGradient(listOf(accents.first(), accents.getOrElse(1) { accents.first() }).map { Color(it) }))
            pressed -> m.background(Color(theme.keyPressedColor))
            function -> m.background(Color(theme.functionKeyColor))
            else -> m.background(Color(theme.keyColor))
        }
    }
    return filled.drawBehind {
        val corner = CornerRadius(6.dp.toPx())
        when (theme.effect) {
            KeyEffect.KEY_GLOW -> if (accents.isNotEmpty()) {
                val c = Color(accents[(col * accents.size).toInt().coerceIn(0, accents.size - 1)])
                drawRoundRect(
                    Brush.radialGradient(listOf(c.copy(alpha = Alpha.HALO), Color.Transparent)),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    c.copy(alpha = Alpha.EMPHASIS),
                    cornerRadius = corner,
                    style = Stroke(BorderWidth.medium.toPx()),
                )
            }
            KeyEffect.RGB_BORDER ->
                drawRoundRect(rainbow(col + phase.value), cornerRadius = corner, style = Stroke(2.dp.toPx()))
            else -> Unit
        }
        if (theme.keyShape == KeyShape.MECHANICAL) {
            // Mép dưới tối tạo cảm giác phím cơ.
            drawRoundRect(
                Palette.scrim.copy(alpha = Alpha.GLOW),
                topLeft = Offset(0f, size.height - BorderWidth.thick.toPx()),
                size = androidx.compose.ui.geometry.Size(size.width, BorderWidth.thick.toPx()),
                cornerRadius = CornerRadius(BorderWidth.thick.toPx()),
            )
        }
    }
}
