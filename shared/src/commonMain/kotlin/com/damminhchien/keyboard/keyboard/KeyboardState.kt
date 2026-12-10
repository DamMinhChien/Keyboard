package com.damminhchien.keyboard.keyboard

enum class ShiftState { OFF, ONCE, CAPS }

enum class KeyboardPage { LETTERS, SYMBOLS1, SYMBOLS2 }

data class KeyboardState(
    val shift: ShiftState = ShiftState.OFF,
    val page: KeyboardPage = KeyboardPage.LETTERS,
) {
    fun tapShift(doubleTap: Boolean): KeyboardState = copy(
        shift = when (shift) {
            ShiftState.CAPS -> ShiftState.OFF
            ShiftState.OFF, ShiftState.ONCE ->
                if (doubleTap) ShiftState.CAPS else if (shift == ShiftState.OFF) ShiftState.ONCE else ShiftState.OFF
        },
    )

    fun afterLetter(): KeyboardState =
        if (shift == ShiftState.ONCE) copy(shift = ShiftState.OFF) else this

    fun withPage(p: KeyboardPage): KeyboardState = copy(page = p)
}
