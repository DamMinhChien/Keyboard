package com.damminhchien.keyboard.clipboard

import com.damminhchien.keyboard.util.ListCodec

/**
 * Mã hóa toàn bộ lịch sử bảng tạm (cả mục chưa ghim) thành một chuỗi để lưu qua SettingsStore.
 * Mỗi mục là danh sách 4 trường [chữ, imageUri ("" nếu là mục chữ), ghim "1"/"0", createdAt], mã bằng [ListCodec];
 * các mục lại được mã bằng [ListCodec] một lần nữa.
 */
object ClipboardCodec {

    fun encode(history: ClipboardHistory): String =
        ListCodec.encode(
            history.items.map {
                ListCodec.encode(listOf(it.text, it.imageUri.orEmpty(), if (it.pinned) "1" else "0", it.createdAt.toString()))
            },
        )

    /**
     * Không bao giờ ném lỗi. Bản ghi hỏng bị bỏ qua; dữ liệu không đọc được thì trả lịch sử rỗng.
     * Kết quả được chuẩn hóa (nhóm ghim trước, bỏ trùng) nên giữ đúng bất biến của [ClipboardHistory].
     */
    fun decode(encoded: String?): ClipboardHistory {
        val items = ListCodec.decode(encoded).mapNotNull(::decodeItem)
        val unique = items.distinctBy { it.key }
        return ClipboardHistory(items = unique.filter { it.pinned } + unique.filter { !it.pinned })
    }

    private fun decodeItem(record: String): ClipItem? {
        val f = ListCodec.decode(record)
        if (f.size != 4) return null
        val createdAt = f[3].toLongOrNull() ?: return null
        val pinned = when (f[2]) {
            "1" -> true
            "0" -> false
            else -> return null
        }
        val imageUri = f[1].ifEmpty { null }
        if (imageUri == null && f[0].isBlank()) return null
        return ClipItem(text = if (imageUri == null) f[0] else "", pinned = pinned, imageUri = imageUri, createdAt = createdAt)
    }
}
