package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.keyboard.font.KeyFonts
import com.damminhchien.keyboard.keyboard.Key
import com.damminhchien.keyboard.keyboard.KeyboardPage
import com.damminhchien.keyboard.keyboard.Layouts
import com.damminhchien.keyboard.keyboard.ShiftState
import com.damminhchien.keyboard.presentation.EnterIcon
import com.damminhchien.keyboard.presentation.EnterWord
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.presentation.KeyboardMetrics
import com.damminhchien.keyboard.presentation.KeyboardPanel
import com.damminhchien.keyboard.presentation.KeyboardUiState
import com.damminhchien.keyboard.presentation.enterDisplay
import com.damminhchien.keyboard.presentation.previewRect
import com.damminhchien.keyboard.presentation.shiftDisplay
import com.damminhchien.keyboard.presentation.showsPreview
import com.damminhchien.keyboard.presentation.swappedOneHanded
import com.damminhchien.keyboard.presentation.voiceLanguageLabel
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.settings.spaceLabel
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.panels.ClipboardPanel
import com.damminhchien.keyboard.ui.keyboard.panels.EditPanel
import com.damminhchien.keyboard.ui.keyboard.panels.EmojiPanel
import com.damminhchien.keyboard.ui.keyboard.panels.QuickSettingsPanel
import com.damminhchien.keyboard.ui.keyboard.panels.StickerTab
import com.damminhchien.keyboard.ui.keyboard.panels.VoicePanel
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.kb_enter_go
import keyboard.shared.generated.resources.kb_enter_next
import keyboard.shared.generated.resources.kb_enter_search
import keyboard.shared.generated.resources.kb_enter_send
import keyboard.shared.generated.resources.kb_exit_one_handed
import keyboard.shared.generated.resources.kb_swap_side
import org.jetbrains.compose.resources.stringResource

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

/** Chế độ một tay: phím chiếm 0.82 bề rộng ở một bên, bên kia là cột nút đổi bên và thoát. */
@Composable
private fun OneHandedFrame(
    mode: OneHandedMode,
    height: Dp,
    theme: KeyboardTheme,
    onAction: (KeyAction) -> Unit,
    content: @Composable () -> Unit,
) {
    if (mode == OneHandedMode.OFF) {
        content()
        return
    }
    val keysOnLeft = mode == OneHandedMode.LEFT
    val keyWeight = KeyboardMetrics.ONE_HANDED_KEY_FRACTION
    // Chiều cao cố định (không dùng IntrinsicSize vì các bảng có lưới Lazy không đo nội tại được).
    Row(Modifier.fillMaxWidth().height(height)) {
        if (!keysOnLeft) OneHandedSide(Modifier.weight(1f - keyWeight), theme, onAction)
        Box(Modifier.weight(keyWeight)) { content() }
        if (keysOnLeft) OneHandedSide(Modifier.weight(1f - keyWeight), theme, onAction)
    }
}

@Composable
private fun OneHandedSide(modifier: Modifier, theme: KeyboardTheme, onAction: (KeyAction) -> Unit) {
    Column(modifier.fillMaxHeight()) {
        SideIconButton(theme, Icons.Outlined.SwapHoriz, stringResource(Res.string.kb_swap_side)) {
            onAction(KeyAction.ChangeSettings { it.copy(oneHandedMode = swappedOneHanded(it.oneHandedMode)) })
        }
        SideIconButton(theme, Icons.Outlined.OpenInFull, stringResource(Res.string.kb_exit_one_handed)) {
            onAction(KeyAction.ChangeSettings { it.copy(oneHandedMode = OneHandedMode.OFF) })
        }
    }
}

@Composable
private fun ColumnScope.SideIconButton(
    theme: KeyboardTheme,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        Modifier.weight(1f).fillMaxWidth().clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = Color(theme.toolbarIconColor),
            modifier = Modifier.size(IconSize.xl),
        )
    }
}

@Composable
private fun KeyBody(
    ui: KeyboardUiState,
    keyHeight: Dp,
    phase: State<Float>,
    onPreview: (KeyPreviewState?) -> Unit,
    onAction: (KeyAction) -> Unit,
) {
    val settings = ui.settings
    val page = ui.keyboardState.page
    // Hàng số dùng chung cho mọi trang để chiều cao không nhảy khi đổi trang.
    if (settings.showNumberRow) KeyRow(Layouts.numberRow, ui, keyHeight, phase, onPreview, onAction)
    val rows = if (page == KeyboardPage.LETTERS) {
        Layouts.letters(settings.layout)
    } else {
        Layouts.symbols(page, settings.showNumberRow)
    }
    rows.forEach { KeyRow(it, ui, keyHeight, phase, onPreview, onAction) }
}

@Composable
private fun KeyRow(
    keys: List<Key>,
    ui: KeyboardUiState,
    keyHeight: Dp,
    phase: State<Float>,
    onPreview: (KeyPreviewState?) -> Unit,
    onAction: (KeyAction) -> Unit,
) {
    val onlyLetters = keys.all { it is Key.Letter }
    Row(Modifier.fillMaxWidth().height(keyHeight)) {
        if (onlyLetters && keys.size < 10) Spacer(Modifier.weight((10 - keys.size) / 2f))
        keys.forEachIndexed { i, key -> KeyCell(key, ui, (i + 0.5f) / keys.size, phase, onPreview, onAction) }
        if (onlyLetters && keys.size < 10) Spacer(Modifier.weight((10 - keys.size) / 2f))
    }
}

@Composable
private fun RowScope.KeyCell(
    key: Key,
    ui: KeyboardUiState,
    col: Float,
    phase: State<Float>,
    onPreview: (KeyPreviewState?) -> Unit,
    onAction: (KeyAction) -> Unit,
) {
    val theme = ui.theme
    val spec = keySpec(key, ui)
    // Khối pointerInput sống qua nhiều lần dựng lại nên luôn đọc bản mới nhất qua State.
    val keyFamily = rememberKeyFontFamily(KeyFonts.byId(ui.settings.keyFontId))
    val latestSpec by rememberUpdatedState(spec)
    val latestAction by rememberUpdatedState(onAction)
    val latestPreview by rememberUpdatedState(onPreview)
    var pressed by remember { mutableStateOf(false) }
    var bounds by remember { mutableStateOf<Rect?>(null) }
    val stepPx = with(LocalDensity.current) { KeyboardMetrics.CURSOR_STEP_DP.dp.toPx() }

    val setPressed: (Boolean) -> Unit = { down ->
        pressed = down
        val b = bounds
        if (down && latestSpec.preview && b != null) latestPreview(KeyPreviewState(latestSpec.label, b)) else latestPreview(null)
    }

    Box(
        Modifier.weight(spec.weight).fillMaxSize().padding(Spacing.xxs)
            .onGloballyPositioned { bounds = it.boundsInRoot() }
            .themedKey(theme, pressed, spec.function, col, phase)
            .then(if (spec.highlighted) Modifier.background(Color(theme.keyTextColor)) else Modifier)
            // Khoá theo loại phím và trang: đổi trang thì cử chỉ đang chạy (lặp Backspace...) bị huỷ.
            .pointerInput(spec.kind, ui.keyboardState.page, spec.longPress != null, ui.settings.longPressMillis, ui.settings.longPressOnRelease) {
                when (spec.kind) {
                    KeyKind.BACKSPACE -> detectBackspaceHold(
                        onPressedChange = setPressed,
                        onBackspace = { latestAction(KeyAction.Backspace) },
                        onDeleteWord = { latestAction(KeyAction.DeleteWord) },
                    )
                    KeyKind.SPACE -> detectSpaceGestures(
                        stepPx = stepPx,
                        onPressedChange = setPressed,
                        onTap = { latestSpec.action?.let(latestAction) },
                        onMoveCursor = { latestAction(KeyAction.MoveCursor(it)) },
                        onLongPress = { latestAction(KeyAction.ShowImePicker) },
                    )
                    KeyKind.TAP -> detectKeyTap(
                        onPressedChange = setPressed,
                        onTap = { latestSpec.action?.let(latestAction) },
                        onLongPress = if (spec.longPress != null) {
                            { latestSpec.longPress?.let(latestAction) }
                        } else {
                            null
                        },
                        longPressMillis = ui.settings.longPressMillis.toLong(),
                        // Mọi phím giữ (ký tự phụ, dấu phẩy mở emoji, quả địa cầu) đều theo cùng một cài đặt.
                        commitOnRelease = ui.settings.longPressOnRelease,
                        // Giữ đủ lâu thì bong bóng đổi sang ký tự sẽ được nhập thay vì ký tự gốc.
                        onLongPressArmed = {
                            val current = latestSpec
                            val b = bounds
                            if (current.preview && current.longPressLabel != null && b != null) {
                                latestPreview(KeyPreviewState(current.longPressLabel, b))
                            }
                        },
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val textColor = if (spec.highlighted) Color(theme.functionKeyColor) else keyTextColorFor(theme, col, spec.function)
        if (spec.icon != null) {
            val vector = when (spec.icon) {
                EnterIcon.SEARCH -> Icons.Outlined.Search
                EnterIcon.SEND -> Icons.AutoMirrored.Outlined.Send
            }
            Icon(vector, contentDescription = spec.label, tint = textColor, modifier = Modifier.size(IconSize.xl))
        } else {
            Text(
                spec.label,
                color = textColor,
                fontSize = spec.fontSize.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = keyFamily,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        if (spec.hint != null) {
            Text(
                spec.hint.toString(),
                color = Color(theme.keyTextColor).copy(alpha = Alpha.MUTED_TEXT),
                fontSize = FontSize.xxs,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = Spacing.xs, top = Spacing.xxs),
            )
        }
        if (spec.hintIcon != null) {
            Icon(
                spec.hintIcon,
                contentDescription = null,
                tint = Color(theme.keyTextColor).copy(alpha = Alpha.MUTED_TEXT),
                modifier = Modifier.align(Alignment.TopEnd)
                    .padding(end = Spacing.xs, top = HintTopPadding).size(HintIconSize),
            )
        }
        if (spec.underline) {
            Box(
                Modifier.align(Alignment.BottomCenter).padding(bottom = Spacing.sm)
                    .width(UnderlineWidth).height(Spacing.xxs).background(textColor),
            )
        }
    }
}

private enum class KeyKind { TAP, BACKSPACE, SPACE }

private data class KeySpec(
    val label: String,
    val action: KeyAction?,
    val weight: Float = 1f,
    val function: Boolean = false,
    val hint: Char? = null,
    /** Biểu tượng nhỏ ở góc phím (thay cho ký tự gợi ý), ví dụ emoji trên phím dấu phẩy. */
    val hintIcon: ImageVector? = null,
    val longPress: KeyAction? = null,
    /** Chữ hiện trên bong bóng khi giữ đủ lâu (ký tự sẽ được nhập). */
    val longPressLabel: String? = null,
    val kind: KeyKind = KeyKind.TAP,
    val fontSize: Int = 22,
    /** Có bong bóng phóng to khi nhấn (đã tính cả cài đặt keyPreview). */
    val preview: Boolean = false,
    val icon: EnterIcon? = null,
    /** Đảo màu phím (Shift một lần hoặc Caps Lock). */
    val highlighted: Boolean = false,
    val underline: Boolean = false,
)

@Composable
private fun keySpec(key: Key, ui: KeyboardUiState): KeySpec {
    val state = ui.keyboardState
    val settings = ui.settings
    val preview = settings.keyPreview && showsPreview(key)
    return when (key) {
        is Key.Letter -> {
            val ch = if (state.shift != ShiftState.OFF && key.char.isLetter()) key.char.uppercaseChar() else key.char
            val showHint = settings.showSpecialKeys && key.hint != null && state.page == KeyboardPage.LETTERS
            KeySpec(
                label = ch.toString(), action = KeyAction.Char(ch),
                hint = if (showHint) key.hint else null,
                longPress = if (showHint) KeyAction.Char(key.hint!!) else null,
                longPressLabel = if (showHint) key.hint.toString() else null,
                preview = preview,
            )
        }
        Key.Shift -> {
            val d = shiftDisplay(state.shift)
            KeySpec(d.glyph, KeyAction.Shift, weight = 1.5f, function = true, highlighted = d.highlighted, underline = d.underline)
        }
        Key.Backspace -> KeySpec("⌫", KeyAction.Backspace, weight = 1.5f, function = true, kind = KeyKind.BACKSPACE)
        Key.Symbols -> KeySpec("?123", KeyAction.GoPage(KeyboardPage.SYMBOLS1), weight = 1.5f, function = true, fontSize = 16)
        Key.Letters -> KeySpec("ABC", KeyAction.GoPage(KeyboardPage.LETTERS), weight = 1.5f, function = true, fontSize = 16)
        Key.More -> KeySpec(
            if (state.page == KeyboardPage.SYMBOLS1) "=\\<" else "?123",
            KeyAction.GoPage(if (state.page == KeyboardPage.SYMBOLS1) KeyboardPage.SYMBOLS2 else KeyboardPage.SYMBOLS1),
            weight = 1.5f, function = true, fontSize = 16,
        )
        // Giữ phím dấu phẩy mở bảng emoji (như Gboard).
        Key.Comma -> KeySpec(
            ",", KeyAction.Char(','), function = true, preview = preview,
            hintIcon = Icons.Outlined.EmojiEmotions,
            longPress = KeyAction.OpenPanel(KeyboardPanel.EMOJI), longPressLabel = "\uD83D\uDE0A",
        )
        Key.Language -> KeySpec(
            "🌐", KeyAction.ToggleLanguage, function = true, fontSize = 20, longPress = KeyAction.ShowImePicker,
        )
        Key.Space -> KeySpec(
            label = ui.inputMode.spaceLabel(), action = KeyAction.Space, weight = 4f, fontSize = 14, kind = KeyKind.SPACE,
        )
        Key.Period -> KeySpec(".", KeyAction.Char('.'), function = true, preview = preview)
        Key.Enter -> {
            val d = enterDisplay(ui.enterKind)
            val label = d.text ?: stringResource(
                when {
                    d.word == EnterWord.GO -> Res.string.kb_enter_go
                    d.word == EnterWord.NEXT -> Res.string.kb_enter_next
                    d.icon == EnterIcon.SEARCH -> Res.string.kb_enter_search
                    else -> Res.string.kb_enter_send
                },
            )
            KeySpec(
                label = label,
                action = KeyAction.Enter, weight = 1.5f, function = true,
                fontSize = if (label.length > 1 && d.icon == null) 16 else 22,
                icon = d.icon,
            )
        }
    }
}

private val HintTopPadding = 3.dp
private val HintIconSize = 11.dp
private val UnderlineWidth = 16.dp
