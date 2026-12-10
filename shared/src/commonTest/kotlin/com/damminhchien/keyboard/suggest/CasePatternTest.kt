package com.damminhchien.keyboard.suggest

import kotlin.test.Test
import kotlin.test.assertEquals

class CasePatternTest {

    @Test
    fun chuThuongGiuNguyen() {
        assertEquals("hello", applyCasePattern("hel", "hello"))
    }

    @Test
    fun vietHoaChuDauThiVietHoaChuDauCuaTu() {
        assertEquals("Hello", applyCasePattern("Hel", "hello"))
        assertEquals("Hello", applyCasePattern("H", "hello"))
    }

    @Test
    fun toanChuHoaTuHaiChuTroLenThiVietHoaCaTu() {
        assertEquals("HELLO", applyCasePattern("HEL", "hello"))
        assertEquals("HE", applyCasePattern("HE", "he"))
    }

    @Test
    fun motChuHoaDuyNhatChiVietHoaChuDau() {
        assertEquals("The", applyCasePattern("T", "the"))
    }

    @Test
    fun tuCoSanChuHoaThiGiuNguyen() {
        assertEquals("I", applyCasePattern("i", "I"))
        assertEquals("I'm", applyCasePattern("i'", "I'm"))
        assertEquals("Monday", applyCasePattern("mon", "Monday"))
        assertEquals("Monday", applyCasePattern("Mon", "Monday"))
    }

    @Test
    fun tuCoSanChuHoaNhungGoToanChuHoaThiVietHoaCaTu() {
        assertEquals("I'M", applyCasePattern("IM", "I'm"))
        assertEquals("MONDAY", applyCasePattern("MON", "Monday"))
    }

    @Test
    fun dauNhayKhongTinhLaChuCai() {
        // "I'" chỉ có một chữ cái nên không tính là gõ toàn chữ hoa
        assertEquals("I'm", applyCasePattern("I'", "I'm"))
        assertEquals("Don't", applyCasePattern("D'", "don't"))
    }

    @Test
    fun chuoiGoRongThiGiuNguyenTu() {
        assertEquals("hello", applyCasePattern("", "hello"))
    }
}
