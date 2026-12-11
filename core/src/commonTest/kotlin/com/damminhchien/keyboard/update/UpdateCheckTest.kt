package com.damminhchien.keyboard.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdateCheckTest {
    @Test
    fun `tag có tiền tố v vẫn so sánh đúng`() {
        assertTrue(isNewerVersion("v1.0.1", "1.0.0"))
        assertFalse(isNewerVersion("v1.0.0", "1.0.0"))
    }

    @Test
    fun `so sánh theo số chứ không theo chữ`() {
        assertTrue(isNewerVersion("1.10.0", "1.9.0"))
        assertTrue(isNewerVersion("2.0", "1.9.9"))
    }

    @Test
    fun `thiếu thành phần coi như 0`() {
        assertFalse(isNewerVersion("1.0", "1.0.0"))
        assertTrue(isNewerVersion("1.0.1", "1.0"))
    }

    @Test
    fun `bản cũ hơn hoặc tag không hiểu được thì không báo mới`() {
        assertFalse(isNewerVersion("0.9.0", "1.0.0"))
        assertFalse(isNewerVersion("nightly", "1.0.0"))
        assertFalse(isNewerVersion("", "1.0.0"))
    }

    @Test
    fun `bản tiền phát hành không báo khi cùng số phiên bản`() {
        assertFalse(isNewerVersion("1.0.0-beta.1", "1.0.0"))
        assertTrue(isNewerVersion("1.1.0-rc1", "1.0.0"))
    }

    @Test
    fun `đọc bản phát hành từ JSON của GitHub`() {
        val json = """
            {"tag_name":"v1.2.0","html_url":"https://github.com/DamMinhChien/Keyboard/releases/tag/v1.2.0",
             "body":"- Sửa lỗi","draft":false,"prerelease":false,
             "assets":[{"name":"notes.txt","browser_download_url":"https://x/notes.txt"},
                       {"name":"keyboard-1.2.0.apk","browser_download_url":"https://x/keyboard-1.2.0.apk"}]}
        """.trimIndent()
        val info = parseLatestRelease(json)
        assertEquals("v1.2.0", info?.tag)
        assertEquals("https://x/keyboard-1.2.0.apk", info?.apkUrl)
        assertEquals("https://github.com/DamMinhChien/Keyboard/releases/tag/v1.2.0", info?.pageUrl)
        assertEquals("• Sửa lỗi", info?.notes)
    }

    @Test
    fun `JSON hỏng hoặc thiếu tag thì trả null`() {
        assertNull(parseLatestRelease("không phải json"))
        assertNull(parseLatestRelease("""{"message":"Not Found"}"""))
    }
}
