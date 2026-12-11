package com.damminhchien.keyboard.update

import kotlin.test.Test
import kotlin.test.assertEquals

class ReleaseNotesTest {
    @Test
    fun `ghi chú tự sinh chỉ có chú thích và Full Changelog thì rỗng`() {
        val raw = """
            <!-- Release notes generated using configuration in .github/release.yml at v1.0.5 -->


            **Full Changelog**: https://github.com/DamMinhChien/Keyboard/compare/v1.0.4...v1.0.5
        """.trimIndent()
        assertEquals("", cleanReleaseNotes(raw))
    }

    @Test
    fun `danh sách pull request được rút gọn thành gạch đầu dòng sạch`() {
        val raw = """
            ## What's Changed
            ### Bug fixes
            * fix: sửa lỗi **gõ** nhanh by @DamMinhChien in https://github.com/DamMinhChien/Keyboard/pull/12
            * feat: thêm [chủ đề](https://x.vn) mới in https://github.com/DamMinhChien/Keyboard/pull/13

            **Full Changelog**: https://github.com/DamMinhChien/Keyboard/compare/v1.0.4...v1.0.5
        """.trimIndent()
        val expected = """
            Bug fixes
            • fix: sửa lỗi gõ nhanh
            • feat: thêm chủ đề mới
        """.trimIndent()
        assertEquals(expected, cleanReleaseNotes(raw))
    }

    @Test
    fun `ghi chú viết tay giữ nguyên nội dung và đổi gạch đầu dòng`() {
        val raw = """
            Có gì mới:
            - Sửa lỗi `Telex`
            - Thêm font



            Cảm ơn bạn!
        """.trimIndent().replace("\n", "\r\n")
        val expected = """
            Có gì mới:
            • Sửa lỗi Telex
            • Thêm font

            Cảm ơn bạn!
        """.trimIndent()
        assertEquals(expected, cleanReleaseNotes(raw))
    }

    @Test
    fun `bỏ mục người đóng góp mới và chuỗi rỗng không lỗi`() {
        val raw = """
            ## New Contributors
            * @a made their first contribution in https://github.com/x/y/pull/1
            * Thêm A
        """.trimIndent()
        assertEquals("• Thêm A", cleanReleaseNotes(raw))
        assertEquals("", cleanReleaseNotes(""))
    }
}
