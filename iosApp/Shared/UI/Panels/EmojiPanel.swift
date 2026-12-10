import SwiftUI

/// Bảng emoji: hàng tab danh mục, lưới 8 cột, hàng dưới có ABC và Xoá.
struct EmojiPanel: View {
    let theme: KeyboardTheme
    let recent: [String]
    let height: CGFloat
    let onAction: (KeyAction) -> Void

    @State private var category: EmojiCategory = .smileys
    @State private var didPickInitial = false

    private var emojis: [String] {
        category == .recent ? recent : EmojiData.emojis(in: category)
    }

    var body: some View {
        VStack(spacing: 0) {
            tabs
            ZStack {
                if emojis.isEmpty {
                    Text("Chưa có emoji gần đây")
                        .font(.system(size: 13))
                        .foregroundColor(Color(argb: theme.toolbarIconColor))
                } else {
                    ScrollView {
                        LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 0), count: 8), spacing: 2) {
                            ForEach(Array(emojis.enumerated()), id: \.offset) { _, e in
                                Button { onAction(.commitText(e)) } label: {
                                    Text(e)
                                        .font(.system(size: category == .emoticons ? 13 : 26))
                                        .minimumScaleFactor(0.5)
                                        .lineLimit(1)
                                        .foregroundColor(Color(argb: theme.keyTextColor))
                                        .frame(maxWidth: .infinity, minHeight: 38)
                                        .contentShape(Rectangle())
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.horizontal, 2)
                    }
                    .id(category)
                }
            }
            .frame(maxHeight: .infinity)
            bottomRow
        }
        .frame(height: height)
        .onAppear {
            // Có emoji gần đây thì mở tab đó trước, giống bản Android.
            if !didPickInitial {
                didPickInitial = true
                if !recent.isEmpty { category = .recent }
            }
        }
    }

    private var tabs: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 2) {
                ForEach(EmojiCategory.allCases, id: \.self) { c in
                    Button { category = c } label: {
                        Text(c.tabIcon)
                            .font(.system(size: 18))
                            .frame(width: 40, height: KeyboardMetrics.topRowHeight)
                            .background(
                                RoundedRectangle(cornerRadius: 6, style: .continuous)
                                    .fill(c == category ? Color(argb: theme.accentColor).opacity(0.3) : Color.clear)
                            )
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(c.label)
                }
            }
            .padding(.horizontal, 2)
        }
        .frame(height: KeyboardMetrics.topRowHeight)
    }

    private var bottomRow: some View {
        HStack(spacing: 0) {
            Button { onAction(.closePanel) } label: {
                panelLabel("ABC", theme: theme, size: 16)
                    .frame(width: 64, height: 40)
                    .background(RoundedRectangle(cornerRadius: 6, style: .continuous).fill(Color(argb: theme.functionKeyColor)))
                    .padding(2)
            }
            .buttonStyle(.plain)
            Spacer(minLength: 0)
            PanelCell(theme: theme, repeats: true, background: Color(argb: theme.functionKeyColor),
                      onFire: { onAction(.backspace) }) {
                panelIcon("delete.left", theme: theme)
            }
            .frame(width: 64, height: 44)
        }
        .frame(height: 44)
    }
}
