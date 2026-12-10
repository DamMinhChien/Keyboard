package com.damminhchien.keyboard.keyboard

import kotlin.test.Test
import kotlin.test.assertEquals

class KeyboardStateTest {
    @Test fun tapShift_once_isOnce() =
        assertEquals(ShiftState.ONCE, KeyboardState().tapShift(doubleTap = false).shift)

    @Test fun tapShift_double_isCaps() =
        assertEquals(ShiftState.CAPS, KeyboardState().tapShift(doubleTap = true).shift)

    @Test fun tapShift_whenCaps_isOff() =
        assertEquals(ShiftState.OFF, KeyboardState(shift = ShiftState.CAPS).tapShift(doubleTap = false).shift)

    @Test fun tapShift_whenOnce_isOff() =
        assertEquals(ShiftState.OFF, KeyboardState(shift = ShiftState.ONCE).tapShift(doubleTap = false).shift)

    @Test fun afterLetter_onceBecomesOff() =
        assertEquals(ShiftState.OFF, KeyboardState(shift = ShiftState.ONCE).afterLetter().shift)

    @Test fun afterLetter_capsStays() =
        assertEquals(ShiftState.CAPS, KeyboardState(shift = ShiftState.CAPS).afterLetter().shift)

    @Test fun withPage_changesPageOnly() {
        val s = KeyboardState(shift = ShiftState.CAPS).withPage(KeyboardPage.SYMBOLS1)
        assertEquals(KeyboardPage.SYMBOLS1, s.page)
        assertEquals(ShiftState.CAPS, s.shift)
    }

    @Test fun layouts_letterRowsHaveExpectedChars() {
        fun letters(row: List<Key>) = row.filterIsInstance<Key.Letter>()
        val rows = Layouts.letters(KeyboardLayoutType.QWERTY)
        assertEquals("qwertyuiop", letters(rows[0]).map { it.char }.joinToString(""))
        assertEquals("1234567890", letters(rows[0]).map { it.hint }.joinToString(""))
        assertEquals("asdfghjkl", letters(rows[1]).map { it.char }.joinToString(""))
        assertEquals("@#$%&-+()", letters(rows[1]).map { it.hint }.joinToString(""))
        assertEquals("zxcvbnm", letters(rows[2]).map { it.char }.joinToString(""))
        assertEquals("*\"':;!?", letters(rows[2]).map { it.hint }.joinToString(""))
        assertEquals(Key.Shift, rows[2].first())
        assertEquals(Key.Backspace, rows[2].last())
    }

    @Test fun layouts_numberRowIsDigits() =
        assertEquals("1234567890", Layouts.numberRow.filterIsInstance<Key.Letter>().map { it.char }.joinToString(""))

    // --- Caps Lock theo thời gian (now tính bằng ms) ---
    @Test fun tapShift_now_firstTapIsOnce() =
        assertEquals(ShiftState.ONCE, KeyboardState().tapShift(now = 1000).shift)

    @Test fun tapShift_now_secondTapWithin350IsCaps() {
        val s = KeyboardState().tapShift(now = 1000).tapShift(now = 1300)
        assertEquals(ShiftState.CAPS, s.shift)
    }

    @Test fun tapShift_now_secondTapAfter350IsOff() {
        val s = KeyboardState().tapShift(now = 1000).tapShift(now = 1400)
        assertEquals(ShiftState.OFF, s.shift)
    }

    @Test fun tapShift_now_tapWhenCapsTurnsOff() {
        val caps = KeyboardState().tapShift(now = 1000).tapShift(now = 1200)
        assertEquals(ShiftState.OFF, caps.tapShift(now = 5000).shift)
    }

    @Test fun tapShift_now_tapRightAfterCapsOffGivesOnceNotCaps() {
        val caps = KeyboardState().tapShift(now = 1000).tapShift(now = 1200)
        val off = caps.tapShift(now = 1300)
        assertEquals(ShiftState.OFF, off.shift)
        assertEquals(ShiftState.ONCE, off.tapShift(now = 1400).shift)
    }

    @Test fun tapShift_now_onceReleasedAfterLetterThenTapIsOnce() {
        val s = KeyboardState().tapShift(now = 1000).afterLetter().tapShift(now = 1100)
        assertEquals(ShiftState.ONCE, s.shift)
    }

    @Test fun tapShift_now_capsStaysAfterLetters() {
        val s = KeyboardState().tapShift(now = 0).tapShift(now = 100).afterLetter().afterLetter()
        assertEquals(ShiftState.CAPS, s.shift)
    }
}
