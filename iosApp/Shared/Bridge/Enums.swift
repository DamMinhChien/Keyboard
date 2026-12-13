import Foundation
import KeyboardCore

/// Chế độ gõ. Giá trị raw là tên enum Kotlin.
enum InputMode: String, CaseIterable {
    case telex = "TELEX"
    case vni = "VNI"
    case english = "ENGLISH"

    init(core: KeyboardCore.InputMode) { self = InputMode(rawValue: core.name) ?? .telex }
    var core: KeyboardCore.InputMode {
        switch self {
        case .telex: return .telex
        case .vni: return .vni
        case .english: return .english
        }
    }

    /// Chữ hiện trên phím cách (Kotlin `spaceLabel`).
    var spaceLabel: String { core.spaceLabel() }

    /// Tên ngắn trên phím ngôn ngữ.
    var shortLabel: String { self == .english ? "EN" : "VI" }
}

/// Bố cục hàng chữ.
enum KeyboardLayoutType: String, CaseIterable {
    case qwerty = "QWERTY"
    case azerty = "AZERTY"
    case dvorak = "DVORAK"

    init(core: KeyboardCore.KeyboardLayoutType) { self = KeyboardLayoutType(rawValue: core.name) ?? .qwerty }
    var core: KeyboardCore.KeyboardLayoutType {
        switch self {
        case .qwerty: return .qwerty
        case .azerty: return .azerty
        case .dvorak: return .dvorak
        }
    }
    var label: String { core.label }
}

/// Chế độ một tay.
enum OneHandedMode: String, CaseIterable {
    case off = "OFF"
    case left = "LEFT"
    case right = "RIGHT"

    init(core: KeyboardCore.OneHandedMode) { self = OneHandedMode(rawValue: core.name) ?? .off }
    var core: KeyboardCore.OneHandedMode {
        switch self {
        case .off: return .off
        case .left: return .left
        case .right: return .right
        }
    }

    /// Nút một tay trên thanh công cụ: tắt -> phải -> trái -> tắt.
    var next: OneHandedMode { OneHandedMode(core: KeyboardMetricsKt.nextOneHanded(mode: core)) }

    /// Nút đổi bên trong chế độ một tay; tắt thì giữ nguyên.
    var swapped: OneHandedMode { OneHandedMode(core: KeyboardMetricsKt.swappedOneHanded(mode: core)) }
}

/// Thời gian giữ mục bảng tạm chưa ghim.
enum ClipRetention: String, CaseIterable {
    case min15 = "MIN_15"
    case hour1 = "HOUR_1"
    case day1 = "DAY_1"
    case week1 = "WEEK_1"
    case month1 = "MONTH_1"

    init(core: KeyboardCore.ClipRetention) { self = ClipRetention(rawValue: core.name) ?? .month1 }
    var core: KeyboardCore.ClipRetention {
        switch self {
        case .min15: return .min15
        case .hour1: return .hour1
        case .day1: return .day1
        case .week1: return .week1
        case .month1: return .month1
        }
    }
    var label: String {
        switch self {
        case .min15: return "15 phút"
        case .hour1: return "1 giờ"
        case .day1: return "1 ngày"
        case .week1: return "1 tuần"
        case .month1: return "1 tháng"
        }
    }
    /// Mili giây.
    var millis: Int { Int(core.millis) }
}

enum KeyboardPage: String {
    case letters = "LETTERS"
    case symbols1 = "SYMBOLS1"
    case symbols2 = "SYMBOLS2"

    init(core: KeyboardCore.KeyboardPage) { self = KeyboardPage(rawValue: core.name) ?? .letters }
    var core: KeyboardCore.KeyboardPage {
        switch self {
        case .letters: return .letters
        case .symbols1: return .symbols1
        case .symbols2: return .symbols2
        }
    }
}

enum ShiftState: String {
    case off = "OFF"
    case once = "ONCE"
    case caps = "CAPS"

    init(core: KeyboardCore.ShiftState) { self = ShiftState(rawValue: core.name) ?? .off }
    var core: KeyboardCore.ShiftState {
        switch self {
        case .off: return .off
        case .once: return .once
        case .caps: return .caps
        }
    }
}

/// Thứ tự các tab trong bảng emoji. `recent` không có dữ liệu tĩnh.
enum EmojiCategory: String, CaseIterable {
    case recent = "RECENT"
    case smileys = "SMILEYS"
    case people = "PEOPLE"
    case nature = "NATURE"
    case food = "FOOD"
    case travel = "TRAVEL"
    case activities = "ACTIVITIES"
    case objects = "OBJECTS"
    case symbols = "SYMBOLS"
    case flags = "FLAGS"
    case emoticons = "EMOTICONS"

    var core: KeyboardCore.EmojiCategory {
        switch self {
        case .recent: return .recent
        case .smileys: return .smileys
        case .people: return .people
        case .nature: return .nature
        case .food: return .food
        case .travel: return .travel
        case .activities: return .activities
        case .objects: return .objects
        case .symbols: return .symbols
        case .flags: return .flags
        case .emoticons: return .emoticons
        }
    }
    var label: String { core.label }

    /// Hình đại diện trên tab (chỉ có ở iOS).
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
