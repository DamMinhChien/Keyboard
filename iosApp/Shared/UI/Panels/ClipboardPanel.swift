import SwiftUI

/// Bảng tạm bản iOS. Extension không theo dõi được clipboard nền nên có nút "Lưu clipboard hiện tại"
/// (cần Full Access). Chạm một dòng để chèn; ghim, xoá từng mục. Chỉ lưu chữ.
struct ClipboardPanel: View {
    let ui: KeyboardUiState
    let height: CGFloat
    let onAction: (KeyAction) -> Void

    @State private var pinnedOnly = false

    private var theme: KeyboardTheme { ui.theme }

    private var shown: [ClipItem] {
        pinnedOnly ? ui.clipboard.filter { $0.pinned } : ui.clipboard
    }

    var body: some View {
        VStack(spacing: 0) {
            PanelHeader(title: "Bảng tạm", theme: theme, onBack: { onAction(.closePanel) }) {
                headerButton(pinnedOnly ? "pin.fill" : "pin", label: "Chỉ mục đã ghim") { pinnedOnly.toggle() }
                headerButton("trash", label: "Xoá các mục chưa ghim") { onAction(.clip(.clear, "")) }
            }
            if !ui.settings.clipboardHistory {
                message("Lịch sử bảng tạm đang tắt. Bật trong app ở mục Cài đặt.")
            } else {
                Button { onAction(.clip(.saveCurrent, "")) } label: {
                    HStack(spacing: 6) {
                        Image(systemName: "square.and.arrow.down")
                        Text("Lưu clipboard hiện tại")
                    }
                    .font(.system(size: 13))
                    .foregroundColor(Color(argb: theme.accentColor))
                    .frame(maxWidth: .infinity, minHeight: 30)
                    .background(RoundedRectangle(cornerRadius: 6, style: .continuous).fill(Color(argb: theme.keyColor)))
                    .padding(.horizontal, 4)
                }
                .buttonStyle(.plain)
                if let notice = ui.notice {
                    Text(notice)
                        .font(.system(size: 11))
                        .foregroundColor(Color(argb: theme.accentColor))
                        .padding(.horizontal, 8).padding(.top, 2)
                }
                if shown.isEmpty {
                    message(pinnedOnly ? "Chưa ghim mục nào." : "Chưa có gì. Sao chép chữ ở app khác rồi bấm Lưu.")
                } else {
                    ScrollView {
                        LazyVStack(spacing: 2) {
                            ForEach(shown) { item in row(item) }
                        }
                        .padding(.horizontal, 4).padding(.top, 2)
                    }
                }
            }
            Spacer(minLength: 0)
        }
        .frame(height: height)
    }

    private func row(_ item: ClipItem) -> some View {
        HStack(spacing: 0) {
            Button { onAction(.commitText(item.text)) } label: {
                Text(item.text.replacingOccurrences(of: "\n", with: " "))
                    .font(.system(size: 14))
                    .foregroundColor(Color(argb: theme.keyTextColor))
                    .lineLimit(1)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, 8)
                    .frame(height: 36)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            headerButton(item.pinned ? "pin.fill" : "pin", label: item.pinned ? "Bỏ ghim" : "Ghim") {
                onAction(.clip(item.pinned ? .unpin : .pin, item.text))
            }
            headerButton("trash", label: "Xoá") { onAction(.clip(.delete, item.text)) }
        }
        .background(RoundedRectangle(cornerRadius: 6, style: .continuous).fill(Color(argb: theme.keyColor)))
    }

    private func headerButton(_ symbol: String, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 16))
                .foregroundColor(Color(argb: theme.toolbarIconColor))
                .frame(width: 36, height: 36)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }

    private func message(_ text: String) -> some View {
        Text(text)
            .font(.system(size: 13))
            .foregroundColor(Color(argb: theme.toolbarIconColor))
            .multilineTextAlignment(.center)
            .padding(16)
            .frame(maxWidth: .infinity)
    }
}
