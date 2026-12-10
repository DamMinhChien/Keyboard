import Foundation
import KeyboardCore

enum EmojiData {
    /// Emoji của một danh mục (`recent` rỗng: lấy từ `RecentEmojiStore`).
    static func emojis(in category: EmojiCategory) -> [String] {
        KeyboardCore.EmojiData.shared.byCategory[category.core] ?? []
    }
}

/// Đưa [emoji] lên đầu danh sách gần đây, bỏ bản trùng, giữ tối đa [max] mục.
func pushRecent(_ recent: [String], _ emoji: String, max: Int = 28) -> [String] {
    EmojiDataKt.pushRecent(recent: recent, emoji: emoji, max: Int32(max))
}
