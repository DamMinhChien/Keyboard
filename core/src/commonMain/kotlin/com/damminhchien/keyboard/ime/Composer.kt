package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.vietime.Telex
import com.damminhchien.keyboard.vietime.VNI
import com.damminhchien.keyboard.vietime.isPlausibleSyllable

/** Giữ chuỗi phím thô của từ đang gõ và cho ra dạng đã bỏ dấu. */
class Composer(var mode: InputMode) {
    private val raw = StringBuilder()

    val isComposing: Boolean get() = raw.isNotEmpty()

    val display: String get() = displayOf(raw.toString())

    /** Bật thì từ không phải âm tiết tiếng Việt ("android", "text") được giữ nguyên chữ đã gõ, không bỏ dấu. */
    var strict: Boolean = true

    private fun displayOf(s: String): String {
        if (s.isEmpty()) return ""
        val converted = runCatching {
            when (mode) {
                InputMode.TELEX -> Telex.telexToVietnamese(s)
                InputMode.VNI -> VNI.VNIToVietnamese(s)
                InputMode.ENGLISH -> s
            }
        }.getOrDefault(s).ifEmpty { s }
        return if (strict && !isPlausibleSyllable(converted)) s else converted
    }

    fun accepts(c: Char): Boolean = when (mode) {
        // Tiếng Anh cũng ghép từ (để gợi ý/gõ vuốt thay được cả từ); dấu nháy chỉ ghép khi đã có chữ: "don't".
        InputMode.ENGLISH -> c.isAsciiLetter() || (c == '\'' && raw.isNotEmpty())
        InputMode.TELEX -> c.isAsciiLetter()
        InputMode.VNI -> c.isAsciiLetter() || (c in '0'..'9' && raw.isNotEmpty())
    }

    fun append(c: Char) {
        require(accepts(c)) { "Ký tự không được nhận: $c" }
        raw.append(c)
    }

    /**
     * Xóa một chữ hiển thị: ưu tiên bỏ ký tự thô (từ cuối về đầu) cho ra đúng chữ hiển thị bớt một ký tự,
     * để "toans" -> "toá"; không có thì bỏ dần tới khi chữ ngắn đi. False nếu đang rỗng.
     */
    fun backspace(): Boolean {
        if (raw.isEmpty()) return false
        val current = display
        val target = current.dropLast(1)
        val original = raw.toString()
        for (i in original.indices.reversed()) {
            val candidate = StringBuilder(original).deleteAt(i).toString()
            if (displayOf(candidate) == target) {
                raw.setLength(0)
                raw.append(candidate)
                return true
            }
        }
        do {
            raw.deleteAt(raw.length - 1)
        } while (raw.isNotEmpty() && display.length >= current.length)
        return true
    }

    /**
     * Nhặt lại từ [word] đã có sẵn trong ô nhập (con trỏ ở cuối từ) khi gõ phím bỏ dấu [c], ví dụ "chao" + `f` -> "chào".
     * Chỉ nhận từ toàn chữ cái ASCII (chưa dấu) và chỉ khi [c] thật sự biến đổi từ; ngược lại trả false và không đổi gì.
     */
    fun resume(word: String, c: Char): Boolean {
        if (isComposing || mode == InputMode.ENGLISH || word.isEmpty() || !word.all { it.isAsciiLetter() }) return false
        raw.append(word)
        val accepted = accepts(c)
        if (accepted) raw.append(c)
        val combined = word + c
        if (!accepted || displayOf(combined) == combined) {
            raw.clear()
            return false
        }
        return true
    }

    /** Thay cả từ đang ghép (gợi ý, gõ vuốt). Chỉ dùng cho tiếng Anh, nơi chữ hiển thị chính là chuỗi thô. */
    fun setText(text: String) {
        raw.setLength(0)
        raw.append(text)
    }

    fun take(): String = display.also { clear() }

    fun clear() {
        raw.clear()
    }

    private fun Char.isAsciiLetter() = this in 'a'..'z' || this in 'A'..'Z'
}
