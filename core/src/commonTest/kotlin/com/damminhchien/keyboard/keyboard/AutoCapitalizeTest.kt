package com.damminhchien.keyboard.keyboard

import kotlin.test.Test
import kotlin.test.assertEquals

class AutoCapitalizeTest {
    @Test fun empty_true() = assertEquals(true, shouldAutoCapitalize(""))
    @Test fun afterPeriodAndSpace_true() = assertEquals(true, shouldAutoCapitalize("Xin chào. "))
    @Test fun afterPeriodWithoutSpace_false() = assertEquals(false, shouldAutoCapitalize("Xin chào."))
    @Test fun midSentence_false() = assertEquals(false, shouldAutoCapitalize("xin chào"))
    @Test fun afterQuestionAndSpace_true() = assertEquals(true, shouldAutoCapitalize("Gì? "))
    @Test fun afterNewline_true() = assertEquals(true, shouldAutoCapitalize("a\n"))
    @Test fun afterWordAndSpace_false() = assertEquals(false, shouldAutoCapitalize("xin "))
}
