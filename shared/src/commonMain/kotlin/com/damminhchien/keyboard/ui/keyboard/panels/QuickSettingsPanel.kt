package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.presentation.panels.QuickTile
import com.damminhchien.keyboard.presentation.panels.QuickTileId
import com.damminhchien.keyboard.presentation.panels.quickTileAction
import com.damminhchien.keyboard.presentation.panels.quickTiles
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.BorderWidth
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.PanelHeader
import com.damminhchien.keyboard.ui.keyboard.accentColor
import com.damminhchien.keyboard.ui.label
import com.damminhchien.keyboard.ui.uiLanguageSupported
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.toolbar_quick_settings
import org.jetbrains.compose.resources.stringResource

/** Bảng cài đặt nhanh: lưới 4 cột, chạm ô để đổi cài đặt ngay trên bàn phím. */
@Composable
fun QuickSettingsPanel(
    theme: KeyboardTheme,
    settings: KeyboardSettings,
    height: Dp,
    onAction: (KeyAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().height(height)) {
        PanelHeader(
            title = stringResource(Res.string.toolbar_quick_settings),
            theme = theme,
            onBack = { onAction(KeyAction.ClosePanel) },
        )
        // Lưới 4 cột chia đều phần cao còn lại: mọi ô cùng kích thước, hàng nào cũng có khoảng thở.
        Column(
            Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            quickTiles(settings).filter { it.id != QuickTileId.UI_LANGUAGE || uiLanguageSupported }.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    row.forEach { tile ->
                        QuickTileCell(tile, tile.label(settings), theme, Modifier.weight(1f).fillMaxHeight()) {
                            onAction(quickTileAction(tile.id))
                        }
                    }
                    // Hàng cuối thiếu ô thì chừa chỗ để ô không bị kéo giãn.
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun QuickTileCell(
    tile: QuickTile,
    label: String,
    theme: KeyboardTheme,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val accent = theme.accentColor()
    val shape = RoundedCornerShape(Corner.md)
    // Ô đang bật: nền ngả màu nhấn, viền màu nhấn, chữ đậm. Ô đang tắt: nền phím thường, icon và chữ mờ hơn.
    val keyColor = Color(theme.keyColor)
    val iconTint = if (tile.active) accent else Color(theme.toolbarIconColor).copy(alpha = Alpha.DIM_TEXT)
    val textColor = if (tile.active) accent else Color(theme.keyTextColor).copy(alpha = Alpha.SECONDARY_TEXT)
    Column(
        modifier
            .clip(shape)
            .background(if (tile.active) accent.copy(alpha = Alpha.TINT).compositeOver(keyColor) else keyColor)
            .then(if (tile.active) Modifier.border(BorderWidth.medium, accent, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(tile.id.quickTileIcon(), contentDescription = null, tint = iconTint, modifier = Modifier.size(IconSize.lg))
        Spacer(Modifier.height(Spacing.xs))
        Text(
            label,
            color = textColor,
            fontSize = FontSize.xs,
            fontWeight = if (tile.active) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun QuickTileId.quickTileIcon(): ImageVector = when (this) {
    QuickTileId.THEME -> Icons.Outlined.Palette
    QuickTileId.SOUND -> Icons.Outlined.MusicNote
    QuickTileId.VIBRATE -> Icons.Outlined.Vibration
    QuickTileId.NUMBER_ROW -> Icons.Outlined.Pin
    QuickTileId.SPECIAL_KEYS -> Icons.Outlined.AlternateEmail
    QuickTileId.LAYOUT -> Icons.Outlined.Dashboard
    QuickTileId.LANGUAGE -> Icons.Outlined.Language
    QuickTileId.ONE_HANDED -> Icons.Outlined.PanTool
    QuickTileId.HEIGHT -> Icons.Outlined.Height
    QuickTileId.UI_LANGUAGE -> Icons.Outlined.Translate
    QuickTileId.MORE -> Icons.Outlined.Tune
}
