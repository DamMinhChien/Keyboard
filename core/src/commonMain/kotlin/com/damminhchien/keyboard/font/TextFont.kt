package com.damminhchien.keyboard.font

/**
 * Kiểu phông chữ dạng Unicode: đổi chữ cái và số ASCII sang ký tự tương ứng (đậm, nghiêng, bong bóng...).
 * Chữ Việt có dấu được tách thành chữ gốc cộng dấu rời nên vẫn đổi kiểu được; ký tự khác giữ nguyên.
 */
class TextFont internal constructor(
    val id: String,
    val name: String,
    private val table: List<String>?,
    private val suffix: String,
) {
    fun apply(text: String): String {
        if (table == null && suffix.isEmpty()) return text
        val sb = StringBuilder(text.length * 2)
        for (c in text) {
            val decomposed = VIETNAMESE_DECOMPOSITION[c]
            if (decomposed != null) {
                appendStyled(sb, decomposed[0])
                sb.append(decomposed, 1, decomposed.length)
            } else {
                appendStyled(sb, c)
            }
        }
        return sb.toString()
    }

    private fun appendStyled(sb: StringBuilder, c: Char) {
        val index = when (c) {
            in 'A'..'Z' -> c - 'A'
            in 'a'..'z' -> 26 + (c - 'a')
            in '0'..'9' -> 52 + (c - '0')
            else -> -1
        }
        if (index < 0) {
            sb.append(c)
            return
        }
        sb.append(table?.get(index) ?: c.toString())
        if (suffix.isNotEmpty()) sb.append(suffix)
    }
}

object TextFonts {
    const val NORMAL_ID = "normal"

    val normal = TextFont(NORMAL_ID, "Bình thường", null, "")

    val all: List<TextFont> = listOf(normal) +
        FONT_DEFS.map { (id, name, def) -> TextFont(id, name, def.first, def.second) }

    fun byId(id: String): TextFont = all.firstOrNull { it.id == id } ?: normal
}
