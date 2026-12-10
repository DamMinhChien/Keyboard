package com.damminhchien.keyboard.keyboard

import kotlin.test.Test
import kotlin.test.assertEquals

class DoubleSpaceTest {
    @Test fun afterWord_true() = assertEquals(true, shouldReplaceDoubleSpace("xin "))
    @Test fun afterDigit_true() = assertEquals(true, shouldReplaceDoubleSpace("a1 "))
    @Test fun afterPeriod_false() = assertEquals(false, shouldReplaceDoubleSpace("xin. "))
    @Test fun empty_false() = assertEquals(false, shouldReplaceDoubleSpace(""))
    @Test fun singleSpace_false() = assertEquals(false, shouldReplaceDoubleSpace(" "))
    @Test fun afterTwoSpaces_false() = assertEquals(false, shouldReplaceDoubleSpace("xin  "))
    @Test fun noTrailingSpace_false() = assertEquals(false, shouldReplaceDoubleSpace("xin"))
}
