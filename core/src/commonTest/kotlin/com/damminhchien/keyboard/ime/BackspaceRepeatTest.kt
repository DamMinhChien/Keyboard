package com.damminhchien.keyboard.ime

import kotlin.test.Test
import kotlin.test.assertEquals

class BackspaceRepeatTest {
    @Test fun delay_firstIs400ThenFast() {
        assertEquals(400L, BackspaceRepeat.delayMillis(0))
        assertEquals(50L, BackspaceRepeat.delayMillis(1))
        assertEquals(50L, BackspaceRepeat.delayMillis(30))
    }

    @Test fun unit_charUntilTenthRepeat() {
        assertEquals(BackspaceRepeat.Unit.CHAR, BackspaceRepeat.unitFor(0))
        assertEquals(BackspaceRepeat.Unit.CHAR, BackspaceRepeat.unitFor(9))
        assertEquals(BackspaceRepeat.Unit.WORD, BackspaceRepeat.unitFor(10))
        assertEquals(BackspaceRepeat.Unit.WORD, BackspaceRepeat.unitFor(50))
    }

    @Test fun word_empty() = assertEquals(0, wordDeleteLength(""))
    @Test fun word_single() = assertEquals(5, wordDeleteLength("hello"))
    @Test fun word_lastOfMany() = assertEquals(5, wordDeleteLength("say hello"))
    @Test fun word_trailingSpaces() = assertEquals(7, wordDeleteLength("say hello  "))
    @Test fun word_onlySpaces() = assertEquals(3, wordDeleteLength("   "))
    @Test fun word_newlineCountsAsSpace() = assertEquals(6, wordDeleteLength("a\nhello\n"))
    @Test fun word_vietnamese() = assertEquals(4, wordDeleteLength("xin việt"))

    @Test fun word_emojiPairNotSplit() {
        val s = "hi 😀"
        assertEquals(2, wordDeleteLength(s))
    }

    @Test fun word_textWithEmojiAttached() {
        val s = "a b😀"
        assertEquals(3, wordDeleteLength(s))
    }
}
