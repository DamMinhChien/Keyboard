package com.damminhchien.keyboard.util

import kotlin.test.Test
import kotlin.test.assertEquals

class ListCodecTest {

    private fun roundTrip(items: List<String>) = assertEquals(items, ListCodec.decode(ListCodec.encode(items)))

    @Test
    fun encode_ghiDoDaiRoiNoiDung() {
        assertEquals("3:abc2:xy", ListCodec.encode(listOf("abc", "xy")))
        assertEquals("", ListCodec.encode(emptyList()))
        assertEquals("0:", ListCodec.encode(listOf("")))
    }

    @Test
    fun roundTrip_giuNguyenMoiLoaiChuoi() {
        roundTrip(emptyList())
        roundTrip(listOf("xin chào", "Tiếng Việt có dấu: ắ ặ ỗ ữ"))
        roundTrip(listOf("😀", "👍🏽 ok", "👨‍👩‍👧"))
        roundTrip(listOf("a:b", "::", "3:abc", "12:"))
        roundTrip(listOf("123", "0", "42"))
        roundTrip(listOf("", "x", "", ""))
        roundTrip(listOf("dòng 1\ndòng 2", "\n", "\r\n\t"))
    }

    @Test
    fun encode_doDaiTinhTheoKyTuUtf16() {
        // "😀" là cặp thay thế, dài 2 ký tự UTF-16.
        assertEquals("2:😀", ListCodec.encode(listOf("😀")))
    }

    @Test
    fun decode_nullHoacRong_traDanhSachRong() {
        assertEquals(emptyList<String>(), ListCodec.decode(null))
        assertEquals(emptyList<String>(), ListCodec.decode(""))
    }

    @Test
    fun decode_hong_khongNem_traPhanDaDoc() {
        assertEquals(emptyList<String>(), ListCodec.decode("abc"))
        assertEquals(emptyList<String>(), ListCodec.decode("5:ab"))
        assertEquals(emptyList<String>(), ListCodec.decode("-1:x"))
        assertEquals(listOf("abc"), ListCodec.decode("3:abc2:"))
        assertEquals(listOf("abc"), ListCodec.decode("3:abcxyz"))
        assertEquals(listOf("a"), ListCodec.decode("1:a:b"))
        assertEquals(emptyList<String>(), ListCodec.decode(":x"))
        assertEquals(emptyList<String>(), ListCodec.decode("+1:x"))
        assertEquals(emptyList<String>(), ListCodec.decode("99999999999999999999:x"))
    }
}
