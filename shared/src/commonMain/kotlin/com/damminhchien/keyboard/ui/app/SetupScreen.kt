package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.ime.ImeStatus

@Composable
fun SetupScreen(status: ImeStatus, onOpenImeSettings: () -> Unit, onPickIme: () -> Unit) {
    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("BÀN PHÍM", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Bật và chọn bàn phím để bắt đầu dùng.", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(32.dp))
        Text("Bước 1: Bật bàn phím", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onOpenImeSettings, enabled = !status.enabled) {
            Text(if (status.enabled) "Đã bật" else "Bật bàn phím")
        }
        Spacer(Modifier.height(24.dp))
        Text("Bước 2: Chọn bàn phím", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onPickIme, enabled = status.enabled && !status.selected) {
            Text(if (status.selected) "Đã chọn" else "Chọn bàn phím")
        }
    }
}
