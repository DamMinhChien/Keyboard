package com.damminhchien.keyboard.suggest

import kotlin.test.Test
import kotlin.test.assertEquals

class WordListParserTest {

    @Test
    fun tachTheoTabVaNhieuDauCach() {
        val text = "the\t1000\nhello    120\nhelp \t 150"
        assertEquals(
            listOf(WordEntry("the", 1000), WordEntry("hello", 120), WordEntry("help", 150)),
            parseWordList(text),
        )
    }

    @Test
    fun dongChiCoTuThiTanSuatLaMot() {
        assertEquals(listOf(WordEntry("apple", 1)), parseWordList("apple"))
    }

    @Test
    fun boQuaDongTrongVaChuThich() {
        val text = "# danh sách từ\n\n   \nword 5\n  # chú thích thụt lề\n"
        assertEquals(listOf(WordEntry("word", 5)), parseWordList(text))
    }

    @Test
    fun catKhoangTrangDauCuoiDong() {
        assertEquals(listOf(WordEntry("space", 7)), parseWordList("   space 7   "))
    }

    @Test
    fun xuLyXuongDongCrlf() {
        val text = "one 3\r\ntwo 2\r\nthree\r\n"
        assertEquals(
            listOf(WordEntry("one", 3), WordEntry("two", 2), WordEntry("three", 1)),
            parseWordList(text),
        )
    }

    @Test
    fun giuDauNhayTrongTu() {
        val text = "don't 50\nI'm 400\no'clock"
        assertEquals(
            listOf(WordEntry("don't", 50), WordEntry("I'm", 400), WordEntry("o'clock", 1)),
            parseWordList(text),
        )
    }

    @Test
    fun boQuaDongSai() {
        val text = listOf(
            "'tis 10",      // bắt đầu bằng dấu nháy
            "abc1 10",      // có chữ số
            "co-op 10",     // có gạch nối
            "café 10",      // chữ có dấu
            "word abc",     // tần suất không phải số
            "word 0",       // tần suất < 1
            "word -5",      // tần suất âm
            "word 1.5",     // không phải số nguyên
            "word 99999999999", // tràn Int
            "two words 3",  // thừa cột
            "ok 2",
        ).joinToString("\n")
        assertEquals(listOf(WordEntry("ok", 2)), parseWordList(text))
    }

    @Test
    fun chuoiRongTraVeDanhSachRong() {
        assertEquals(emptyList<WordEntry>(), parseWordList(""))
        assertEquals(emptyList<WordEntry>(), parseWordList("\n\n\r\n"))
    }
}
