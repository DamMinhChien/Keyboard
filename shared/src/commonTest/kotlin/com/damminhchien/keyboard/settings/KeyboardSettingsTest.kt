package com.damminhchien.keyboard.settings

import com.damminhchien.keyboard.ime.InputMode
import kotlin.test.Test
import kotlin.test.assertEquals

class KeyboardSettingsTest {
    @Test fun defaults_matchScreenshots() {
        val s = KeyboardSettings()
        assertEquals(true, s.showNumberRow)
        assertEquals(true, s.showSpecialKeys)
        assertEquals(true, s.showToolbar)
        assertEquals(false, s.soundOn)
        assertEquals(true, s.vibrateOn)
        assertEquals(true, s.doubleSpacePeriod)
        assertEquals(true, s.autoCapitalize)
        assertEquals(InputMode.TELEX, s.inputMode)
        assertEquals("black", s.themeId)
    }

    @Test fun roundTrip_keepsAllFields() {
        val s = KeyboardSettings(
            showNumberRow = false, showSpecialKeys = false, showToolbar = false,
            inputMode = InputMode.VNI, soundOn = true, vibrateOn = false,
            doubleSpacePeriod = false, autoCapitalize = false, themeId = "rgb_ninja",
        )
        assertEquals(s, settingsFromMap(s.toMap()))
    }

    @Test fun unknownMode_fallsBackToTelex() =
        assertEquals(InputMode.TELEX, settingsFromMap(mapOf("inputMode" to "KLINGON")).inputMode)

    @Test fun missingKeys_useDefaults() = assertEquals(KeyboardSettings(), settingsFromMap(emptyMap()))

    @Test fun wrongTypes_useDefaults() =
        assertEquals(KeyboardSettings(), settingsFromMap(mapOf("showToolbar" to "yes", "themeId" to 5)))
}
