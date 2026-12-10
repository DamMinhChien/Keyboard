package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.settings.KeyboardSettings

@Composable
fun SettingsScreen(settings: KeyboardSettings, onChange: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    var showPrivacy by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
        Text("Cài đặt", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))

        Group("BÀN PHÍM")
        SwitchRow("Hàng số", settings.showNumberRow) { v -> onChange { it.copy(showNumberRow = v) } }
        SwitchRow("Phím đặc biệt", settings.showSpecialKeys) { v -> onChange { it.copy(showSpecialKeys = v) } }
        SwitchRow("Thanh công cụ", settings.showToolbar) { v -> onChange { it.copy(showToolbar = v) } }
        SwitchRow("Âm thanh khi gõ", settings.soundOn) { v -> onChange { it.copy(soundOn = v) } }
        SwitchRow("Rung khi gõ", settings.vibrateOn) { v -> onChange { it.copy(vibrateOn = v) } }

        Group("PHƯƠNG PHÁP NHẬP")
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(InputMode.TELEX to "Telex", InputMode.VNI to "VNI", InputMode.ENGLISH to "English").forEach { (m, label) ->
                FilterChip(selected = settings.inputMode == m, onClick = { onChange { it.copy(inputMode = m) } }, label = { Text(label) })
            }
        }
        SwitchRow("Nhấn cách hai lần thành dấu chấm", settings.doubleSpacePeriod) { v -> onChange { it.copy(doubleSpacePeriod = v) } }

        Group("BÀN PHÍM THÔNG MINH")
        SwitchRow("Tự động viết hoa", settings.autoCapitalize) { v -> onChange { it.copy(autoCapitalize = v) } }

        Group("HỖ TRỢ")
        Text("Chính sách quyền riêng tư", modifier = Modifier.fillMaxWidth().clickable { showPrivacy = true }.padding(horizontal = 20.dp, vertical = 14.dp))
    }
    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            confirmButton = { TextButton(onClick = { showPrivacy = false }) { Text("Đóng") } },
            title = { Text("Quyền riêng tư") },
            text = { Text("Bàn phím không thu thập, lưu hay gửi bất kỳ nội dung bạn gõ nào. Ứng dụng không dùng mạng.") },
        )
    }
}

@Composable
private fun Group(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 6.dp))
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChecked(!checked) }.padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
