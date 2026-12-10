import Foundation

let minKeyboardHeightPercent = 70
let maxKeyboardHeightPercent = 130

/// Cài đặt bàn phím, dùng chung cho app và extension (lưu JSON trong App Group).
/// Tên trường giống bản Android. Bỏ các trường Android có mà iOS không dùng: gợi ý từ, gõ vuốt, ảnh bảng tạm.
struct KeyboardSettings: Codable, Equatable {
    var showNumberRow = true
    var showSpecialKeys = true
    var showToolbar = true
    /// Chế độ gõ đang dùng: telex/vni là Tiếng Việt, english là tiếng Anh.
    var inputMode: InputMode = .telex
    var soundOn = false
    var vibrateOn = true
    var doubleSpacePeriod = true
    var autoCapitalize = true
    var themeId = Themes.defaultTheme.id
    var layout: KeyboardLayoutType = .qwerty
    /// Kiểu gõ Tiếng Việt để quay về khi chạm phím ngôn ngữ từ English (chỉ telex hoặc vni).
    var vietnameseMethod: InputMode = .telex
    var vietnameseEnabled = true
    var englishEnabled = true
    /// Nhớ nội dung người dùng lưu vào bảng tạm.
    var clipboardHistory = true
    /// Thời gian giữ mục bảng tạm chưa ghim.
    var clipboardRetention: ClipRetention = .hour1
    /// Bong bóng phóng to phím khi chạm.
    var keyPreview = true
    var keyboardHeightPercent = 100
    var oneHandedMode: OneHandedMode = .off

    init() {}

    /// Giá trị thiếu, sai kiểu hoặc lạ rơi về mặc định; các trường mâu thuẫn được chỉnh cho nhất quán.
    init(from decoder: Decoder) throws {
        let d = KeyboardSettings()
        let c = try decoder.container(keyedBy: CodingKeys.self)
        func value<T: Decodable>(_ key: CodingKeys, _ fallback: T) -> T {
            (try? c.decodeIfPresent(T.self, forKey: key)) ?? fallback
        }
        showNumberRow = value(.showNumberRow, d.showNumberRow)
        showSpecialKeys = value(.showSpecialKeys, d.showSpecialKeys)
        showToolbar = value(.showToolbar, d.showToolbar)
        inputMode = value(.inputMode, d.inputMode)
        soundOn = value(.soundOn, d.soundOn)
        vibrateOn = value(.vibrateOn, d.vibrateOn)
        doubleSpacePeriod = value(.doubleSpacePeriod, d.doubleSpacePeriod)
        autoCapitalize = value(.autoCapitalize, d.autoCapitalize)
        themeId = value(.themeId, d.themeId)
        layout = value(.layout, d.layout)
        vietnameseMethod = value(.vietnameseMethod, d.vietnameseMethod)
        vietnameseEnabled = value(.vietnameseEnabled, d.vietnameseEnabled)
        englishEnabled = value(.englishEnabled, d.englishEnabled)
        clipboardHistory = value(.clipboardHistory, d.clipboardHistory)
        clipboardRetention = value(.clipboardRetention, d.clipboardRetention)
        keyPreview = value(.keyPreview, d.keyPreview)
        keyboardHeightPercent = value(.keyboardHeightPercent, d.keyboardHeightPercent)
        oneHandedMode = value(.oneHandedMode, d.oneHandedMode)
        self = normalized()
    }

    /// Chỉnh cho nhất quán: kiểu gõ Tiếng Việt, ít nhất một ngôn ngữ bật, chiều cao trong khoảng cho phép.
    func normalized() -> KeyboardSettings {
        var s = self
        // Đang gõ Tiếng Việt thì chế độ hiện tại là kiểu gõ.
        if s.inputMode != .english {
            s.vietnameseMethod = s.inputMode
        } else if s.vietnameseMethod == .english {
            s.vietnameseMethod = .telex
        }
        if !s.vietnameseEnabled && !s.englishEnabled { s.vietnameseEnabled = true }
        if s.inputMode == .english && !s.englishEnabled { s.inputMode = s.vietnameseMethod }
        if s.inputMode != .english && !s.vietnameseEnabled { s.inputMode = .english }
        s.keyboardHeightPercent = min(max(s.keyboardHeightPercent, minKeyboardHeightPercent), maxKeyboardHeightPercent)
        return s
    }

    // MARK: - Ngôn ngữ

    /// Chạm phím ngôn ngữ: Tiếng Việt <-> English.
    /// Trả nil khi chỉ bật một ngôn ngữ (không có gì để đổi).
    func toggledLanguage() -> KeyboardSettings? {
        guard vietnameseEnabled && englishEnabled else { return nil }
        var s = self
        s.inputMode = inputMode == .english ? vietnameseMethod : .english
        return s
    }

    /// Chọn kiểu gõ Tiếng Việt; đang gõ Tiếng Việt thì đổi luôn chế độ hiện tại. `.english` bị bỏ qua.
    func withVietnameseMethod(_ method: InputMode) -> KeyboardSettings {
        guard method != .english else { return self }
        var s = self
        s.vietnameseMethod = method
        if inputMode != .english { s.inputMode = method }
        return s
    }

    /// Bật/tắt ngôn ngữ; tắt ngôn ngữ đang dùng thì chuyển sang ngôn ngữ còn lại. Tắt cả hai bị từ chối.
    func withLanguagesEnabled(vietnamese: Bool, english: Bool) -> KeyboardSettings {
        guard vietnamese || english else { return self }
        var s = self
        s.vietnameseEnabled = vietnamese
        s.englishEnabled = english
        if inputMode == .english && !english {
            s.inputMode = vietnameseMethod
        } else if inputMode != .english && !vietnamese {
            s.inputMode = .english
        }
        return s
    }

    /// Theme đang chọn.
    var theme: KeyboardTheme { Themes.byId(themeId) }
}
