package com.damminhchien.keyboard.clipboard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class ClipboardHistoryTest {

    private fun u(text: String) = ClipItem(text, pinned = false)
    private fun p(text: String) = ClipItem(text, pinned = true)

    @Test
    fun added_mucMoiLenDau() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).added("c", 0)
        assertEquals(listOf(u("c"), u("b"), u("a")), h.items)
    }

    @Test
    fun added_chuoiTrong_boQua() {
        val h = ClipboardHistory().added("a", 0)
        assertSame(h, h.added("", 0))
        assertSame(h, h.added("   \n", 0))
    }

    @Test
    fun added_trungLap_doiLenDauNhom() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).added("c", 0).added("a", 0)
        assertEquals(listOf(u("a"), u("c"), u("b")), h.items)
    }

    @Test
    fun added_trungMucDaGhim_giuGhimVaLenDauNhomGhim() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).pinned("a").pinned("b").added("x", 0).added("a", 0)
        assertEquals(listOf(p("a"), p("b"), u("x")), h.items)
    }

    @Test
    fun added_quaDai_catTheoMaxLength() {
        val h = ClipboardHistory(maxLength = 5).added("abcdefgh", 0)
        assertEquals(listOf(u("abcde")), h.items)
        // Bản cắt trùng mục đã có thì coi là trùng lặp.
        val h2 = h.added("x", 0).added("abcdeXYZ", 0)
        assertEquals(listOf(u("abcde"), u("x")), h2.items)
    }

    @Test
    fun added_vuotMaxUnpinned_boMucCuNhat() {
        val h = ClipboardHistory(maxUnpinned = 3).added("a", 0).added("b", 0).added("c", 0).added("d", 0)
        assertEquals(listOf(u("d"), u("c"), u("b")), h.items)
    }

    @Test
    fun added_vuotMaxUnpinned_khongBoMucDaGhim() {
        val h = ClipboardHistory(maxUnpinned = 2)
            .added("a", 0).pinned("a")
            .added("b", 0).pinned("b")
            .added("c", 0).added("d", 0).added("e", 0)
        assertEquals(listOf(p("b"), p("a"), u("e"), u("d")), h.items)
    }

    @Test
    fun pinned_chuyenLenDauNhomGhim() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).added("c", 0).pinned("b")
        assertEquals(listOf(p("b"), u("c"), u("a")), h.items)
        val h2 = h.pinned("a")
        assertEquals(listOf(p("a"), p("b"), u("c")), h2.items)
        // Ghim lại mục đã ghim: lên đầu nhóm ghim.
        assertEquals(listOf(p("b"), p("a"), u("c")), h2.pinned("b").items)
    }

    @Test
    fun pinned_khongCo_giuNguyen() {
        val h = ClipboardHistory().added("a", 0)
        assertSame(h, h.pinned("zzz"))
    }

    @Test
    fun unpinned_thanhMucThuongMoiNhat() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).added("c", 0).pinned("a").pinned("b")
        assertEquals(listOf(p("b"), p("a"), u("c")), h.items)
        assertEquals(listOf(p("a"), u("b"), u("c")), h.unpinned("b", 0).items)
    }

    @Test
    fun unpinned_catTheoMaxUnpinned() {
        val h = ClipboardHistory(maxUnpinned = 2).added("a", 0).pinned("a").added("b", 0).added("c", 0)
        assertEquals(listOf(p("a"), u("c"), u("b")), h.items)
        assertEquals(listOf(u("a"), u("c")), h.unpinned("a", 0).items)
    }

    @Test
    fun unpinned_khongCo_giuNguyen() {
        val h = ClipboardHistory().added("a", 0)
        assertSame(h, h.unpinned("zzz", 0))
    }

    @Test
    fun removed_xoaMucBatKy() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).added("c", 0).pinned("a")
        assertEquals(listOf(p("a"), u("b")), h.removed("c").items)
        assertEquals(listOf(u("c"), u("b")), h.removed("a").items)
        assertEquals(h.items, h.removed("zzz").items)
    }

    @Test
    fun cleared_chiGiuMucDaGhim() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).added("c", 0).pinned("b").pinned("a")
        val cleared = h.cleared()
        assertEquals(listOf(p("a"), p("b")), cleared.items)
        assertEquals(emptyList<ClipItem>(), ClipboardHistory().added("x", 0).cleared().items)
    }

    @Test
    fun pinnedTexts_theoThuTu() {
        val h = ClipboardHistory().added("a", 0).added("b", 0).added("c", 0).pinned("c").pinned("a")
        assertEquals(listOf("a", "c"), h.pinnedTexts)
        assertEquals(emptyList<String>(), ClipboardHistory().added("x", 0).pinnedTexts)
    }

    @Test
    fun withPinned_khoiPhuc_boTrongVaTrung_giuThuTu() {
        val h = ClipboardHistory.withPinned(listOf("x", "", "y", "x", "  ", "z"))
        assertEquals(listOf(p("x"), p("y"), p("z")), h.items)
        assertEquals(listOf("x", "y", "z"), h.pinnedTexts)
        assertEquals(emptyList<ClipItem>(), ClipboardHistory.withPinned(emptyList()).items)
    }

    @Test
    fun withPinned_roiThemMucMoi_giuBatBienThuTu() {
        val h = ClipboardHistory.withPinned(listOf("x", "y")).added("a", 0).added("b", 0).added("x", 0)
        assertEquals(listOf(p("x"), p("y"), u("b"), u("a")), h.items)
    }

    @Test
    fun chuoiThaoTac_luonGiuNhomGhimTruocNhomThuong() {
        var h = ClipboardHistory(maxUnpinned = 3)
        val ops: List<(ClipboardHistory) -> ClipboardHistory> = listOf(
            { it.added("1", 0) }, { it.added("2", 0) }, { it.pinned("1") }, { it.added("3", 0) },
            { it.added("4", 0) }, { it.added("5", 0) }, { it.pinned("4") }, { it.unpinned("1", 0) },
            { it.added("2", 0) }, { it.removed("5") }, { it.added("6", 0) }, { it.cleared() },
            { it.added("7", 0) }, { it.unpinned("4", 0) },
        )
        for (op in ops) {
            h = op(h)
            val firstUnpinned = h.items.indexOfFirst { !it.pinned }
            if (firstUnpinned >= 0) {
                assertEquals(true, h.items.drop(firstUnpinned).none { it.pinned }, "Thứ tự sai: ${h.items}")
            }
            assertEquals(true, h.items.count { !it.pinned } <= 3)
            assertEquals(h.items.size, h.items.map { it.text }.distinct().size)
        }
        assertEquals(listOf(u("4"), u("7")), h.items)
    }

    // ---- Thời gian, ảnh ----

    private fun img(uri: String, now: Long = 0, pinned: Boolean = false) =
        ClipItem("", pinned, imageUri = uri, createdAt = now)

    @Test
    fun added_ghiThoiDiem_vaTrungThiLamMoiThoiDiem() {
        val h = ClipboardHistory().added("a", 100).added("a", 500)
        assertEquals(listOf(ClipItem("a", false, null, 500)), h.items)
    }

    @Test
    fun addedImage_themAnhLenDau_vaTrungUriThiDoiLenDau() {
        val h = ClipboardHistory().addedImage("u1", 1).added("t", 2).addedImage("u2", 3)
        assertEquals(listOf(img("u2", 3), ClipItem("t", false, null, 2), img("u1", 1)), h.items)
        val h2 = h.addedImage("u1", 9)
        assertEquals(listOf(img("u1", 9), img("u2", 3), ClipItem("t", false, null, 2)), h2.items)
        assertSame(h, h.addedImage("  ", 1))
    }

    @Test
    fun anh_danhTinhLaUri_ghimBoGhimXoa() {
        val h = ClipboardHistory().addedImage("u1", 1).added("u1x", 2)
        val p = h.pinned("u1")
        assertEquals(listOf(img("u1", 1, pinned = true), ClipItem("u1x", false, null, 2)), p.items)
        val un = p.unpinned("u1", 50)
        assertEquals(img("u1", 50), un.items.first())
        assertEquals(listOf(ClipItem("u1x", false, null, 2)), h.removed("u1").items)
    }

    @Test
    fun maxImages_boAnhThuongCuNhat_vaBaoQuaDiff() {
        var full = ClipboardHistory(maxImages = 99)
        var h = ClipboardHistory(maxImages = 3)
        for (i in 1..5) {
            full = full.addedImage("u$i", i.toLong())
            h = h.addedImage("u$i", i.toLong())
        }
        assertEquals(listOf("u5", "u4", "u3"), h.items.map { it.imageUri })
        assertEquals(listOf("u2", "u1"), full.imageUrisNotIn(h))
    }

    @Test
    fun maxImages_anhDaGhimKhongChiemChoAnhThuong() {
        var h = ClipboardHistory(maxImages = 2)
        h = h.addedImage("p1", 1).pinned("p1").addedImage("p2", 2).pinned("p2")
        for (i in 1..3) h = h.addedImage("a$i", 10L + i)
        assertEquals(listOf("p2", "p1", "a3", "a2"), h.items.map { it.imageUri })
    }

    @Test
    fun maxImages_khongAnhHuongMucChu() {
        val h = ClipboardHistory(maxImages = 1).added("t1", 1).addedImage("u1", 2).added("t2", 3).addedImage("u2", 4)
        assertEquals(listOf("u2", "t2", "t1"), h.items.map { it.key })
    }

    @Test
    fun expired_boMucThuongQuaHan_giuMucGhim() {
        val h = ClipboardHistory()
            .added("cu", 0).added("moi", 900).added("ghim", 0).pinned("ghim")
            .addedImage("anhCu", 0).addedImage("anhGhim", 0).pinned("anhGhim")
        val out = h.expired(now = 1000, retentionMillis = 500)
        assertEquals(listOf("anhGhim", "ghim", "moi"), out.items.map { it.key })
    }

    @Test
    fun expired_dungBienThiBo_chuaToiThiGiu() {
        val h = ClipboardHistory().added("a", 0)
        assertEquals(emptyList<ClipItem>(), h.expired(now = 500, retentionMillis = 500).items)
        assertEquals(1, h.expired(now = 499, retentionMillis = 500).items.size)
    }

    @Test
    fun expired_khongDoi_traChinhNo_vaDongHoLui_giu() {
        val h = ClipboardHistory().added("a", 1000)
        assertSame(h, h.expired(now = 1000, retentionMillis = 10))
        assertSame(h, h.expired(now = 5, retentionMillis = 10))
    }

    @Test
    fun imageUrisNotIn_baoAnhBiLoai() {
        val h = ClipboardHistory().addedImage("u1", 0).addedImage("u2", 0).addedImage("u3", 0).pinned("u3")
        assertEquals(listOf("u2", "u1"), h.imageUrisNotIn(h.expired(now = 100, retentionMillis = 10)))
        assertEquals(listOf("u2", "u1"), h.imageUrisNotIn(h.cleared()))
        assertEquals(listOf("u2"), h.imageUrisNotIn(h.removed("u2").addedImage("u1", 5)))
        assertEquals(emptyList<String>(), h.imageUrisNotIn(h))
    }

    @Test
    fun unpinned_lamMoiThoiDiemDeKhongHetHanNgay() {
        val h = ClipboardHistory().added("a", 0).pinned("a")
        val un = h.unpinned("a", 10_000)
        assertEquals(1, un.expired(now = 10_100, retentionMillis = 1_000).items.size)
    }

    @Test
    fun pinnedTexts_khongTinhAnh() {
        val h = ClipboardHistory().added("a", 0).pinned("a").addedImage("u", 0).pinned("u")
        assertEquals(listOf("a"), h.pinnedTexts)
    }
}
