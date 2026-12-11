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
import com.damminhchien.keyboard.ui.Palette
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.common_cancel
import keyboard.shared.generated.resources.common_close
import keyboard.shared.generated.resources.editor_background
import keyboard.shared.generated.resources.editor_background_2
import keyboard.shared.generated.resources.editor_brightness
import keyboard.shared.generated.resources.editor_change_image
import keyboard.shared.generated.resources.editor_color
import keyboard.shared.generated.resources.editor_delete_theme
import keyboard.shared.generated.resources.editor_hue
import keyboard.shared.generated.resources.editor_image
import keyboard.shared.generated.resources.editor_image_dim
import keyboard.shared.generated.resources.editor_image_required
import keyboard.shared.generated.resources.editor_key_opacity
import keyboard.shared.generated.resources.editor_key_text
import keyboard.shared.generated.resources.editor_keys
import keyboard.shared.generated.resources.editor_pick_image
import keyboard.shared.generated.resources.editor_saturation
import keyboard.shared.generated.resources.editor_save
import keyboard.shared.generated.resources.editor_solid
import keyboard.shared.generated.resources.editor_title
import keyboard.shared.generated.resources.theme_gradient
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Phần của theme đang được chỉnh màu. */
private enum class ColorTarget(val label: StringResource) {
    BACKGROUND(Res.string.editor_background),
    BACKGROUND_2(Res.string.editor_background_2),
    KEY(Res.string.editor_keys),
    TEXT(Res.string.editor_key_text),
}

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
                        stringResource(Res.string.editor_title), style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onDismiss,
                    ) { Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.common_close)) }
                }
                Box(
                    Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.lg)
                        .clip(RoundedCornerShape(Corner.xl)),
                ) {
                    ThemePreview(draft.toTheme())
                }

                Section(stringResource(Res.string.editor_background))
                ChipsRow {
                    listOf(
                        CustomBackground.SOLID to stringResource(Res.string.editor_solid),
                        CustomBackground.GRADIENT to stringResource(Res.string.theme_gradient),
                        CustomBackground.IMAGE to stringResource(Res.string.editor_image),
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
                        }) {
                            Text(
                                stringResource(
                                    if (draft.imageName == null) {
                                        Res.string.editor_pick_image
                                    } else {
                                        Res.string.editor_change_image
                                    },
                                ),
                            )
                        }
                        if (needsImage) {
                            Text(
                                stringResource(Res.string.editor_image_required),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    LabeledSlider(
                        stringResource(Res.string.editor_image_dim),
                        "${draft.imageDim}%",
                        draft.imageDim.toFloat(),
                        0f..MAX_IMAGE_DIM.toFloat(),
                    ) {
                        draft = draft.copy(imageDim = it.roundToInt())
                    }
                }

                Section(stringResource(Res.string.editor_color))
                ChipsRow {
                    ColorTarget.entries.filter { !it.hiddenIn(draft.background) }.forEach { t ->
                        FilterChip(
                            selected = target == t,
                            onClick = { select(t) },
                            label = { Text(stringResource(t.label)) },
                            leadingIcon = { ColorDot(draft.colorOf(t), 18) },
                        )
                    }
                }
                Row(
                    Modifier.horizontalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.xxl, vertical = Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                ) {
                    Palette.swatches.forEach { argb ->
                        ColorDot(argb, 34, selected = draft.colorOf(target) == argb) {
                            hsv = argbToHsv(argb)
                            setColor(argb)
                        }
                    }
                }
                LabeledSlider(
                    stringResource(Res.string.editor_hue),
                    "",
                    hsv.first,
                    0f..359f,
                ) { hsv = Triple(it, hsv.second, hsv.third); setColor(hsvToArgb(hsv.first, hsv.second, hsv.third)) }
                LabeledSlider(
                    stringResource(Res.string.editor_saturation),
                    "",
                    hsv.second,
                    0f..1f,
                ) { hsv = Triple(hsv.first, it, hsv.third); setColor(hsvToArgb(hsv.first, hsv.second, hsv.third)) }
                LabeledSlider(
                    stringResource(Res.string.editor_brightness),
                    "",
                    hsv.third,
                    0f..1f,
                ) { hsv = Triple(hsv.first, hsv.second, it); setColor(hsvToArgb(hsv.first, hsv.second, hsv.third)) }

                Section(stringResource(Res.string.editor_keys))
                LabeledSlider(
                    stringResource(Res.string.editor_key_opacity),
                    "${draft.keyOpacity}%", draft.keyOpacity.toFloat(), MIN_KEY_OPACITY.toFloat()..100f,
                ) { draft = draft.copy(keyOpacity = it.roundToInt()) }

                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Spacing.xxl, vertical = Spacing.xxl),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) {
                            Text(
                                stringResource(Res.string.editor_delete_theme),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    Box(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
                    Button(
                        onClick = { onSave(draft) },
                        enabled = !needsImage,
                    ) { Text(stringResource(Res.string.editor_save)) }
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
@Suppress("DEPRECATION") // Slider(value, onValueChange) bị đánh dấu cũ ở Material3 1.13; chuyển sang SliderState sau.
private fun LabeledSlider(label: String, value: String, current: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.padding(horizontal = Spacing.xxl)) {
        Row {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            if (value.isNotEmpty()) Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(value = current.coerceIn(range), onValueChange = onChange, valueRange = range)
    }
}
