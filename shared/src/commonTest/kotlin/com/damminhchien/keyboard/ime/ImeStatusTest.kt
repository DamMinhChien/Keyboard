package com.damminhchien.keyboard.ime

import kotlin.test.Test
import kotlin.test.assertEquals

class ImeStatusTest {
    private val mine = "com.damminhchien.keyboard/.ime.KeyboardService"
    private val gboard = "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME"

    @Test fun notEnabled_isNotReady() =
        assertEquals(false, computeImeStatus(listOf(gboard), gboard, mine).ready)

    @Test fun enabledButNotDefault_isNotReady() {
        val s = computeImeStatus(listOf(gboard, mine), gboard, mine)
        assertEquals(true, s.enabled)
        assertEquals(false, s.selected)
        assertEquals(false, s.ready)
    }

    @Test fun enabledAndDefault_isReady() =
        assertEquals(true, computeImeStatus(listOf(gboard, mine), mine, mine).ready)

    @Test fun defaultIdNull_isNotReady() =
        assertEquals(false, computeImeStatus(listOf(mine), null, mine).ready)
}
