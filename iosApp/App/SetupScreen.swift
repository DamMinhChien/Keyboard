import SwiftUI

/// Tab "Hướng dẫn": các bước thêm bàn phím vào iOS, bật Full Access, và ô gõ thử.
struct SetupScreen: View {
    @EnvironmentObject private var model: AppModel
    @State private var sample = ""

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    step(1, "Thêm bàn phím",
                         "Cài đặt > Cài đặt chung > Bàn phím > Bàn phím > Thêm bàn phím mới… rồi chọn \"Bàn phím\".",
                         done: model.keyboardAdded)
                    step(2, "Cho phép truy cập đầy đủ (tuỳ chọn)",
                         "Trong danh sách bàn phím, chạm \"Bàn phím\" rồi bật \"Cho phép truy cập đầy đủ\". Cần cho rung, dán và bảng tạm; gõ chữ vẫn dùng được khi tắt.",
                         done: model.fullAccess)
                    step(3, "Chọn bàn phím khi gõ",
                         "Ở ô nhập bất kỳ, giữ nút quả địa cầu 🌐 rồi chọn \"Bàn phím\".",
                         done: nil)
                    Button("Mở Cài đặt iOS") { openSystemSettings() }
                }
                Section("GÕ THỬ") {
                    TextField("Chạm vào đây rồi chọn bàn phím", text: $sample, axis: .vertical)
                        .lineLimit(1...4)
                }
            }
            .navigationTitle("Hướng dẫn")
        }
    }

    private func step(_ n: Int, _ title: String, _ detail: String, done: Bool?) -> some View {
        HStack(alignment: .top, spacing: 12) {
            Image(systemName: done == true ? "checkmark.circle.fill" : "\(n).circle")
                .foregroundColor(done == true ? .green : .accentColor)
                .font(.title2)
            VStack(alignment: .leading, spacing: 4) {
                Text(title).font(.headline)
                Text(detail).font(.subheadline).foregroundColor(.secondary)
            }
        }
        .padding(.vertical, 4)
    }
}
