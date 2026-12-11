package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.clipboard.ClipItem
import com.damminhchien.keyboard.clipboard.ClipRetention
import com.damminhchien.keyboard.presentation.ClipOp
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.PanelHeader
import com.damminhchien.keyboard.ui.keyboard.accentColor
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.clip_clear_unpinned
import keyboard.shared.generated.resources.clip_disabled
import keyboard.shared.generated.resources.clip_empty
import keyboard.shared.generated.resources.clip_no_pinned
import keyboard.shared.generated.resources.clip_show_all
import keyboard.shared.generated.resources.clip_show_pinned
import keyboard.shared.generated.resources.clip_unpin
import keyboard.shared.generated.resources.clipboard_title
import keyboard.shared.generated.resources.common_delete
import org.jetbrains.compose.resources.stringResource

/**
 * Bảng tạm thay cho vùng phím: tiêu đề giữa, nút quay lại trái, nút ghim ở phải tiêu đề để lọc mục đã ghim.
 * Mỗi dòng: nội dung rút gọn một dòng (chạm để dán), nút ghim, nút xóa.
 * Mục ảnh vẽ ảnh thu nhỏ bằng [imageContent] (do Android cấp vì commonMain không giải mã được ảnh);
 * chạm ảnh gọi [onPasteImage]. Với mục ảnh, [KeyAction.Clip] mang `text = uri` (xem [ClipItem.key]).
 * Nền trong suốt, bàn phím vẽ nền theme phía sau.
 */
@Composable
fun ClipboardPanel(
    theme: KeyboardTheme,
    items: List<ClipItem>,
    historyEnabled: Boolean,
    retention: ClipRetention,
    notice: String?,
    height: Dp,
    onAction: (KeyAction) -> Unit,
    imageContent: @Composable (uri: String, modifier: Modifier) -> Unit,
    onPasteImage: (uri: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = Color(theme.keyTextColor)
    val iconColor = Color(theme.toolbarIconColor)
    var onlyPinned by remember { mutableStateOf(false) }
    val shown = if (onlyPinned) items.filter { it.pinned } else items
    Column(modifier.fillMaxWidth().height(height)) {
        PanelHeader(
            title = stringResource(Res.string.clipboard_title),
            theme = theme,
            onBack = { onAction(KeyAction.ClosePanel) },
            trailing = {
                if (items.any { !it.pinned }) {
                    IconButton(onClick = { onAction(KeyAction.Clip(ClipOp.CLEAR)) }) {
                        Icon(
                            Icons.Outlined.DeleteSweep,
                            contentDescription = stringResource(Res.string.clip_clear_unpinned),
                            tint = iconColor,
                        )
                    }
                }
                IconButton(onClick = { onlyPinned = !onlyPinned }) {
                    if (onlyPinned) {
                        Icon(
                            Icons.Filled.PushPin,
                            contentDescription = stringResource(Res.string.clip_show_all),
                            tint = theme.accentColor(),
                        )
                    } else {
                        Icon(
                            Icons.Outlined.PushPin,
                            contentDescription = stringResource(Res.string.clip_show_pinned),
                            tint = iconColor,
                        )
                    }
                }
            },
        )
        if (notice != null) {
            Text(
                notice,
                color = theme.accentColor(),
                fontSize = FontSize.sm,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            )
        } else if (!historyEnabled) {
            Text(
                stringResource(Res.string.clip_disabled),
                color = textColor.copy(alpha = Alpha.DIM_TEXT),
                fontSize = FontSize.sm,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            )
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            if (shown.isEmpty()) {
                Text(
                    stringResource(if (items.isEmpty()) Res.string.clip_empty else Res.string.clip_no_pinned),
                    color = textColor.copy(alpha = Alpha.DIM_TEXT),
                    fontSize = FontSize.lg,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = Spacing.xxxl),
                )
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(shown, key = { it.key }) { item ->
                        ClipRow(item, theme, onAction, imageContent, onPasteImage)
                    }
                }
            }
        }
    }
}

/** Một dòng bảng tạm: chữ hoặc ảnh thu nhỏ, nút ghim/bỏ ghim, nút xóa. */
@Composable
private fun ClipRow(
    item: ClipItem,
    theme: KeyboardTheme,
    onAction: (KeyAction) -> Unit,
    imageContent: @Composable (uri: String, modifier: Modifier) -> Unit,
    onPasteImage: (uri: String) -> Unit,
) {
    val iconColor = Color(theme.toolbarIconColor)
    val imageUri = item.imageUri
    Row(
        Modifier.fillMaxWidth().heightIn(min = ControlSize.touchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (imageUri != null) {
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = ControlSize.touchTarget)
                    .clickable { onPasteImage(imageUri) }
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                contentAlignment = Alignment.CenterStart,
            ) {
                imageContent(imageUri, Modifier.size(width = 96.dp, height = 56.dp).clip(RoundedCornerShape(Corner.xs)))
            }
        } else {
            Text(
                item.text,
                color = Color(theme.keyTextColor),
                fontSize = FontSize.xl,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = ControlSize.touchTarget)
                    .clickable { onAction(KeyAction.CommitText(item.text)) }
                    .padding(horizontal = Spacing.lg, vertical = 14.dp),
            )
        }
        IconButton(onClick = { onAction(KeyAction.Clip(if (item.pinned) ClipOp.UNPIN else ClipOp.PIN, item.key)) }) {
            if (item.pinned) {
                Icon(
                    Icons.Filled.PushPin,
                    contentDescription = stringResource(Res.string.clip_unpin),
                    tint = theme.accentColor(),
                )
            } else {
                Icon(Icons.Outlined.PushPin, contentDescription = "Ghim", tint = iconColor)
            }
        }
        IconButton(onClick = { onAction(KeyAction.Clip(ClipOp.DELETE, item.key)) }) {
            Icon(Icons.Outlined.Delete, contentDescription = stringResource(Res.string.common_delete), tint = iconColor)
        }
    }
}
