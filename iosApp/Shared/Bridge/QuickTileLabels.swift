import Foundation

enum QuickTileLabels {
    static func label(for id: String, settings: KeyboardSettings) -> String? {
        switch id {
        case "THEME": return "Chủ đề"
        case "SOUND": return "Âm thanh"
        case "VIBRATE": return "Rung"
        case "NUMBER_ROW": return "Hàng số"
        case "SPECIAL_KEYS": return "Ký tự đặc biệt"
        case "LAYOUT": return "Bố cục: \(settings.layout.label)"
        case "LANGUAGE":
            return "Ngôn ngữ: \(settings.inputMode == .english ? "English" : "Tiếng Việt")"
        case "ONE_HANDED":
            switch settings.oneHandedMode {
            case .off: return "Một tay"
            case .left: return "Một tay: Trái"
            case .right: return "Một tay: Phải"
            }
        case "HEIGHT": return "Chiều cao: \(settings.keyboardHeightPercent)%"
        default: return nil
        }
    }
}
