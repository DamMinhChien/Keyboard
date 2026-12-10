package com.damminhchien.keyboard.settings

import kotlinx.coroutines.flow.StateFlow

interface SettingsStore {
    val settings: StateFlow<KeyboardSettings>
    fun update(transform: (KeyboardSettings) -> KeyboardSettings)
}
