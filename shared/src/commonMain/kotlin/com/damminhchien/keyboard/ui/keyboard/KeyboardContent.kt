package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.presentation.KeyboardMetrics
import com.damminhchien.keyboard.presentation.KeyboardPanel
import com.damminhchien.keyboard.presentation.KeyboardUiState
import com.damminhchien.keyboard.presentation.previewRect
import com.damminhchien.keyboard.presentation.voiceLanguageLabel
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.panels.ClipboardPanel
import com.damminhchien.keyboard.ui.keyboard.panels.EditPanel
import com.damminhchien.keyboard.ui.keyboard.panels.EmojiPanel
import com.damminhchien.keyboard.ui.keyboard.panels.QuickSettingsPanel
import com.damminhchien.keyboard.ui.keyboard.panels.StickerTab
import com.damminhchien.keyboard.ui.keyboard.panels.VoicePanel

/**
 * Toàn bộ giao diện bàn phím: thanh công cụ, thân phím hoặc một bảng (emoji, bảng tạm...).
 * Giao diện chỉ đọc [uiState] và báo mọi thao tác qua [onAction].
 *
 * @param applyNavigationBarInsets chỉ bật khi là bàn phím thật: chừa chỗ cho thanh điều hướng.
 * @param imageContent vẽ ảnh của mục bảng tạm từ URI (Android cấp, vd. Coil); mặc định không vẽ gì.
 * @param onPasteImage chèn ảnh của mục bảng tạm vào ô nhập (không đi qua [KeyAction]).
 * @param stickerTab tab sticker/GIF của người dùng trong bảng emoji; null thì không hiện tab.
 */
@Composable
fun KeyboardContent(
    uiState: KeyboardUiState,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
    applyNavigationBarInsets: Boolean = false,
    imageContent: @Composable (uri: String, modifier: Modifier) -> Unit = { _, _ -> },
    onPasteImage: (uri: String) -> Unit = {},
    stickerTab: StickerTab? = null,
) {
    val theme = uiState.theme
    val settings = uiState.settings
    val phase = rememberEffectPhase(theme.effect)
    val keyHeight = KeyboardMetrics.keyHeightDp(settings.keyboardHeightPercent, uiState.landscape).dp
    val bodyHeight = keyHeight * KeyboardMetrics.bodyRowCount(settings.showNumberRow)
    val topHeight = if (uiState.panel != null || settings.showToolbar) TopRowHeight else 0.dp
    val frameHeight = topHeight + bodyHeight + 8.dp // 8dp là đệm dọc 4dp + 4dp của cột nội dung
    var preview by remember { mutableStateOf<KeyPreviewState?>(null) }
    var rootBounds by remember { mutableStateOf<Rect?>(null) }
    // Đổi bảng hoặc trang thì bong bóng cũ không còn ý nghĩa.
    LaunchedEffect(uiState.panel, uiState.keyboardState.page) { preview = null }

    Box(
        modifier.themeBackground(theme, phase)
            .then(if (applyNavigationBarInsets) Modifier.navigationBarsPadding() else Modifier)
            .onGloballyPositioned { rootBounds = it.boundsInRoot() },
    ) {
        OneHandedFrame(settings.oneHandedMode, frameHeight, theme, onAction) {
            Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.xxs, vertical = Spacing.xs)) {
                val panel = uiState.panel
                if (panel != null) {
                    // Bảng tự vẽ tiêu đề, thay cả thanh công cụ lẫn thân phím và giữ nguyên chiều cao.
                    PanelBody(
                        panel, uiState, TopRowHeight + bodyHeight, onAction, imageContent, onPasteImage, stickerTab,
                    )
                } else {
                    if (settings.showToolbar) Toolbar(theme, settings, onAction)
                    KeyBody(uiState, keyHeight, phase, { preview = it }, onAction)
                }
            }
        }
        val p = preview
        val root = rootBounds
        if (p != null && root != null) {
            val b = p.bounds
            val rect = previewRect(b.left - root.left, b.top - root.top, b.width, b.height, root.width)
            KeyPreviewBubble(theme, p.label, rect)
        }
    }
}

@Composable
private fun PanelBody(
    panel: KeyboardPanel,
    ui: KeyboardUiState,
    height: Dp,
    onAction: (KeyAction) -> Unit,
    imageContent: @Composable (uri: String, modifier: Modifier) -> Unit,
    onPasteImage: (uri: String) -> Unit,
    stickerTab: StickerTab?,
) {
    when (panel) {
        KeyboardPanel.EMOJI -> EmojiPanel(
            theme = ui.theme,
            categories = ui.emojiCategories,
            recent = ui.recentEmojis,
            height = height,
            onAction = onAction,
            stickerTab = stickerTab,
            stickers = ui.stickers,
            notice = ui.notice,
        )
        KeyboardPanel.CLIPBOARD -> ClipboardPanel(
            theme = ui.theme,
            items = ui.clipboard,
            historyEnabled = ui.settings.clipboardHistory,
            retention = ui.settings.clipboardRetention,
            notice = ui.notice,
            height = height,
            onAction = onAction,
            imageContent = imageContent,
            onPasteImage = onPasteImage,
        )
        KeyboardPanel.EDIT -> EditPanel(ui.theme, ui.selecting, height, onAction)
        KeyboardPanel.SETTINGS -> QuickSettingsPanel(ui.theme, ui.settings, height, onAction)
        KeyboardPanel.VOICE -> VoicePanel(ui.theme, ui.voice, voiceLanguageLabel(ui.inputMode), height, onAction)
    }
}
