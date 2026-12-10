package com.damminhchien.keyboard.clipboard

import kotlin.test.Test
import kotlin.test.assertEquals

class ClipboardCodecTest {

    @Test
    fun roundTrip_giuDayDuMuc() {
        val h = ClipboardHistory(
            items = listOf(
                ClipItem("ghim", pinned = true, createdAt = 5L),
                ClipItem("", pinned = true, imageUri = "file:///a/1.png", createdAt = 6L),
                ClipItem("thuong", createdAt = 7L),
                ClipItem("", imageUri = "file:///a/2.png", createdAt = 8L),
            ),
        )
        assertEquals(h.items, ClipboardCodec.decode(ClipboardCodec.encode(h)).items)
    }

    @Test
    fun roundTrip_kyTuDacBiet() {
        val text = "dòng 1\ndòng 2\tTab: 12:34 \"q\" \\ 😀 5:x"
        val h = ClipboardHistory(items = listOf(ClipItem(text, createdAt = 1234567890123L)))
        assertEquals(h.items, ClipboardCodec.decode(ClipboardCodec.encode(h)).items)
    }

    @Test
    fun rong_roundTrip() {
        assertEquals(emptyList<ClipItem>(), ClipboardCodec.decode(ClipboardCodec.encode(ClipboardHistory())).items)
    }

    @Test
    fun duLieuHong_traRong() {
        assertEquals(emptyList<ClipItem>(), ClipboardCodec.decode(null).items)
        assertEquals(emptyList<ClipItem>(), ClipboardCodec.decode("").items)
        assertEquals(emptyList<ClipItem>(), ClipboardCodec.decode("rác không đúng định dạng").items)
        assertEquals(emptyList<ClipItem>(), ClipboardCodec.decode("999:abc").items)
    }

    @Test
    fun banGhiThieuTruongHoacSaiSo_biBoQua() {
        val bad1 = com.damminhchien.keyboard.util.ListCodec.encode(listOf("a", "", "1")) // thiếu createdAt
        val bad2 = com.damminhchien.keyboard.util.ListCodec.encode(listOf("a", "", "1", "khong-phai-so"))
        val good = com.damminhchien.keyboard.util.ListCodec.encode(listOf("ok", "", "0", "9"))
        val encoded = com.damminhchien.keyboard.util.ListCodec.encode(listOf(bad1, bad2, good))
        assertEquals(listOf(ClipItem("ok", false, null, 9L)), ClipboardCodec.decode(encoded).items)
    }

    @Test
    fun giaiMa_chuanHoaThuTuVaBoTrung() {
        // Dữ liệu sai thứ tự (thường trước ghim) và trùng: kết quả vẫn đúng bất biến.
        val h = ClipboardHistory(
            items = listOf(ClipItem("t", createdAt = 1), ClipItem("p", pinned = true, createdAt = 2), ClipItem("t", createdAt = 3)),
        )
        val out = ClipboardCodec.decode(ClipboardCodec.encode(h)).items
        assertEquals(listOf(ClipItem("p", true, null, 2), ClipItem("t", false, null, 1)), out)
    }

    @Test
    fun giaiMa_mucChuTrongBiBoQua() {
        val rec = com.damminhchien.keyboard.util.ListCodec.encode(listOf("  ", "", "0", "1"))
        assertEquals(emptyList<ClipItem>(), ClipboardCodec.decode(com.damminhchien.keyboard.util.ListCodec.encode(listOf(rec))).items)
    }
}
