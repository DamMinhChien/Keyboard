package com.damminhchien.keyboard.vietime

import com.damminhchien.keyboard.ime.Composer
import com.damminhchien.keyboard.ime.InputMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SyllableCheckTest {
    private fun ok(vararg words: String) = words.forEach { assertTrue(isPlausibleSyllable(it), "$it phải hợp lệ") }

    private fun bad(vararg words: String) = words.forEach { assertFalse(isPlausibleSyllable(it), "$it phải bị loại") }

    @Test fun amTietThuong() =
        ok("chào", "việt", "nghiêng", "thuở", "quốc", "giường", "gì", "gieo", "quay", "đi", "ư", "xoong")

    @Test fun dangGoDoLaHopLe() = ok("", "t", "tr", "ngh", "q", "qu", "vie", "thuo", "d", "đ")

    @Test fun amCuoiSai() = bad("and", "anđ", "ánd", "tex", "texb")

    @Test fun amDauSai() = bad("st", "cl", "str", "bra", "kla", "clown", "zan")

    @Test fun cuoiTCPChChiNhanSacNang() {
        bad("tẽt", "bảc", "mủp", "lờch")
        ok("tét", "bạc", "mập", "lệch", "tet")
    }

    @Test fun haiDauThanhLaSai() = bad("ảá")

    @Test fun nguyenAmSauAmCuoiLaSai() = bad("bana")

    @Test fun ghVaNghChiTruocNguyenAmTruoc() {
        ok("ghe", "nghi", "nghề")
        bad("gha", "ngho")
    }

    @Test fun kyTuKhacChuThiBoQua() = ok("a1", "a b")

    private fun typed(text: String, mode: InputMode = InputMode.TELEX, strict: Boolean = true): String =
        Composer(mode).also { c ->
            c.strict = strict
            text.forEach(c::append)
        }.display

    @Test fun androidGiuNguyen() = assertEquals("android", typed("android"))

    @Test fun textKhongThanhTet() = assertEquals("text", typed("text"))

    @Test fun stressVaWindowsGiuNguyen() {
        assertEquals("stress", typed("stress"))
        assertEquals("windows", typed("windows"))
    }

    @Test fun tiengVietHopLeVanBoDau() {
        assertEquals("việt", typed("vietej"))
        assertEquals("chào", typed("chaof"))
        assertEquals("đi", typed("ddi"))
        assertEquals("tiếng", typed("tieengs"))
        assertEquals("Đại", typed("Ddaij"))
    }

    @Test fun vniCungDuocKiemTra() {
        assertEquals("việt", typed("viet65", InputMode.VNI))
        assertEquals("android", typed("android", InputMode.VNI))
    }

    @Test fun goLapPhimDauDeHuyDauRoiGoTiepThanhTuAnh() {
        assertEquals("pú", typed("pus"))
        assertEquals("pus", typed("puss"))
        assertEquals("push", typed("pussh"))
        // Gõ thẳng chữ h sau pú: púh không phải âm tiết nên giữ nguyên chữ đã gõ.
        assertEquals("push", typed("push"))
    }

    @Test fun goServerLienHoacHuyDauDeuRaServer() {
        assertEquals("server", typed("server"))
        assertEquals("server", typed("serrver"))
        assertEquals("Server", typed("Serrver"))
        assertEquals("server", typed("serrver", strict = false))
    }

    @Test fun xoaLuiSauKhiHuyDau() {
        val c = Composer(InputMode.TELEX).also { c -> "serrver".forEach(c::append) }
        assertTrue(c.backspace())
        assertEquals("serve", c.display)
    }

    @Test fun tuTiengAnhThongDungGiuNguyen() {
        listOf("class", "office", "offer", "different", "coffee", "Before").forEach { assertEquals(it, typed(it)) }
    }

    @Test fun tuTiengAnhCoChuDoiGiuNguyen() {
        listOf("error", "errors", "mirror", "arrow", "Error").forEach { assertEquals(it, typed(it)) }
        // Cách gõ hủy dấu quen tay vẫn dùng được.
        assertEquals("error", typed("errror"))
        assertEquals("server", typed("serrver"))
        assertEquals("user", typed("usser"))
    }

    @Test fun tuRaAmTietThatVanBoDau() {
        assertEquals("ò", typed("of"))
        assertEquals("of", typed("off"))
        assertEquals("thí", typed("this"))
    }

    @Test fun xoaLuiTuTiengAnhChiMatMotChu() {
        val c = Composer(InputMode.TELEX).also { c -> "office".forEach(c::append) }
        assertTrue(c.backspace())
        assertEquals("offic", c.display)
        c.append('e')
        assertEquals("office", c.display)
    }

    @Test fun baLanPhimDauChoRaHaiChuGiongNhau() = assertEquals("pass", typed("passs"))

    @Test fun lapPhimKhiChuaCoDauHienRaThiGiuNguyenChuDaGo() {
        assertEquals("class", typed("class"))
        assertEquals("stress", typed("stress"))
    }

    @Test fun tatKiemTraThiGoTuDoNhuCu() = assertNotEquals("android", typed("android", strict = false))

    @Test fun xoaLuiTrongTuBiKhoiPhuc() {
        val c = Composer(InputMode.TELEX).also { c ->
            c.strict = true
            "android".forEach(c::append)
        }
        assertTrue(c.backspace())
        assertEquals("androi", c.display)
    }
}
