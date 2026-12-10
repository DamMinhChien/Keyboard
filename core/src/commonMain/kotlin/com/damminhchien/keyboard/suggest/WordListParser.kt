package com.damminhchien.keyboard.suggest

private val WORD_PATTERN = Regex("^[A-Za-z][A-Za-z']*$")
private val WHITESPACE = Regex("\\s+")

/**
 * Đọc danh sách từ dạng văn bản: mỗi dòng một từ, sau đó (tuỳ chọn) khoảng trắng và tần suất nguyên dương.
 * Dòng chỉ có từ thì tần suất là 1. Bỏ qua dòng trống, dòng chú thích `#` và dòng sai định dạng; không ném lỗi.
 */
fun parseWordList(text: String): List<WordEntry> {
    val result = mutableListOf<WordEntry>()
    for (rawLine in text.lines()) {
        val line = rawLine.trim()
        if (line.isEmpty() || line.startsWith("#")) continue
        val parts = line.split(WHITESPACE)
        val word = parts[0]
        if (!WORD_PATTERN.matches(word)) continue
        val frequency = when (parts.size) {
            1 -> 1
            2 -> parts[1].toIntOrNull() ?: continue
            else -> continue
        }
        if (frequency < 1) continue
        result += WordEntry(word, frequency)
    }
    return result
}
