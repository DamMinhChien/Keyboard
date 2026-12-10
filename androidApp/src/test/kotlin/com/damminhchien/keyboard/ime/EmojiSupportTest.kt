package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.emoji.EmojiCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class EmojiSupportTest {
    private val data = mapOf(
        EmojiCategory.SMILEYS to listOf("😀", "😃", "🫠"),
        EmojiCategory.FLAGS to listOf("🏴"),
    )

    @Test fun keepsOnlySupportedEmoji() {
        val out = filterEmojiByFont(data) { it != "🫠" }
        assertEquals(listOf("😀", "😃"), out[EmojiCategory.SMILEYS])
    }

    @Test fun dropsEmptyCategories() {
        val out = filterEmojiByFont(data) { it != "🏴" }
        assertFalse(EmojiCategory.FLAGS in out)
    }

    @Test fun keepsCategoryOrder() {
        assertEquals(data.keys.toList(), filterEmojiByFont(data) { true }.keys.toList())
    }
}
