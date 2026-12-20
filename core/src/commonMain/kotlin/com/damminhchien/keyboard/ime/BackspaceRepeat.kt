package com.damminhchien.keyboard.ime

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Nhịp xoá lặp khi giữ Backspace: lúc đầu xoá từng ký tự, giữ lâu thì xoá cả từ. */
object BackspaceRepeat {
    enum class Unit { CHAR, WORD }

    const val FIRST_DELAY_MS = 400L
    const val REPEAT_DELAY_MS = 50L
    val FIRST_DELAY = 400.milliseconds
    val REPEAT_DELAY = 50.milliseconds

    /** Từ lần lặp thứ này (đếm từ 0) trở đi xoá theo từ. */
    const val WORD_AFTER_REPEATS = 10

    /** Chờ bao lâu trước lần lặp thứ [repeatIndex] (đếm từ 0). */
    fun delayMillis(repeatIndex: Int): Long = if (repeatIndex <= 0) FIRST_DELAY_MS else REPEAT_DELAY_MS

    fun delayDuration(repeatIndex: Int): Duration = if (repeatIndex <= 0) FIRST_DELAY else REPEAT_DELAY

    fun unitFor(repeatIndex: Int): Unit = if (repeatIndex >= WORD_AFTER_REPEATS) Unit.WORD else Unit.CHAR
}

/**
 * Số ký tự (đơn vị UTF-16) cần xoá để bỏ từ gần con trỏ nhất: khoảng trắng cuối rồi cả từ.
 * Từ là chuỗi liền không có khoảng trắng; vì chỉ dừng ở khoảng trắng (thuộc BMP)
 * nên không bao giờ cắt giữa cặp thay thế của emoji.
 */
fun wordDeleteLength(textBefore: String): Int {
    var i = textBefore.length
    while (i > 0 && textBefore[i - 1].isWhitespace()) i--
    while (i > 0 && !textBefore[i - 1].isWhitespace()) i--
    // Phòng hờ: nếu điểm dừng nằm giữa một cặp thay thế thì lùi thêm một đơn vị.
    if (i > 0 && i < textBefore.length &&
        textBefore[i - 1].isHighSurrogate() && textBefore[i].isLowSurrogate()
    ) i--
    return textBefore.length - i
}
