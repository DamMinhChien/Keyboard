package com.damminhchien.keyboard.ime

import kotlin.test.Test
import kotlin.test.assertEquals

class TypingHelpersTest {
    @Test fun moveRightLimitedByTextAfter() = assertEquals(3, clampCursorDelta(5, availableBefore = 10, availableAfter = 3))

    @Test fun moveLeftLimitedByTextBefore() = assertEquals(-2, clampCursorDelta(-5, availableBefore = 2, availableAfter = 10))

    @Test fun withinBoundsUnchanged() {
        assertEquals(2, clampCursorDelta(2, 5, 5))
        assertEquals(-2, clampCursorDelta(-2, 5, 5))
    }

    @Test fun nothingAvailableIsZero() {
        assertEquals(0, clampCursorDelta(4, 0, 0))
        assertEquals(0, clampCursorDelta(-4, 0, 0))
        assertEquals(0, clampCursorDelta(0, 3, 3))
    }
}
