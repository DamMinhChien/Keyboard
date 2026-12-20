package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.damminhchien.keyboard.presentation.shiftDisplay
import com.damminhchien.keyboard.presentation.showsPreview
import com.damminhchien.keyboard.settings.spaceLabel
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.kb_enter_go
import keyboard.shared.generated.resources.kb_enter_next
import keyboard.shared.generated.resources.kb_enter_search
import keyboard.shared.generated.resources.kb_enter_send
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun KeyBody(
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
                        longPressDuration = ui.settings.longPressMillis.milliseconds,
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
