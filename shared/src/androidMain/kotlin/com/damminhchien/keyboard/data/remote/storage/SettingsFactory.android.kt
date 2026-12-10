package com.damminhchien.keyboard.data.remote.storage

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import com.damminhchien.keyboard.data.local.AndroidContextProvider

actual fun createSettings(): Settings {
    val context = AndroidContextProvider.context
    val prefs = context.getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE)
    return SharedPreferencesSettings(prefs)
}
