import SwiftUI

@main
struct KeyboardApp: App {
    @StateObject private var model = AppModel()
    @Environment(\.scenePhase) private var scenePhase

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(model)
                .onChange(of: scenePhase) { phase in
                    // Quay lại app (vd. sau khi bật bàn phím ở Cài đặt iOS, hoặc đổi cài đặt nhanh trong bàn phím).
                    if phase == .active { model.reload() }
                }
        }
    }
}

/// Trạng thái của app: cài đặt dùng chung với extension qua App Group, và tình trạng bật bàn phím.
final class AppModel: ObservableObject {
    private let store = SettingsStore()

    @Published private(set) var settings: KeyboardSettings
    /// Bàn phím đã được thêm trong Cài đặt iOS chưa (đoán từ danh sách bàn phím đang hoạt động).
    @Published private(set) var keyboardAdded = false
    /// Lần gần nhất bàn phím hiện lên, hệ thống có cho Full Access không.
    @Published private(set) var fullAccess = false

    init() {
        settings = store.load()
        refreshStatus()
    }

    func reload() {
        settings = store.load()
        refreshStatus()
    }

    func update(_ transform: (KeyboardSettings) -> KeyboardSettings) {
        settings = store.update(transform)
    }

    private func refreshStatus() {
        let prefix = Bundle.main.bundleIdentifier ?? "com.damminhchien.keyboard"
        keyboardAdded = UITextInputMode.activeInputModes.contains { mode in
            // "identifier" không có trong API công khai nhưng đọc được qua KVC; chỉ dùng để gợi ý trạng thái.
            guard mode.responds(to: Selector(("identifier"))),
                  let id = mode.value(forKey: "identifier") as? String else { return false }
            return id.hasPrefix(prefix)
        }
        fullAccess = store.extensionHasFullAccess
    }
}

struct RootView: View {
    @EnvironmentObject private var model: AppModel
    @State private var tab = 0

    var body: some View {
        TabView(selection: $tab) {
            ThemesScreen()
                .tabItem { Label("Giao diện", systemImage: "paintpalette") }
                .tag(0)
            SettingsScreen()
                .tabItem { Label("Cài đặt", systemImage: "gearshape") }
                .tag(1)
            SetupScreen()
                .tabItem { Label("Hướng dẫn", systemImage: "keyboard") }
                .tag(2)
        }
        .onAppear {
            // Chưa thêm bàn phím thì mở thẳng màn hướng dẫn.
            if !model.keyboardAdded { tab = 2 }
        }
    }
}
