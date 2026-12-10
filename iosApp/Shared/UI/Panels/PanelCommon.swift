import SwiftUI

/// Tiêu đề chung của các bảng: nút quay lại, tên bảng ở giữa, nút phụ bên phải.
struct PanelHeader<Trailing: View>: View {
    let title: String
    let theme: KeyboardTheme
    let onBack: () -> Void
    @ViewBuilder let trailing: () -> Trailing

    var body: some View {
        HStack(spacing: 0) {
            Button(action: onBack) {
                Image(systemName: "chevron.left")
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(Color(argb: theme.toolbarIconColor))
                    .frame(width: KeyboardMetrics.topRowHeight, height: KeyboardMetrics.topRowHeight)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Quay lại")
            Text(title)
                .font(.system(size: 16))
                .foregroundColor(Color(argb: theme.keyTextColor))
                .lineLimit(1)
                .frame(maxWidth: .infinity)
            HStack(spacing: 0) { trailing() }
            Color.clear.frame(width: 4)
        }
        .frame(height: KeyboardMetrics.topRowHeight)
    }
}

extension PanelHeader where Trailing == EmptyView {
    init(title: String, theme: KeyboardTheme, onBack: @escaping () -> Void) {
        self.init(title: title, theme: theme, onBack: onBack, trailing: { EmptyView() })
    }
}

/// Ô nhấn của bảng: bắn ngay khi nhấn; [repeats] thì giữ để lặp (sau 0,4 giây thì cứ 60 ms một lần).
struct PanelCell<Content: View>: View {
    let theme: KeyboardTheme
    var repeats = false
    var background: Color? = nil
    let onFire: () -> Void
    @ViewBuilder let content: () -> Content

    @GestureState private var isDown = false
    @State private var pressed = false
    @State private var started = false
    @State private var task: Task<Void, Never>?

    var body: some View {
        content()
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(pressed ? Color(argb: theme.keyPressedColor) : (background ?? Color(argb: theme.keyColor)))
            .clipShape(RoundedRectangle(cornerRadius: 6, style: .continuous))
            .padding(2)
            .contentShape(Rectangle())
            .gesture(
                DragGesture(minimumDistance: 0)
                    .updating($isDown) { _, state, _ in state = true }
                    .onChanged { _ in
                        guard !started else { return }
                        started = true
                        pressed = true
                        onFire()
                        if repeats {
                            task = Task { @MainActor in
                                try? await Task.sleep(nanoseconds: 400_000_000)
                                while !Task.isCancelled {
                                    onFire()
                                    try? await Task.sleep(nanoseconds: 60_000_000)
                                }
                            }
                        }
                    }
                    .onEnded { _ in finish() }
            )
            .onChange(of: isDown) { down in if !down { finish() } }
            .onDisappear { finish() }
    }

    private func finish() {
        task?.cancel()
        task = nil
        pressed = false
        started = false
    }
}

/// Nhãn chữ của một ô bảng.
func panelLabel(_ text: String, theme: KeyboardTheme, size: CGFloat = 13) -> some View {
    Text(text)
        .font(.system(size: size))
        .foregroundColor(Color(argb: theme.keyTextColor))
        .multilineTextAlignment(.center)
        .lineLimit(2)
}

func panelIcon(_ symbol: String, theme: KeyboardTheme, size: CGFloat = 20) -> some View {
    Image(systemName: symbol)
        .font(.system(size: size))
        .foregroundColor(Color(argb: theme.toolbarIconColor))
}
