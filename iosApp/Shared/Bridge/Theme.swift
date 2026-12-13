import Foundation
import KeyboardCore

enum ThemeCategory: String, CaseIterable {
    case hot = "HOT"
    case led = "LED"
    case mechanical = "MECHANICAL"
    case gradient = "GRADIENT"

    var core: KeyboardCore.ThemeCategory {
        switch self {
        case .hot: return .hot
        case .led: return .led
        case .mechanical: return .mechanical
        case .gradient: return .gradient
        }
    }

    var label: String {
        switch self {
        case .hot: return "Hot"
        case .led: return "LED"
        case .mechanical: return "Mechanical"
        case .gradient: return "Gradient"
        }
    }
}

enum KeyShape: String {
    case flat = "FLAT"
    case rounded = "ROUNDED"
    case mechanical = "MECHANICAL"
}

enum KeyEffect: String {
    case none = "NONE"
    case rgbBorder = "RGB_BORDER"
    case keyGlow = "KEY_GLOW"
    case smoke = "SMOKE"
    case pressBadge = "PRESS_BADGE"
}

/// Bản Swift của `KeyboardCore.KeyboardTheme` (chỉ đọc). Màu dạng ARGB (0xAARRGGBB).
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
    let accentColors: [UInt32]

    init(core c: KeyboardCore.KeyboardTheme) {
        func argb(_ n: KotlinLong) -> UInt32 { UInt32(truncatingIfNeeded: n.int64Value) }
        id = c.id
        name = c.name
        categories = Set(c.categories.compactMap { ThemeCategory(rawValue: $0.name) })
        backgroundColors = c.backgroundColors.map(argb)
        keyColor = UInt32(truncatingIfNeeded: c.keyColor)
        keyPressedColor = UInt32(truncatingIfNeeded: c.keyPressedColor)
        keyTextColor = UInt32(truncatingIfNeeded: c.keyTextColor)
        functionKeyColor = UInt32(truncatingIfNeeded: c.functionKeyColor)
        toolbarIconColor = UInt32(truncatingIfNeeded: c.toolbarIconColor)
        keyShape = KeyShape(rawValue: c.keyShape.name) ?? .rounded
        effect = KeyEffect(rawValue: c.effect.name) ?? .none
        accentColors = c.accentColors.map(argb)
    }

    /// Màu nhấn của theme cho trạng thái đang bật/đang chọn.
    var accentColor: UInt32 { accentColors.first ?? keyTextColor }
}

/// Danh sách theme lấy từ Kotlin (`KeyboardCore.Themes`).
enum Themes {
    static let all: [KeyboardTheme] = KeyboardCore.Themes.shared.all.map { KeyboardTheme(core: $0) }

    /// `byId` của Kotlin rơi về theme mặc định khi id lạ.
    static let defaultTheme: KeyboardTheme = KeyboardTheme(core: KeyboardCore.Themes.shared.byId(id: ""))

    static func byId(_ id: String) -> KeyboardTheme {
        KeyboardTheme(core: KeyboardCore.Themes.shared.byId(id: id))
    }

    static func inCategory(_ c: ThemeCategory) -> [KeyboardTheme] {
        all.filter { $0.categories.contains(c) }
    }
}
