package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.presentation.VoiceUiState
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.PanelHeader
import com.damminhchien.keyboard.ui.keyboard.accentColor
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.common_cancel
import keyboard.shared.generated.resources.common_close
import keyboard.shared.generated.resources.common_done
import keyboard.shared.generated.resources.common_grant_permission
import keyboard.shared.generated.resources.common_retry
import keyboard.shared.generated.resources.voice_listening
import keyboard.shared.generated.resources.voice_need_permission
import keyboard.shared.generated.resources.voice_tap_mic
import keyboard.shared.generated.resources.voice_title
import org.jetbrains.compose.resources.stringResource

/** Bảng nhập giọng nói; [languageLabel] là ngôn ngữ đang nghe, hiện trên tiêu đề. */
@Composable
fun VoicePanel(
    theme: KeyboardTheme,
    state: VoiceUiState,
    languageLabel: String,
    height: Dp,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().height(height)) {
        PanelHeader(
            title = stringResource(Res.string.voice_title, languageLabel),
            theme = theme,
            onBack = { onAction(KeyAction.CancelVoice) },
        )
        Column(
            Modifier.fillMaxWidth().weight(1f).padding(horizontal = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when (state) {
                is VoiceUiState.Listening -> {
                    MicBubble(theme, level = state.level)
                    Spacer(Modifier.height(Spacing.lg))
                    VoiceMessage(theme, state.partial.ifEmpty { stringResource(Res.string.voice_listening) })
                    VoiceButtons(
                        theme,
                        stringResource(Res.string.common_cancel) to KeyAction.CancelVoice,
                        stringResource(Res.string.common_done) to KeyAction.StopVoice,
                        onAction = onAction,
                    )
                }
                VoiceUiState.Idle -> {
                    MicBubble(theme, level = 0f, onClick = { onAction(KeyAction.StartVoice) })
                    Spacer(Modifier.height(Spacing.lg))
                    VoiceMessage(theme, stringResource(Res.string.voice_tap_mic))
                }
                VoiceUiState.NeedsPermission -> {
                    VoiceMessage(theme, stringResource(Res.string.voice_need_permission))
                    VoiceButtons(
                        theme,
                        stringResource(Res.string.common_grant_permission) to KeyAction.RequestMicPermission,
                        stringResource(Res.string.common_close) to KeyAction.CancelVoice,
                        onAction = onAction,
                    )
                }
                is VoiceUiState.Error -> {
                    VoiceMessage(theme, state.message)
                    VoiceButtons(
                        theme,
                        stringResource(Res.string.common_retry) to KeyAction.StartVoice,
                        stringResource(Res.string.common_close) to KeyAction.CancelVoice,
                        onAction = onAction,
                    )
                }
            }
        }
    }
}

/** Micro trên nền tròn; nền phồng theo âm lượng [level] (0..1). */
@Composable
private fun MicBubble(theme: KeyboardTheme, level: Float, onClick: (() -> Unit)? = null) {
    val accent = theme.accentColor()
    val bubbleScale by animateFloatAsState(targetValue = 1f + 0.5f * level.coerceIn(0f, 1f), label = "micLevel")
    Box(
        Modifier.size(MicBubbleSize)
            .then(if (onClick != null) Modifier.clip(CircleShape).clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(MicBubbleSize).scale(bubbleScale).background(accent.copy(alpha = Alpha.HALO), CircleShape))
        Icon(
            Icons.Filled.Mic,
            contentDescription = "Micro",
            tint = accent,
            modifier = Modifier.size(ControlSize.iconBox),
        )
    }
}

@Composable
private fun VoiceMessage(theme: KeyboardTheme, text: String) {
    Text(
        text,
        color = Color(theme.keyTextColor),
        fontSize = FontSize.xxl,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Hai nút chữ nằm ngang dưới thông báo. */
@Composable
private fun VoiceButtons(
    theme: KeyboardTheme,
    vararg buttons: Pair<String, KeyAction>,
    onAction: (KeyAction) -> Unit,
) {
    Row(Modifier.padding(top = Spacing.md), horizontalArrangement = Arrangement.spacedBy(Spacing.xl)) {
        buttons.forEach { (label, action) ->
            TextButton(onClick = { onAction(action) }) {
                Text(label, color = theme.accentColor(), fontSize = FontSize.xl)
            }
        }
    }
}

private val MicBubbleSize = 80.dp
