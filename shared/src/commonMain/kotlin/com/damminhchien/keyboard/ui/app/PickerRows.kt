package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.common_done
import org.jetbrains.compose.resources.stringResource

/** Dòng chọn một trong nhiều mục: giá trị hiện tại nằm bên phải, chạm vào mở hộp thoại, mục đang chọn có dấu tick. */
@Composable
internal fun <T> ChoiceRow(
    icon: ImageVector,
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val selectedLabel = (options.firstOrNull { it.first == selected } ?: options.first()).second
    PickerRow(icon, title, selectedLabel) { open = true }
    if (open) {
        PickerDialog(title, onDismiss = { open = false }) {
            options.forEach { (value, label) ->
                OptionRow(label, value == selected) {
                    onSelect(value)
                    open = false
                }
            }
        }
    }
}

/** Một lựa chọn của [MultiChoiceRow]; ô [enabled] = false bị khóa (ví dụ ngôn ngữ cuối cùng còn bật). */
internal class MultiOption(
    val label: String,
    val checked: Boolean,
    val enabled: Boolean,
    val onChecked: (Boolean) -> Unit,
)

/** Dòng chọn nhiều mục: giá trị là các mục đang tick, chạm vào mở hộp thoại có ô tick cho từng mục. */
@Composable
internal fun MultiChoiceRow(icon: ImageVector, title: String, options: List<MultiOption>) {
    var open by remember { mutableStateOf(false) }
    PickerRow(icon, title, options.filter { it.checked }.joinToString { it.label }) { open = true }
    if (open) {
        PickerDialog(title, onDismiss = { open = false }) {
            options.forEach { CheckboxRow(it.label, it.checked, it.enabled, it.onChecked) }
        }
    }
}

@Composable
private fun PickerRow(icon: ImageVector, title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon)
        // Tiêu đề giữ nguyên chiều rộng, giá trị dài thì co lại và cắt bằng dấu ba chấm để tiêu đề không bị xuống dòng.
        Text(title, modifier = Modifier.padding(start = Spacing.xl))
        Text(
            value,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = Spacing.md),
        )
        Icon(Icons.Outlined.UnfoldMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PickerDialog(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Column { content() } },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_done)) } },
    )
}

@Composable
private fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
}
