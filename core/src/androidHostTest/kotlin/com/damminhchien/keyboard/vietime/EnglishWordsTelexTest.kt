package com.damminhchien.keyboard.vietime

import com.damminhchien.keyboard.ime.Composer
import com.damminhchien.keyboard.ime.InputMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Gõ 2.000 từ tiếng Anh thông dụng nhất qua Telex (bật kiểm tra chính tả, là mặc định) và liệt kê từ ra sai.
 * Các từ đang sai nằm trong `english_telex_wrong.csv` (mỗi dòng `từ gõ,chữ hiện ra`). Test fail khi danh sách
 * này thay đổi: có từ mới bị sai, hoặc có từ đã được sửa (khi đó xóa dòng tương ứng khỏi file).
 */
class EnglishWordsTelexTest {
    private fun resourceLines(name: String): List<String> = javaClass.getResource("/$name")!!
        .readText()
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .toList()

    private fun typed(word: String): String =
        Composer(InputMode.TELEX).also { composer -> word.forEach(composer::append) }.display

    @Test fun tuTiengAnhRaSaiKhopVoiDanhSachDaBiet() {
        val words = resourceLines("english_top_2000.txt")
        assertEquals(2000, words.size)

        val actual = words.mapNotNull { word ->
            val shown = typed(word)
            if (shown == word) null else "$word,$shown"
        }
        println("${actual.size}/${words.size} từ ra sai:\n${actual.joinToString("\n")}")

        val known = resourceLines("english_telex_wrong.csv")
        val newlyWrong = actual - known.toSet()
        val noLongerWrong = known - actual.toSet()
        assertTrue(
            newlyWrong.isEmpty() && noLongerWrong.isEmpty(),
            "Mới bị sai: $newlyWrong\nKhông còn sai như đã ghi: $noLongerWrong",
        )
    }
}
