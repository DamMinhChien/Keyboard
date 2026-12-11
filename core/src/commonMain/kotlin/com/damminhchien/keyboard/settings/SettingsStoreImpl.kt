package com.damminhchien.keyboard.settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Lưu cài đặt bằng multiplatform-settings; giá trị thiếu hoặc sai kiểu rơi về mặc định. */
class SettingsStoreImpl(private val storage: Settings) : SettingsStore {
    private val state = MutableStateFlow(read())

    override val settings: StateFlow<KeyboardSettings> = state

    override fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        val next = transform(read())
        for ((k, v) in next.toMap()) {
            when (v) {
                is Boolean -> storage.putBoolean(k, v)
                is String -> storage.putString(k, v)
                is Int -> storage.putInt(k, v)
            }
        }
        state.value = next
    }

    private fun read(): KeyboardSettings {
        val map = HashMap<String, Any?>()
        for ((key, default) in KeyboardSettings().toMap()) {
            map[key] = when (default) {
                is Boolean -> runCatching { storage.getBooleanOrNull(key) }.getOrNull()
                is Int -> runCatching { storage.getIntOrNull(key) }.getOrNull()
                else -> runCatching { storage.getStringOrNull(key) }.getOrNull()
            }
        }
        return settingsFromMap(map)
    }
}
