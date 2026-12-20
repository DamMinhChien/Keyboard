package com.damminhchien.keyboard.clipboard

/**
 * Lịch sử bảng tạm, bất biến: mỗi thao tác trả bản mới.
 * Bất biến thứ tự: [items] = nhóm đã ghim (ghim gần nhất đứng đầu) rồi tới nhóm thường (mới nhất đứng đầu).
 * Nhóm thường lưu không giới hạn số lượng mục; mục đã ghim luôn được giữ.
 * Danh tính mục là [ClipItem.key]: chữ với mục chữ, URI với mục ảnh.
 * Các hàm đổi trạng thái không tự xóa tệp ảnh: service dùng [imageUrisNotIn] để biết tệp nào mất khỏi lịch sử.
 */
data class ClipboardHistory(
    val items: List<ClipItem> = emptyList(),
    val maxUnpinned: Int = Int.MAX_VALUE,
    val maxLength: Int = 2000,
    val maxImages: Int = Int.MAX_VALUE,
) {

    /** Chữ của các mục chữ đã ghim, theo thứ tự hiển thị. */
    val pinnedTexts: List<String> get() = items.filter { it.pinned && !it.isImage }.map { it.text }

    /** Thêm văn bản vừa sao chép tại thời điểm [now]. Chuỗi trống bị bỏ qua; quá dài thì cắt còn [maxLength] ký tự. */
    fun added(text: String, now: Long): ClipboardHistory {
        if (text.isBlank()) return this
        val cut = text.take(maxLength)
        val wasPinned = items.find { !it.isImage && it.text == cut }?.pinned ?: false
        return withFront(ClipItem(cut, wasPinned, createdAt = now))
    }

    /** Thêm ảnh đã chép vào thư mục app tại [now]. URI trống bị bỏ qua; ảnh trùng URI thì đưa lên đầu. */
    fun addedImage(uri: String, now: Long): ClipboardHistory {
        if (uri.isBlank()) return this
        val wasPinned = items.find { it.imageUri == uri }?.pinned ?: false
        return withFront(ClipItem("", wasPinned, imageUri = uri, createdAt = now))
    }

    /** Ghim một mục có sẵn (theo [ClipItem.key]); mục được đưa lên đầu nhóm ghim. */
    fun pinned(key: String): ClipboardHistory {
        val old = items.find { it.key == key } ?: return this
        return withFront(old.copy(pinned = true))
    }

    /** Bỏ ghim: mục thành mục thường mới nhất, đồng hồ hết hạn tính lại từ [now]. */
    fun unpinned(key: String, now: Long): ClipboardHistory {
        val old = items.find { it.key == key } ?: return this
        return withFront(old.copy(pinned = false, createdAt = now))
    }

    fun removed(key: String): ClipboardHistory = copy(items = items.filter { it.key != key })

    /** Xóa mọi mục thường, giữ mục đã ghim. */
    fun cleared(): ClipboardHistory = copy(items = items.filter { it.pinned })

    /**
     * Bỏ mục chưa ghim đã lưu từ [retentionMillis] trở lên tính tới [now]; mục đã ghim luôn giữ.
     * Mục có [ClipItem.createdAt] ở tương lai (đồng hồ bị chỉnh lùi) được giữ.
     */
    fun expired(now: Long, retentionMillis: Long): ClipboardHistory {
        val kept = items.filter { it.pinned || now - it.createdAt < retentionMillis }
        return if (kept.size == items.size) this else copy(items = kept)
    }

    /** URI ảnh có trong lịch sử này mà không còn trong [other]: tệp cần xóa sau khi chuyển từ bản này sang [other]. */
    fun imageUrisNotIn(other: ClipboardHistory): List<String> {
        val remaining = other.items.mapNotNull { it.imageUri }.toSet()
        return items.mapNotNull { it.imageUri }.filter { it !in remaining }
    }

    /** Bỏ mục cùng danh tính (nếu có) rồi đặt [item] lên đầu nhóm của nó, rồi cắt theo giới hạn. */
    private fun withFront(item: ClipItem): ClipboardHistory {
        val rest = items.filter { it.key != item.key }
        val pinnedGroup = rest.filter { it.pinned }
        val unpinnedGroup = rest.filter { !it.pinned }
        val newItems = if (item.pinned) {
            listOf(item) + pinnedGroup + unpinnedGroup
        } else {
            pinnedGroup + listOf(item) + unpinnedGroup
        }
        return copy(items = trim(newItems))
    }

    private fun trim(list: List<ClipItem>): List<ClipItem> {
        val pinnedGroup = list.filter { it.pinned }
        val unpinnedGroup = list.filter { !it.pinned }
        val finalUnpinned = if (maxUnpinned == Int.MAX_VALUE && maxImages == Int.MAX_VALUE) {
            unpinnedGroup
        } else {
            val imageBudget = maxImages.coerceAtLeast(0)
            var imagesSeen = 0
            unpinnedGroup
                .filter { !it.isImage || (++imagesSeen <= imageBudget) }
                .take(maxUnpinned.coerceAtLeast(0))
        }
        return pinnedGroup + finalUnpinned
    }

    companion object {
        /** Khôi phục các mục chữ đã ghim đã lưu theo cách cũ: bỏ chuỗi trống, bỏ trùng, giữ thứ tự. */
        fun withPinned(texts: List<String>): ClipboardHistory =
            ClipboardHistory(items = texts.filter { it.isNotBlank() }.distinct().map { ClipItem(it, pinned = true) })
    }
}
