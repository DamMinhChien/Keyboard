package com.damminhchien.keyboard.settings

import com.damminhchien.keyboard.clipboard.ClipRetention
import com.damminhchien.keyboard.ime.InputMode
import kotlin.test.Test
import kotlin.test.assertEquals
import com.damminhchien.keyboard.keyboard.KeyboardLayoutType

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
            inputMode = InputMode.VNI, vietnameseMethod = InputMode.VNI, soundOn = true, vibrateOn = false,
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

class KeyboardSettingsV2Test {
    @Test fun defaults_newFields() {
        val s = KeyboardSettings()
        assertEquals(KeyboardLayoutType.QWERTY, s.layout)
        assertEquals(InputMode.TELEX, s.vietnameseMethod)
        assertEquals(true, s.vietnameseEnabled)
        assertEquals(true, s.englishEnabled)
        assertEquals(true, s.showSuggestions)
        assertEquals(true, s.swipeTyping)
        assertEquals(true, s.clipboardHistory)
        assertEquals(100, s.keyboardHeightPercent)
        assertEquals(OneHandedMode.OFF, s.oneHandedMode)
    }

    @Test fun roundTrip_keepsNewFields() {
        val s = KeyboardSettings(
            inputMode = InputMode.ENGLISH, layout = KeyboardLayoutType.DVORAK, vietnameseMethod = InputMode.VNI,
            vietnameseEnabled = true, englishEnabled = true, showSuggestions = false, swipeTyping = false,
            clipboardHistory = false, keyboardHeightPercent = 120, oneHandedMode = OneHandedMode.LEFT,
        )
        assertEquals(s, settingsFromMap(s.toMap()))
    }

    @Test fun height_outOfRange_isClamped() {
        assertEquals(130, settingsFromMap(mapOf("keyboardHeightPercent" to 500)).keyboardHeightPercent)
        assertEquals(70, settingsFromMap(mapOf("keyboardHeightPercent" to 10)).keyboardHeightPercent)
    }

    @Test fun oldSettingsWithVni_keepVniAsVietnameseMethod() =
        assertEquals(InputMode.VNI, settingsFromMap(mapOf("inputMode" to "VNI")).vietnameseMethod)

    @Test fun currentVietnameseMode_winsOverStoredMethod() =
        assertEquals(
            InputMode.VNI,
            settingsFromMap(mapOf("inputMode" to "VNI", "vietnameseMethod" to "TELEX")).vietnameseMethod,
        )

    @Test fun vietnameseMethod_cannotBeEnglish() =
        assertEquals(
            InputMode.TELEX,
            settingsFromMap(mapOf("inputMode" to "ENGLISH", "vietnameseMethod" to "ENGLISH")).vietnameseMethod,
        )

    @Test fun bothLanguagesDisabledInStorage_reEnablesVietnamese() {
        val s = settingsFromMap(mapOf("vietnameseEnabled" to false, "englishEnabled" to false))
        assertEquals(true, s.vietnameseEnabled)
    }

    @Test fun modeOfDisabledLanguage_isCorrected() {
        assertEquals(
            InputMode.VNI,
            settingsFromMap(mapOf("inputMode" to "ENGLISH", "englishEnabled" to false, "vietnameseMethod" to "VNI")).inputMode,
        )
        assertEquals(
            InputMode.ENGLISH,
            settingsFromMap(mapOf("inputMode" to "TELEX", "vietnameseEnabled" to false)).inputMode,
        )
    }

    @Test fun unknownLayoutOrOneHanded_fallBackToDefaults() {
        val s = settingsFromMap(mapOf("layout" to "COLEMAK", "oneHandedMode" to "UP"))
        assertEquals(KeyboardLayoutType.QWERTY, s.layout)
        assertEquals(OneHandedMode.OFF, s.oneHandedMode)
    }
}

class KeyboardSettingsLongPressTest {
    @Test fun defaults_areShorterThanAndroidAndCommitOnRelease() {
        val s = KeyboardSettings()
        assertEquals(300, s.longPressMillis)
        assertEquals(true, s.longPressOnRelease)
    }

    @Test fun roundTrip() {
        val s = KeyboardSettings(longPressMillis = 450, longPressOnRelease = false)
        assertEquals(s, settingsFromMap(s.toMap()))
    }

    @Test fun outOfRange_isClamped() {
        assertEquals(MIN_LONG_PRESS_MILLIS, settingsFromMap(mapOf("longPressMillis" to 10)).longPressMillis)
        assertEquals(MAX_LONG_PRESS_MILLIS, settingsFromMap(mapOf("longPressMillis" to 99999)).longPressMillis)
    }

    @Test fun wrongTypes_fallBackToDefaults() {
        val s = settingsFromMap(mapOf("longPressMillis" to "fast", "longPressOnRelease" to 1))
        assertEquals(300, s.longPressMillis)
        assertEquals(true, s.longPressOnRelease)
    }
}

class KeyboardSettingsClipboardTest {
    @Test fun defaults() {
        val s = KeyboardSettings()
        assertEquals(ClipRetention.MONTH_1, s.clipboardRetention)
        assertEquals(true, s.clipboardImages)
        assertEquals(true, s.keyPreview)
    }

    @Test fun roundTrip() {
        val s = KeyboardSettings(clipboardRetention = ClipRetention.WEEK_1, clipboardImages = false, keyPreview = false)
        assertEquals(s, settingsFromMap(s.toMap()))
    }

    @Test fun unknownRetention_fallsBackToDefault() =
        assertEquals(ClipRetention.MONTH_1, settingsFromMap(mapOf("clipboardRetention" to "FOREVER")).clipboardRetention)

    @Test fun wrongTypes_fallBackToDefaults() {
        val s = settingsFromMap(mapOf("clipboardRetention" to 5, "clipboardImages" to "no", "keyPreview" to 1))
        assertEquals(ClipRetention.MONTH_1, s.clipboardRetention)
        assertEquals(true, s.clipboardImages)
        assertEquals(true, s.keyPreview)
    }
}

class KeyboardSettingsRecentThemesTest {
    @Test fun selecting_putsThemeFirstWithoutDuplicates() {
        val ids = com.damminhchien.keyboard.theme.Themes.all.map { it.id }
        val s = KeyboardSettings().withThemeSelected(ids[1]).withThemeSelected(ids[2]).withThemeSelected(ids[1])
        assertEquals(listOf(ids[1], ids[2]), s.recentThemeIds)
        assertEquals(ids[1], s.themeId)
    }

    @Test fun recent_isCappedAndSurvivesRoundTrip() {
        val ids = com.damminhchien.keyboard.theme.Themes.all.map { it.id }
        var s = KeyboardSettings()
        ids.take(MAX_RECENT_THEMES + 3).forEach { s = s.withThemeSelected(it) }
        assertEquals(MAX_RECENT_THEMES, s.recentThemeIds.size)
        assertEquals(s.recentThemeIds, settingsFromMap(s.toMap()).recentThemeIds)
    }
}

class KeyboardSettingsNotifyUpdateTest {
    @Test fun defaultsToOff_soNothingRunsInBackgroundUntilUserOptsIn() =
        assertEquals(false, KeyboardSettings().notifyUpdate)

    @Test fun roundTrip() {
        val s = KeyboardSettings(notifyUpdate = true)
        assertEquals(s, settingsFromMap(s.toMap()))
    }

    @Test fun wrongType_fallsBackToOff() =
        assertEquals(false, settingsFromMap(mapOf("notifyUpdate" to "yes")).notifyUpdate)
}
