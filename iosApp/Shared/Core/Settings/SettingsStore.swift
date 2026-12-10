import Foundation

/// Kho cài đặt trong App Group: app ghi, extension đọc (và ngược lại với cài đặt nhanh).
final class SettingsStore {
    static let appGroupId = "group.com.damminhchien.keyboard"
    private static let settingsKey = "keyboard_settings_v1"
    private static let fullAccessKey = "extension_has_full_access"

    private let defaults: UserDefaults

    /// Mặc định dùng App Group; nếu chưa bật capability thì rơi về `.standard` để app vẫn chạy (extension sẽ không thấy dữ liệu).
    init(defaults: UserDefaults? = nil) {
        self.defaults = defaults ?? UserDefaults(suiteName: SettingsStore.appGroupId) ?? .standard
    }

    func load() -> KeyboardSettings {
        guard let data = defaults.data(forKey: SettingsStore.settingsKey),
              let settings = try? JSONDecoder().decode(KeyboardSettings.self, from: data)
        else { return KeyboardSettings() }
        return settings
    }

    func save(_ settings: KeyboardSettings) {
        guard let data = try? JSONEncoder().encode(settings.normalized()) else { return }
        defaults.set(data, forKey: SettingsStore.settingsKey)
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
