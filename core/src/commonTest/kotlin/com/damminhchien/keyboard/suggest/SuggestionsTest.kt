package com.damminhchien.keyboard.suggest

import kotlin.test.Test
import kotlin.test.assertEquals

class SuggestionsTest {

    private val dict = sampleDictionary()

    @Test
    fun goiYChuThuong() {
        assertEquals(listOf("help", "hel", "hello"), suggestionsFor("hel", dict))
    }

    @Test
    fun goiYVietHoaChuDau() {
        assertEquals(listOf("Help", "Hel", "Hello"), suggestionsFor("Hel", dict))
    }

    @Test
    fun goiYToanChuHoa() {
        assertEquals(listOf("HELP", "HEL", "HELLO"), suggestionsFor("HEL", dict))
    }

    @Test
    fun tuGoTrungTuTotNhatThiKhongLapLai() {
        assertEquals(listOf("the", "they", "there"), suggestionsFor("the", dict))
        assertEquals(listOf("The", "They", "There"), suggestionsFor("The", dict))
    }

    @Test
    fun tuDangRiengGiuChuHoa() {
        // "i" trùng "I" khi bỏ qua hoa thường nên không hiện thêm "i"
        assertEquals(listOf("I", "I'm"), suggestionsFor("i", dict))
    }

    @Test
    fun khongCoTuHoanThanhThiChiTraVeTuDaGo() {
        assertEquals(listOf("xyz"), suggestionsFor("xyz", dict))
        assertEquals(listOf("Helmets"), suggestionsFor("Helmets", dict))
    }

    @Test
    fun chuoiTrongTraVeRong() {
        assertEquals(emptyList<String>(), suggestionsFor("", dict))
        assertEquals(emptyList<String>(), suggestionsFor("   ", dict))
    }

    @Test
    fun tonTrongLimit() {
        assertEquals(listOf("help"), suggestionsFor("hel", dict, limit = 1))
        assertEquals(listOf("help", "hel", "hello", "hell", "helmet"), suggestionsFor("hel", dict, limit = 5))
        assertEquals(emptyList<String>(), suggestionsFor("hel", dict, limit = 0))
    }

    @Test
    fun tuGoKhopChinhXacNhungKhongPhaiTotNhat() {
        // "hell" có trong từ điển nhưng "hello" hay dùng hơn
        assertEquals(listOf("hello", "hell"), suggestionsFor("hell", dict))
    }
}
