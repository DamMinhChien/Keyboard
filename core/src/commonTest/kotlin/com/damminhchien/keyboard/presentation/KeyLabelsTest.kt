package com.damminhchien.keyboard.presentation

import com.damminhchien.keyboard.ime.EnterKind
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.Key
import com.damminhchien.keyboard.keyboard.ShiftState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class KeyLabelsTest {
    @Test fun enter_newlineShowsReturnGlyph() = assertEquals(EnterDisplay("↵", null), enterDisplay(EnterKind.NEWLINE))
    @Test fun enter_searchUsesIcon() = assertEquals(EnterIcon.SEARCH, enterDisplay(EnterKind.SEARCH).icon)
    @Test fun enter_sendUsesIcon() = assertEquals(EnterIcon.SEND, enterDisplay(EnterKind.SEND).icon)
    @Test fun enter_goNextUseWord_doneUsesGlyph() {
        assertEquals(EnterWord.GO, enterDisplay(EnterKind.GO).word)
        assertEquals(EnterWord.NEXT, enterDisplay(EnterKind.NEXT).word)
        assertEquals("✓", enterDisplay(EnterKind.DONE).text)
    }

    @Test fun enter_everyKindHasExactlyOneOfTextOrIcon() {
        EnterKind.entries.forEach {
            val d = enterDisplay(it)
            assertEquals(1, listOfNotNull(d.text, d.icon, d.word).size, "Thiếu hoặc thừa nhãn cho $it")
        }
    }

    @Test fun shift_threeDistinctStates() {
        val off = shiftDisplay(ShiftState.OFF)
        val once = shiftDisplay(ShiftState.ONCE)
        val caps = shiftDisplay(ShiftState.CAPS)
        assertFalse(off.highlighted)
        assertFalse(off.underline)
        assertTrue(once.highlighted)
        assertFalse(once.underline)
        assertTrue(caps.highlighted)
        assertTrue(caps.underline)
        assertNotEquals(once, caps)
        assertNotEquals(off, once)
    }

    @Test fun preview_onlyForLettersAndPunctuation() {
        assertTrue(showsPreview(Key.Letter('a')))
        assertTrue(showsPreview(Key.Comma))
        assertTrue(showsPreview(Key.Period))
        listOf(Key.Shift, Key.Backspace, Key.Enter, Key.Space, Key.Symbols, Key.Letters, Key.More, Key.Language)
            .forEach { assertFalse(showsPreview(it), "Không được phóng to $it") }
    }

    @Test fun voiceLanguageLabel() {
        assertEquals("English", voiceLanguageLabel(InputMode.ENGLISH))
        assertEquals("Tiếng Việt", voiceLanguageLabel(InputMode.TELEX))
        assertEquals("Tiếng Việt", voiceLanguageLabel(InputMode.VNI))
    }

    @Test fun toolbarHasSevenItems() = assertEquals(7, ToolbarItem.entries.size)

    @Test fun toolbarActions() {
        assertEquals(KeyAction.OpenPanel(KeyboardPanel.SETTINGS), toolbarAction(ToolbarItem.SETTINGS))
        assertEquals(KeyAction.OpenPanel(KeyboardPanel.EDIT), toolbarAction(ToolbarItem.EDIT))
        assertEquals(KeyAction.OpenPanel(KeyboardPanel.CLIPBOARD), toolbarAction(ToolbarItem.CLIPBOARD))
        assertEquals(KeyAction.OpenPanel(KeyboardPanel.VOICE), toolbarAction(ToolbarItem.VOICE))
        assertEquals(KeyAction.OpenPanel(KeyboardPanel.EMOJI), toolbarAction(ToolbarItem.EMOJI))
        assertEquals(KeyAction.OpenThemes, toolbarAction(ToolbarItem.THEMES))
    }

    @Test fun toolbarOneHandedCyclesMode() {
        val action = toolbarAction(ToolbarItem.ONE_HANDED) as KeyAction.ChangeSettings
        val s0 = com.damminhchien.keyboard.settings.KeyboardSettings()
        val s1 = action.transform(s0)
        assertEquals(com.damminhchien.keyboard.settings.OneHandedMode.RIGHT, s1.oneHandedMode)
    }
}
