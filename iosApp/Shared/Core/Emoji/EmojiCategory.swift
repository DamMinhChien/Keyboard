/// Thứ tự các tab trong bảng emoji (theo ảnh mẫu). `recent` không có dữ liệu tĩnh.
enum EmojiCategory: CaseIterable {
    case recent, smileys, people, nature, food, travel, activities, objects, symbols, flags, emoticons

    var label: String {
        switch self {
        case .recent: return "Gần đây"
        case .smileys: return "Mặt cười"
        case .people: return "Con người"
        case .nature: return "Thiên nhiên"
        case .food: return "Đồ ăn"
        case .travel: return "Du lịch"
        case .activities: return "Hoạt động"
        case .objects: return "Đồ vật"
        case .symbols: return "Ký hiệu"
        case .flags: return "Cờ"
        case .emoticons: return "Biểu tượng chữ"
        }
    }

    /// Hình đại diện trên tab.
    var tabIcon: String {
        switch self {
        case .recent: return "🕘"
        case .smileys: return "😀"
        case .people: return "👋"
        case .nature: return "🐻"
        case .food: return "🍔"
        case .travel: return "🚗"
        case .activities: return "⚽"
        case .objects: return "💡"
        case .symbols: return "❤️"
        case .flags: return "🏳️"
        case .emoticons: return ":)"
        }
    }
}

/// Đưa [emoji] lên đầu danh sách gần đây, bỏ bản trùng, giữ tối đa [max] mục.
func pushRecent(_ recent: [String], _ emoji: String, max: Int = 28) -> [String] {
    Array(([emoji] + recent.filter { $0 != emoji }).prefix(max))
}
