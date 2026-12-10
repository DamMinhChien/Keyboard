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

    companion object {
        /** Tên file SharedPreferences riêng của dữ liệu bảng; được loại khỏi sao lưu (xem res/xml/backup_*.xml). */
        const val FILE_NAME = "keyboard_panel_data"

        /**
         * Chuyển dữ liệu bảng từ kho cũ (chung với cài đặt) sang kho riêng, mỗi khóa một lần:
         * khóa đã có ở [to] thì giữ nguyên bản mới, khóa chỉ có ở [from] thì chép sang rồi xoá khỏi [from].
         */
        fun migrate(from: Settings, to: Settings) {
            for (key in listOf(KEY_CLIPBOARD, KEY_RECENT_EMOJIS)) {
                val old = runCatching { from.getStringOrNull(key) }.getOrNull() ?: continue
                if (!to.hasKey(key)) to.putString(key, old)
                from.remove(key)
            }
            val oldTs = runCatching { from.getLongOrNull(KEY_LAST_CLIP) }.getOrNull() ?: return
            if (!to.hasKey(KEY_LAST_CLIP)) to.putLong(KEY_LAST_CLIP, oldTs)
            from.remove(KEY_LAST_CLIP)
        }

        private const val KEY_CLIPBOARD = "clipboard_history_v2"
        private const val KEY_RECENT_EMOJIS = "recent_emojis"
        private const val KEY_LAST_CLIP = "last_clip_timestamp"
    }
}
