package com.damminhchien.keyboard.util

/**
 * Mã hóa danh sách chuỗi thành một chuỗi để lưu cài đặt.
 * Mỗi mục là "<độ dài>:<nội dung>" (độ dài tính theo ký tự UTF-16), nối liền nhau,
 * nên nội dung chứa dấu hai chấm, chữ số hay xuống dòng vẫn giải mã đúng.
 */
object ListCodec {

    fun encode(items: List<String>): String = items.joinToString(separator = "") { "${it.length}:$it" }

    /** Không bao giờ ném lỗi: gặp đoạn hỏng thì dừng và trả phần đã đọc được. */
    fun decode(encoded: String?): List<String> {
        if (encoded.isNullOrEmpty()) return emptyList()
        val result = mutableListOf<String>()
        var pos = 0
        while (pos < encoded.length) {
            val colon = encoded.indexOf(':', startIndex = pos)
            if (colon <= pos) break
            val lengthText = encoded.substring(pos, colon)
            if (!lengthText.all { it in '0'..'9' }) break
            val length = lengthText.toIntOrNull() ?: break
            val start = colon + 1
            if (length > encoded.length - start) break
            result.add(encoded.substring(start, start + length))
            pos = start + length
        }
        return result
    }
}
