import Foundation
import KeyboardCore

/// Một mục bảng tạm (chỉ chữ; bản iOS chưa lưu ảnh). [createdAt] là mili giây.
struct ClipItem: Equatable, Identifiable {
    let text: String
    let pinned: Bool
    let createdAt: Int

    var id: String { text }
}

/// Lịch sử bảng tạm: mọi thao tác (thêm, ghim, hết hạn...) chạy ở Kotlin (`KeyboardCore.ClipboardHistory`).
struct ClipboardHistory: Equatable {
    fileprivate var core: KeyboardCore.ClipboardHistory

    init() {
        core = ClipboardCodec.shared.decode(encoded: nil)
    }

    fileprivate init(core: KeyboardCore.ClipboardHistory) {
        self.core = core
    }

    /// Các mục chữ, theo thứ tự hiển thị.
    var items: [ClipItem] {
        core.items.compactMap { i in
            i.isImage ? nil : ClipItem(text: i.text, pinned: i.pinned, createdAt: Int(i.createdAt))
        }
    }

    func added(_ text: String, now: Int) -> ClipboardHistory {
        ClipboardHistory(core: core.added(text: text, now: Int64(now)))
    }

    func pinned(_ text: String) -> ClipboardHistory { ClipboardHistory(core: core.pinned(key: text)) }

    func unpinned(_ text: String, now: Int) -> ClipboardHistory {
        ClipboardHistory(core: core.unpinned(key: text, now: Int64(now)))
    }

    func removed(_ text: String) -> ClipboardHistory { ClipboardHistory(core: core.removed(key: text)) }

    func cleared() -> ClipboardHistory { ClipboardHistory(core: core.cleared()) }

    func expired(now: Int, retentionMillis: Int) -> ClipboardHistory {
        ClipboardHistory(core: core.expired(now: Int64(now), retentionMillis: Int64(retentionMillis)))
    }

    var encoded: String { ClipboardCodec.shared.encode(history: core) }

    init(encoded: String?) {
        core = ClipboardCodec.shared.decode(encoded: encoded)
    }

    static func == (a: ClipboardHistory, b: ClipboardHistory) -> Bool { a.encoded == b.encoded }
}

/// Lưu bảng tạm trong App Group (chuỗi mã hoá của `ClipboardCodec`).
final class ClipboardStore {
    private static let key = "clipboard_history_v2"
    private let defaults: UserDefaults

    init(defaults: UserDefaults) {
        self.defaults = defaults
    }

    func load() -> ClipboardHistory {
        ClipboardHistory(encoded: defaults.string(forKey: ClipboardStore.key))
    }

    func save(_ history: ClipboardHistory) {
        defaults.set(history.encoded, forKey: ClipboardStore.key)
    }
}

/// Emoji dùng gần đây, lưu trong App Group.
final class RecentEmojiStore {
    private static let key = "recent_emojis_v1"
    private let defaults: UserDefaults

    init(defaults: UserDefaults) {
        self.defaults = defaults
    }

    func load() -> [String] { defaults.stringArray(forKey: RecentEmojiStore.key) ?? [] }

    func push(_ emoji: String) -> [String] {
        let next = pushRecent(load(), emoji)
        defaults.set(next, forKey: RecentEmojiStore.key)
        return next
    }
}

/// Thời gian hiện tại tính bằng mili giây.
func nowMillis() -> Int { Int(Date().timeIntervalSince1970 * 1000) }
