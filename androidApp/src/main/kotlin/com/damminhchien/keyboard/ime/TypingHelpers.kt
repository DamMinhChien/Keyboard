package com.damminhchien.keyboard.ime

/**
 * Giới hạn bước dời con trỏ [delta] (âm là sang trái) trong phạm vi văn bản:
 * không dời quá số ký tự còn lại trước ([availableBefore]) hoặc sau ([availableAfter]) con trỏ.
 */
fun clampCursorDelta(delta: Int, availableBefore: Int, availableAfter: Int): Int = when {
    delta > 0 -> minOf(delta, availableAfter.coerceAtLeast(0))
    delta < 0 -> -minOf(-delta, availableBefore.coerceAtLeast(0))
    else -> 0
}
