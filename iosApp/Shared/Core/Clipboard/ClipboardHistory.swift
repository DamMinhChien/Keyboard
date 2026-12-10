import Foundation

/// Một mục bảng tạm (chỉ chữ; bản iOS chưa lưu ảnh). [createdAt] là mili giây, dùng tính hết hạn.
struct ClipItem: Codable, Equatable, Identifiable {
    var text: String
    var pinned = false
    var createdAt = 0

    var id: String { text }
}

/// Lịch sử bảng tạm, bất biến: mỗi thao tác trả bản mới.
/// Thứ tự: nhóm đã ghim (ghim gần nhất đứng đầu) rồi tới nhóm thường (mới nhất đứng đầu).
/// Nhóm thường giữ tối đa [maxUnpinned] mục; mục đã ghim không bao giờ bị cắt bớt. Danh tính mục là chữ.
struct ClipboardHistory: Codable, Equatable {
    var items: [ClipItem] = []
    var maxUnpinned = 20
    var maxLength = 2000

    /// Thêm văn bản tại thời điểm [now]. Chuỗi trống bị bỏ qua; quá dài thì cắt còn [maxLength] ký tự.
    func added(_ text: String, now: Int) -> ClipboardHistory {
        if text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty { return self }
        let cut = String(text.prefix(maxLength))
        let wasPinned = items.first { $0.text == cut }?.pinned ?? false
        return withFront(ClipItem(text: cut, pinned: wasPinned, createdAt: now))
    }

    /// Ghim một mục có sẵn; mục được đưa lên đầu nhóm ghim.
    func pinned(_ text: String) -> ClipboardHistory {
        guard let old = items.first(where: { $0.text == text }) else { return self }
        var item = old
        item.pinned = true
        return withFront(item)
    }

    /// Bỏ ghim: mục thành mục thường mới nhất, đồng hồ hết hạn tính lại từ [now].
    func unpinned(_ text: String, now: Int) -> ClipboardHistory {
        guard let old = items.first(where: { $0.text == text }) else { return self }
        var item = old
        item.pinned = false
        item.createdAt = now
        return withFront(item)
    }

    func removed(_ text: String) -> ClipboardHistory {
        var copy = self
        copy.items = items.filter { $0.text != text }
        return copy
    }

    /// Xoá mọi mục thường, giữ mục đã ghim.
    func cleared() -> ClipboardHistory {
        var copy = self
        copy.items = items.filter { $0.pinned }
        return copy
    }

    /// Bỏ mục chưa ghim đã lưu từ [retentionMillis] trở lên tính tới [now]; mục đã ghim luôn giữ.
    /// Mục có createdAt ở tương lai (đồng hồ bị chỉnh lùi) được giữ.
    func expired(now: Int, retentionMillis: Int) -> ClipboardHistory {
        let kept = items.filter { $0.pinned || now - $0.createdAt < retentionMillis }
        if kept.count == items.count { return self }
        var copy = self
        copy.items = kept
        return copy
    }

    private func withFront(_ item: ClipItem) -> ClipboardHistory {
        let rest = items.filter { $0.text != item.text }
        let pinnedGroup = rest.filter { $0.pinned }
        let unpinnedGroup = rest.filter { !$0.pinned }
        var copy = self
        if item.pinned {
            copy.items = [item] + pinnedGroup + Array(unpinnedGroup.prefix(max(maxUnpinned, 0)))
        } else {
            copy.items = pinnedGroup + Array(([item] + unpinnedGroup).prefix(max(maxUnpinned, 0)))
        }
        return copy
    }
}

/// Lưu bảng tạm trong App Group.
final class ClipboardStore {
    private static let key = "clipboard_history_v1"
    private let defaults: UserDefaults

    init(defaults: UserDefaults) {
        self.defaults = defaults
    }

    func load() -> ClipboardHistory {
        guard let data = defaults.data(forKey: ClipboardStore.key),
              let history = try? JSONDecoder().decode(ClipboardHistory.self, from: data)
        else { return ClipboardHistory() }
        return history
    }

    func save(_ history: ClipboardHistory) {
        guard let data = try? JSONEncoder().encode(history) else { return }
        defaults.set(data, forKey: ClipboardStore.key)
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
