package com.damminhchien.keyboard.suggest

/**
 * Gợi ý cho từ đang gõ [typed], tối đa [limit] từ, không trùng nhau khi bỏ qua hoa/thường.
 *
 * Thứ tự: từ hoàn thành tốt nhất, rồi chính từ đang gõ (nếu khác từ tốt nhất), rồi các từ hoàn thành còn lại.
 * Mọi từ lấy từ từ điển đều được đưa về kiểu hoa/thường của [typed] bằng [applyCasePattern].
 */
fun suggestionsFor(typed: String, dictionary: WordDictionary, limit: Int = 3): List<String> {
    if (typed.isBlank() || limit <= 0) return emptyList()
    val completions = dictionary.completions(typed, limit + 2)
        .map { applyCasePattern(typed, it.word) }
    if (completions.isEmpty()) return listOf(typed)

    val result = mutableListOf<String>()
    fun add(word: String) {
        if (result.size < limit && result.none { it.equals(word, ignoreCase = true) }) result += word
    }
    add(completions.first())
    add(typed)
    completions.drop(1).forEach(::add)
    return result
}
