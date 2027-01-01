package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.vietime.ENGLISH_KEPT_AS_TYPED
import com.damminhchien.keyboard.vietime.Telex
import com.damminhchien.keyboard.vietime.VNI
import com.damminhchien.keyboard.vietime.isPlausibleSyllable

private fun isKeptEnglish(mode: InputMode, s: String) =
    mode == InputMode.TELEX && s.lowercase() in ENGLISH_KEPT_AS_TYPED

/** Giữ chuỗi phím thô của từ đang gõ và cho ra dạng đã bỏ dấu. */
class Composer(var mode: InputMode) {
    private val raw = StringBuilder()

    val isComposing: Boolean get() = raw.isNotEmpty()

    /** Đã xóa lùi trong một từ tiếng Anh được giữ nguyên: phần còn lại vẫn là chữ thường. */
    private var literal = false

    val display: String get() = if (literal) raw.toString() else displayOf(raw.toString())

    /** Bật thì từ không phải âm tiết tiếng Việt ("android", "text") được giữ nguyên chữ đã gõ, không bỏ dấu. */
    var strict: Boolean = true

    private fun convert(s: String): String = runCatching {
        when (mode) {
            InputMode.TELEX -> Telex.telexToVietnamese(s)
            InputMode.VNI -> VNI.VNIToVietnamese(s)
            InputMode.ENGLISH -> s
        }
    }.getOrDefault(s).ifEmpty { s }

    private fun displayOf(s: String): String {
        if (s.isEmpty()) return ""
        if (strict && isKeptEnglish(mode, s)) return s
        val undo = undoIndex(s)
        // Đã hủy dấu thì phần gõ sau là chữ thường: "serrver" -> "server", "gooogle" -> "google".
        if (undo >= 0) return convert(s.substring(0, undo + 1)) + s.substring(undo + 1)
        val converted = convert(s)
        return if (!strict || isPlausibleSyllable(converted)) converted else s
    }

    /**
     * Vị trí lần gõ lặp phím đầu tiên để hủy dấu của một âm tiết đang hợp lệ, -1 nếu không có: "pus" hiện "pú",
     * gõ thêm `s` thì hủy dấu thành "pus", rồi gõ `h` ra "push" (không phải "puss", "pussh"). Tương tự với mũ và móc:
     * "goo" hiện "gô", gõ thêm `o` thành "goo", rồi "gle" ra "google" (không phải "gooogle"). Lặp phím mà trước đó
     * chưa hề hiện dấu ("class", "stress") thì không tính: những từ này vẫn giữ nguyên chữ đã gõ.
     */
    private fun undoIndex(s: String): Int {
        if (mode != InputMode.TELEX) return -1
        return s.indices.firstOrNull { j ->
            val key = s[j].lowercaseChar()
            val before = s.substring(0, j)
            if (!isUndoKey(before, key)) return@firstOrNull false
            val shown = convert(before)
            shown != before && isPlausibleSyllable(shown)
        } ?: -1
    }

    /** [key] gõ sau [before] có phải là lần lặp dùng để hủy dấu không. */
    private fun isUndoKey(before: String, key: Char): Boolean = when {
        // Phím thanh và `w`: một lần đã ra dấu, lần thứ hai hủy.
        key in Telex.TONES || key == 'w' -> {
            val firstVowel = before.indexOfFirst { it.lowercaseChar() in VOWEL_LETTERS }
            val earlier = if (firstVowel < 0) 0 else before.drop(firstVowel).count { it.lowercaseChar() == key }
            earlier == 1
        }
        // â, ê, ô: hai lần liền mới ra mũ, lần thứ ba liền đó hủy.
        key in CIRCUMFLEX_KEYS -> before.length >= 2 && before.takeLast(2).all { it.lowercaseChar() == key }
        else -> false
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
        if (literal || (strict && isKeptEnglish(mode, raw.toString()))) {
            raw.deleteAt(raw.length - 1)
            literal = raw.isNotEmpty()
            return true
        }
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
        clear()
        raw.append(text)
    }

    fun take(): String = display.also { clear() }

    fun clear() {
        raw.clear()
        literal = false
    }

    private fun Char.isAsciiLetter() = this in 'a'..'z' || this in 'A'..'Z'

    private companion object {
        const val VOWEL_LETTERS = "aeiouy"
        const val CIRCUMFLEX_KEYS = "aeo"
    }
}
