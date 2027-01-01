package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.vietime.Telex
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

    @Test fun telex_google_typedPlainOrWithUndo_displaysGoogle() {
        listOf("google", "gooogle", "Google", "Gooogle", "GOOOGLE").forEach { keys ->
            val expected = keys.replace("ooo", "oo").replace("OOO", "OO")
            assertEquals(expected, type(InputMode.TELEX, keys).display, keys)
        }
    }

    @Test fun telex_undoCircumflexOrHorn_restStaysLiteral() {
        val cases = mapOf(
            "gooo" to "goo", "gooogl" to "googl", "goood" to "good", "boook" to "book", "fooot" to "foot",
            "tooo" to "too", "zooom" to "zoom", "seeen" to "seen", "neeed" to "need", "keeep" to "keep",
            "lowwer" to "lower", "sawwmill" to "sawmill",
        )
        cases.forEach { (keys, expected) -> assertEquals(expected, type(InputMode.TELEX, keys).display, keys) }
    }

    @Test fun backspace_afterCircumflexUndo_removesOneLetter() {
        val c = type(InputMode.TELEX, "gooogle")
        assertTrue(c.backspace())
        assertEquals("googl", c.display)
    }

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

    @Test fun telex_data_variations() {
        // Kiểm tra Telex engine chuyển đổi trực tiếp:
        assertEquals("dât", Telex.telexToVietnamese("data"))
        assertEquals("data", Telex.telexToVietnamese("dataa"))
        assertEquals("đât", Telex.telexToVietnamese("ddata"))
        assertEquals("đata", Telex.telexToVietnamese("ddataa"))

        // Kiểm tra qua Composer (chế độ strict giữ nguyên từ tiếng Anh):
        val c = type(InputMode.TELEX, "dataa")
        assertEquals("dataa", c.display)
        c.strict = false
        assertEquals("data", c.display)
    }

    private fun simulateTyping(mode: InputMode, keystrokes: String): String {
        val composer = Composer(mode)
        val result = StringBuilder()
        for (ch in keystrokes) {
            if (composer.accepts(ch)) {
                composer.append(ch)
            } else {
                if (composer.isComposing) {
                    result.append(composer.take())
                }
                result.append(ch)
            }
        }
        if (composer.isComposing) {
            result.append(composer.take())
        }
        return result.toString()
    }

    @Test fun telex_mixed_paragraph_typing() {
        val rawKeys = "Chaof banj, chunsg tooi ddang dungf Android Studio ddeer vietes code dataa vaf telex!"
        val expected = "Chào bạn, chúng tôi đang dùng Android Studio để viết code dataa và telex!"
        assertEquals(expected, simulateTyping(InputMode.TELEX, rawKeys))
    }

    @Test fun telex_backend_article_paragraph_1() {
        val rawKeys = "API (Application Programming Interface) laf mootj taapj hopwj casc quy tacws cho pheps casc uwngs dungj giao tieeps voisw nhau."
        val expected = "API (Application Programming Interface) là một tập hợp các quy tắc cho phép các ứng dụng giao tiếp với nhau."
        assertEquals(expected, simulateTyping(InputMode.TELEX, rawKeys))
    }

    @Test fun telex_backend_article_paragraph_2() {
        val rawKeys = "RESTful API hoox trowj casc phuowng thuwcs HTTP nhuw GET, POSTS, PUT, DELETE ddeer tuowng tacs voisw cow sowr duwx lieeuj Caching vaf Load Balancer."
        val expected = "RESTful API hỗ trợ các phương thức HTTP như GET, POST, PUT, DELETE để tương tác với cơ sở dữ liệu Caching và Load Balancer."
        assertEquals(expected, simulateTyping(InputMode.TELEX, rawKeys))
    }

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
