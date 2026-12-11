package com.damminhchien.keyboard.ime

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ComposerTest {
    @Test fun resume_telex_addsToneToExistingWord() {
        val c = Composer(InputMode.TELEX)
        assertTrue(c.resume("chao", 'f'))
        assertEquals("chào", c.display)
    }

    @Test fun resume_vni_addsToneToExistingWord() {
        val c = Composer(InputMode.VNI)
        assertTrue(c.resume("chao", '2'))
        assertEquals("chào", c.display)
    }

    @Test fun resume_keepsCapital() {
        val c = Composer(InputMode.TELEX)
        assertTrue(c.resume("Chao", 'f'))
        assertEquals("Chào", c.display)
    }

    @Test fun resume_rejectsKeyThatDoesNotTransform() {
        val c = Composer(InputMode.TELEX)
        assertFalse(c.resume("xin", 'k'))
        assertFalse(c.isComposing)
    }

    @Test fun resume_rejectsWordWithDiacriticsOrDigitsOrEmpty() {
        val c = Composer(InputMode.TELEX)
        assertFalse(c.resume("chào", 'f'))
        assertFalse(c.resume("abc1", 'f'))
        assertFalse(c.resume("", 'f'))
        assertFalse(c.isComposing)
    }

    @Test fun resume_neverInEnglishMode() {
        assertFalse(Composer(InputMode.ENGLISH).resume("chao", 'f'))
    }

    @Test fun resume_thenBackspace_behavesLikeTypedWord() {
        val c = Composer(InputMode.TELEX)
        assertTrue(c.resume("chao", 'f'))
        assertTrue(c.backspace())
        assertEquals("chà", c.display)
    }

    @Test fun resume_refusesWhileAlreadyComposing() {
        val c = type(InputMode.TELEX, "ch")
        assertFalse(c.resume("chao", 'f'))
        assertEquals("ch", c.display)
    }

    private fun type(mode: InputMode, text: String): Composer =
        Composer(mode).also { c -> text.forEach { c.append(it) } }

    @Test fun telex_cas_displaysCa_acute() = assertEquals("cá", type(InputMode.TELEX, "cas").display)

    @Test fun telex_Did_displaysDi_withCapital() = assertEquals("Đi", type(InputMode.TELEX, "Did").display)

    @Test fun backspace_ofCa_acute_leavesC() {
        val c = type(InputMode.TELEX, "cas")
        assertTrue(c.backspace())
        assertEquals("c", c.display)
    }

    @Test fun backspace_ofCan_circumflex_leavesCa_circumflex() {
        val c = type(InputMode.TELEX, "caan")
        assertTrue(c.backspace())
        assertEquals("câ", c.display)
    }

    @Test fun backspace_ofToan_acuteTypedAtEnd_keepsAcute() {
        val c = type(InputMode.TELEX, "toans")
        assertTrue(c.backspace())
        assertEquals("toá", c.display)
    }

    @Test fun backspace_ofViet_dotTypedAtEnd_keepsMarks() {
        val c = type(InputMode.TELEX, "vietej")
        assertTrue(c.backspace())
        assertEquals("việ", c.display)
    }

    @Test fun backspace_onEmpty_returnsFalse() = assertFalse(Composer(InputMode.TELEX).backspace())

    @Test fun backspace_untilEmpty_endsNotComposing() {
        val c = type(InputMode.TELEX, "ba")
        c.backspace(); c.backspace()
        assertFalse(c.isComposing)
        assertEquals("", c.display)
    }

    @Test fun english_acceptsLettersAndInnerApostrophe() {
        val c = Composer(InputMode.ENGLISH)
        assertTrue(c.accepts('a'))
        assertFalse(c.accepts('1'))
        assertFalse(c.accepts('\''), "chưa có chữ thì dấu nháy là dấu câu, không ghép vào từ")
        "don".forEach { c.append(it) }
        assertTrue(c.accepts('\''))
        c.append('\''); c.append('t')
        assertEquals("don't", c.display)
    }

    @Test fun setText_replacesWordBeingComposed() {
        val c = type(InputMode.ENGLISH, "helo")
        c.setText("hello")
        assertEquals("hello", c.display)
        assertTrue(c.backspace())
        assertEquals("hell", c.display)
    }

    @Test fun setText_empty_endsComposing() {
        val c = type(InputMode.ENGLISH, "ab")
        c.setText("")
        assertFalse(c.isComposing)
    }

    @Test fun telex_acceptsLettersButNotDigitsOrPunctuation() {
        val c = Composer(InputMode.TELEX)
        assertTrue(c.accepts('a'))
        assertFalse(c.accepts('1'))
        assertFalse(c.accepts('.'))
        assertFalse(c.accepts(' '))
    }

    @Test fun vni_digitRejectedWhenEmpty() = assertFalse(Composer(InputMode.VNI).accepts('1'))

    @Test fun vni_digitAcceptedAfterLetter() {
        val c = type(InputMode.VNI, "a")
        assertTrue(c.accepts('1'))
    }

    @Test fun vni_a1_displaysA_acute() = assertEquals("á", type(InputMode.VNI, "a1").display)

    @Test fun take_returnsDisplayAndClears() {
        val c = type(InputMode.TELEX, "cas")
        assertEquals("cá", c.take())
        assertFalse(c.isComposing)
    }

    @Test fun clear_endsComposing() {
        val c = type(InputMode.TELEX, "cas")
        c.clear()
        assertFalse(c.isComposing)
    }

    @Test fun nonVietnameseWords_areKept() {
        assertEquals("chew", type(InputMode.TELEX, "chew").display)
        assertEquals("cfrs", type(InputMode.TELEX, "cfrs").display)
    }

    @Test fun neverEmptyForNonEmptyRaw() {
        val alphabet = "abcdefghijklmnopqrstuvwxyz0123456789"
        for (mode in listOf(InputMode.TELEX, InputMode.VNI)) {
            for (a in alphabet) {
                for (b in alphabet) {
                    for (x in alphabet) {
                        val c = Composer(mode)
                        for (ch in "$a$b$x") if (c.accepts(ch)) c.append(ch)
                        if (c.isComposing) assertTrue(c.display.isNotEmpty(), "empty for <$a$b$x> in $mode")
                    }
                }
            }
        }
    }
}
