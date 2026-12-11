package com.damminhchien.keyboard.ui.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.Palette
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.rainbow
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.setup_enable
import keyboard.shared.generated.resources.setup_enable_desc
import keyboard.shared.generated.resources.setup_enabled
import keyboard.shared.generated.resources.setup_select_button
import keyboard.shared.generated.resources.setup_select_desc
import keyboard.shared.generated.resources.setup_select_title
import keyboard.shared.generated.resources.setup_selected
import keyboard.shared.generated.resources.setup_step_done
import keyboard.shared.generated.resources.setup_subtitle
import keyboard.shared.generated.resources.setup_title
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.sin

private enum class StepState { DONE, ACTIVE, LOCKED }

/** Màn đầu tiên: bàn phím LED chạy hiệu ứng ở trên, hai bước bật và chọn bàn phím hiện lần lượt bên dưới. */
@Composable
fun SetupScreen(status: ImeStatus, onOpenImeSettings: () -> Unit, onPickIme: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }

    val step1 = if (status.enabled) StepState.DONE else StepState.ACTIVE
    val step2 = when {
        status.selected -> StepState.DONE
        status.enabled -> StepState.ACTIVE
        else -> StepState.LOCKED
    }
    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.xxxl, vertical = Spacing.xxxl),
    ) {
        Reveal(shown, 0) { LedKeyboardHero(Modifier.fillMaxWidth().height(HeroHeight)) }
        Spacer(Modifier.height(Spacing.huge))
        Reveal(shown, 1) {
            Column {
                Text(
                    stringResource(Res.string.setup_title),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    stringResource(Res.string.setup_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(Spacing.xxxl))
        Reveal(shown, 2) {
            StepCard(
                number = 1,
                title = stringResource(Res.string.setup_enable),
                description = stringResource(Res.string.setup_enable_desc),
                state = step1,
                buttonLabel = stringResource(Res.string.setup_enable),
                doneLabel = stringResource(Res.string.setup_enabled),
                onClick = onOpenImeSettings,
            )
        }
        Spacer(Modifier.height(Spacing.lg))
        Reveal(shown, 3) {
            StepCard(
                number = 2,
                title = stringResource(Res.string.setup_select_title),
                description = stringResource(Res.string.setup_select_desc),
                state = step2,
                buttonLabel = stringResource(Res.string.setup_select_button),
                doneLabel = stringResource(Res.string.setup_selected),
                onClick = onPickIme,
            )
        }
    }
}

/** Hiện lần lượt: mờ dần và trượt nhẹ từ dưới, mỗi khối trễ thêm một nhịp. */
@Composable
private fun Reveal(visible: Boolean, order: Int, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450, delayMillis = order * 120)) +
            slideInVertically(tween(600, delayMillis = order * 120, easing = FastOutSlowInEasing)) { it / 5 },
    ) { content() }
}

/** Bàn phím LED nhỏ: viền từng phím đổi màu cầu vồng và sáng lên theo sóng chạy qua các hàng. */
@Composable
private fun LedKeyboardHero(modifier: Modifier = Modifier) {
    val phase by rememberInfiniteTransition(label = "hero").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    Box(
        modifier.clip(RoundedCornerShape(Corner.xxxl))
            .background(Brush.verticalGradient(Palette.heroGradient)),
    ) {
        Canvas(Modifier.fillMaxSize().padding(horizontal = Spacing.xl, vertical = Spacing.xxl)) {
            // Quầng sáng phía dưới đổi màu theo pha.
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(rainbow(phase).copy(alpha = Alpha.TINT), Color.Transparent),
                    center = Offset(size.width / 2f, size.height),
                    radius = size.width * 0.6f,
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width / 2f, size.height),
            )
            val rows = listOf(10, 9, 7)
            val gap = 5.dp.toPx()
            val keyW = (size.width - gap * 9) / 10f
            val spaceRowCount = 1
            val totalRows = rows.size + spaceRowCount
            val keyH = (size.height - gap * (totalRows - 1)) / totalRows
            val corner = CornerRadius(6.dp.toPx())
            val stroke = Stroke(width = 1.8.dp.toPx())
            rows.forEachIndexed { r, n ->
                val rowW = n * keyW + (n - 1) * gap
                val startX = (size.width - rowW) / 2f
                val y = r * (keyH + gap)
                for (c in 0 until n) {
                    val x = startX + c * (keyW + gap)
                    val hue = c / 12f + r * 0.1f + phase
                    val wave = (sin(2.0 * PI * (phase * 2f - c * 0.09f - r * 0.2f)).toFloat() + 1f) / 2f
                    val color = rainbow(hue)
                    drawRoundRect(
                        color.copy(alpha = KEY_FILL_BASE + KEY_FILL_RANGE * wave),
                        Offset(x, y), Size(keyW, keyH), corner,
                    )
                    drawRoundRect(
                        color.copy(alpha = KEY_STROKE_BASE + KEY_STROKE_RANGE * wave),
                        Offset(x, y), Size(keyW, keyH), corner, stroke,
                    )
                }
            }
            // Phím cách ở hàng cuối.
            val spaceW = keyW * 5 + gap * 4
            val x = (size.width - spaceW) / 2f
            val y = rows.size * (keyH + gap)
            val color = rainbow(phase + 0.5f)
            val wave = (sin(2.0 * PI * phase * 2f).toFloat() + 1f) / 2f
            drawRoundRect(
                color.copy(alpha = KEY_FILL_BASE + SPACE_FILL_RANGE * wave),
                Offset(x, y), Size(spaceW, keyH), corner,
            )
            drawRoundRect(
                color.copy(alpha = KEY_STROKE_BASE + KEY_STROKE_RANGE * wave),
                Offset(x, y), Size(spaceW, keyH), corner, stroke,
            )
        }
    }
}

@Composable
private fun StepCard(
    number: Int,
    title: String,
    description: String,
    state: StepState,
    buttonLabel: String,
    doneLabel: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // Bước đang chờ bạn làm có viền chàm nhấp nháy nhẹ để kéo mắt tới.
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseAlpha",
    )
    val container by animateColorAsState(
        when (state) {
            StepState.ACTIVE -> colors.surfaceContainerHigh
            StepState.DONE -> colors.surfaceContainer
            StepState.LOCKED -> colors.surfaceContainer
        },
        label = "container",
    )
    val borderColor = when (state) {
        StepState.ACTIVE -> colors.primary.copy(alpha = pulse)
        StepState.DONE -> colors.primary.copy(alpha = Alpha.GLOW)
        StepState.LOCKED -> colors.outlineVariant
    }
    Surface(
        shape = RoundedCornerShape(Corner.xxl),
        color = container,
        border = BorderStroke(if (state == StepState.ACTIVE) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth().alpha(if (state == StepState.LOCKED) 0.6f else 1f),
    ) {
        Column(Modifier.padding(Spacing.xxl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepBadge(number, state)
                Spacer(Modifier.size(Spacing.xl))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.xxs),
                    )
                }
            }
            AnimatedVisibility(visible = state == StepState.ACTIVE) {
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.xl).height(ControlSize.touchTarget),
                    shape = RoundedCornerShape(Corner.lg),
                ) { Text(buttonLabel, fontWeight = FontWeight.SemiBold) }
            }
            AnimatedVisibility(visible = state == StepState.DONE) {
                Text(
                    doneLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                    modifier = Modifier.padding(top = Spacing.lg),
                )
            }
        }
    }
}

/** Huy hiệu số bước; khi xong thì số xoay thành dấu tích bật nảy ra. */
@Composable
private fun StepBadge(number: Int, state: StepState) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        when (state) {
            StepState.DONE -> colors.primary
            StepState.ACTIVE -> colors.primaryContainer
            StepState.LOCKED -> colors.surfaceVariant
        },
        label = "badgeFill",
    )
    Box(Modifier.size(ControlSize.iconBox).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = state == StepState.DONE,
            transitionSpec = {
                (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) + fadeIn()) togetherWith
                    (scaleOut() + fadeOut())
            },
            label = "badge",
        ) { done ->
            if (done) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = stringResource(Res.string.setup_step_done),
                    tint = colors.onPrimary,
                )
            } else {
                Text(
                    number.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (state == StepState.ACTIVE) colors.onPrimaryContainer else colors.onSurfaceVariant,
                )
            }
        }
    }
}

private val HeroHeight = 168.dp

// Độ sáng nền phím minh họa: nền = BASE + RANGE * sóng chạy (0..1); viền cũng theo sóng nhưng đậm hơn.
private const val KEY_FILL_BASE = 0.08f
private const val KEY_FILL_RANGE = 0.26f
private const val SPACE_FILL_RANGE = 0.2f
private const val KEY_STROKE_BASE = 0.55f
private const val KEY_STROKE_RANGE = 0.45f
