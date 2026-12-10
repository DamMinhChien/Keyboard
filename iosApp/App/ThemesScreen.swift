import SwiftUI

/// Tab "Giao diện": lưới thumbnail theme, lọc theo nhóm, chạm để chọn.
struct ThemesScreen: View {
    @EnvironmentObject private var model: AppModel
    @State private var category: ThemeCategory = .hot

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                Picker("Nhóm", selection: $category) {
                    ForEach(ThemeCategory.allCases, id: \.self) { c in Text(c.label).tag(c) }
                }
                .pickerStyle(.segmented)
                .padding(.horizontal, 16)
                .padding(.vertical, 8)

                ScrollView {
                    LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 16) {
                        ForEach(Themes.inCategory(category)) { theme in
                            ThemeCard(theme: theme, selected: theme.id == model.settings.themeId) {
                                model.update { var s = $0; s.themeId = theme.id; return s }
                            }
                        }
                    }
                    .padding(16)
                }
            }
            .navigationTitle("BÀN PHÍM")
        }
    }
}

/// Kích thước tự nhiên của bàn phím để vẽ thumbnail rồi thu nhỏ (khớp bản Android: 360 x 308).
private let designWidth: CGFloat = 360
private let designHeight: CGFloat = 308

private struct ThemeCard: View {
    let theme: KeyboardTheme
    let selected: Bool
    let onTap: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Color.clear
                .aspectRatio(designWidth / designHeight, contentMode: .fit)
                .overlay(
                    GeometryReader { geo in
                        KeyboardView(ui: KeyboardUiState(theme: theme, settings: KeyboardSettings()), onAction: { _ in })
                            .frame(width: designWidth, height: designHeight)
                            .environment(\.effectsAnimated, false)
                            .scaleEffect(geo.size.width / designWidth, anchor: .topLeading)
                            .frame(width: geo.size.width, height: geo.size.height, alignment: .topLeading)
                    }
                )
                .allowsHitTesting(false)
                .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                .overlay(alignment: .topTrailing) {
                    if selected {
                        Text("✓ Đang dùng")
                            .font(.caption)
                            .foregroundColor(.white)
                            .padding(.horizontal, 10).padding(.vertical, 4)
                            .background(Capsule().fill(Color.black.opacity(0.8)))
                            .padding(8)
                    }
                }
            Text(theme.name)
                .font(.body)
                .fontWeight(selected ? .bold : .regular)
        }
        .contentShape(Rectangle())
        .onTapGesture(perform: onTap)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(theme.name + (selected ? ", đang dùng" : ""))
        .accessibilityAddTraits(.isButton)
    }
}
