import SwiftUI

/// Chọn theme ngay trong bàn phím (extension không mở được app). Danh sách đầy đủ theo nhóm có trong app.
struct ThemesPanel: View {
    let theme: KeyboardTheme
    let height: CGFloat
    let onAction: (KeyAction) -> Void

    var body: some View {
        VStack(spacing: 0) {
            PanelHeader(title: "Chủ đề", theme: theme, onBack: { onAction(.closePanel) })
            ScrollView {
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 3), spacing: 8) {
                    ForEach(Themes.all) { t in
                        Button { onAction(.changeSettings { var s = $0; s.themeId = t.id; return s }) } label: {
                            swatch(t)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(t.name)
                    }
                }
                .padding(.horizontal, 6)
                .padding(.bottom, 4)
            }
        }
        .frame(height: height)
    }

    private func swatch(_ t: KeyboardTheme) -> some View {
        let bg = t.backgroundColors.map { Color(argb: $0) }
        let selected = t.id == theme.id
        return VStack(spacing: 4) {
            ZStack {
                LinearGradient(colors: bg.count == 1 ? [bg[0], bg[0]] : bg, startPoint: .top, endPoint: .bottom)
                HStack(spacing: 3) {
                    ForEach(0..<4, id: \.self) { i in
                        RoundedRectangle(cornerRadius: 3)
                            .fill(Color(argb: (t.keyColor >> 24) == 0 ? (t.accentColors.first ?? t.keyTextColor) : (i == 3 ? t.functionKeyColor : t.keyColor)))
                            .frame(height: 14)
                    }
                }
                .padding(.horizontal, 8)
            }
            .frame(height: 40)
            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 8, style: .continuous)
                    .strokeBorder(Color(argb: theme.accentColor), lineWidth: selected ? 2 : 0)
            )
            Text(selected ? "✓ " + t.name : t.name)
                .font(.system(size: 11, weight: selected ? .bold : .regular))
                .foregroundColor(Color(argb: theme.keyTextColor))
                .lineLimit(1)
        }
    }
}
