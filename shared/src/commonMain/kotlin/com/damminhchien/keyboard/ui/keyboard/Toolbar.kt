package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.theme.KeyboardTheme

/** Bảy ô của thanh công cụ, theo thứ tự từ trái sang phải. */
enum class ToolbarItem { SETTINGS, EDIT, CLIPBOARD, ONE_HANDED, VOICE, EMOJI, THEMES }

fun toolbarAction(item: ToolbarItem): KeyAction = when (item) {
    ToolbarItem.SETTINGS -> KeyAction.OpenPanel(KeyboardPanel.SETTINGS)
    ToolbarItem.EDIT -> KeyAction.OpenPanel(KeyboardPanel.EDIT)
    ToolbarItem.CLIPBOARD -> KeyAction.OpenPanel(KeyboardPanel.CLIPBOARD)
    ToolbarItem.ONE_HANDED -> KeyAction.ChangeSettings { it.copy(oneHandedMode = nextOneHanded(it.oneHandedMode)) }
    ToolbarItem.VOICE -> KeyAction.OpenPanel(KeyboardPanel.VOICE)
    ToolbarItem.EMOJI -> KeyAction.OpenPanel(KeyboardPanel.EMOJI)
    ToolbarItem.THEMES -> KeyAction.OpenThemes
}

private fun ToolbarItem.icon(): ImageVector = when (this) {
    ToolbarItem.SETTINGS -> Icons.Outlined.Settings
    ToolbarItem.EDIT -> Icons.Outlined.TextFields
    ToolbarItem.CLIPBOARD -> Icons.Outlined.ContentPaste
    ToolbarItem.ONE_HANDED -> Icons.Outlined.PanTool
    ToolbarItem.VOICE -> Icons.Outlined.Mic
    ToolbarItem.EMOJI -> Icons.Outlined.EmojiEmotions
    ToolbarItem.THEMES -> Icons.Outlined.Palette
}

private fun ToolbarItem.description(): String = when (this) {
    ToolbarItem.SETTINGS -> "Cài đặt nhanh"
    ToolbarItem.EDIT -> "Sửa văn bản"
    ToolbarItem.CLIPBOARD -> "Bảng tạm"
    ToolbarItem.ONE_HANDED -> "Chế độ một tay"
    ToolbarItem.VOICE -> "Giọng nói"
    ToolbarItem.EMOJI -> "Emoji"
    ToolbarItem.THEMES -> "Chủ đề"
}

@Composable
internal fun Toolbar(theme: KeyboardTheme, settings: KeyboardSettings, onAction: (KeyAction) -> Unit) {
    Row(Modifier.fillMaxWidth().height(TopRowHeight), verticalAlignment = Alignment.CenterVertically) {
        ToolbarItem.entries.forEach { item ->
            val active = item == ToolbarItem.ONE_HANDED && settings.oneHandedMode != OneHandedMode.OFF
            Box(
                Modifier.weight(1f).fillMaxSize().clickable { onAction(toolbarAction(item)) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    item.icon(),
                    contentDescription = item.description(),
                    tint = if (active) theme.accentColor() else Color(theme.toolbarIconColor),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
