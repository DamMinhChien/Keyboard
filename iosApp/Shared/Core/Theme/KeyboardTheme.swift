enum ThemeCategory: CaseIterable {
    case hot, led, mechanical, gradient

    var label: String {
        switch self {
        case .hot: return "Hot"
        case .led: return "LED"
        case .mechanical: return "Mechanical"
        case .gradient: return "Gradient"
        }
    }
}

enum KeyShape { case flat, rounded, mechanical }

enum KeyEffect { case none, rgbBorder, keyGlow, smoke, pressBadge }

/// Màu dạng ARGB (0xAARRGGBB). Dữ liệu thuần để dùng chung cho bàn phím và app.
struct KeyboardTheme: Equatable, Identifiable {
    let id: String
    let name: String
    let categories: Set<ThemeCategory>
    let backgroundColors: [UInt32]
    let keyColor: UInt32
    let keyPressedColor: UInt32
    let keyTextColor: UInt32
    let functionKeyColor: UInt32
    let toolbarIconColor: UInt32
    let keyShape: KeyShape
    let effect: KeyEffect
    var accentColors: [UInt32] = []

    /// Màu nhấn của theme cho trạng thái đang bật/đang chọn.
    var accentColor: UInt32 { accentColors.first ?? keyTextColor }
}
