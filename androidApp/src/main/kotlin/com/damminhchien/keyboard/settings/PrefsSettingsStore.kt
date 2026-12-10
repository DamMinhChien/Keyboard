package com.damminhchien.keyboard.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Lưu cài đặt vào SharedPreferences; app và bàn phím cùng process nên nhận thay đổi ngay. */
class PrefsSettingsStore(context: Context) : SettingsStore {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE)

    private val state = MutableStateFlow(read())

    // Giữ tham chiếu mạnh: SharedPreferences chỉ giữ listener bằng weak reference.
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> state.value = read() }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    override val settings: StateFlow<KeyboardSettings> = state

    override fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        val next = transform(read())
        prefs.edit().apply {
            for ((k, v) in next.toMap()) when (v) {
                is Boolean -> putBoolean(k, v)
                is String -> putString(k, v)
            }
        }.apply()
        state.value = next
    }

    private fun read(): KeyboardSettings = settingsFromMap(prefs.all)
}
