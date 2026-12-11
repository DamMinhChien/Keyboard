package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.nav_settings
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(settings: KeyboardSettings, onChange: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    val dark = LocalAppDark.current
    val pageColor = if (dark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer
    Column(
        Modifier.fillMaxSize().background(pageColor).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(top = Spacing.md, bottom = Spacing.xxxl),
    ) {
        ScreenTitle(
            stringResource(Res.string.nav_settings),
            Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.xs),
        )
        TypingTestField()
        AppearanceSection(settings, onChange)
        InputSection(settings, onChange)
        SmartSection(settings, onChange)
        ClipboardSection(settings, onChange)
        VoiceSection()
        UpdateSection(settings, onChange)
        SupportSection(settings, onChange)
    }
}
