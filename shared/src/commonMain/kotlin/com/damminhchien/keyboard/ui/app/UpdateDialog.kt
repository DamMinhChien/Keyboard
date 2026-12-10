package com.damminhchien.keyboard.ui.app

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.damminhchien.keyboard.update.ReleaseInfo

/** Báo có bản mới: "Tải về" mở APK (hoặc trang phát hành nếu không có APK), "Để sau" đóng hộp. */
@Composable
internal fun UpdateDialog(release: ReleaseInfo, openUrl: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Có phiên bản mới ${release.tag}") },
        text = { Text(release.notes.ifBlank { "Bản cập nhật mới đã sẵn sàng trên GitHub." }) },
        confirmButton = {
            TextButton(
                onClick = {
                    openUrl(release.apkUrl ?: release.pageUrl)
                    onDismiss()
                },
            ) { Text("Tải về") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Để sau") } },
    )
}
