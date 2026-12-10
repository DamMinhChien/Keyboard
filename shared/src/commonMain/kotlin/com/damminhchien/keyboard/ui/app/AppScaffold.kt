package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.settings.SettingsStore

private enum class Tab(val label: String, val glyph: String) {
    HOME("Trang chủ", "⌂"),
    SETTINGS("Cài đặt", "⚙"),
}

@Composable
fun AppScaffold(
    store: SettingsStore,
    imeStatus: ImeStatus,
    onOpenImeSettings: () -> Unit,
    onPickIme: () -> Unit,
) {
    if (!imeStatus.ready) {
        SetupScreen(imeStatus, onOpenImeSettings, onPickIme)
        return
    }
    val settings by store.settings.collectAsState()
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Text(t.glyph) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                Tab.HOME -> HomeScreen(settings.themeId) { id -> store.update { it.copy(themeId = id) } }
                Tab.SETTINGS -> SettingsScreen(settings) { transform -> store.update(transform) }
            }
        }
    }
}
