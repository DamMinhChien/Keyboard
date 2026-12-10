package com.damminhchien.keyboard.settings

import com.damminhchien.keyboard.ime.InputMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class LanguageSwitchTest {
    @Test fun globe_fromVietnamese_goesToEnglish() =
        assertEquals(InputMode.ENGLISH, KeyboardSettings(inputMode = InputMode.TELEX).toggledLanguage()?.inputMode)

    @Test fun globe_fromEnglish_returnsToChosenVietnameseMethod() {
        val s = KeyboardSettings(inputMode = InputMode.ENGLISH, vietnameseMethod = InputMode.VNI)
        assertEquals(InputMode.VNI, s.toggledLanguage()?.inputMode)
    }

    @Test fun globe_withOnlyOneLanguage_returnsNull_soServiceSwitchesKeyboard() {
        assertNull(KeyboardSettings(englishEnabled = false).toggledLanguage())
        assertNull(KeyboardSettings(inputMode = InputMode.ENGLISH, vietnameseEnabled = false).toggledLanguage())
    }

    @Test fun choosingVni_whileTypingVietnamese_switchesModeNow() {
        val s = KeyboardSettings(inputMode = InputMode.TELEX).withVietnameseMethod(InputMode.VNI)
        assertEquals(InputMode.VNI, s.inputMode)
        assertEquals(InputMode.VNI, s.vietnameseMethod)
    }

    @Test fun choosingVni_whileTypingEnglish_keepsEnglish() {
        val s = KeyboardSettings(inputMode = InputMode.ENGLISH).withVietnameseMethod(InputMode.VNI)
        assertEquals(InputMode.ENGLISH, s.inputMode)
        assertEquals(InputMode.VNI, s.vietnameseMethod)
    }

    @Test fun choosingEnglishAsVietnameseMethod_isIgnored() {
        val s = KeyboardSettings()
        assertSame(s, s.withVietnameseMethod(InputMode.ENGLISH))
    }

    @Test fun disablingCurrentLanguage_movesToTheOther() {
        assertEquals(
            InputMode.ENGLISH,
            KeyboardSettings(inputMode = InputMode.TELEX).withLanguagesEnabled(vietnamese = false, english = true).inputMode,
        )
        assertEquals(
            InputMode.VNI,
            KeyboardSettings(inputMode = InputMode.ENGLISH, vietnameseMethod = InputMode.VNI)
                .withLanguagesEnabled(vietnamese = true, english = false).inputMode,
        )
    }

    @Test fun disablingBothLanguages_isRefused() {
        val s = KeyboardSettings()
        assertSame(s, s.withLanguagesEnabled(vietnamese = false, english = false))
    }

    @Test fun spaceLabels() {
        assertEquals("Tiếng Việt (Telex)", InputMode.TELEX.spaceLabel())
        assertEquals("Tiếng Việt (VNI)", InputMode.VNI.spaceLabel())
        assertEquals("English (US)", InputMode.ENGLISH.spaceLabel())
    }
}
