import SwiftUI
import KeyboardCore

/// Mọi thứ giao diện bàn phím báo cho controller. Giao diện không tự sửa văn bản.
enum KeyAction {
    case char(Character)
    case shift
    case backspace
    /// Giữ Backspace đủ lâu: xoá cả từ trước con trỏ.
    case deleteWord
    case space
    case enter
    case goPage(KeyboardPage)
    /// Chạm phím ngôn ngữ: Tiếng Việt <-> English.
    case toggleLanguage
    /// Kéo ngang trên phím cách: dời con trỏ [delta] ký tự (âm là sang trái).
    case moveCursor(Int)
    /// Chèn nguyên văn: emoji, mục bảng tạm.
    case commitText(String)
    case openPanel(KeyboardPanel)
    case closePanel
    case edit(EditCommand)
    case clip(ClipOp, String)
    /// Đổi cài đặt ngay trên bàn phím (cài đặt nhanh, nút một tay, chọn theme).
    case changeSettings((KeyboardSettings) -> KeyboardSettings)
}

/// Bảng thay cho vùng phím (mở từ thanh công cụ). iOS không có bảng giọng nói.
enum KeyboardPanel { case emoji, clipboard, edit, settings, themes }

/// Lệnh của bảng sửa văn bản bản iOS (extension không đặt được vùng chọn nên không có chọn/sao chép/cắt/lên/xuống).
enum EditCommand { case left, right, home, end, paste, backspace }

enum ClipOp { case pin, unpin, delete, clear, saveCurrent }

/// Trạng thái giao diện bàn phím: chỉ đọc, do controller (hoặc app khi vẽ thumbnail) cấp.
struct KeyboardUiState {
    var theme: KeyboardTheme
    var settings: KeyboardSettings
    var keyboardState = KeyboardState()
    var panel: KeyboardPanel? = nil
    var enterKind: EnterKind = .newline
    var landscape = false
    /// Hệ thống đòi nút quả địa cầu (`needsInputModeSwitchKey`).
    var needsNextKeyboardKey = false
    var recentEmojis: [String] = []
    var clipboard: [ClipItem] = []
    /// Thông báo ngắn trong bảng tạm (vd. thiếu Full Access).
    var notice: String? = nil

    var inputMode: InputMode { settings.inputMode }

    init(theme: KeyboardTheme, settings: KeyboardSettings) {
        self.theme = theme
        self.settings = settings
    }

    /// Có hàng trên cùng (thanh công cụ hoặc tiêu đề bảng) không.
    var hasTopRow: Bool { panel != nil || settings.showToolbar }

    var totalHeight: CGFloat {
        KeyboardMetrics.totalHeight(settings: settings, landscape: landscape, hasTop: hasTopRow)
    }
}

/// Sáu ô của thanh công cụ, từ trái sang phải.
enum KeyboardToolbarItem: CaseIterable {
    case settings, edit, clipboard, oneHanded, emoji, themes

    var symbol: String {
        switch self {
        case .settings: return "gearshape"
        case .edit: return "character.cursor.ibeam"
        case .clipboard: return "doc.on.clipboard"
        case .oneHanded: return "hand.raised"
        case .emoji: return "face.smiling"
        case .themes: return "paintpalette"
        }
    }

    var label: String {
        switch self {
        case .settings: return "Cài đặt nhanh"
        case .edit: return "Sửa văn bản"
        case .clipboard: return "Bảng tạm"
        case .oneHanded: return "Chế độ một tay"
        case .emoji: return "Emoji"
        case .themes: return "Chủ đề"
        }
    }

    var action: KeyAction {
        switch self {
        case .settings: return .openPanel(.settings)
        case .edit: return .openPanel(.edit)
        case .clipboard: return .openPanel(.clipboard)
        case .oneHanded: return .changeSettings { var s = $0; s.oneHandedMode = s.oneHandedMode.next; return s }
        case .emoji: return .openPanel(.emoji)
        case .themes: return .openPanel(.themes)
        }
    }
}

/// Các ô của bảng cài đặt nhanh, theo thứ tự hiển thị.
enum QuickTileId: CaseIterable { case theme, sound, vibrate, numberRow, specialKeys, layout, language, oneHanded, height }

/// Một ô cài đặt nhanh; [active] là đang bật (tô màu nhấn).
struct QuickTile {
    let id: QuickTileId
    let label: String
    let symbol: String
    let active: Bool
}

func quickTileLabel(_ id: QuickTileId) -> String {
    switch id {
    case .theme: return "Chủ đề"
    case .sound: return "Âm thanh"
    case .vibrate: return "Rung"
    case .numberRow: return "Hàng số"
    case .specialKeys: return "Phím đặc biệt"
    case .layout: return "Bố cục"
    case .language: return "Ngôn ngữ"
    case .oneHanded: return "Một tay"
    case .height: return "Chiều cao"
    }
}

/// Nhãn và trạng thái bật của từng ô do Kotlin quyết định (`quickTiles`); biểu tượng SF Symbol là phần riêng của iOS.
func quickTiles(_ s: KeyboardSettings) -> [QuickTile] {
    let symbols: [String: String] = [
        "THEME": "paintpalette", "SOUND": "speaker.wave.2", "VIBRATE": "iphone.radiowaves.left.and.right",
        "NUMBER_ROW": "number", "SPECIAL_KEYS": "textformat.abc", "LAYOUT": "keyboard", "LANGUAGE": "globe",
        "ONE_HANDED": "hand.raised", "HEIGHT": "arrow.up.and.down",
    ]
    let ids: [String: QuickTileId] = [
        "THEME": .theme, "SOUND": .sound, "VIBRATE": .vibrate, "NUMBER_ROW": .numberRow, "SPECIAL_KEYS": .specialKeys,
        "LAYOUT": .layout, "LANGUAGE": .language, "ONE_HANDED": .oneHanded, "HEIGHT": .height,
    ]
    // Ô "Khác" (mở app) không có trên iOS nên bị bỏ qua.
    return QuickSettingTilesKt.quickTiles(settings: s.core).compactMap { (tile: KeyboardCore.QuickTile) -> QuickTile? in
        guard let id = ids[tile.id.name] else { return nil }
        return QuickTile(id: id, label: quickTileLabel(id), symbol: symbols[tile.id.name] ?? "square", active: tile.active)
    }
}

/// Thao tác khi chạm một ô.
func quickTileAction(_ id: QuickTileId) -> KeyAction {
    switch id {
    case .theme: return .openPanel(.themes)
    case .sound: return .changeSettings { var s = $0; s.soundOn.toggle(); return s }
    case .vibrate: return .changeSettings { var s = $0; s.vibrateOn.toggle(); return s }
    case .numberRow: return .changeSettings { var s = $0; s.showNumberRow.toggle(); return s }
    case .specialKeys: return .changeSettings { var s = $0; s.showSpecialKeys.toggle(); return s }
    case .layout:
        return .changeSettings {
            var s = $0
            switch s.layout {
            case .qwerty: s.layout = .azerty
            case .azerty: s.layout = .dvorak
            case .dvorak: s.layout = .qwerty
            }
            return s
        }
    case .language: return .changeSettings { $0.toggledLanguage() ?? $0 }
    case .oneHanded: return .changeSettings { var s = $0; s.oneHandedMode = s.oneHandedMode.next; return s }
    case .height:
        return .changeSettings { var s = $0; s.keyboardHeightPercent = KeyboardMetrics.nextHeightPercent(s.keyboardHeightPercent); return s }
    }
}
