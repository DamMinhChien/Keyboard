package com.damminhchien.keyboard.ui.keyboard

import com.damminhchien.keyboard.keyboard.KeyboardPage

sealed interface KeyAction {
    data class Char(val c: kotlin.Char) : KeyAction
    data object Shift : KeyAction
    data object Backspace : KeyAction
    data object Space : KeyAction
    data object Enter : KeyAction
    data class GoPage(val page: KeyboardPage) : KeyAction
    data object ToggleLanguage : KeyAction
    data object OpenSettings : KeyAction
}
