/// Chế độ gõ. Tên raw giữ giống bản Android để dữ liệu cài đặt đọc được chéo.
enum InputMode: String, Codable, CaseIterable {
    case telex = "TELEX"
    case vni = "VNI"
    case english = "ENGLISH"

    /// Chữ hiện trên phím cách.
    var spaceLabel: String {
        switch self {
        case .telex: return "Tiếng Việt (Telex)"
        case .vni: return "Tiếng Việt (VNI)"
        case .english: return "English (US)"
        }
    }

    /// Tên ngắn trên phím ngôn ngữ.
    var shortLabel: String { self == .english ? "EN" : "VI" }
}
