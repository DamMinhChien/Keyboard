import SwiftUI

/// Bảng sửa văn bản bản iOS. Extension không đặt được vùng chọn nên chỉ có: ← →, đầu/cuối dòng, dán, xoá.
struct EditPanel: View {
    let theme: KeyboardTheme
    let height: CGFloat
    let onAction: (KeyAction) -> Void

    var body: some View {
        VStack(spacing: 0) {
            PanelHeader(title: "Sửa văn bản", theme: theme, onBack: { onAction(.closePanel) })
            HStack(spacing: 0) {
                cell(.left, repeats: true) { panelIcon("chevron.left", theme: theme, size: 24) }
                cell(.right, repeats: true) { panelIcon("chevron.right", theme: theme, size: 24) }
                cell(.paste) { panelLabel("DÁN", theme: theme) }
            }
            .frame(maxHeight: .infinity)
            HStack(spacing: 0) {
                cell(.home) { panelIcon("arrow.left.to.line", theme: theme) }
                cell(.end) { panelIcon("arrow.right.to.line", theme: theme) }
                cell(.backspace, repeats: true) { panelIcon("delete.left", theme: theme) }
            }
            .frame(maxHeight: .infinity)
        }
        .frame(height: height)
    }

    private func cell<C: View>(_ command: EditCommand, repeats: Bool = false, @ViewBuilder _ content: @escaping () -> C) -> some View {
        PanelCell(theme: theme, repeats: repeats, onFire: { onAction(.edit(command)) }, content: content)
    }
}
