package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.Key
import com.damminhchien.keyboard.keyboard.KeyboardPage
import com.damminhchien.keyboard.keyboard.KeyboardState
import com.damminhchien.keyboard.keyboard.Layouts
import com.damminhchien.keyboard.keyboard.ShiftState
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.theme.KeyboardTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val KeyHeight = 52.dp
private val ToolbarIcons = listOf("⚙", "⌶", "☑", "GIF", "♪", "☺", "✎")

@Composable
fun KeyboardContent(
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    state: KeyboardState,
    inputMode: InputMode,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
    /** Chỉ bật khi là bàn phím thật: chừa chỗ cho thanh điều hướng của hệ thống. */
    applyNavigationBarInsets: Boolean = false,
) {
    val phase = rememberEffectPhase(theme.effect)
    Column(
        modifier.themeBackground(theme, phase)
            .then(if (applyNavigationBarInsets) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 2.dp, vertical = 4.dp),
    ) {
        if (settings.showToolbar) Toolbar(theme, onAction)
        // Hàng số dùng chung cho mọi trang để chiều cao không nhảy khi đổi trang.
        if (settings.showNumberRow) KeyRow(Layouts.numberRow, theme, settings, state, inputMode, phase, onAction)
        val rows = when (state.page) {
            KeyboardPage.LETTERS -> Layouts.letters
            KeyboardPage.SYMBOLS1 -> if (settings.showNumberRow) Layouts.symbols1.drop(1) else Layouts.symbols1
            KeyboardPage.SYMBOLS2 -> Layouts.symbols2
        }
        rows.forEach { KeyRow(it, theme, settings, state, inputMode, phase, onAction) }
    }
}

@Composable
private fun Toolbar(theme: KeyboardTheme, onAction: (KeyAction) -> Unit) {
    Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
        ToolbarIcons.forEachIndexed { i, glyph ->
            val enabled = i == 0
            Box(
                Modifier.weight(1f).fillMaxSize()
                    .then(if (enabled) Modifier.clickable { onAction(KeyAction.OpenSettings) } else Modifier)
                    .alpha(if (enabled) 1f else 0.4f),
                contentAlignment = Alignment.Center,
            ) {
                Text(glyph, color = Color(theme.toolbarIconColor), fontSize = if (glyph == "GIF") 12.sp else 20.sp)
            }
        }
    }
}

@Composable
private fun KeyRow(
    keys: List<Key>,
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    state: KeyboardState,
    inputMode: InputMode,
    phase: State<Float>,
    onAction: (KeyAction) -> Unit,
) {
    val onlyLetters = keys.all { it is Key.Letter }
    Row(Modifier.fillMaxWidth().height(KeyHeight)) {
        if (onlyLetters && keys.size < 10) Spacer(Modifier.weight((10 - keys.size) / 2f))
        keys.forEachIndexed { i, key -> KeyCell(key, theme, settings, state, inputMode, (i + 0.5f) / keys.size, phase, onAction) }
        if (onlyLetters && keys.size < 10) Spacer(Modifier.weight((10 - keys.size) / 2f))
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.KeyCell(
    key: Key,
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    state: KeyboardState,
    inputMode: InputMode,
    col: Float,
    phase: State<Float>,
    onAction: (KeyAction) -> Unit,
) {
    val shifted = state.shift != ShiftState.OFF
    val spec = keySpec(key, shifted, settings, state, inputMode)
    var pressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Box(
        Modifier.weight(spec.weight).fillMaxSize().padding(2.dp)
            .themedKey(theme, pressed, spec.function, col, phase)
            .pointerInput(spec.action, spec.longPress) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        if (spec.repeat) {
                            spec.action?.let(onAction)
                            val job = scope.launch {
                                delay(400)
                                while (isActive) { spec.action?.let(onAction); delay(60) }
                            }
                            try {
                                tryAwaitRelease()
                            } finally {
                                job.cancel()
                                pressed = false
                            }
                        } else {
                            try {
                                tryAwaitRelease()
                            } finally {
                                pressed = false
                            }
                        }
                    },
                    onTap = { if (!spec.repeat) spec.action?.let(onAction) },
                    onLongPress = { spec.longPress?.let(onAction) },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            spec.label,
            color = keyTextColorFor(theme, col, spec.function),
            fontSize = spec.fontSize.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        if (spec.hint != null) {
            Text(
                spec.hint.toString(),
                color = Color(theme.keyTextColor).copy(alpha = 0.6f),
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp, top = 2.dp),
            )
        }
    }
}

private data class KeySpec(
    val label: String,
    val action: KeyAction?,
    val weight: Float = 1f,
    val function: Boolean = false,
    val hint: Char? = null,
    val longPress: KeyAction? = null,
    val repeat: Boolean = false,
    val fontSize: Int = 22,
)

private fun keySpec(
    key: Key,
    shifted: Boolean,
    settings: KeyboardSettings,
    state: KeyboardState,
    inputMode: InputMode,
): KeySpec = when (key) {
    is Key.Letter -> {
        val ch = if (shifted && key.char.isLetter()) key.char.uppercaseChar() else key.char
        val showHint = settings.showSpecialKeys && key.hint != null && state.page == KeyboardPage.LETTERS
        KeySpec(
            label = ch.toString(), action = KeyAction.Char(ch),
            hint = if (showHint) key.hint else null,
            longPress = if (showHint) KeyAction.Char(key.hint!!) else null,
        )
    }
    Key.Shift -> KeySpec(
        label = if (state.shift == ShiftState.CAPS) "⇪" else "⇧", action = KeyAction.Shift,
        weight = 1.5f, function = true,
    )
    Key.Backspace -> KeySpec("⌫", KeyAction.Backspace, weight = 1.5f, function = true, repeat = true)
    Key.Symbols -> KeySpec("?123", KeyAction.GoPage(KeyboardPage.SYMBOLS1), weight = 1.5f, function = true, fontSize = 16)
    Key.Letters -> KeySpec("ABC", KeyAction.GoPage(KeyboardPage.LETTERS), weight = 1.5f, function = true, fontSize = 16)
    Key.More -> KeySpec(
        if (state.page == KeyboardPage.SYMBOLS1) "=\\<" else "?123",
        KeyAction.GoPage(if (state.page == KeyboardPage.SYMBOLS1) KeyboardPage.SYMBOLS2 else KeyboardPage.SYMBOLS1),
        weight = 1.5f, function = true, fontSize = 16,
    )
    Key.Comma -> KeySpec(",", KeyAction.Char(','), function = true)
    Key.Language -> KeySpec("🌐", KeyAction.ToggleLanguage, function = true, fontSize = 20)
    Key.Space -> KeySpec(
        label = when (inputMode) {
            InputMode.TELEX -> "Tiếng Việt (Telex)"
            InputMode.VNI -> "Tiếng Việt (VNI)"
            InputMode.ENGLISH -> "English (US)"
        },
        action = KeyAction.Space, weight = 4f, fontSize = 14,
    )
    Key.Period -> KeySpec(".", KeyAction.Char('.'), function = true)
    Key.Enter -> KeySpec("↵", KeyAction.Enter, weight = 1.5f, function = true)
}
