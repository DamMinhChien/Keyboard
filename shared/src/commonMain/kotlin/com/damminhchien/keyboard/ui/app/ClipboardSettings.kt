package com.damminhchien.keyboard.ui.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.runtime.Composable
import com.damminhchien.keyboard.clipboard.ClipRetention
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.ui.label
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.clipboard_title
import keyboard.shared.generated.resources.settings_clip_history
import keyboard.shared.generated.resources.settings_clip_images
import keyboard.shared.generated.resources.settings_key_preview
import keyboard.shared.generated.resources.settings_pinned_hint
import keyboard.shared.generated.resources.settings_retention
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ClipboardSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.clipboard_title).uppercase()) {
        item {
            SwitchRow(
                Icons.Outlined.ContentPaste,
                stringResource(Res.string.settings_clip_history),
                settings.clipboardHistory,
            ) { v -> onChange { it.copy(clipboardHistory = v) } }
        }
        if (settings.clipboardHistory) {
            item {
                ChoiceRow(
                    Icons.Outlined.Schedule,
                    stringResource(Res.string.settings_retention),
                    ClipRetention.entries.map { it to it.label() },
                    settings.clipboardRetention,
                ) { r -> onChange { it.copy(clipboardRetention = r) } }
            }
            item {
                SwitchRow(
                    Icons.Outlined.Image,
                    stringResource(Res.string.settings_clip_images),
                    settings.clipboardImages,
                ) { v -> onChange { it.copy(clipboardImages = v) } }
            }
        }
        item {
            SwitchRow(
                Icons.Outlined.ZoomIn,
                stringResource(Res.string.settings_key_preview),
                settings.keyPreview,
            ) { v -> onChange { it.copy(keyPreview = v) } }
        }
    }
    if (settings.clipboardHistory) CardHint(stringResource(Res.string.settings_pinned_hint))
}
