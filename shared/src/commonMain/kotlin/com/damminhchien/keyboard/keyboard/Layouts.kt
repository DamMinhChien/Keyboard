package com.damminhchien.keyboard.keyboard

object Layouts {
    private fun letterRow(chars: String, hints: String): List<Key> =
        chars.mapIndexed { i, c -> Key.Letter(c, hints.getOrNull(i)) }

    private fun plainRow(chars: String): List<Key> = chars.map { Key.Letter(it) }

    val numberRow: List<Key> = plainRow("1234567890")

    private val bottomLetters: List<Key> =
        listOf(Key.Symbols, Key.Comma, Key.Language, Key.Space, Key.Period, Key.Enter)

    private val bottomSymbols: List<Key> =
        listOf(Key.Letters, Key.Comma, Key.Language, Key.Space, Key.Period, Key.Enter)

    val letters: List<List<Key>> = listOf(
        letterRow("qwertyuiop", "1234567890"),
        letterRow("asdfghjkl", "@#$%&-+()"),
        listOf(Key.Shift) + letterRow("zxcvbnm", "*\"':;!?") + Key.Backspace,
        bottomLetters,
    )

    val symbols1: List<List<Key>> = listOf(
        plainRow("1234567890"),
        plainRow("@#$%&-+()"),
        listOf<Key>(Key.More) + plainRow("*\"':;!?") + Key.Backspace,
        bottomSymbols,
    )

    val symbols2: List<List<Key>> = listOf(
        plainRow("~`|•√π÷×¶∆"),
        plainRow("£¢€¥^°={}"),
        listOf<Key>(Key.More) + plainRow("\\©®™✓[]") + Key.Backspace,
        bottomSymbols,
    )
}
