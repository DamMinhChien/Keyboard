package com.damminhchien.keyboard.ui.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.update.ReleaseInfo
import com.damminhchien.keyboard.update.UpdateResult
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.settings_auto_check
import keyboard.shared.generated.resources.settings_check_failed
import keyboard.shared.generated.resources.settings_check_update
import keyboard.shared.generated.resources.settings_checking
import keyboard.shared.generated.resources.settings_notify_update
import keyboard.shared.generated.resources.settings_section_update
import keyboard.shared.generated.resources.settings_up_to_date
import keyboard.shared.generated.resources.settings_version
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** Trạng thái dòng "Kiểm tra cập nhật" để hiện chữ bên phải. */
private sealed interface CheckState {
    data object Idle : CheckState
    data object Checking : CheckState
    data object UpToDate : CheckState
    data object Failed : CheckState
}

@Composable
internal fun UpdateSection(settings: KeyboardSettings, onChange: SettingsChange) {
    val actions = LocalAppActions.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<CheckState>(CheckState.Idle) }
    var found by remember { mutableStateOf<ReleaseInfo?>(null) }
    SettingsCard(stringResource(Res.string.settings_section_update).uppercase()) {
        item {
            val status = when (state) {
                CheckState.Idle -> stringResource(Res.string.settings_version, actions.appVersion)
                CheckState.Checking -> stringResource(Res.string.settings_checking)
                CheckState.UpToDate -> stringResource(Res.string.settings_up_to_date)
                CheckState.Failed -> stringResource(Res.string.settings_check_failed)
            }
            LinkRow(Icons.Outlined.SystemUpdate, stringResource(Res.string.settings_check_update), status) {
                if (state != CheckState.Checking) {
                    state = CheckState.Checking
                    scope.launch {
                        when (val result = actions.checkUpdate()) {
                            is UpdateResult.Available -> { found = result.release; state = CheckState.Idle }
                            UpdateResult.UpToDate -> state = CheckState.UpToDate
                            UpdateResult.Failed -> state = CheckState.Failed
                        }
                    }
                }
            }
        }
        item {
            SwitchRow(
                Icons.Outlined.Sync,
                stringResource(Res.string.settings_auto_check),
                settings.autoCheckUpdate,
            ) { v ->
                onChange { it.copy(autoCheckUpdate = v) }
            }
        }
        item {
            SwitchRow(
                Icons.Outlined.NotificationsActive,
                stringResource(Res.string.settings_notify_update),
                settings.notifyUpdate,
            ) { v ->
                onChange { it.copy(notifyUpdate = v) }
            }
        }
    }
    found?.let { UpdateDialog(it, actions.openUrl) { found = null } }
}
