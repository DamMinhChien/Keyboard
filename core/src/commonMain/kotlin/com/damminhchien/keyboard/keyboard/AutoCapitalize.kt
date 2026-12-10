package com.damminhchien.keyboard.keyboard

/** Có nên viết hoa chữ kế tiếp, dựa vào văn bản đứng trước con trỏ. */
fun shouldAutoCapitalize(textBeforeCursor: String): Boolean {
    if (textBeforeCursor.isEmpty()) return true
    if (textBeforeCursor.last() == '\n') return true
    if (textBeforeCursor.last() != ' ') return false
    val trimmed = textBeforeCursor.trimEnd(' ')
    return trimmed.isEmpty() || trimmed.last() in ".!?\n"
}
