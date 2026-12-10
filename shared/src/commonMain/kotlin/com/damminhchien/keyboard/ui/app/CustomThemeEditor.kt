package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.damminhchien.keyboard.theme.CustomBackground
import com.damminhchien.keyboard.theme.CustomTheme
import com.damminhchien.keyboard.theme.MAX_IMAGE_DIM
import com.damminhchien.keyboard.theme.MIN_KEY_OPACITY
import com.damminhchien.keyboard.theme.argbToHsv
import com.damminhchien.keyboard.theme.hsvToArgb
import com.damminhchien.keyboard.theme.toTheme
import com.damminhchien.keyboard.ui.BorderWidth
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.Spacing
import kotlin.math.roundToInt

/** Phần của theme đang được chỉnh màu. */
private enum class ColorTarget(val label: String) {
    BACKGROUND("Nền"), BACKGROUND_2("Nền 2"), KEY("Phím"), TEXT("Chữ phím"),
}

private val SWATCHES = listOf(
    0xFF000000L, 0xFF2B2B2B, 0xFF616161, 0xFFFFFFFF, 0xFFF2F2F2, 0xFFE53935, 0xFFFF7043, 0xFFFFB300,
    0xFF43A047, 0xFF00ACC1, 0xFF1E88E5, 0xFF3949AB, 0xFF8E24AA, 0xFFD81B60, 0xFF6D4C41, 0xFFF8BBD0,
)

/** Màn tạo hoặc sửa theme tự tạo: xem trước ngay, chọn nền (màu, chuyển màu, ảnh), màu phím và chữ. */
@Composable
internal fun CustomThemeEditor(
    initial: CustomTheme?,
    onSave: (CustomTheme) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(initial ?: CustomTheme()) }
    var target by remember { mutableStateOf(ColorTarget.BACKGROUND) }
    var hsv by remember { mutableStateOf(argbToHsv(draft.colorOf(ColorTarget.BACKGROUND))) }
    val actions = LocalAppActions.current
    val needsImage = draft.background == CustomBackground.IMAGE && draft.imageName == null

    fun select(next: ColorTarget) {
        target = next
        hsv = argbToHsv(draft.colorOf(next))
    }

    fun setColor(argb: Long) {
        draft = draft.withColor(target, argb)
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = Spacing.xxxl)) {
                Row(
                    Modifier.fillMaxWidth().padding(start = Spacing.xxl, end = Spacing.md, top = Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Theme của tôi", style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Đóng") }
                }
                Box(
                    Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.lg)
                        .clip(RoundedCornerShape(Corner.xl)),
                ) {
                    ThemePreview(draft.toTheme())
                }

                Section("Nền")
                ChipsRow {
                    listOf(
                        CustomBackground.SOLID to "Màu đơn",
                        CustomBackground.GRADIENT to "Chuyển màu",
                        CustomBackground.IMAGE to "Ảnh",
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = draft.background == mode,
                            onClick = {
                                draft = draft.copy(background = mode)
                                if (target.hiddenIn(mode)) select(ColorTarget.KEY)
                            },
                            label = { Text(label) },
                        )
                    }
                }
                if (draft.background == CustomBackground.IMAGE) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = Spacing.xxl, vertical = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                    ) {
                        OutlinedButton(onClick = {
                            actions.pickBackgroundImage { name -> if (name != null) draft = draft.copy(imageName = name) }
                        }) { Text(if (draft.imageName == null) "Chọn ảnh" else "Đổi ảnh") }
                        if (needsImage) {
                            Text("Hãy chọn một ảnh", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    LabeledSlider("Làm tối ảnh", "${draft.imageDim}%", draft.imageDim.toFloat(), 0f..MAX_IMAGE_DIM.toFloat()) {
                        draft = draft.copy(imageDim = it.roundToInt())
                    }
                }

                Section("Màu")
                ChipsRow {
                    ColorTarget.entries.filter { !it.hiddenIn(draft.background) }.forEach { t ->
                        FilterChip(
                            selected = target == t,
                            onClick = { select(t) },
                            label = { Text(t.label) },
                            leadingIcon = { ColorDot(draft.colorOf(t), 18) },
                        )
                    }
                }
                Row(
                    Modifier.horizontalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.xxl, vertical = Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                ) {
                    SWATCHES.forEach { argb ->
                        ColorDot(argb, 34, selected = draft.colorOf(target) == argb) {
                            hsv = argbToHsv(argb)
                            setColor(argb)
                        }
                    }
                }
                LabeledSlider("Sắc màu", "", hsv.first, 0f..359f) { hsv = Triple(it, hsv.second, hsv.third); setColor(hsvToArgb(hsv.first, hsv.second, hsv.third)) }
                LabeledSlider("Độ đậm", "", hsv.second, 0f..1f) { hsv = Triple(hsv.first, it, hsv.third); setColor(hsvToArgb(hsv.first, hsv.second, hsv.third)) }
                LabeledSlider("Độ sáng", "", hsv.third, 0f..1f) { hsv = Triple(hsv.first, hsv.second, it); setColor(hsvToArgb(hsv.first, hsv.second, hsv.third)) }

                Section("Phím")
                LabeledSlider(
                    "Độ đặc của phím", "${draft.keyOpacity}%", draft.keyOpacity.toFloat(), MIN_KEY_OPACITY.toFloat()..100f,
                ) { draft = draft.copy(keyOpacity = it.roundToInt()) }

                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Spacing.xxl, vertical = Spacing.xxl),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) { Text("Xóa theme", color = MaterialTheme.colorScheme.error) }
                    }
                    Box(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Hủy") }
                    Button(onClick = { onSave(draft) }, enabled = !needsImage) { Text("Lưu và dùng") }
                }
            }
        }
    }
}

private fun ColorTarget.hiddenIn(mode: CustomBackground): Boolean = when (this) {
    ColorTarget.BACKGROUND -> mode == CustomBackground.IMAGE
    ColorTarget.BACKGROUND_2 -> mode != CustomBackground.GRADIENT
    else -> false
}

private fun CustomTheme.colorOf(t: ColorTarget): Long = when (t) {
    ColorTarget.BACKGROUND -> color1
    ColorTarget.BACKGROUND_2 -> color2
    ColorTarget.KEY -> keyColor
    ColorTarget.TEXT -> keyTextColor
}

private fun CustomTheme.withColor(t: ColorTarget, argb: Long): CustomTheme = when (t) {
    ColorTarget.BACKGROUND -> copy(color1 = argb)
    ColorTarget.BACKGROUND_2 -> copy(color2 = argb)
    ColorTarget.KEY -> copy(keyColor = argb)
    ColorTarget.TEXT -> copy(keyTextColor = argb)
}

@Composable
private fun Section(title: String) {
    Text(
        title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = Spacing.xxl, top = Spacing.xl, bottom = Spacing.xs),
    )
}

@Composable
private fun ChipsRow(content: @Composable () -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Spacing.xxl),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

@Composable
private fun ColorDot(argb: Long, sizeDp: Int, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val border = if (selected) {
        BorderStroke(BorderWidth.thick, colors.primary)
    } else {
        BorderStroke(BorderWidth.thin, colors.outline)
    }
    Box(
        Modifier.size(sizeDp.dp).clip(CircleShape).background(Color(argb)).border(border, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    )
}

@Composable
private fun LabeledSlider(label: String, value: String, current: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.padding(horizontal = Spacing.xxl)) {
        Row {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            if (value.isNotEmpty()) Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(value = current.coerceIn(range), onValueChange = onChange, valueRange = range)
    }
}
