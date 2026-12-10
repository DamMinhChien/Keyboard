package com.damminhchien.keyboard.keyboard

sealed interface Key {
    data class Letter(val char: Char, val hint: Char? = null) : Key
    data object Shift : Key
    data object Backspace : Key
    /** Chuyển sang trang số/ký tự (?123). */
    data object Symbols : Key
    /** Từ trang ký tự về chữ (ABC). */
    data object Letters : Key
    /** Chuyển giữa hai trang ký tự. */
    data object More : Key
    data object Comma : Key
    data object Language : Key
    data object Space : Key
    data object Period : Key
    data object Enter : Key
}
