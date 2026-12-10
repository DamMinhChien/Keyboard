package com.damminhchien.keyboard.ui.keyboard.panels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.sp
import com.damminhchien.keyboard.clipboard.ClipItem
import com.damminhchien.keyboard.clipboard.ClipRetention
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.keyboard.ClipOp
import com.damminhchien.keyboard.ui.keyboard.KeyAction
import com.damminhchien.keyboard.ui.keyboard.PanelHeader
import com.damminhchien.keyboard.ui.keyboard.accentColor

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
            title = "Bảng tạm",
            theme = theme,
            onBack = { onAction(KeyAction.ClosePanel) },
            trailing = {
                if (items.any { !it.pinned }) {
                    IconButton(onClick = { onAction(KeyAction.Clip(ClipOp.CLEAR)) }) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = "Xóa các mục chưa ghim", tint = iconColor)
                    }
                }
                IconButton(onClick = { onlyPinned = !onlyPinned }) {
                    if (onlyPinned) {
                        Icon(Icons.Filled.PushPin, contentDescription = "Hiện tất cả", tint = theme.accentColor())
                    } else {
                        Icon(Icons.Outlined.PushPin, contentDescription = "Chỉ hiện mục đã ghim", tint = iconColor)
                    }
                }
            },
        )
        if (notice != null) {
            Text(
                notice,
                color = theme.accentColor(),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            )
        } else if (!historyEnabled) {
            Text(
                "Lịch sử bảng tạm đang tắt trong Cài đặt",
                color = textColor.copy(alpha = 0.7f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            )
        } else {
            Text(
                "Mục chưa ghim tự xoá sau ${retention.label}",
                color = textColor.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
            )
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            if (shown.isEmpty()) {
                Text(
                    if (items.isEmpty()) "Chưa có gì được sao chép" else "Chưa có mục nào được ghim",
                    color = textColor.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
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
        Modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (imageUri != null) {
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { onPasteImage(imageUri) }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                imageContent(imageUri, Modifier.size(width = 96.dp, height = 56.dp).clip(RoundedCornerShape(6.dp)))
            }
        } else {
            Text(
                item.text,
                color = Color(theme.keyTextColor),
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { onAction(KeyAction.CommitText(item.text)) }
                    .padding(horizontal = 12.dp, vertical = 14.dp),
            )
        }
        IconButton(onClick = { onAction(KeyAction.Clip(if (item.pinned) ClipOp.UNPIN else ClipOp.PIN, item.key)) }) {
            if (item.pinned) {
                Icon(Icons.Filled.PushPin, contentDescription = "Bỏ ghim", tint = theme.accentColor())
            } else {
                Icon(Icons.Outlined.PushPin, contentDescription = "Ghim", tint = iconColor)
            }
        }
        IconButton(onClick = { onAction(KeyAction.Clip(ClipOp.DELETE, item.key)) }) {
            Icon(Icons.Outlined.Delete, contentDescription = "Xóa", tint = iconColor)
        }
    }
}
