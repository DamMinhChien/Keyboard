package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.ui.FontSize
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.common_back
import org.jetbrains.compose.resources.stringResource

/** Chiều cao hàng trên cùng (thanh công cụ, gợi ý, tiêu đề bảng). */
val TopRowHeight: Dp = 40.dp

/** Màu nhấn của theme cho trạng thái đang bật/đang chọn. */
fun KeyboardTheme.accentColor(): Color = Color(accentColors.firstOrNull() ?: keyTextColor)

/** Tiêu đề chung của các bảng: nút quay lại, tên bảng ở giữa, nút phụ bên phải. */
@Composable
fun PanelHeader(
    title: String,
    theme: KeyboardTheme,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    // Tên bảng căn giữa theo cả hàng, không phụ thuộc có nút phụ bên phải hay không.
    Box(modifier.fillMaxWidth().height(TopRowHeight)) {
        Box(
            Modifier.align(Alignment.CenterStart).size(TopRowHeight).clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(Res.string.common_back),
                tint = Color(theme.toolbarIconColor),
            )
        }
        Text(
            title,
            color = Color(theme.keyTextColor),
            fontSize = FontSize.xxl,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = TopRowHeight + Spacing.md),
        )
        Row(
            Modifier.align(Alignment.CenterEnd).height(TopRowHeight).padding(end = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            content = trailing,
        )
    }
}
