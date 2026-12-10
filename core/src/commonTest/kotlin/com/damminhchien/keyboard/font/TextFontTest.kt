package com.damminhchien.keyboard.font

import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.settingsFromMap
import com.damminhchien.keyboard.settings.toMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TextFontTest {
    private val sample = "Xin chào Keyboard 123, đẹp quá!"

    @Test fun normal_leavesTextUntouched() = assertEquals(sample, TextFonts.normal.apply(sample))

    @Test fun noBoldOrItalicStyles_becauseTheyAreNotFonts() {
        val ids = TextFonts.all.map { it.id }
        for (bad in listOf("bold", "italic", "bold_italic", "bold_script", "sans_bold", "sans_italic")) {
            assertTrue(bad !in ids, bad)
        }
    }

    @Test fun ids_areUniqueAndNormalFirst() {
        assertEquals(TextFonts.all.size, TextFonts.all.map { it.id }.toSet().size)
        assertEquals("normal", TextFonts.all.first().id)
    }

    @Test fun mono_mapsLettersAndDigits() {
        assertEquals("\uD835\uDE70\uD835\uDE8A\uD835\uDFF7", TextFonts.byId("mono").apply("Aa1"))
    }

    @Test fun script_usesLetterlikeExceptions() {
        assertEquals("\u212C", TextFonts.byId("script").apply("B"))
        assertEquals("\u212F", TextFonts.byId("script").apply("e"))
    }

    @Test fun circled_digitsAndZero() {
        assertEquals("\u2460\u24EA", TextFonts.byId("circled").apply("10"))
    }

    @Test fun vietnameseAccent_keepsBaseStyledPlusCombiningMark() {
        assertEquals(TextFonts.byId("mono").apply("a") + "\u0309", TextFonts.byId("mono").apply("\u1EA3"))
    }

    @Test fun d_withStroke_getsStrokeMark() {
        assertEquals(TextFonts.byId("mono").apply("d") + "\u0335", TextFonts.byId("mono").apply("\u0111"))
    }

    @Test fun punctuationAndSpaces_passThrough() = assertEquals(" ,.!?", TextFonts.byId("mono").apply(" ,.!?"))

    @Test fun strike_appendsMarkAfterEachLetter() = assertEquals("a\u0336b\u0336", TextFonts.byId("strike").apply("ab"))

    @Test fun everyFont_handlesFullAsciiAndVietnamese() {
        for (f in TextFonts.all) assertTrue(f.apply(sample).isNotEmpty(), f.id)
    }

    @Test fun unknownId_fallsBackToNormal() = assertEquals(TextFonts.normal, TextFonts.byId("khong-co"))

    @Test fun keyFonts_idsUniqueDefaultFirstAndFallback() {
        assertEquals(KeyFonts.all.size, KeyFonts.all.map { it.id }.toSet().size)
        assertEquals(KeyFonts.default, KeyFonts.all.first())
        assertEquals(KeyFonts.default, KeyFonts.byId("khong-co"))
    }

    @Test fun keyFontSetting_roundTripAndFallback() {
        val s = KeyboardSettings(keyFontId = "serif")
        assertEquals(s, settingsFromMap(s.toMap()))
        assertEquals("default", settingsFromMap(mapOf("keyFontId" to "khong-co")).keyFontId)
    }

    @Test fun settings_roundTripAndFallback() {
        val s = KeyboardSettings(fontId = "mono")
        assertEquals(s, settingsFromMap(s.toMap()))
        assertEquals("normal", settingsFromMap(mapOf("fontId" to "khong-co")).fontId)
        assertEquals("normal", KeyboardSettings().fontId)
    }
}
