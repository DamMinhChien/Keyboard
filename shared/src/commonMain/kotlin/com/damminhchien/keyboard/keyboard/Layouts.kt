package com.damminhchien.keyboard.keyboard

/** Các hàng phím của bàn phím: hàng chữ theo bố cục và hai trang ký tự. */
object Layouts {
    /** Hàng phím chữ; ký tự thứ i nhận gợi ý thứ i (thiếu gợi ý thì để null). */
    private fun letterRow(chars: String, hints: String): List<Key> =
        chars.mapIndexed { i, c -> Key.Letter(c, hints.getOrNull(i)) }

    private fun plainRow(chars: String): List<Key> = chars.map { Key.Letter(it) }

    val numberRow: List<Key> = plainRow("1234567890")

    private const val ROW1_HINTS = "1234567890"
    private const val ROW2_HINTS = "@#$%&-+()"
    private const val ROW3_HINTS = "*\"':;!?"

    private val bottomLetters: List<Key> =
        listOf(Key.Symbols, Key.Comma, Key.Language, Key.Space, Key.Period, Key.Enter)

    private val bottomSymbols: List<Key> =
        listOf(Key.Letters, Key.Comma, Key.Letter('_'), Key.Space, Key.Letter('/'), Key.Period, Key.Enter)

    /** Ba hàng chữ (hàng 3 có Shift và Backspace) cộng hàng dưới cùng. */
    private fun letterRows(row1: String, row2: String, row3: String): List<List<Key>> = listOf(
        letterRow(row1, ROW1_HINTS),
        letterRow(row2, ROW2_HINTS),
        listOf<Key>(Key.Shift) + letterRow(row3, ROW3_HINTS) + Key.Backspace,
        bottomLetters,
    )

    private val qwerty = letterRows("qwertyuiop", "asdfghjkl", "zxcvbnm")
    private val azerty = letterRows("azertyuiop", "qsdfghjklm", "wxcvbn'")
    private val dvorak = letterRows("',.pyfgcrl", "aoeuidhtns", "qjkxbmwvz")

    /** Bốn hàng của trang chữ theo bố cục đã chọn. */
    fun letters(layout: KeyboardLayoutType): List<List<Key>> = when (layout) {
        KeyboardLayoutType.QWERTY -> qwerty
        KeyboardLayoutType.AZERTY -> azerty
        KeyboardLayoutType.DVORAK -> dvorak
    }

    /** Hàng 3 của trang ký tự: More, các ký tự, Backspace. */
    private fun symbolRow3(chars: String): List<Key> =
        listOf<Key>(Key.More) + plainRow(chars) + Key.Backspace

    private const val MATH_ROW = "~`|•√π÷×¶∆" // ~`|•√π÷×¶∆
    private const val CURRENCY_ROW = "£€¥¢^°={}\\" // £€¥¢^°={}\

    private val symbols1WithNumberRow = listOf(
        plainRow(MATH_ROW),
        plainRow("@#₫%&-+()"), // ₫ là đồng Việt Nam
        symbolRow3("*\"':;!?"),
        bottomSymbols,
    )

    private val symbols1WithoutNumberRow = listOf(
        plainRow("1234567890"),
        plainRow("@#₫%&-+()"),
        symbolRow3("*\"':;!?"),
        bottomSymbols,
    )

    private val symbols2WithNumberRow = listOf(
        plainRow(CURRENCY_ROW),
        plainRow("©®™✓[]<>§"), // ©®™✓[]<>§
        symbolRow3("¿¡«»‰…¬"), // ¿¡«»‰…¬
        bottomSymbols,
    )

    private val symbols2WithoutNumberRow = listOf(
        plainRow(MATH_ROW),
        plainRow(CURRENCY_ROW),
        symbolRow3("©®™✓[]<>"), // ©®™✓[]<>
        bottomSymbols,
    )

    /**
     * Bốn hàng của trang ký tự [page] (SYMBOLS1 hoặc SYMBOLS2).
     * Khi hàng số đang hiện ở trên ([numberRowShown]) thì trang không lặp lại chữ số.
     */
    fun symbols(page: KeyboardPage, numberRowShown: Boolean): List<List<Key>> {
        require(page != KeyboardPage.LETTERS) { "Trang chữ không có hàng ký tự" }
        return when (page) {
            KeyboardPage.SYMBOLS1 -> if (numberRowShown) symbols1WithNumberRow else symbols1WithoutNumberRow
            KeyboardPage.SYMBOLS2 -> if (numberRowShown) symbols2WithNumberRow else symbols2WithoutNumberRow
            KeyboardPage.LETTERS -> error("Không tới được")
        }
    }
}
