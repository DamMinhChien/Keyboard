import SwiftUI

enum KeyKind { case tap, backspace, space, globe }

/// Mô tả một phím để vẽ và xử lý chạm (port KeySpec của bản Android).
struct KeySpec {
    var label: String
    var action: KeyAction?
    var weight: CGFloat = 1
    var function = false
    var hint: Character? = nil
    var longPress: KeyAction? = nil
    var kind: KeyKind = .tap
    var fontSize: CGFloat = 22
    /// Có bong bóng phóng to khi nhấn (đã tính cả cài đặt keyPreview).
    var preview = false
    /// Tên SF Symbol thay cho chữ (Enter).
    var symbol: String? = nil
    /// Đảo màu phím (Shift một lần hoặc Caps Lock).
    var highlighted = false
    var underline = false
    var accessibility: String? = nil
}

/// Bong bóng phóng to phím: nhãn và khung của phím trong hệ toạ độ "kb" của bàn phím.
struct PreviewState: Equatable {
    let label: String
    let rect: CGRect
}

private struct CellFrameKey: PreferenceKey {
    static var defaultValue: CGRect = .zero
    static func reduce(value: inout CGRect, nextValue: () -> CGRect) { value = nextValue() }
}

/// Một phím. Chạm xử lý bằng DragGesture(minimumDistance: 0) để biết lúc nhấn xuống/nhả ra:
/// - phím thường: bắn khi nhả (nếu ngón tay còn ở trong phím), giữ lâu thì bắn `longPress`;
/// - Backspace: bắn ngay khi nhấn, giữ thì lặp (xoá ký tự, sau 10 lần thì xoá từ);
/// - phím cách: kéo ngang dời con trỏ, nhả mà chưa kéo thì là một cú chạm;
/// - quả địa cầu: nút UIKit do extension cấp (`globe`), không dùng gesture.
struct KeyView: View {
    let spec: KeySpec
    let theme: KeyboardTheme
    let col: Double
    let onAction: (KeyAction) -> Void
    let onPreview: (PreviewState?) -> Void
    let onFeedback: () -> Void
    let globe: (() -> AnyView)?

    @GestureState private var isDown = false
    @State private var started = false
    @State private var armed = false
    @State private var pressed = false
    @State private var frame: CGRect = .zero
    @State private var holdTask: Task<Void, Never>?
    @State private var longPressFired = false
    @State private var lastCursorStep = 0
    @State private var cursorMoved = false

    var body: some View {
        let visual = ZStack {
            KeyBackground(theme: theme, pressed: pressed, function: spec.function, highlighted: spec.highlighted, col: col)
            label
            if let hint = spec.hint {
                Text(String(hint))
                    .font(.system(size: 10))
                    .foregroundColor(Color(argb: theme.keyTextColor).opacity(0.6))
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topTrailing)
                    .padding(.trailing, 4).padding(.top, 2)
            }
            if spec.underline {
                Rectangle().fill(textColor).frame(width: 16, height: 2)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
                    .padding(.bottom, 6)
            }
        }
        .padding(2)
        .contentShape(Rectangle())
        .background(
            GeometryReader { proxy in
                Color.clear.preference(key: CellFrameKey.self, value: proxy.frame(in: .named("kb")))
            }
        )
        .onPreferenceChange(CellFrameKey.self) { frame = $0 }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(spec.accessibility ?? spec.label)
        .accessibilityAddTraits(.isButton)
        .accessibilityAction { if let a = spec.action { onAction(a) } }

        if spec.kind == .globe {
            visual.overlay { if let g = globe { g() } }
        } else {
            visual
                .gesture(drag)
                .onChange(of: isDown) { down in
                    // Cử chỉ bị hệ thống huỷ: dọn timer và trạng thái nhấn, không bắn phím.
                    if !down { stopHold(); pressed = false; started = false; onPreview(nil) }
                }
                .onDisappear { stopHold() }
        }
    }

    private var textColor: Color {
        spec.highlighted ? Color(argb: theme.functionKeyColor) : keyTextColorFor(theme, col: col, function: spec.function)
    }

    @ViewBuilder private var label: some View {
        if let symbol = spec.symbol {
            Image(systemName: symbol).font(.system(size: 20)).foregroundColor(textColor)
        } else {
            Text(spec.label)
                .font(.system(size: spec.fontSize))
                .foregroundColor(textColor)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
        }
    }

    // MARK: - Cử chỉ

    private var drag: some Gesture {
        DragGesture(minimumDistance: 0)
            .updating($isDown) { _, state, _ in state = true }
            .onChanged { value in
                if !started {
                    started = true
                    begin()
                }
                if spec.kind == .space { trackCursor(value.translation.width) }
            }
            .onEnded { value in end(value) }
    }

    private func begin() {
        armed = true
        pressed = true
        longPressFired = false
        cursorMoved = false
        lastCursorStep = 0
        onFeedback()
        if spec.preview && !frame.isEmpty { onPreview(PreviewState(label: spec.label, rect: frame)) }

        switch spec.kind {
        case .backspace:
            onAction(.backspace)
            holdTask = Task { @MainActor in
                var repeatIndex = 0
                while !Task.isCancelled {
                    try? await Task.sleep(nanoseconds: UInt64(BackspaceRepeat.delay(forRepeat: repeatIndex) * 1_000_000_000))
                    if Task.isCancelled { return }
                    onAction(BackspaceRepeat.unit(forRepeat: repeatIndex) == .word ? .deleteWord : .backspace)
                    repeatIndex += 1
                }
            }
        case .tap:
            if let lp = spec.longPress {
                holdTask = Task { @MainActor in
                    try? await Task.sleep(nanoseconds: 400_000_000)
                    if Task.isCancelled { return }
                    longPressFired = true
                    onPreview(nil)
                    onAction(lp)
                }
            }
        case .space, .globe:
            break
        }
    }

    private func trackCursor(_ translationX: CGFloat) {
        let steps = Int((translationX / KeyboardMetrics.cursorStep).rounded(.towardZero))
        if steps != lastCursorStep {
            onAction(.moveCursor(steps - lastCursorStep))
            lastCursorStep = steps
            cursorMoved = true
        }
    }

    private func end(_ value: DragGesture.Value) {
        let wasArmed = armed
        armed = false
        started = false
        stopHold()
        pressed = false
        onPreview(nil)
        guard wasArmed else { return }

        switch spec.kind {
        case .backspace, .globe:
            return
        case .space:
            if !cursorMoved, let a = spec.action { onAction(a) }
        case .tap:
            let bounds = CGRect(origin: .zero, size: frame.size).insetBy(dx: -12, dy: -12)
            if !longPressFired && bounds.contains(value.location), let a = spec.action { onAction(a) }
        }
    }

    private func stopHold() {
        holdTask?.cancel()
        holdTask = nil
    }
}
