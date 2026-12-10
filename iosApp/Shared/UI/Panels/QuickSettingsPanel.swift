import SwiftUI

/// Bảng cài đặt nhanh: lưới 4 cột; ô đang bật tô màu nhấn.
struct QuickSettingsPanel: View {
    let theme: KeyboardTheme
    let settings: KeyboardSettings
    let height: CGFloat
    let onAction: (KeyAction) -> Void

    var body: some View {
        VStack(spacing: 0) {
            PanelHeader(title: "Cài đặt nhanh", theme: theme, onBack: { onAction(.closePanel) })
            ScrollView {
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 4), count: 4), spacing: 4) {
                    ForEach(quickTiles(settings), id: \.id) { tile in
                        Button { onAction(quickTileAction(tile.id)) } label: {
                            VStack(spacing: 4) {
                                Image(systemName: tile.symbol).font(.system(size: 20))
                                Text(tile.label).font(.system(size: 11)).lineLimit(2).multilineTextAlignment(.center)
                            }
                            .foregroundColor(tile.active ? Color(argb: theme.accentColor) : Color(argb: theme.keyTextColor))
                            .frame(maxWidth: .infinity, minHeight: 56)
                            .background(
                                RoundedRectangle(cornerRadius: 8, style: .continuous).fill(
                                    tile.active ? Color(argb: theme.accentColor).opacity(0.25) : Color(argb: theme.keyColor)
                                )
                            )
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(tile.label)
                    }
                }
                .padding(.horizontal, 2)
            }
        }
        .frame(height: height)
    }
}
