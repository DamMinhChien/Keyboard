package com.damminhchien.keyboard.update

private val HTML_COMMENT = Regex("""<!--.*?-->""", RegexOption.DOT_MATCHES_ALL)
private val HEADING = Regex("""^#{1,6}\s+(.*)$""")
private val LIST_MARKER = Regex("""^\s*[-*+]\s+""")
private val PULL_REQUEST_SUFFIX = Regex("""\s+(by\s+@\S+\s+)?in\s+https?://\S+$""")
private val MARKDOWN_LINK = Regex("""\[([^\]]+)]\([^)]*\)""")
private val BOLD = Regex("""(\*\*|__)(.+?)\1""")
private val INLINE_CODE = Regex("`([^`]*)`")
private val NOISE_HEADINGS = setOf("what's changed", "new contributors")
private val MANY_BLANK_LINES = Regex("""\n{3,}""")
private const val BULLET = "• "

/**
 * Biến ghi chú phát hành do GitHub sinh tự động (Markdown, có chú thích HTML, dòng "Full Changelog",
 * đường dẫn pull request) thành văn bản thuần dễ đọc cho hộp thoại cập nhật. Trả chuỗi rỗng khi
 * không còn nội dung nào đáng hiển thị.
 */
fun cleanReleaseNotes(markdown: String): String =
    markdown.replace("\r\n", "\n")
        .replace(HTML_COMMENT, "")
        .lineSequence()
        .map { it.trimEnd() }
        .filterNot(::isNoiseLine)
        .map(::cleanLine)
        .joinToString("\n")
        .replace(MANY_BLANK_LINES, "\n\n")
        .trim()

private fun isNoiseLine(line: String): Boolean {
    val text = line.trim()
    val heading = HEADING.matchEntire(text)?.groupValues?.get(1)?.trim()?.lowercase()
    return text.startsWith("**Full Changelog**", ignoreCase = true) ||
        text.contains("made their first contribution", ignoreCase = true) ||
        heading in NOISE_HEADINGS
}

private fun cleanLine(line: String): String {
    val withoutHeading = HEADING.matchEntire(line.trim())?.groupValues?.get(1) ?: line
    val item = LIST_MARKER.containsMatchIn(withoutHeading)
    return withoutHeading
        .replace(LIST_MARKER, "")
        .replace(PULL_REQUEST_SUFFIX, "")
        .replace(MARKDOWN_LINK, "$1")
        .replace(BOLD, "$2")
        .replace(INLINE_CODE, "$1")
        .trim()
        .let { if (item && it.isNotEmpty()) BULLET + it else it }
}
