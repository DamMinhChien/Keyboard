package com.damminhchien.keyboard.keyboard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LayoutsTest {
    /** Chuỗi ký tự của các phím chữ trong hàng (bỏ phím chức năng). */
    private fun chars(row: List<Key>): String =
        row.filterIsInstance<Key.Letter>().map { it.char }.joinToString("")

    /** Chuỗi gợi ý của các phím chữ; phím không có gợi ý bị bỏ qua. */
    private fun hints(row: List<Key>): String =
        row.filterIsInstance<Key.Letter>().mapNotNull { it.hint }.joinToString("")

    private val lettersBottom: List<Key> =
        listOf(Key.Symbols, Key.Comma, Key.Language, Key.Space, Key.Period, Key.Enter)

    private val symbolsBottom: List<Key> =
        listOf(Key.Letters, Key.Comma, Key.Letter('_'), Key.Space, Key.Letter('/'), Key.Period, Key.Enter)

    // ---- Hàng chữ ----

    @Test fun letters_everyLayout_hasFourRows() {
        for (type in KeyboardLayoutType.entries) {
            assertEquals(4, Layouts.letters(type).size, "bố cục $type")
        }
    }

    @Test fun letters_everyLayout_containsEachLetterOnce() {
        for (type in KeyboardLayoutType.entries) {
            val all = Layouts.letters(type).take(3).joinToString("") { chars(it) }
            val onlyLetters = all.filter { it in 'a'..'z' }
            assertEquals(26, onlyLetters.length, "bố cục $type")
            for (c in 'a'..'z') {
                assertEquals(1, onlyLetters.count { it == c }, "chữ $c trong bố cục $type")
            }
        }
    }

    @Test fun letters_everyLayout_row3StartsWithShiftEndsWithBackspace() {
        for (type in KeyboardLayoutType.entries) {
            val row3 = Layouts.letters(type)[2]
            assertEquals(Key.Shift, row3.first(), "bố cục $type")
            assertEquals(Key.Backspace, row3.last(), "bố cục $type")
        }
    }

    @Test fun letters_everyLayout_bottomRow() {
        for (type in KeyboardLayoutType.entries) {
            assertEquals(lettersBottom, Layouts.letters(type)[3], "bố cục $type")
        }
    }

    @Test fun letters_everyLayout_row1HintsAreDigits() {
        for (type in KeyboardLayoutType.entries) {
            assertEquals("1234567890", hints(Layouts.letters(type)[0]), "bố cục $type")
        }
    }

    @Test fun letters_qwerty_exactRows() {
        val rows = Layouts.letters(KeyboardLayoutType.QWERTY)
        assertEquals("qwertyuiop", chars(rows[0]))
        assertEquals("asdfghjkl", chars(rows[1]))
        assertEquals("zxcvbnm", chars(rows[2]))
        assertEquals("@#$%&-+()", hints(rows[1]))
        assertEquals("*\"':;!?", hints(rows[2]))
    }

    @Test fun letters_azerty_exactRows() {
        val rows = Layouts.letters(KeyboardLayoutType.AZERTY)
        assertEquals("azertyuiop", chars(rows[0]))
        assertEquals("qsdfghjklm", chars(rows[1]))
        assertEquals("wxcvbn'", chars(rows[2]))
        assertEquals("@#$%&-+()", hints(rows[1]))
        assertEquals(Key.Letter('m'), rows[1].last())
        assertEquals("*\"':;!?", hints(rows[2]))
    }

    @Test fun letters_dvorak_exactRows() {
        val rows = Layouts.letters(KeyboardLayoutType.DVORAK)
        assertEquals("',.pyfgcrl", chars(rows[0]))
        assertEquals("aoeuidhtns", chars(rows[1]))
        assertEquals("qjkxbmwvz", chars(rows[2]))
        assertEquals("@#$%&-+()", hints(rows[1]))
        assertEquals(Key.Letter('s'), rows[1].last())
        assertEquals("*\"':;!?", hints(rows[2]))
        assertEquals(Key.Letter('v'), rows[2][8])
        assertEquals(Key.Letter('z'), rows[2][9])
    }

    // ---- Trang ký tự ----

    private fun assertSymbolRows(rows: List<List<Key>>, r1: String, r2: String, r3: String) {
        assertEquals(4, rows.size)
        assertEquals(r1, chars(rows[0]))
        assertEquals(r2, chars(rows[1]))
        assertEquals(r3, chars(rows[2]))
        assertEquals(Key.More, rows[2].first())
        assertEquals(Key.Backspace, rows[2].last())
        assertEquals(symbolsBottom, rows[3])
        // Trang ký tự không có gợi ý.
        assertEquals("", rows.take(3).joinToString("") { hints(it) })
    }

    @Test fun symbols1_withNumberRow() = assertSymbolRows(
        Layouts.symbols(KeyboardPage.SYMBOLS1, numberRowShown = true),
        "~`|•√π÷×¶∆",
        "@#₫%&-+()",
        "*\"':;!?",
    )

    @Test fun symbols1_withoutNumberRow() = assertSymbolRows(
        Layouts.symbols(KeyboardPage.SYMBOLS1, numberRowShown = false),
        "1234567890",
        "@#₫%&-+()",
        "*\"':;!?",
    )

    @Test fun symbols2_withNumberRow() = assertSymbolRows(
        Layouts.symbols(KeyboardPage.SYMBOLS2, numberRowShown = true),
        "£€¥¢^°={}\\",
        "©®™✓[]<>§",
        "¿¡«»‰…¬",
    )

    @Test fun symbols2_withoutNumberRow() = assertSymbolRows(
        Layouts.symbols(KeyboardPage.SYMBOLS2, numberRowShown = false),
        "~`|•√π÷×¶∆",
        "£€¥¢^°={}\\",
        "©®™✓[]<>",
    )

    @Test fun symbols_bottomHasUnderscoreAndSlashButNoLanguage() {
        for (page in listOf(KeyboardPage.SYMBOLS1, KeyboardPage.SYMBOLS2)) {
            for (shown in listOf(true, false)) {
                val bottom = Layouts.symbols(page, shown)[3]
                assertTrue(Key.Letter('_') in bottom)
                assertTrue(Key.Letter('/') in bottom)
                assertFalse(Key.Language in bottom)
            }
        }
    }

    @Test fun symbols_lettersPage_throws() {
        assertFailsWith<IllegalArgumentException> {
            Layouts.symbols(KeyboardPage.LETTERS, numberRowShown = true)
        }
    }

    @Test fun numberRow_isDigitsWithoutHints() {
        assertEquals("1234567890", chars(Layouts.numberRow))
        assertEquals(10, Layouts.numberRow.size)
        assertTrue(Layouts.numberRow.all { it is Key.Letter && it.hint == null })
    }
}
