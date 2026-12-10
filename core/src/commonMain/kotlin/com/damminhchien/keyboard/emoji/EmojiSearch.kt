package com.damminhchien.keyboard.emoji

private val FOLD_MAP: Map<Char, Char> = buildMap {
    fun add(base: Char, chars: String) = chars.forEach { put(it, base) }
    add('a', "àáảãạăằắẳẵặâầấẩẫậ")
    add('e', "èéẻẽẹêềếểễệ")
    add('i', "ìíỉĩị")
    add('o', "òóỏõọôồốổỗộơờớởỡợ")
    add('u', "ùúủũụưừứửữự")
    add('y', "ỳýỷỹỵ")
    add('d', "đ")
}

/** Dấu kết hợp (dạng tổ hợp NFD) và bộ chọn biến thể emoji. */
private fun Char.isIgnorable(): Boolean = this in '̀'..'ͯ' || this == '️'

/** Chữ thường, bỏ dấu tiếng Việt, đ thành d. Dùng để so khớp khi gõ không dấu. */
fun foldVietnamese(text: String): String {
    val sb = StringBuilder(text.length)
    for (ch in text.lowercase()) {
        if (ch.isIgnorable()) continue
        sb.append(FOLD_MAP[ch] ?: ch)
    }
    return sb.toString()
}

/**
 * Tìm emoji trong [candidates] theo từ khóa tiếng Việt, không phân biệt dấu và hoa thường.
 * Mỗi từ trong [query] phải khớp đầu một từ khóa (hoặc nằm trong từ khóa, xếp sau).
 * Khớp với tên chính xếp trước, giữ nguyên thứ tự gốc khi bằng điểm. Tối đa [max] kết quả.
 */
fun searchEmoji(query: String, candidates: List<String>, max: Int = 60): List<String> {
    val tokens = foldVietnamese(query).split(' ').filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return emptyList()
    val scored = ArrayList<Pair<String, Int>>()
    for (emoji in candidates) {
        val phrases = EmojiKeywords.foldedPhrases(emoji) ?: continue
        var total = 0
        var ok = true
        for (token in tokens) {
            val s = tokenScore(token, phrases)
            if (s < 0) { ok = false; break }
            total += s
        }
        if (ok) scored += emoji to total
    }
    return scored.sortedBy { it.second }.take(max).map { it.first }
}

/** 0: khớp đầu từ của tên chính; 1: khớp đầu từ của từ khóa khác; 2: nằm trong từ; -1: không khớp. */
private fun tokenScore(token: String, phrases: List<List<String>>): Int {
    val best = phrases.withIndex().minOfOrNull { (index, words) -> phraseScore(token, words, index) } ?: NO_MATCH
    return if (best == NO_MATCH) -1 else best
}

private const val NO_MATCH = Int.MAX_VALUE

private fun phraseScore(token: String, words: List<String>, index: Int): Int = when {
    words.any { it.startsWith(token) } -> if (index == 0) 0 else 1
    words.any { it.contains(token) } -> 2
    else -> NO_MATCH
}
