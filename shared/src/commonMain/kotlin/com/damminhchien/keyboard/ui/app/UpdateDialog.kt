package com.damminhchien.keyboard.ui.app

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.damminhchien.keyboard.update.ReleaseInfo
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.update_default_notes
import keyboard.shared.generated.resources.update_download
import keyboard.shared.generated.resources.update_later
import keyboard.shared.generated.resources.update_title
import org.jetbrains.compose.resources.stringResource

/** Báo có bản mới: "Tải về" mở APK (hoặc trang phát hành nếu không có APK), "Để sau" đóng hộp. */
@Composable
internal fun UpdateDialog(release: ReleaseInfo, openUrl: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.update_title, release.tag)) },
        text = { Text(release.notes.ifBlank { stringResource(Res.string.update_default_notes) }) },
        confirmButton = {
            TextButton(
                onClick = {
                    openUrl(release.apkUrl ?: release.pageUrl)
                    onDismiss()
                },
            ) { Text(stringResource(Res.string.update_download)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.update_later)) } },
    )
}
