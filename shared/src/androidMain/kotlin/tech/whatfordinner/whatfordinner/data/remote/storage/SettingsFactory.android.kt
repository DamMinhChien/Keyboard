package tech.whatfordinner.whatfordinner.data.remote.storage

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import tech.whatfordinner.whatfordinner.data.local.AndroidContextProvider

actual fun createSettings(): Settings {
    val context = AndroidContextProvider.context
    val prefs = context.getSharedPreferences("whatfordinner_settings", Context.MODE_PRIVATE)
    return SharedPreferencesSettings(prefs)
}
