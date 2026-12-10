package com.damminhchien.keyboard.ime

import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.damminhchien.keyboard.emoji.EmojiCategory
import com.damminhchien.keyboard.emoji.EmojiData
import com.damminhchien.keyboard.emoji.pushRecent
import kotlin.concurrent.thread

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
class EmojiSupport(private val panelData: PanelDataStore) {
    var categories: Map<EmojiCategory, List<String>> by mutableStateOf(emptyMap())
        private set
    var recent: List<String> by mutableStateOf(panelData.loadRecentEmojis())
        private set

    /** Lọc theo font trên luồng nền; chỉ gọi một lần. */
    fun loadAsync() {
        val main = Handler(Looper.getMainLooper())
        thread(name = "emoji-filter", isDaemon = true) {
            val paint = Paint()
            val filtered = runCatching { filterEmojiByFont(EmojiData.byCategory) { paint.hasGlyph(it) } }.getOrNull()
            if (filtered != null) main.post { categories = filtered }
        }
    }

    /** Ghi nhận emoji vừa chèn từ bảng emoji. */
    fun used(emoji: String) {
        recent = pushRecent(recent, emoji)
        panelData.saveRecentEmojis(recent)
    }
}
