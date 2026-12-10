import SwiftUI

/// Model cho extension: controller đổi `ui`, SwiftUI vẽ lại.
final class KeyboardModel: ObservableObject {
    @Published var ui: KeyboardUiState

    init(ui: KeyboardUiState) {
        self.ui = ui
    }
}

/// Vỏ gắn model vào [KeyboardView] (dùng trong extension).
struct KeyboardRootView: View {
    @ObservedObject var model: KeyboardModel
    let onAction: (KeyAction) -> Void
    var onFeedback: () -> Void = {}
    var globe: (() -> AnyView)? = nil

    var body: some View {
        KeyboardView(ui: model.ui, onAction: onAction, onFeedback: onFeedback, globe: globe)
    }
}

/// Toàn bộ giao diện bàn phím: thanh công cụ, thân phím hoặc một bảng (emoji, bảng tạm...).
/// Chỉ đọc [ui] và báo mọi thao tác qua [onAction]. Dùng cả cho thumbnail trong app (onAction rỗng).
struct KeyboardView: View {
    let ui: KeyboardUiState
    let onAction: (KeyAction) -> Void
    var onFeedback: () -> Void = {}
    /// Nút quả địa cầu của UIKit (chỉ extension cấp); nil thì phím chỉ để vẽ.
    var globe: (() -> AnyView)? = nil

    @State private var preview: PreviewState?

    private var keyHeight: CGFloat {
        KeyboardMetrics.keyHeight(heightPercent: ui.settings.keyboardHeightPercent, landscape: ui.landscape)
    }

    private var bodyHeight: CGFloat {
        keyHeight * CGFloat(KeyboardMetrics.bodyRowCount(numberRowShown: ui.settings.showNumberRow))
    }

    var body: some View {
        GeometryReader { root in
            ZStack(alignment: .topLeading) {
                ThemeBackground(theme: ui.theme)
                OneHandedFrame(mode: ui.settings.oneHandedMode, theme: ui.theme, onAction: onAction) {
                    VStack(spacing: 0) {
                        if let panel = ui.panel {
                            // Bảng tự vẽ tiêu đề, thay cả thanh công cụ lẫn thân phím và giữ nguyên chiều cao.
                            PanelBody(panel: panel, ui: ui, height: KeyboardMetrics.topRowHeight + bodyHeight, onAction: onAction)
                        } else {
                            if ui.settings.showToolbar { ToolbarView(ui: ui, onAction: onAction) }
                            KeyBody(ui: ui, keyHeight: keyHeight, onAction: onAction, onPreview: { preview = $0 },
                                    onFeedback: onFeedback, globe: globe)
                        }
                    }
                    .padding(.horizontal, 2)
                    .padding(.vertical, 4)
                }
                if let p = preview {
                    PreviewBubble(theme: ui.theme, state: p, rootWidth: root.size.width)
                }
            }
            .coordinateSpace(name: "kb")
        }
        .frame(height: ui.totalHeight)
        // Đổi bảng hoặc trang thì bong bóng cũ không còn ý nghĩa.
        .onChange(of: ui.panel == nil) { _ in preview = nil }
        .onChange(of: ui.keyboardState.page) { _ in preview = nil }
    }
}

// MARK: - Bong bóng phóng to

private struct PreviewBubble: View {
    let theme: KeyboardTheme
    let state: PreviewState
    let rootWidth: CGFloat

    var body: some View {
        let w = state.rect.width * KeyboardMetrics.previewScale
        let h = state.rect.height * KeyboardMetrics.previewScale
        let x = min(max(state.rect.midX - w / 2, 0), max(rootWidth - w, 0))
        let y = max(state.rect.maxY - h, 0)
        // Phím trong suốt (RGB Circle...) thì lấy màu nền thay.
        let fillArgb = (theme.keyColor >> 24) == 0 ? (theme.backgroundColors.last ?? theme.keyColor) : theme.keyColor
        ZStack {
            RoundedRectangle(cornerRadius: 10, style: .continuous).fill(Color(argb: fillArgb))
            RoundedRectangle(cornerRadius: 10, style: .continuous)
                .strokeBorder(Color(argb: theme.accentColor).opacity(0.8), lineWidth: 1.5)
            Text(state.label).font(.system(size: 30)).foregroundColor(Color(argb: theme.keyTextColor))
        }
        .frame(width: w, height: h)
        .shadow(color: Color.black.opacity(0.35), radius: 4, y: 2)
        .offset(x: x, y: y)
        .allowsHitTesting(false)
    }
}

// MARK: - Một tay

/// Chế độ một tay: phím chiếm 0.82 bề rộng ở một bên, bên kia là cột nút đổi bên và thoát.
private struct OneHandedFrame<Content: View>: View {
    let mode: OneHandedMode
    let theme: KeyboardTheme
    let onAction: (KeyAction) -> Void
    @ViewBuilder let content: () -> Content

    var body: some View {
        if mode == .off {
            content()
        } else {
            GeometryReader { geo in
                let keyWidth = geo.size.width * KeyboardMetrics.oneHandedKeyFraction
                let sideWidth = geo.size.width - keyWidth
                HStack(spacing: 0) {
                    if mode == .right { side.frame(width: sideWidth) }
                    content().frame(width: keyWidth)
                    if mode == .left { side.frame(width: sideWidth) }
                }
            }
        }
    }

    private var side: some View {
        VStack(spacing: 0) {
            sideButton("arrow.left.arrow.right", "Đổi bên") {
                onAction(.changeSettings { var s = $0; s.oneHandedMode = s.oneHandedMode.swapped; return s })
            }
            sideButton("arrow.up.left.and.arrow.down.right", "Thoát chế độ một tay") {
                onAction(.changeSettings { var s = $0; s.oneHandedMode = .off; return s })
            }
        }
    }

    private func sideButton(_ symbol: String, _ label: String, _ action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 22))
                .foregroundColor(Color(argb: theme.toolbarIconColor))
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }
}

// MARK: - Thanh công cụ

private struct ToolbarView: View {
    let ui: KeyboardUiState
    let onAction: (KeyAction) -> Void

    var body: some View {
        HStack(spacing: 0) {
            ForEach(KeyboardToolbarItem.allCases, id: \.self) { item in
                let active = item == .oneHanded && ui.settings.oneHandedMode != .off
                Button { onAction(item.action) } label: {
                    Image(systemName: item.symbol)
                        .font(.system(size: 19))
                        .foregroundColor(Color(argb: active ? ui.theme.accentColor : ui.theme.toolbarIconColor))
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(item.label)
            }
        }
        .frame(height: KeyboardMetrics.topRowHeight)
    }
}

// MARK: - Bảng

private struct PanelBody: View {
    let panel: KeyboardPanel
    let ui: KeyboardUiState
    let height: CGFloat
    let onAction: (KeyAction) -> Void

    var body: some View {
        switch panel {
        case .emoji: EmojiPanel(theme: ui.theme, recent: ui.recentEmojis, height: height, onAction: onAction)
        case .clipboard: ClipboardPanel(ui: ui, height: height, onAction: onAction)
        case .edit: EditPanel(theme: ui.theme, height: height, onAction: onAction)
        case .settings: QuickSettingsPanel(theme: ui.theme, settings: ui.settings, height: height, onAction: onAction)
        case .themes: ThemesPanel(theme: ui.theme, height: height, onAction: onAction)
        }
    }
}

// MARK: - Thân phím

private struct KeyBody: View {
    let ui: KeyboardUiState
    let keyHeight: CGFloat
    let onAction: (KeyAction) -> Void
    let onPreview: (PreviewState?) -> Void
    let onFeedback: () -> Void
    let globe: (() -> AnyView)?

    var body: some View {
        let settings = ui.settings
        let page = ui.keyboardState.page
        let globeKey = ui.needsNextKeyboardKey
        let rows: [[Key]] = page == .letters
            ? Layouts.letters(settings.layout, nextKeyboard: globeKey)
            : Layouts.symbols(page, numberRowShown: settings.showNumberRow, nextKeyboard: globeKey)
        // Hàng số dùng chung cho mọi trang để chiều cao không nhảy khi đổi trang.
        VStack(spacing: 0) {
            if settings.showNumberRow {
                KeyRow(keys: Layouts.numberRow, ui: ui, keyHeight: keyHeight, onAction: onAction,
                       onPreview: onPreview, onFeedback: onFeedback, globe: globe)
            }
            ForEach(rows.indices, id: \.self) { i in
                KeyRow(keys: rows[i], ui: ui, keyHeight: keyHeight, onAction: onAction,
                       onPreview: onPreview, onFeedback: onFeedback, globe: globe)
            }
        }
        // Đổi trang thì dựng lại phím: cử chỉ đang chạy (lặp Backspace...) bị huỷ.
        .id(page)
    }
}

private struct KeyRow: View {
    let keys: [Key]
    let ui: KeyboardUiState
    let keyHeight: CGFloat
    let onAction: (KeyAction) -> Void
    let onPreview: (PreviewState?) -> Void
    let onFeedback: () -> Void
    let globe: (() -> AnyView)?

    var body: some View {
        let specs = keys.map { keySpec($0, ui) }
        let onlyLetters = keys.allSatisfy { key in
            if case .letter = key { return true }
            return false
        }
        // Hàng chữ ngắn hơn 10 phím thì chừa lề hai bên cho cân.
        let pad: CGFloat = (onlyLetters && keys.count < 10) ? CGFloat(10 - keys.count) / 2 : 0
        let total = specs.reduce(pad * 2) { $0 + $1.weight }
        GeometryReader { geo in
            HStack(spacing: 0) {
                if pad > 0 { Color.clear.frame(width: geo.size.width * pad / total) }
                ForEach(specs.indices, id: \.self) { i in
                    KeyView(
                        spec: specs[i], theme: ui.theme, col: (Double(i) + 0.5) / Double(specs.count),
                        onAction: onAction, onPreview: onPreview, onFeedback: onFeedback, globe: globe
                    )
                    .frame(width: geo.size.width * specs[i].weight / total)
                }
                if pad > 0 { Color.clear.frame(width: geo.size.width * pad / total) }
            }
        }
        .frame(height: keyHeight)
    }
}

/// Dựng KeySpec cho từng loại phím theo trạng thái (port keySpec của bản Android).
private func keySpec(_ key: Key, _ ui: KeyboardUiState) -> KeySpec {
    let state = ui.keyboardState
    let settings = ui.settings
    switch key {
    case .letter(let c, let hint):
        var ch = c
        if state.shift != .off && state.page == .letters && c.isLetter {
            let up = c.uppercased()
            if up.count == 1 { ch = up.first! }
        }
        let showHint = settings.showSpecialKeys && hint != nil && state.page == .letters
        return KeySpec(
            label: String(ch), action: .char(ch),
            hint: showHint ? hint : nil,
            longPress: showHint ? .char(hint!) : nil,
            preview: settings.keyPreview
        )
    case .shift:
        let d = ShiftDisplay.of(state.shift)
        return KeySpec(label: d.glyph, action: .shift, weight: 1.5, function: true,
                       highlighted: d.highlighted, underline: d.underline, accessibility: "Shift")
    case .backspace:
        return KeySpec(label: "⌫", action: .backspace, weight: 1.5, function: true, kind: .backspace, accessibility: "Xoá")
    case .symbols:
        return KeySpec(label: "?123", action: .goPage(.symbols1), weight: 1.5, function: true, fontSize: 16)
    case .letters:
        return KeySpec(label: "ABC", action: .goPage(.letters), weight: 1.5, function: true, fontSize: 16)
    case .more:
        let onFirst = state.page == .symbols1
        return KeySpec(label: onFirst ? "=\\<" : "?123", action: .goPage(onFirst ? .symbols2 : .symbols1),
                       weight: 1.5, function: true, fontSize: 16)
    case .comma:
        return KeySpec(label: ",", action: .char(","), function: true, preview: settings.keyPreview)
    case .language:
        return KeySpec(label: ui.inputMode.shortLabel, action: .toggleLanguage, function: true, fontSize: 15,
                       accessibility: "Đổi ngôn ngữ: " + ui.inputMode.spaceLabel)
    case .nextKeyboard:
        return KeySpec(label: "🌐", action: nil, function: true, kind: .globe, fontSize: 20, accessibility: "Bàn phím kế tiếp")
    case .space:
        return KeySpec(label: ui.inputMode.spaceLabel, action: .space, weight: 4, kind: .space, fontSize: 14,
                       accessibility: "Dấu cách")
    case .period:
        return KeySpec(label: ".", action: .char("."), function: true, preview: settings.keyPreview)
    case .enter:
        let k = ui.enterKind
        let long = (k.text?.count ?? 0) > 1
        return KeySpec(label: k.text ?? k.accessibilityLabel, action: .enter, weight: 1.5, function: true,
                       fontSize: long ? 16 : 22, symbol: k.symbolName, accessibility: k.accessibilityLabel)
    }
}
