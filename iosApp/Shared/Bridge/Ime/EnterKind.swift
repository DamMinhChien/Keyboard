/// Hành vi và nhãn phím Enter theo ô nhập. iOS không có `performEditorAction`:
/// phím luôn chèn "\n" và hệ thống tự hiểu là Return/Search/Go... của ô nhập.
enum EnterKind {
    case newline, go, search, send, next, done

    /// Chữ trên phím; nil nếu dùng biểu tượng (xem `symbolName`).
    var text: String? {
        switch self {
        case .newline: return "↵"
        case .go: return "Đi"
        case .search, .send: return nil
        case .next: return "Tiếp"
        case .done: return "✓"
        }
    }

    /// Tên SF Symbol thay cho chữ.
    var symbolName: String? {
        switch self {
        case .search: return "magnifyingglass"
        case .send: return "paperplane"
        default: return nil
        }
    }

    /// Nhãn đọc cho VoiceOver.
    var accessibilityLabel: String {
        switch self {
        case .newline: return "Xuống dòng"
        case .go: return "Đi"
        case .search: return "Tìm kiếm"
        case .send: return "Gửi"
        case .next: return "Tiếp"
        case .done: return "Xong"
        }
    }
}
