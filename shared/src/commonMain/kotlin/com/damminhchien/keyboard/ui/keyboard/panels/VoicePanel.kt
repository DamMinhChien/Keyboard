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
import androidx.compose.ui.unit.sp
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.keyboard.KeyAction
import com.damminhchien.keyboard.ui.keyboard.PanelHeader
import com.damminhchien.keyboard.ui.keyboard.VoiceUiState
import com.damminhchien.keyboard.ui.keyboard.accentColor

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
        PanelHeader(title = "Giọng nói · $languageLabel", theme = theme, onBack = { onAction(KeyAction.CancelVoice) })
        Column(
            Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when (state) {
                is VoiceUiState.Listening -> {
                    MicBubble(theme, level = state.level)
                    Spacer(Modifier.height(12.dp))
                    VoiceMessage(theme, state.partial.ifEmpty { "Đang nghe…" })
                    VoiceButtons(theme, "Hủy" to KeyAction.CancelVoice, "Xong" to KeyAction.StopVoice, onAction = onAction)
                }
                VoiceUiState.Idle -> {
                    MicBubble(theme, level = 0f, onClick = { onAction(KeyAction.StartVoice) })
                    Spacer(Modifier.height(12.dp))
                    VoiceMessage(theme, "Chạm micro để nói")
                }
                VoiceUiState.NeedsPermission -> {
                    VoiceMessage(theme, "Cần quyền micro để nhập bằng giọng nói.")
                    VoiceButtons(
                        theme,
                        "Cấp quyền" to KeyAction.RequestMicPermission,
                        "Đóng" to KeyAction.CancelVoice,
                        onAction = onAction,
                    )
                }
                is VoiceUiState.Error -> {
                    VoiceMessage(theme, state.message)
                    VoiceButtons(theme, "Thử lại" to KeyAction.StartVoice, "Đóng" to KeyAction.CancelVoice, onAction = onAction)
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
        Modifier.size(80.dp).then(if (onClick != null) Modifier.clip(CircleShape).clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(80.dp).scale(bubbleScale).background(accent.copy(alpha = 0.25f), CircleShape))
        Icon(Icons.Filled.Mic, contentDescription = "Micro", tint = accent, modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun VoiceMessage(theme: KeyboardTheme, text: String) {
    Text(
        text,
        color = Color(theme.keyTextColor),
        fontSize = 16.sp,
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
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        buttons.forEach { (label, action) ->
            TextButton(onClick = { onAction(action) }) {
                Text(label, color = theme.accentColor(), fontSize = 15.sp)
            }
        }
    }
}
