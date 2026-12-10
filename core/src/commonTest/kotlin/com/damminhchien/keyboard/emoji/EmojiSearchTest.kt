package com.damminhchien.keyboard.emoji

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EmojiSearchTest {
    private val all = EmojiData.byCategory.filterKeys { it != EmojiCategory.EMOTICONS }.values.flatten()

    @Test
    fun `foldVietnamese bo dau va doi d`() {
        assertEquals("cuoi nghieng ngua", foldVietnamese("Cười Nghiêng Ngửa"))
        assertEquals("duong", foldVietnamese("đường"))
    }

    @Test
    fun `foldVietnamese bo dau to hop roi`() {
        // "ư" + dấu hỏi dạng tổ hợp (NFD): u + móc + hỏi
        assertEquals("u", foldVietnamese("ử"))
    }

    @Test
    fun `go khong dau van ra emoji co dau`() {
        assertTrue("😂" in searchEmoji("cuoi", all))
        assertTrue("😂" in searchEmoji("cười", all))
    }

    @Test
    fun `tim ra theo ten`() {
        assertTrue("🍕" in searchEmoji("pizza", all))
        assertTrue("❤️" in searchEmoji("tim", all))
        assertTrue("🇻🇳" in searchEmoji("viet nam", all))
    }

    @Test
    fun `nhieu tu thi moi tu deu phai khop`() {
        val r = searchEmoji("co viet", all)
        assertTrue("🇻🇳" in r)
        assertTrue("🍕" !in r)
    }

    @Test
    fun `khop ten dung dau danh sach`() {
        assertEquals("🍕", searchEmoji("pizza", all).first())
    }

    @Test
    fun `chi tra ve emoji nam trong danh sach ung vien`() {
        assertEquals(listOf("🍕"), searchEmoji("pizza", listOf("🍕", "😀")))
        assertEquals(emptyList(), searchEmoji("pizza", listOf("😀")))
    }

    @Test
    fun `chuoi rong hoac chi co dau cach thi khong co ket qua`() {
        assertEquals(emptyList(), searchEmoji("", all))
        assertEquals(emptyList(), searchEmoji("   ", all))
    }

    @Test
    fun `khong thay thi tra ve rong`() {
        assertEquals(emptyList(), searchEmoji("zzzzxyq", all))
    }

    @Test
    fun `gioi han so ket qua`() {
        assertEquals(3, searchEmoji("co", all, max = 3).size)
    }

    @Test
    fun `khop khong phan biet bien the FE0F`() {
        assertTrue(searchEmoji("tim do", listOf("❤")).isNotEmpty())
        assertTrue(searchEmoji("tim do", listOf("❤️")).isNotEmpty())
    }

    @Test
    fun `moi emoji tinh deu co tu khoa`() {
        val thieu = all.filter {
            val name = foldVietnamese(EmojiKeywords.nameOf(it).orEmpty()).ifBlank { "#" }
            searchEmoji(name, listOf(it)).isEmpty()
        }
        assertEquals(emptyList(), thieu, "Thiếu từ khóa: $thieu")
    }
}
