package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.label

/** Hàm sửa cài đặt: nhận bản biến đổi, lưu kết quả. */
internal typealias SettingsChange = ((KeyboardSettings) -> KeyboardSettings) -> Unit

@Composable
internal fun LinkRow(icon: ImageVector, label: String, value: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.xl, vertical = Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon)
        Text(label, modifier = Modifier.weight(1f).padding(start = Spacing.xl))
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.md),
            )
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Dòng chọn một trong nhiều mục: giá trị hiện tại nằm bên phải, chạm vào thì hộp cuộn dọc mở ngay dưới dòng. */
@Composable
internal fun <T> ChoiceRow(
    icon: ImageVector,
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedIndex = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(Spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RowIcon(icon)
            Text(title, modifier = Modifier.weight(1f).padding(start = Spacing.xl))
            Text(
                options[selectedIndex].second,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = Spacing.md),
            )
            Icon(
                if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.UnfoldMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (expanded) {
            WheelPicker(
                labels = options.map { it.second },
                selectedIndex = selectedIndex,
                onSelect = { index -> onSelect(options[index].first) },
                modifier = Modifier.padding(start = 72.dp, end = Spacing.xl, bottom = Spacing.md),
            )
        }
    }
}

/** Tiêu đề nhóm, chữ nhỏ xám nằm trên thẻ. */
@Composable
internal fun Group(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 36.dp, top = Spacing.xxxl, bottom = Spacing.md),
    )
}

/** Chú thích nhỏ ngay dưới một thẻ. */
@Composable
internal fun CardHint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 36.dp, end = 36.dp, top = Spacing.md),
    )
}

/** Các mục của một thẻ; [SettingsCard] vẽ vạch ngăn giữa các mục. */
internal class CardItems {
    val list = mutableListOf<@Composable () -> Unit>()
    fun item(content: @Composable () -> Unit) {
        list += content
    }
}

/** Thẻ bo góc chứa một nhóm cài đặt, các mục cách nhau bằng vạch mảnh. */
@Composable
internal fun SettingsCard(title: String, build: CardItems.() -> Unit) {
    val items = CardItems().apply(build).list
    val dark = LocalAppDark.current
    // Tiêu đề nhóm và thẻ gói chung một Column để mỗi mục cài đặt chỉ là một khối UI gốc.
    Column {
        Group(title)
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xl),
            shape = RoundedCornerShape(Corner.xxl),
            color = if (dark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
        ) {
            Column {
                items.forEachIndexed { index, content ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = Alpha.MUTED_TEXT),
                        )
                    }
                    content()
                }
            }
        }
    }
}

/** Ô vuông bo góc chứa biểu tượng đầu mỗi dòng. */
@Composable
internal fun RowIcon(icon: ImageVector) {
    Box(
        Modifier.size(ControlSize.iconBox).clip(RoundedCornerShape(Corner.md))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(IconSize.lg),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Dòng có tiêu đề (và giá trị bên phải) với phần điều khiển (chip, thanh trượt, ô chọn) nằm bên dưới. */
@Composable
internal fun BlockRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowIcon(icon)
            Text(title, modifier = Modifier.weight(1f).padding(start = Spacing.xl))
            if (value != null) Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(Modifier.padding(top = Spacing.md)) { content() }
    }
}

@Composable
internal fun SwitchRow(icon: ImageVector, label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChecked(!checked) }
            .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon)
        Text(label, modifier = Modifier.weight(1f).padding(horizontal = Spacing.xl))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
internal fun CheckboxRow(label: String, checked: Boolean, enabled: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled) { onChecked(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChecked, enabled = enabled)
        Text(label, modifier = Modifier.weight(1f))
    }
}
