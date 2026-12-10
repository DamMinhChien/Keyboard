package com.damminhchien.keyboard.suggest

/**
 * Đưa [word] (dạng trong từ điển) về đúng kiểu hoa/thường người dùng đang gõ ở [typed].
 *
 * - Gõ từ 2 chữ cái trở lên và tất cả đều hoa ("HEL") → viết hoa cả từ.
 * - Từ điển đã có chữ hoa ("I", "I'm", "Monday") → giữ nguyên.
 * - Gõ chữ đầu hoa ("Hel") → viết hoa chữ đầu của từ.
 * - Còn lại giữ nguyên.
 */
fun applyCasePattern(typed: String, word: String): String {
    val letters = typed.filter { it.isLetter() }
    val allCaps = letters.length >= 2 && letters.all { it.isUpperCase() }
    return when {
        allCaps -> word.uppercase()
        word.any { it.isUpperCase() } -> word
        typed.firstOrNull()?.isUpperCase() == true -> word.replaceFirstChar { it.uppercaseChar() }
        else -> word
    }
}
