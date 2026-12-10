/// Thời gian giữ mục bảng tạm chưa ghim; mục đã ghim không bao giờ hết hạn.
enum ClipRetention: String, Codable, CaseIterable {
    case min15 = "MIN_15"
    case hour1 = "HOUR_1"
    case day1 = "DAY_1"
    case week1 = "WEEK_1"

    var label: String {
        switch self {
        case .min15: return "15 phút"
        case .hour1: return "1 giờ"
        case .day1: return "1 ngày"
        case .week1: return "1 tuần"
        }
    }

    /// Mili giây.
    var millis: Int {
        switch self {
        case .min15: return 15 * 60 * 1000
        case .hour1: return 60 * 60 * 1000
        case .day1: return 24 * 60 * 60 * 1000
        case .week1: return 7 * 24 * 60 * 60 * 1000
        }
    }
}
