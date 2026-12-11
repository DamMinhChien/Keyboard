package com.damminhchien.keyboard.ui.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.damminhchien.keyboard.AppInfo
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.UiLanguage
import com.damminhchien.keyboard.ui.label
import com.damminhchien.keyboard.ui.uiLanguageSupported
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.about_1
import keyboard.shared.generated.resources.about_2
import keyboard.shared.generated.resources.about_3
import keyboard.shared.generated.resources.about_4
import keyboard.shared.generated.resources.about_5
import keyboard.shared.generated.resources.common_close
import keyboard.shared.generated.resources.privacy_1
import keyboard.shared.generated.resources.privacy_2
import keyboard.shared.generated.resources.privacy_3
import keyboard.shared.generated.resources.privacy_4
import keyboard.shared.generated.resources.settings_about
import keyboard.shared.generated.resources.settings_app_language
import keyboard.shared.generated.resources.settings_contact
import keyboard.shared.generated.resources.settings_privacy_policy
import keyboard.shared.generated.resources.settings_privacy_title
import keyboard.shared.generated.resources.settings_section_support
import keyboard.shared.generated.resources.settings_source_code
import org.jetbrains.compose.resources.stringResource

@Composable
private fun privacyText(): String = listOf(
    stringResource(Res.string.privacy_1),
    stringResource(Res.string.privacy_2),
    stringResource(Res.string.privacy_3),
    stringResource(Res.string.privacy_4),
).joinToString("\n")

@Composable
private fun aboutText(): String = listOf(
    stringResource(Res.string.about_1),
    stringResource(Res.string.about_2),
    stringResource(Res.string.about_3),
    stringResource(Res.string.about_4),
    stringResource(Res.string.about_5, AppInfo.GITHUB_URL),
).joinToString("\n\n")

@Composable
internal fun SupportSection(settings: KeyboardSettings, onChange: SettingsChange) {
    val openUrl = LocalAppActions.current.openUrl
    var showPrivacy by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    SettingsCard(stringResource(Res.string.settings_section_support).uppercase()) {
        if (uiLanguageSupported) {
            item {
                ChoiceRow(
                    Icons.Outlined.Language,
                    stringResource(Res.string.settings_app_language),
                    UiLanguage.entries.map { it to it.label() },
                    settings.uiLanguage,
                ) { language -> onChange { it.copy(uiLanguage = language) } }
            }
        }
        item {
            LinkRow(
                Icons.Outlined.PrivacyTip,
                stringResource(Res.string.settings_privacy_policy),
            ) { showPrivacy = true }
        }
        item { LinkRow(Icons.Outlined.Info, stringResource(Res.string.settings_about)) { showAbout = true } }
        item {
            LinkRow(Icons.Outlined.Code, stringResource(Res.string.settings_source_code)) { openUrl(AppInfo.GITHUB_URL) }
        }
        item {
            LinkRow(Icons.Outlined.Email, stringResource(Res.string.settings_contact)) { openUrl(AppInfo.CONTACT_URL) }
        }
    }
    if (showPrivacy) InfoDialog(
        stringResource(Res.string.settings_privacy_title),
        privacyText(),
    ) { showPrivacy = false }
    if (showAbout) InfoDialog(stringResource(Res.string.settings_about), aboutText()) { showAbout = false }
}

@Composable
private fun InfoDialog(title: String, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_close)) } },
        title = { Text(title) },
        text = { Text(text) },
    )
}
