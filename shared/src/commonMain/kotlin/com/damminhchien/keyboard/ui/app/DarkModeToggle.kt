package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.damminhchien.keyboard.settings.SettingsStore
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.toggle_to_dark
import keyboard.shared.generated.resources.toggle_to_light
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** Giao diện app đang tối hay sáng (đã tính cả chế độ theo hệ thống). */
val LocalAppDark = compositionLocalOf { false }

/** Hàng tiêu đề màn hình: chữ bên trái, nút bật tắt chế độ tối bên phải. */
@Composable
internal fun ScreenTitle(title: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
        DarkModeToggle()
    }
}

@Composable
internal fun DarkModeToggle() {
    val store = koinInject<SettingsStore>()
    val dark = LocalAppDark.current
    IconButton(onClick = { store.update { it.copy(appDarkMode = if (dark) "light" else "dark") } }) {
        Icon(
            if (dark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = stringResource(
                if (dark) Res.string.toggle_to_light else Res.string.toggle_to_dark,
            ),
        )
    }
}
