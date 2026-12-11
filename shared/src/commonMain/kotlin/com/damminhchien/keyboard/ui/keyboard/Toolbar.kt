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
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.presentation.ToolbarItem
import com.damminhchien.keyboard.presentation.toolbarAction
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.IconSize
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.clipboard_title
import keyboard.shared.generated.resources.edit_title
import keyboard.shared.generated.resources.one_handed
import keyboard.shared.generated.resources.toolbar_emoji
import keyboard.shared.generated.resources.toolbar_quick_settings
import keyboard.shared.generated.resources.toolbar_themes
import keyboard.shared.generated.resources.voice
import org.jetbrains.compose.resources.stringResource

private fun ToolbarItem.icon(): ImageVector = when (this) {
    ToolbarItem.SETTINGS -> Icons.Outlined.Settings
    ToolbarItem.EDIT -> Icons.Outlined.TextFields
    ToolbarItem.CLIPBOARD -> Icons.Outlined.ContentPaste
    ToolbarItem.ONE_HANDED -> Icons.Outlined.PanTool
    ToolbarItem.VOICE -> Icons.Outlined.Mic
    ToolbarItem.EMOJI -> Icons.Outlined.EmojiEmotions
    ToolbarItem.THEMES -> Icons.Outlined.Palette
}

@Composable
private fun ToolbarItem.description(): String = when (this) {
    ToolbarItem.SETTINGS -> stringResource(Res.string.toolbar_quick_settings)
    ToolbarItem.EDIT -> stringResource(Res.string.edit_title)
    ToolbarItem.CLIPBOARD -> stringResource(Res.string.clipboard_title)
    ToolbarItem.ONE_HANDED -> stringResource(Res.string.one_handed)
    ToolbarItem.VOICE -> stringResource(Res.string.voice)
    ToolbarItem.EMOJI -> stringResource(Res.string.toolbar_emoji)
    ToolbarItem.THEMES -> stringResource(Res.string.toolbar_themes)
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
                    modifier = Modifier.size(IconSize.lg),
                )
            }
        }
    }
}
