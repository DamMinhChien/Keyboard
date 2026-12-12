package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.MAX_LONG_PRESS_MILLIS
import com.damminhchien.keyboard.settings.MIN_LONG_PRESS_MILLIS
import com.damminhchien.keyboard.settings.withLanguagesEnabled
import com.damminhchien.keyboard.settings.withVietnameseMethod
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.common_grant_permission
import keyboard.shared.generated.resources.settings_auto_capitalize
import keyboard.shared.generated.resources.settings_double_space
import keyboard.shared.generated.resources.settings_granted
import keyboard.shared.generated.resources.settings_hold_time
import keyboard.shared.generated.resources.settings_keep_foreign
import keyboard.shared.generated.resources.settings_languages
import keyboard.shared.generated.resources.settings_long_press_hint_hold
import keyboard.shared.generated.resources.settings_long_press_hint_release
import keyboard.shared.generated.resources.settings_long_press_release
import keyboard.shared.generated.resources.settings_mic_permission
import keyboard.shared.generated.resources.settings_ms
import keyboard.shared.generated.resources.settings_section_input
import keyboard.shared.generated.resources.settings_section_smart
import keyboard.shared.generated.resources.settings_sound
import keyboard.shared.generated.resources.settings_vibrate
import keyboard.shared.generated.resources.settings_vietnamese
import keyboard.shared.generated.resources.settings_vietnamese_method
import keyboard.shared.generated.resources.voice
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Bước 50 ms của thanh trượt thời gian giữ phím: 150..600 có 8 điểm dừng ở giữa. */
private const val LONG_PRESS_STEP = 50

@Composable
internal fun InputSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.settings_section_input).uppercase()) {
        item {
            val onlyVietnamese = settings.vietnameseEnabled && !settings.englishEnabled
            val onlyEnglish = settings.englishEnabled && !settings.vietnameseEnabled
            // Ô của ngôn ngữ duy nhất còn bật bị khóa để luôn có ít nhất một ngôn ngữ.
            MultiChoiceRow(
                Icons.Outlined.Language,
                stringResource(Res.string.settings_languages),
                listOf(
                    MultiOption(stringResource(Res.string.settings_vietnamese), settings.vietnameseEnabled, !onlyVietnamese) { v ->
                        onChange { it.withLanguagesEnabled(vietnamese = v, english = it.englishEnabled) }
                    },
                    MultiOption("English (US)", settings.englishEnabled, !onlyEnglish) { v ->
                        onChange { it.withLanguagesEnabled(vietnamese = it.vietnameseEnabled, english = v) }
                    },
                ),
            )
        }
        item {
            ChoiceRow(
                Icons.Outlined.Keyboard,
                stringResource(Res.string.settings_vietnamese_method),
                listOf(InputMode.TELEX to "Telex", InputMode.VNI to "VNI"),
                settings.vietnameseMethod,
            ) { method -> onChange { it.withVietnameseMethod(method) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Keyboard,
                stringResource(Res.string.settings_keep_foreign),
                settings.vietnameseSpellCheck,
            ) { v -> onChange { it.copy(vietnameseSpellCheck = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Notifications,
                stringResource(Res.string.settings_sound),
                settings.soundOn,
            ) { v -> onChange { it.copy(soundOn = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Vibration,
                stringResource(Res.string.settings_vibrate),
                settings.vibrateOn,
            ) { v -> onChange { it.copy(vibrateOn = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.MoreHoriz,
                stringResource(Res.string.settings_double_space),
                settings.doubleSpacePeriod,
            ) { v -> onChange { it.copy(doubleSpacePeriod = v) } }
        }
        item { LongPressSlider(settings.longPressMillis) { ms -> onChange { it.copy(longPressMillis = ms) } } }
        item {
            SwitchRow(
                Icons.Outlined.TouchApp,
                stringResource(Res.string.settings_long_press_release),
                settings.longPressOnRelease,
            ) { v -> onChange { it.copy(longPressOnRelease = v) } }
        }
    }
    CardHint(
        if (settings.longPressOnRelease) {
            stringResource(Res.string.settings_long_press_hint_release)
        } else {
            stringResource(Res.string.settings_long_press_hint_hold)
        },
    )
}

@Composable
internal fun SmartSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.settings_section_smart).uppercase()) {
        item {
            SwitchRow(
                Icons.Outlined.TextFields,
                stringResource(Res.string.settings_auto_capitalize),
                settings.autoCapitalize,
            ) { v -> onChange { it.copy(autoCapitalize = v) } }
        }
        // Gợi ý từ và gõ vuốt đang hoãn nên ẩn công tắc (giá trị vẫn nằm trong cài đặt).
    }
}

@Composable
internal fun VoiceSection() {
    val actions = LocalAppActions.current
    SettingsCard(stringResource(Res.string.voice).uppercase()) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RowIcon(Icons.Outlined.Mic)
                Text(
                    stringResource(Res.string.settings_mic_permission),
                    modifier = Modifier.weight(1f).padding(start = Spacing.xl),
                )
                if (actions.micGranted) {
                    Text(stringResource(Res.string.settings_granted), color = MaterialTheme.colorScheme.primary)
                } else {
                    Button(onClick = actions.onRequestMic) { Text(stringResource(Res.string.common_grant_permission)) }
                }
            }
        }
    }
}

/** Thanh trượt thời gian giữ phím, bước 50 ms. */
@Composable
@Suppress("DEPRECATION") // Slider(value, onValueChange) bị đánh dấu cũ ở Material3 1.13; chuyển sang SliderState sau.
private fun LongPressSlider(millis: Int, onFinished: (Int) -> Unit) {
    var dragging by remember(millis) { mutableFloatStateOf(millis.toFloat()) }
    BlockRow(
        Icons.Outlined.Gesture,
        stringResource(Res.string.settings_hold_time),
        value = stringResource(Res.string.settings_ms, (dragging / LONG_PRESS_STEP).roundToInt() * LONG_PRESS_STEP),
    ) {
        Slider(
            value = dragging,
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                onFinished(
                    ((dragging / LONG_PRESS_STEP).roundToInt() * LONG_PRESS_STEP)
                        .coerceIn(MIN_LONG_PRESS_MILLIS, MAX_LONG_PRESS_MILLIS),
                )
            },
            valueRange = MIN_LONG_PRESS_MILLIS.toFloat()..MAX_LONG_PRESS_MILLIS.toFloat(),
            steps = (MAX_LONG_PRESS_MILLIS - MIN_LONG_PRESS_MILLIS) / LONG_PRESS_STEP - 1,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
