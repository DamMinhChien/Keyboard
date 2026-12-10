import Foundation
import KeyboardCore

let minKeyboardHeightPercent = Int(KeyboardSettingsKt.MIN_KEYBOARD_HEIGHT_PERCENT)
let maxKeyboardHeightPercent = Int(KeyboardSettingsKt.MAX_KEYBOARD_HEIGHT_PERCENT)

/// Cài đặt bàn phím, dùng chung cho app và extension. Dữ liệu và mọi quy tắc (chuẩn hoá, đổi ngôn ngữ) ở Kotlin
/// (`KeyboardCore.KeyboardSettings`); struct này chỉ là bản Swift của các trường iOS dùng để SwiftUI sửa từng trường.
/// Trường Android có mà iOS chưa dùng (gợi ý từ, gõ vuốt, ảnh bảng tạm, thời gian giữ phím) luôn là mặc định.
struct KeyboardSettings: Equatable {
    var showNumberRow: Bool
    var showSpecialKeys: Bool
    var showToolbar: Bool
    var inputMode: InputMode
    var soundOn: Bool
    var vibrateOn: Bool
    var doubleSpacePeriod: Bool
    var autoCapitalize: Bool
    var themeId: String
    var layout: KeyboardLayoutType
    var vietnameseMethod: InputMode
    var vietnameseEnabled: Bool
    var englishEnabled: Bool
    var clipboardHistory: Bool
    var clipboardRetention: ClipRetention
    var keyPreview: Bool
    var keyboardHeightPercent: Int
    var oneHandedMode: OneHandedMode

    /// Mặc định của Kotlin (map rỗng: mọi trường rơi về mặc định).
    init() {
        self.init(core: KeyboardSettingsKt.settingsFromMap(m: [:]))
    }

    init(core c: KeyboardCore.KeyboardSettings) {
        showNumberRow = c.showNumberRow
        showSpecialKeys = c.showSpecialKeys
        showToolbar = c.showToolbar
        inputMode = InputMode(core: c.inputMode)
        soundOn = c.soundOn
        vibrateOn = c.vibrateOn
        doubleSpacePeriod = c.doubleSpacePeriod
        autoCapitalize = c.autoCapitalize
        themeId = c.themeId
        layout = KeyboardLayoutType(core: c.layout)
        vietnameseMethod = InputMode(core: c.vietnameseMethod)
        vietnameseEnabled = c.vietnameseEnabled
        englishEnabled = c.englishEnabled
        clipboardHistory = c.clipboardHistory
        clipboardRetention = ClipRetention(core: c.clipboardRetention)
        keyPreview = c.keyPreview
        keyboardHeightPercent = Int(c.keyboardHeightPercent)
        oneHandedMode = OneHandedMode(core: c.oneHandedMode)
    }

    /// Dạng lưu: toàn kiểu Swift thuần (Bool, Int, String), hợp lệ cho UserDefaults.
    var dictionary: [String: Any] {
        [
            "showNumberRow": showNumberRow,
            "showSpecialKeys": showSpecialKeys,
            "showToolbar": showToolbar,
            "inputMode": inputMode.rawValue,
            "soundOn": soundOn,
            "vibrateOn": vibrateOn,
            "doubleSpacePeriod": doubleSpacePeriod,
            "autoCapitalize": autoCapitalize,
            "themeId": themeId,
            "layout": layout.rawValue,
            "vietnameseMethod": vietnameseMethod.rawValue,
            "vietnameseEnabled": vietnameseEnabled,
            "englishEnabled": englishEnabled,
            "clipboardHistory": clipboardHistory,
            "clipboardRetention": clipboardRetention.rawValue,
            "keyPreview": keyPreview,
            "keyboardHeightPercent": keyboardHeightPercent,
            "oneHandedMode": oneHandedMode.rawValue,
        ]
    }

    /// Các khoá kiểu số nguyên trong `dictionary`.
    private static let intKeys: Set<String> = ["keyboardHeightPercent"]

    /// Dựng bản Kotlin từ `dictionary` (hoặc dữ liệu đọc từ UserDefaults). Ép kiểu rõ ràng bằng KotlinInt/KotlinBoolean:
    /// NSNumber trần có thể thành Long bên Kotlin và bị `as? Int` loại. Kotlin tự chỉnh giá trị sai về mặc định.
    static func core(from stored: [String: Any]) -> KeyboardCore.KeyboardSettings {
        var m: [String: Any] = [:]
        for (key, value) in stored {
            if let s = value as? String {
                m[key] = s
            } else if let n = value as? NSNumber {
                m[key] = intKeys.contains(key) ? KotlinInt(int: n.int32Value) : KotlinBoolean(bool: n.boolValue)
            }
        }
        return KeyboardSettingsKt.settingsFromMap(m: m)
    }

    var core: KeyboardCore.KeyboardSettings { KeyboardSettings.core(from: dictionary) }

    /// Chỉnh cho nhất quán (ít nhất một ngôn ngữ bật, chiều cao trong khoảng...) theo quy tắc của Kotlin.
    func normalized() -> KeyboardSettings { KeyboardSettings(core: core) }

    /// Chạm phím ngôn ngữ: Tiếng Việt <-> English. Trả nil khi chỉ bật một ngôn ngữ.
    func toggledLanguage() -> KeyboardSettings? {
        LanguageSwitchKt.toggledLanguage(core).map { KeyboardSettings(core: $0) }
    }

    /// Chọn kiểu gõ Tiếng Việt; đang gõ Tiếng Việt thì đổi luôn chế độ hiện tại.
    func withVietnameseMethod(_ method: InputMode) -> KeyboardSettings {
        KeyboardSettings(core: LanguageSwitchKt.withVietnameseMethod(core, method: method.core))
    }

    /// Bật/tắt ngôn ngữ; tắt cả hai bị từ chối.
    func withLanguagesEnabled(vietnamese: Bool, english: Bool) -> KeyboardSettings {
        KeyboardSettings(core: LanguageSwitchKt.withLanguagesEnabled(core, vietnamese: vietnamese, english: english))
    }

    /// Theme đang chọn.
    var theme: KeyboardTheme { Themes.byId(themeId) }
}

/// Kho cài đặt trong App Group: app ghi, extension đọc (và ngược lại với cài đặt nhanh).
/// Lưu bằng UserDefaults của App Group (NSUserDefaults dưới multiplatform-settings), mỗi trường một khoá trong một từ điển.
final class SettingsStore {
    static let appGroupId = "group.com.damminhchien.keyboard"
    private static let settingsKey = "keyboard_settings_v2"
    private static let fullAccessKey = "extension_has_full_access"

    private let defaults: UserDefaults

    /// Mặc định dùng App Group; nếu chưa bật capability thì rơi về `.standard` để app vẫn chạy (extension sẽ không thấy dữ liệu).
    init(defaults: UserDefaults? = nil) {
        self.defaults = defaults ?? UserDefaults(suiteName: SettingsStore.appGroupId) ?? .standard
    }

    func load() -> KeyboardSettings {
        guard let stored = defaults.dictionary(forKey: SettingsStore.settingsKey) else { return KeyboardSettings() }
        return KeyboardSettings(core: KeyboardSettings.core(from: stored))
    }

    func save(_ settings: KeyboardSettings) {
        defaults.set(settings.normalized().dictionary, forKey: SettingsStore.settingsKey)
    }

    /// Đọc, biến đổi, ghi lại và trả bản mới.
    @discardableResult
    func update(_ transform: (KeyboardSettings) -> KeyboardSettings) -> KeyboardSettings {
        let next = transform(load()).normalized()
        save(next)
        return next
    }

    /// Extension ghi mỗi lần hiện để app biết người dùng đã bật Full Access chưa.
    var extensionHasFullAccess: Bool {
        get { defaults.bool(forKey: SettingsStore.fullAccessKey) }
        set { defaults.set(newValue, forKey: SettingsStore.fullAccessKey) }
    }

    /// Dùng cho kho khác (bảng tạm, emoji gần đây) chung App Group.
    var rawDefaults: UserDefaults { defaults }
}
