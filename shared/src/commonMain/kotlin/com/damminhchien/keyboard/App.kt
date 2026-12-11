package com.damminhchien.keyboard

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import com.damminhchien.keyboard.settings.SettingsStore
import com.damminhchien.keyboard.ui.app.LocalAppDark
import org.koin.compose.koinInject
import androidx.compose.ui.Modifier
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.ui.app.AppActions
import com.damminhchien.keyboard.ui.app.AppDarkColors
import com.damminhchien.keyboard.ui.app.AppLightColors
import com.damminhchien.keyboard.ui.app.AppScaffold
import com.damminhchien.keyboard.ui.app.UpdateDialog
import com.damminhchien.keyboard.ui.app.WhatsNew
import com.damminhchien.keyboard.ui.app.LocalAppActions

/**
 * Gốc giao diện app. [startTab] là tab bàn phím yêu cầu ("home" hoặc "settings");
 * [tabRequest] tăng mỗi lần bàn phím yêu cầu lại để chuyển tab khi app đang mở.
 */
@Composable
fun App(
    imeStatus: ImeStatus,
    onOpenImeSettings: () -> Unit,
    onPickIme: () -> Unit,
    startTab: String = "home",
    tabRequest: Int = 0,
    appActions: AppActions = AppActions(),
) {
    // Màu app theo chế độ sáng/tối của hệ thống.
    val store = koinInject<SettingsStore>()
    val mode = store.settings.collectAsState().value.appDarkMode
    val dark = when (mode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val colors = if (dark) AppDarkColors else AppLightColors
    MaterialTheme(colorScheme = colors) {
        // Surface đặt nền và màu chữ mặc định theo colorScheme (cả màn Setup không có Scaffold).
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            CompositionLocalProvider(LocalAppActions provides appActions, LocalAppDark provides dark) {
                AppScaffold(imeStatus, onOpenImeSettings, onPickIme, startTab, tabRequest)
                appActions.availableUpdate?.let { UpdateDialog(it, appActions.openUrl, appActions.onDismissUpdate) }
                appActions.whatsNewVersion?.let { WhatsNew(it, appActions.onDismissWhatsNew) }
            }
        }
    }
}
