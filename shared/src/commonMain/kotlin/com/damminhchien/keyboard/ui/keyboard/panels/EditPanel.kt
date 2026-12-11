package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.LastPage
import androidx.compose.material.icons.outlined.FirstPage
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.presentation.EditCommand
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.PanelHeader
import com.damminhchien.keyboard.ui.keyboard.accentColor
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.edit_copy
import keyboard.shared.generated.resources.edit_cut
import keyboard.shared.generated.resources.edit_paste
import keyboard.shared.generated.resources.edit_select
import keyboard.shared.generated.resources.edit_select_all
import keyboard.shared.generated.resources.edit_title
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Bảng sửa văn bản: mũi tên, chọn, chọn tất cả, sao chép, cắt, dán, đầu/cuối dòng, xóa.
 * [selecting] là đang ở chế độ chọn (mũi tên mở rộng vùng chọn), ô "CHỌN" được tô màu nhấn.
 */
@Composable
fun EditPanel(
    theme: KeyboardTheme,
    selecting: Boolean,
    height: Dp,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectBackground = if (selecting) theme.accentColor().copy(alpha = Alpha.GLOW) else Color(theme.keyColor)
    Column(modifier.fillMaxWidth().height(height)) {
        PanelHeader(
            title = stringResource(Res.string.edit_title),
            theme = theme,
            onBack = { onAction(KeyAction.ClosePanel) },
        )
        Row(Modifier.fillMaxWidth().weight(3f).padding(horizontal = Spacing.xxs)) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                EditPanelCell(Modifier.weight(1f).fillMaxWidth(), theme, EditCommand.LEFT, onAction, repeat = true, icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft)
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                EditPanelCell(Modifier.weight(1f).fillMaxWidth(), theme, EditCommand.UP, onAction, repeat = true, icon = Icons.Outlined.KeyboardArrowUp)
                EditPanelCell(
                    Modifier.weight(1f).fillMaxWidth(),
                    theme,
                    EditCommand.SELECT,
                    onAction,
                    label = stringResource(Res.string.edit_select).uppercase(),
                    background = selectBackground,
                )
                EditPanelCell(Modifier.weight(1f).fillMaxWidth(), theme, EditCommand.DOWN, onAction, repeat = true, icon = Icons.Outlined.KeyboardArrowDown)
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                EditPanelCell(Modifier.weight(1f).fillMaxWidth(), theme, EditCommand.RIGHT, onAction, repeat = true, icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight)
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                EditPanelCell(
                    Modifier.weight(1f).fillMaxWidth(),
                    theme,
                    EditCommand.SELECT_ALL,
                    onAction,
                    label = stringResource(Res.string.edit_select_all).uppercase(),
                )
                EditPanelCell(
                    Modifier.weight(1f).fillMaxWidth(),
                    theme,
                    EditCommand.COPY,
                    onAction,
                    label = stringResource(Res.string.edit_copy).uppercase(),
                )
                EditPanelCell(
                    Modifier.weight(1f).fillMaxWidth(),
                    theme,
                    EditCommand.PASTE,
                    onAction,
                    label = stringResource(Res.string.edit_paste).uppercase(),
                )
            }
        }
        // Hàng dưới cao khoảng một phím.
        Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = Spacing.xxs, vertical = 0.dp)) {
            EditPanelCell(Modifier.weight(1f).fillMaxHeight(), theme, EditCommand.HOME, onAction, icon = Icons.Outlined.FirstPage)
            EditPanelCell(
                Modifier.weight(1f).fillMaxHeight(),
                theme,
                EditCommand.END,
                onAction,
                icon = Icons.AutoMirrored.Outlined.LastPage,
            )
            EditPanelCell(
                Modifier.weight(1f).fillMaxHeight(),
                theme,
                EditCommand.CUT,
                onAction,
                label = stringResource(Res.string.edit_cut).uppercase(),
            )
            EditPanelCell(Modifier.weight(1f).fillMaxHeight(), theme, EditCommand.BACKSPACE, onAction, repeat = true, icon = Icons.AutoMirrored.Outlined.Backspace)
        }
    }
}

/** Một ô của bảng; [repeat] thì giữ để lặp (lần đầu ngay, sau 400 ms thì cứ 60 ms một lần). */
@Composable
private fun EditPanelCell(
    modifier: Modifier,
    theme: KeyboardTheme,
    command: EditCommand,
    onAction: (KeyAction) -> Unit,
    repeat: Boolean = false,
    label: String? = null,
    icon: ImageVector? = null,
    background: Color = Color(theme.keyColor),
) {
    var pressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val currentOnAction by rememberUpdatedState(onAction)
    val action = KeyAction.Edit(command)
    Box(
        modifier.padding(Spacing.xxs)
            .clip(RoundedCornerShape(Corner.xs))
            .background(if (pressed) Color(theme.keyPressedColor) else background)
            .pointerInput(command, repeat) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        if (repeat) {
                            currentOnAction(action)
                            val job = scope.launch {
                                delay(400)
                                while (isActive) {
                                    currentOnAction(action)
                                    delay(60)
                                }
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
                    onTap = { if (!repeat) currentOnAction(action) },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = label ?: command.name, tint = Color(theme.toolbarIconColor))
        } else if (label != null) {
            Text(
                label,
                color = Color(theme.keyTextColor),
                fontSize = FontSize.md,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}
