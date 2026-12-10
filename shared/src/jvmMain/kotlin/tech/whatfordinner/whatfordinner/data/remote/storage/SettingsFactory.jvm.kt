package tech.whatfordinner.whatfordinner.data.remote.storage

import com.russhwolf.settings.PreferencesSettings
import com.russhwolf.settings.Settings
import java.util.prefs.Preferences

actual fun createSettings(): Settings {
    val prefs = Preferences.userRoot().node("tech.whatfordinner.whatfordinner")
    return PreferencesSettings(prefs)
}
