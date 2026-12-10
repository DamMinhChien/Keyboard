package com.damminhchien.keyboard.suggest

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Từ điển mẫu dùng chung cho các test gợi ý. */
internal fun sampleDictionary(): WordDictionary = WordDictionary(
    listOf(
        WordEntry("the", 1000),
        WordEntry("they", 300),
        WordEntry("them", 200),
        WordEntry("then", 250),
        WordEntry("there", 280),
        WordEntry("theory", 20),
        WordEntry("hello", 120),
        WordEntry("help", 150),
        WordEntry("hell", 30),
        WordEntry("helmet", 10),
        WordEntry("I", 900),
        WordEntry("I'm", 400),
        WordEntry("THE", 50),
    ),
)

class WordDictionaryTest {

    @Test
    fun boTrungKhongPhanBietHoaThuongGiuTanSuatCaoNhat() {
        val dict = sampleDictionary()
        assertEquals(12, dict.size)
        assertEquals(1000, dict.frequency("the"))
        assertEquals(listOf("the"), dict.entries.filter { it.word.equals("the", ignoreCase = true) }.map { it.word })
    }

    @Test
    fun boTrungGiuMucCoTanSuatCaoHon() {
        val dict = WordDictionary(listOf(WordEntry("us", 5), WordEntry("US", 80)))
        assertEquals(listOf(WordEntry("US", 80)), dict.entries)
    }

    @Test
    fun boTrungBangTanSuatThiGiuMucDauTien() {
        val dict = WordDictionary(listOf(WordEntry("Apple", 7), WordEntry("apple", 7)))
        assertEquals(listOf(WordEntry("Apple", 7)), dict.entries)
    }

    @Test
    fun entriesSapTheoTanSuatGiamRoiTheoTu() {
        val dict = WordDictionary(
            listOf(WordEntry("b", 5), WordEntry("c", 9), WordEntry("a", 5), WordEntry("d", 1)),
        )
        assertEquals(listOf("c", "a", "b", "d"), dict.entries.map { it.word })
    }

    @Test
    fun containsVaFrequencyKhongPhanBietHoaThuong() {
        val dict = sampleDictionary()
        assertTrue(dict.contains("HELLO"))
        assertTrue(dict.contains("i'M"))
        assertFalse(dict.contains("hel"))
        assertEquals(120, dict.frequency("Hello"))
        assertEquals(900, dict.frequency("i"))
        assertEquals(0, dict.frequency("xyz"))
    }

    @Test
    fun completionsTheoTienTo() {
        val dict = sampleDictionary()
        assertEquals(
            listOf(WordEntry("the", 1000), WordEntry("they", 300), WordEntry("there", 280)),
            dict.completions("the", 3),
        )
        assertEquals(listOf("the", "they"), dict.completions("TH", 2).map { it.word })
        assertEquals(listOf("help", "hello", "hell", "helmet"), dict.completions("hel", 10).map { it.word })
        assertEquals(listOf("I", "I'm"), dict.completions("i", 5).map { it.word })
        assertEquals(listOf("I'm"), dict.completions("i'", 5).map { it.word })
    }

    @Test
    fun completionsGomCaTuKhopChinhXac() {
        val dict = sampleDictionary()
        assertEquals(listOf("hello", "hell"), dict.completions("hell", 5).map { it.word })
        assertEquals(listOf("hello"), dict.completions("hello", 5).map { it.word })
    }

    @Test
    fun completionsRongKhiTienToTrongHoacLimitKhongDuong() {
        val dict = sampleDictionary()
        assertEquals(emptyList<WordEntry>(), dict.completions("", 3))
        assertEquals(emptyList<WordEntry>(), dict.completions("  ", 3))
        assertEquals(emptyList<WordEntry>(), dict.completions("the", 0))
        assertEquals(emptyList<WordEntry>(), dict.completions("the", -1))
        assertEquals(emptyList<WordEntry>(), dict.completions("xyz", 3))
        assertEquals(emptyList<WordEntry>(), dict.completions("helmets", 3))
    }

    @Test
    fun tuDienRong() {
        val dict = WordDictionary(emptyList())
        assertEquals(0, dict.size)
        assertEquals(emptyList<WordEntry>(), dict.completions("a", 3))
        assertFalse(dict.contains("a"))
    }
}
