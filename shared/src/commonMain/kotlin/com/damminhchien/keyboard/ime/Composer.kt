package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.vietime.Telex
import com.damminhchien.keyboard.vietime.VNI

/** Giữ chuỗi phím thô của từ đang gõ và cho ra dạng đã bỏ dấu. */
class Composer(var mode: InputMode) {
    private val raw = StringBuilder()

    val isComposing: Boolean get() = raw.isNotEmpty()

    val display: String
        get() {
            if (raw.isEmpty()) return ""
            val s = raw.toString()
            return runCatching {
                when (mode) {
                    InputMode.TELEX -> Telex.telexToVietnamese(s)
                    InputMode.VNI -> VNI.VNIToVietnamese(s)
                    InputMode.ENGLISH -> s
                }
            }.getOrDefault(s).ifEmpty { s }
        }

    fun accepts(c: Char): Boolean = when (mode) {
        InputMode.ENGLISH -> false
        InputMode.TELEX -> c.isAsciiLetter()
        InputMode.VNI -> c.isAsciiLetter() || (c in '0'..'9' && raw.isNotEmpty())
    }

    fun append(c: Char) {
        require(accepts(c)) { "Ký tự không được nhận: $c" }
        raw.append(c)
    }

    /** Bỏ ký tự thô cuối cho tới khi chữ hiển thị ngắn đi (hoặc hết). False nếu đang rỗng. */
    fun backspace(): Boolean {
        if (raw.isEmpty()) return false
        val before = display.length
        do {
            raw.deleteAt(raw.length - 1)
        } while (raw.isNotEmpty() && display.length >= before)
        return true
    }

    fun take(): String = display.also { clear() }

    fun clear() {
        raw.clear()
    }

    private fun Char.isAsciiLetter() = this in 'a'..'z' || this in 'A'..'Z'
}
