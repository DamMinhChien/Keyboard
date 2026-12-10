package com.damminhchien.keyboard.ime

import com.damminhchien.keyboard.clipboard.ClipboardCodec
import com.damminhchien.keyboard.clipboard.ClipboardHistory
import com.damminhchien.keyboard.util.ListCodec
import com.russhwolf.settings.Settings

/**
 * Lưu dữ liệu của các bảng (lịch sử bảng tạm, emoji gần đây) trong [Settings].
 * Lịch sử bảng tạm có thể chứa nội dung nhạy cảm: chỉ nằm trong bộ nhớ riêng của app, không bao giờ ghi log.
 */
class PanelDataStore(private val storage: Settings) {

    fun loadClipboard(): ClipboardHistory =
        ClipboardCodec.decode(runCatching { storage.getStringOrNull(KEY_CLIPBOARD) }.getOrNull())

    fun saveClipboard(history: ClipboardHistory) {
        storage.putString(KEY_CLIPBOARD, ClipboardCodec.encode(history))
    }

    /** Thời điểm của clip hệ thống đã xử lý gần nhất; 0 nếu chưa có. */
    fun loadLastClipTimestamp(): Long = runCatching { storage.getLongOrNull(KEY_LAST_CLIP) }.getOrNull() ?: 0L

    fun saveLastClipTimestamp(timestamp: Long) {
        storage.putLong(KEY_LAST_CLIP, timestamp)
    }

    fun loadRecentEmojis(): List<String> =
        ListCodec.decode(runCatching { storage.getStringOrNull(KEY_RECENT_EMOJIS) }.getOrNull())

    fun saveRecentEmojis(recent: List<String>) {
        storage.putString(KEY_RECENT_EMOJIS, ListCodec.encode(recent))
    }

    private companion object {
        const val KEY_CLIPBOARD = "clipboard_history_v2"
        const val KEY_RECENT_EMOJIS = "recent_emojis"
        const val KEY_LAST_CLIP = "last_clip_timestamp"
    }
}
