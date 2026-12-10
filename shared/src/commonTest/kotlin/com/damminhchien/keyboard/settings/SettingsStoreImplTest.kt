package com.damminhchien.keyboard.settings

import com.damminhchien.keyboard.ime.InputMode
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsStoreImplTest {
    @Test fun emptyStorage_givesDefaults() =
        assertEquals(KeyboardSettings(), SettingsStoreImpl(MapSettings()).settings.value)

    @Test fun update_persistsAndEmits() {
        val backing = MapSettings()
        val store = SettingsStoreImpl(backing)
        store.update { it.copy(themeId = "cyber_glow", inputMode = InputMode.VNI, soundOn = true) }
        assertEquals("cyber_glow", store.settings.value.themeId)
        // Một store mới trên cùng nơi lưu đọc lại đúng giá trị đã ghi.
        val reopened = SettingsStoreImpl(backing).settings.value
        assertEquals("cyber_glow", reopened.themeId)
        assertEquals(InputMode.VNI, reopened.inputMode)
        assertEquals(true, reopened.soundOn)
    }

    @Test fun wrongTypeInStorage_fallsBackToDefault() {
        val backing = MapSettings("showNumberRow" to "khong-phai-bool", "inputMode" to "LA")
        val s = SettingsStoreImpl(backing).settings.value
        assertEquals(true, s.showNumberRow)
        assertEquals(InputMode.TELEX, s.inputMode)
    }

    @Test fun intAndEnumSettings_persist() {
        val backing = MapSettings()
        SettingsStoreImpl(backing).update {
            it.copy(
                keyboardHeightPercent = 115,
                oneHandedMode = OneHandedMode.RIGHT,
                layout = com.damminhchien.keyboard.keyboard.KeyboardLayoutType.AZERTY,
            )
        }
        val reopened = SettingsStoreImpl(backing).settings.value
        assertEquals(115, reopened.keyboardHeightPercent)
        assertEquals(OneHandedMode.RIGHT, reopened.oneHandedMode)
        assertEquals(com.damminhchien.keyboard.keyboard.KeyboardLayoutType.AZERTY, reopened.layout)
    }

    @Test fun clipboardSettings_persist() {
        val backing = MapSettings()
        SettingsStoreImpl(backing).update {
            it.copy(clipboardRetention = com.damminhchien.keyboard.clipboard.ClipRetention.DAY_1, clipboardImages = false, keyPreview = false)
        }
        val reopened = SettingsStoreImpl(backing).settings.value
        assertEquals(com.damminhchien.keyboard.clipboard.ClipRetention.DAY_1, reopened.clipboardRetention)
        assertEquals(false, reopened.clipboardImages)
        assertEquals(false, reopened.keyPreview)
    }
}
