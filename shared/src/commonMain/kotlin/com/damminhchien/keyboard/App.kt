package com.damminhchien.keyboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.settings.SettingsStore
import com.damminhchien.keyboard.ui.app.AppScaffold

@Composable
fun App(
    store: SettingsStore,
    imeStatus: ImeStatus,
    onOpenImeSettings: () -> Unit,
    onPickIme: () -> Unit,
) {
    MaterialTheme {
        AppScaffold(store, imeStatus, onOpenImeSettings, onPickIme)
    }
}
