package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.damminhchien.keyboard.keyboard.KeyboardLayoutType
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.MAX_KEYBOARD_HEIGHT_PERCENT
import com.damminhchien.keyboard.settings.MIN_KEYBOARD_HEIGHT_PERCENT
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.ui.label
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.one_handed
import keyboard.shared.generated.resources.settings_height
import keyboard.shared.generated.resources.settings_layout
import keyboard.shared.generated.resources.settings_left
import keyboard.shared.generated.resources.settings_number_row
import keyboard.shared.generated.resources.settings_off
import keyboard.shared.generated.resources.settings_right
import keyboard.shared.generated.resources.settings_section_keyboard
import keyboard.shared.generated.resources.settings_show_toolbar
import keyboard.shared.generated.resources.settings_special_keys
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Bước 5% của thanh trượt chiều cao: 70..130 có 11 điểm dừng ở giữa. */
private const val HEIGHT_STEP = 5

@Composable
internal fun AppearanceSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.settings_section_keyboard).uppercase()) {
        item {
            ChoiceRow(
                Icons.Outlined.Dashboard,
                stringResource(Res.string.settings_layout),
                KeyboardLayoutType.entries.map { it to it.label },
                settings.layout,
            ) { layout -> onChange { it.copy(layout = layout) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Tag,
                stringResource(Res.string.settings_number_row),
                settings.showNumberRow,
            ) { v -> onChange { it.copy(showNumberRow = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.AlternateEmail,
                stringResource(Res.string.settings_special_keys),
                settings.showSpecialKeys,
            ) { v -> onChange { it.copy(showSpecialKeys = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Tune,
                stringResource(Res.string.settings_show_toolbar),
                settings.showToolbar,
            ) { v -> onChange { it.copy(showToolbar = v) } }
        }
        item { HeightSlider(settings.keyboardHeightPercent) { percent -> onChange { it.copy(keyboardHeightPercent = percent) } } }
        item {
            val modes = listOf(
                OneHandedMode.OFF to stringResource(Res.string.settings_off),
                OneHandedMode.LEFT to stringResource(Res.string.settings_left),
                OneHandedMode.RIGHT to stringResource(Res.string.settings_right),
            )
            ChoiceRow(
                Icons.Outlined.PanTool,
                stringResource(Res.string.one_handed),
                modes,
                settings.oneHandedMode,
            ) { mode ->
                onChange { it.copy(oneHandedMode = mode) }
            }
        }
    }
}

/** Thanh trượt chiều cao: giữ giá trị tạm khi kéo, chỉ lưu khi thả tay. */
@Composable
@Suppress("DEPRECATION") // Slider(value, onValueChange) bị đánh dấu cũ ở Material3 1.13; chuyển sang SliderState sau.
private fun HeightSlider(percent: Int, onFinished: (Int) -> Unit) {
    var dragging by remember(percent) { mutableFloatStateOf(percent.toFloat()) }
    BlockRow(Icons.Outlined.Height, stringResource(Res.string.settings_height), value = "${dragging.roundToInt()}%") {
        Slider(
            value = dragging,
            onValueChange = { dragging = it },
            onValueChangeFinished = { onFinished(snapHeight(dragging)) },
            valueRange = MIN_KEYBOARD_HEIGHT_PERCENT.toFloat()..MAX_KEYBOARD_HEIGHT_PERCENT.toFloat(),
            steps = (MAX_KEYBOARD_HEIGHT_PERCENT - MIN_KEYBOARD_HEIGHT_PERCENT) / HEIGHT_STEP - 1,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Làm tròn về bội số 5 gần nhất trong khoảng cho phép. */
private fun snapHeight(value: Float): Int =
    ((value / HEIGHT_STEP).roundToInt() * HEIGHT_STEP).coerceIn(MIN_KEYBOARD_HEIGHT_PERCENT, MAX_KEYBOARD_HEIGHT_PERCENT)
