package com.damminhchien.keyboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.ui.app.AppScaffold

@Composable
fun App(imeStatus: ImeStatus, onOpenImeSettings: () -> Unit, onPickIme: () -> Unit) {
    MaterialTheme {
        AppScaffold(imeStatus, onOpenImeSettings, onPickIme)
    }
}
