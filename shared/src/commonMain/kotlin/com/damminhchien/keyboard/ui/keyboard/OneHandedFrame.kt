package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.presentation.KeyboardMetrics
import com.damminhchien.keyboard.presentation.swappedOneHanded
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.IconSize
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.kb_exit_one_handed
import keyboard.shared.generated.resources.kb_swap_side
import org.jetbrains.compose.resources.stringResource

/** Chế độ một tay: phím chiếm 0.82 bề rộng ở một bên, bên kia là cột nút đổi bên và thoát. */
@Composable
internal fun OneHandedFrame(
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
