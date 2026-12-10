package com.damminhchien.keyboard.emoji

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EmojiDataTest {
    @Test
    fun `pushRecent dua len dau`() {
        assertEquals(listOf("c", "a", "b"), pushRecent(listOf("a", "b"), "c"))
    }

    @Test
    fun `pushRecent bo trung va dua len dau`() {
        assertEquals(listOf("b", "a", "c"), pushRecent(listOf("a", "b", "c"), "b"))
    }

    @Test
    fun `pushRecent cat theo max`() {
        assertEquals(listOf("d", "a", "b"), pushRecent(listOf("a", "b", "c"), "d", max = 3))
    }

    @Test
    fun `pushRecent tu danh sach rong`() {
        assertEquals(listOf("a"), pushRecent(emptyList(), "a"))
    }

    @Test
    fun `moi danh muc tinh co 30 den 80 muc khong rong khong trung`() {
        val expected = EmojiCategory.entries.filter { it != EmojiCategory.RECENT }
        assertEquals(expected, EmojiData.byCategory.keys.toList())
        assertFalse(EmojiData.byCategory.containsKey(EmojiCategory.RECENT))
        EmojiData.byCategory.forEach { (cat, list) ->
            assertTrue(list.size in 30..80, "$cat có ${list.size} mục")
            assertEquals(list.size, list.toSet().size, "$cat có mục trùng")
            assertTrue(list.none { it.isBlank() }, "$cat có mục rỗng")
        }
    }
}
