package com.damminhchien.keyboard

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.ime.KeyboardService
import com.damminhchien.keyboard.ime.computeImeStatus
import com.damminhchien.keyboard.settings.PrefsSettingsStore

class MainActivity : ComponentActivity() {
    private var imeStatus by mutableStateOf(ImeStatus(enabled = false, selected = false))

    private val myId: String
        get() = ComponentName(this, KeyboardService::class.java).flattenToShortString()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val store = PrefsSettingsStore(this)
        setContent {
            App(
                store = store,
                imeStatus = imeStatus,
                onOpenImeSettings = { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                onPickIme = { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshImeStatus()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) refreshImeStatus() // sau khi đóng hộp chọn bàn phím
    }

    private fun refreshImeStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabled = imm.enabledInputMethodList.map { it.id }
        val default = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        imeStatus = computeImeStatus(enabled, default, myId)
    }
}
