package com.damminhchien.keyboard.ime

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EnterKeyTest {
    private val text = 0x1
    private val multiLine = 0x20000
    private val noEnterAction = 0x40000000

    @Test fun actionNone_isNewline() = assertEquals(EnterKind.NEWLINE, enterKind(1, text))
    @Test fun actionUnspecified_isNewline() = assertEquals(EnterKind.NEWLINE, enterKind(0, text))
    @Test fun go() = assertEquals(EnterKind.GO, enterKind(2, text))
    @Test fun search() = assertEquals(EnterKind.SEARCH, enterKind(3, text))
    @Test fun send() = assertEquals(EnterKind.SEND, enterKind(4, text))
    @Test fun next() = assertEquals(EnterKind.NEXT, enterKind(5, text))
    @Test fun done() = assertEquals(EnterKind.DONE, enterKind(6, text))
    @Test fun previous_isNext() = assertEquals(EnterKind.NEXT, enterKind(7, text))

    @Test fun multiLine_isNewlineEvenWithAction() =
        assertEquals(EnterKind.NEWLINE, enterKind(3, text or multiLine))

    @Test fun noEnterActionFlag_isNewline() =
        assertEquals(EnterKind.NEWLINE, enterKind(3 or noEnterAction, text))

    @Test fun otherFlagsIgnored() =
        assertEquals(EnterKind.SEARCH, enterKind(3 or 0x10000000, text))

    @Test fun multiLineFlagOnNonTextClass_isIgnored() =
        assertEquals(EnterKind.SEND, enterKind(4, 0x2 or multiLine))

    @Test fun unknownAction_isNewline() = assertEquals(EnterKind.NEWLINE, enterKind(99, text))

    @Test fun editorAction_mapping() {
        assertNull(EnterKind.NEWLINE.editorAction())
        assertEquals(2, EnterKind.GO.editorAction())
        assertEquals(3, EnterKind.SEARCH.editorAction())
        assertEquals(4, EnterKind.SEND.editorAction())
        assertEquals(5, EnterKind.NEXT.editorAction())
        assertEquals(6, EnterKind.DONE.editorAction())
    }
}
