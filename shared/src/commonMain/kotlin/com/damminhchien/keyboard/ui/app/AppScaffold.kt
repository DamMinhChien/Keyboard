package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.settings.SettingsStore
import org.koin.compose.koinInject

/** Khóa tab Cài đặt, trùng `AppIntents.TAB_SETTINGS` bên androidApp. */
private const val TAB_SETTINGS_KEY = "settings"

private object HomeTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(0u, "Trang chủ") }

    @Composable
    override fun Content() {
        val store = koinInject<SettingsStore>()
        val settings by store.settings.collectAsState()
        HomeScreen(settings.themeId) { id -> store.update { it.copy(themeId = id) } }
    }
}

private object SettingsTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(1u, "Cài đặt") }

    @Composable
    override fun Content() {
        val store = koinInject<SettingsStore>()
        val settings by store.settings.collectAsState()
        SettingsScreen(settings) { transform -> store.update(transform) }
    }
}

private fun glyphOf(tab: Tab) = if (tab === HomeTab) "⌂" else "⚙"

private fun tabOf(key: String): Tab = if (key == TAB_SETTINGS_KEY) SettingsTab else HomeTab

@Composable
fun AppScaffold(
    imeStatus: ImeStatus,
    onOpenImeSettings: () -> Unit,
    onPickIme: () -> Unit,
    startTab: String = "home",
    tabRequest: Int = 0,
) {
    if (!imeStatus.ready) {
        SetupScreen(imeStatus, onOpenImeSettings, onPickIme)
        return
    }
    TabNavigator(tabOf(startTab)) {
        val navigator = LocalTabNavigator.current
        // Bàn phím mở lại app khi app đang mở: chuyển sang tab được yêu cầu.
        LaunchedEffect(tabRequest) { navigator.current = tabOf(startTab) }
        Scaffold(
            bottomBar = {
                NavigationBar {
                    TabItem(HomeTab)
                    TabItem(SettingsTab)
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding)) { CurrentTab() }
        }
    }
}

@Composable
private fun RowScope.TabItem(tab: Tab) {
    val navigator = LocalTabNavigator.current
    NavigationBarItem(
        selected = navigator.current == tab,
        onClick = { navigator.current = tab },
        icon = { Text(glyphOf(tab)) },
        label = { Text(tab.options.title) },
    )
}
