package com.damminhchien.keyboard.ime

import android.graphics.Paint
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.damminhchien.keyboard.emoji.EmojiCategory
import com.damminhchien.keyboard.emoji.EmojiData
import com.damminhchien.keyboard.emoji.pushRecent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Giữ lại emoji mà [supported] cho là vẽ được; danh mục rỗng bị bỏ, thứ tự giữ nguyên. */
fun filterEmojiByFont(
    data: Map<EmojiCategory, List<String>>,
    supported: (String) -> Boolean,
): Map<EmojiCategory, List<String>> {
    val out = LinkedHashMap<EmojiCategory, List<String>>()
    for ((category, list) in data) {
        val kept = list.filter(supported)
        if (kept.isNotEmpty()) out[category] = kept
    }
    return out
}

/**
 * Dữ liệu cho bảng emoji: danh sách đã lọc theo font của máy (nạp nền một lần) và emoji gần đây (lưu qua [PanelDataStore]).
 * Chưa nạp xong thì [categories] rỗng, bảng emoji tự dùng danh sách đầy đủ.
 */
class EmojiSupport(private val panelData: PanelDataStore, private val scope: CoroutineScope) {
    var categories: Map<EmojiCategory, List<String>> by mutableStateOf(emptyMap())
        private set
    var recent: List<String> by mutableStateOf(panelData.loadRecentEmojis())
        private set

    /** Lọc theo font trên luồng nền; chỉ gọi một lần. */
    fun loadAsync() {
        scope.launch {
            val filtered = withContext(Dispatchers.Default) {
                val paint = Paint()
                runCatching { filterEmojiByFont(EmojiData.byCategory) { paint.hasGlyph(it) } }.getOrNull()
            }
            if (filtered != null) categories = filtered
        }
    }

    /** Ghi nhận emoji vừa chèn từ bảng emoji. */
    fun used(emoji: String) {
        recent = pushRecent(recent, emoji)
        panelData.saveRecentEmojis(recent)
    }
}
