import SwiftUI

private let privacyText =
    "Bàn phím không thu thập, lưu hay gửi nội dung bạn gõ ra ngoài máy, và ứng dụng không có mã truy cập mạng. " +
    "Cài đặt và bảng tạm lưu trên máy, trong vùng dữ liệu chung (App Group) chỉ ứng dụng này và bàn phím của nó đọc được. " +
    "Mục bảng tạm chưa ghim tự xoá sau thời gian bạn chọn; mục đã ghim được giữ cho tới khi bạn xoá. " +
    "\"Cho phép truy cập đầy đủ\" chỉ dùng để rung khi gõ và để đọc clipboard khi bạn bấm Dán hoặc Lưu clipboard hiện tại."

/// Tab "Cài đặt": tương ứng SettingsScreen của bản Android.
struct SettingsScreen: View {
    @EnvironmentObject private var model: AppModel
    @State private var height: Double = 100

    private func binding<T>(_ keyPath: WritableKeyPath<KeyboardSettings, T>) -> Binding<T> {
        Binding(
            get: { model.settings[keyPath: keyPath] },
            set: { value in model.update { var s = $0; s[keyPath: keyPath] = value; return s } }
        )
    }

    private var onlyVietnamese: Bool { model.settings.vietnameseEnabled && !model.settings.englishEnabled }
    private var onlyEnglish: Bool { model.settings.englishEnabled && !model.settings.vietnameseEnabled }

    var body: some View {
        NavigationStack {
            Form {
                keyboardSection
                inputSection
                smartSection
                clipboardSection
                accessSection
                supportSection
            }
            .navigationTitle("Cài đặt")
            .onAppear { height = Double(model.settings.keyboardHeightPercent) }
        }
    }

    private var keyboardSection: some View {
        Section("BÀN PHÍM") {
            Picker("Bố cục bàn phím", selection: binding(\.layout)) {
                ForEach(KeyboardLayoutType.allCases, id: \.self) { Text($0.label).tag($0) }
            }
            .pickerStyle(.segmented)
            Toggle("Hàng số", isOn: binding(\.showNumberRow))
            Toggle("Phím ký tự đặc biệt", isOn: binding(\.showSpecialKeys))
            Toggle("Thanh công cụ", isOn: binding(\.showToolbar))
            Toggle("Phóng to phím khi chạm", isOn: binding(\.keyPreview))
            VStack(alignment: .leading) {
                Text("Chiều cao bàn phím: \(Int(height))%")
                Slider(value: $height, in: Double(minKeyboardHeightPercent)...Double(maxKeyboardHeightPercent), step: 5) { editing in
                    if !editing { model.update { var s = $0; s.keyboardHeightPercent = Int(height); return s } }
                }
            }
            Picker("Chế độ một tay", selection: binding(\.oneHandedMode)) {
                Text("Tắt").tag(OneHandedMode.off)
                Text("Trái").tag(OneHandedMode.left)
                Text("Phải").tag(OneHandedMode.right)
            }
            .pickerStyle(.segmented)
        }
    }

    private var inputSection: some View {
        Section("PHƯƠNG PHÁP NHẬP") {
            // Ô của ngôn ngữ duy nhất còn bật bị khoá để luôn có ít nhất một ngôn ngữ.
            Toggle("Tiếng Việt", isOn: Binding(
                get: { model.settings.vietnameseEnabled },
                set: { v in model.update { $0.withLanguagesEnabled(vietnamese: v, english: $0.englishEnabled) } }
            ))
            .disabled(onlyVietnamese)
            Toggle("English (US)", isOn: Binding(
                get: { model.settings.englishEnabled },
                set: { v in model.update { $0.withLanguagesEnabled(vietnamese: $0.vietnameseEnabled, english: v) } }
            ))
            .disabled(onlyEnglish)
            Picker("Kiểu gõ Tiếng Việt", selection: Binding(
                get: { model.settings.vietnameseMethod },
                set: { m in model.update { $0.withVietnameseMethod(m) } }
            )) {
                Text("Telex").tag(InputMode.telex)
                Text("VNI").tag(InputMode.vni)
            }
            .pickerStyle(.segmented)
            Toggle("Âm thanh khi gõ", isOn: binding(\.soundOn))
            Toggle("Rung khi gõ", isOn: binding(\.vibrateOn))
            Toggle("Nhấn cách hai lần thành dấu chấm", isOn: binding(\.doubleSpacePeriod))
        }
    }

    private var smartSection: some View {
        Section("BÀN PHÍM THÔNG MINH") {
            Toggle("Tự động viết hoa", isOn: binding(\.autoCapitalize))
        }
    }

    private var clipboardSection: some View {
        Section {
            Toggle("Lưu lịch sử bảng tạm", isOn: binding(\.clipboardHistory))
            if model.settings.clipboardHistory {
                Picker("Thời gian lưu", selection: binding(\.clipboardRetention)) {
                    ForEach(ClipRetention.allCases, id: \.self) { Text($0.label).tag($0) }
                }
            }
        } header: {
            Text("BẢNG TẠM")
        } footer: {
            Text("Mục đã ghim không bao giờ tự xoá. Trên iOS, bảng tạm chỉ lưu chữ và bạn bấm \"Lưu clipboard hiện tại\" trong bàn phím để thêm mục.")
        }
    }

    private var accessSection: some View {
        Section {
            HStack {
                Text("Truy cập đầy đủ")
                Spacer()
                Text(model.fullAccess ? "Đã bật" : "Chưa bật")
                    .foregroundColor(model.fullAccess ? .green : .secondary)
            }
            Button("Mở Cài đặt iOS") { openSystemSettings() }
        } header: {
            Text("QUYỀN")
        } footer: {
            Text("Cần để rung khi gõ, dán và lưu clipboard. Trạng thái cập nhật mỗi lần bàn phím hiện lên.")
        }
    }

    private var supportSection: some View {
        Section("HỖ TRỢ") {
            NavigationLink("Chính sách quyền riêng tư") {
                ScrollView { Text(privacyText).padding() }
                    .navigationTitle("Quyền riêng tư")
                    .navigationBarTitleDisplayMode(.inline)
            }
        }
    }
}

func openSystemSettings() {
    if let url = URL(string: UIApplication.openSettingsURLString) {
        UIApplication.shared.open(url)
    }
}
