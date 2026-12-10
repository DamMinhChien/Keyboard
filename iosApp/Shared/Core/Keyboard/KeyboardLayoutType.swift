/// Bố cục hàng chữ. Telex/VNI vẫn dùng được vì engine chỉ nhìn ký tự, không nhìn vị trí phím.
enum KeyboardLayoutType: String, Codable, CaseIterable {
    case qwerty = "QWERTY"
    case azerty = "AZERTY"
    case dvorak = "DVORAK"

    var label: String {
        switch self {
        case .qwerty: return "QWERTY"
        case .azerty: return "AZERTY"
        case .dvorak: return "Dvorak"
        }
    }
}

enum KeyboardPage { case letters, symbols1, symbols2 }

enum ShiftState { case off, once, caps }

/// Chế độ một tay: thu hẹp phần phím về một bên, bên còn lại là cột nút đổi bên/thoát.
enum OneHandedMode: String, Codable, CaseIterable {
    case off = "OFF"
    case left = "LEFT"
    case right = "RIGHT"

    /// Nút một tay trên thanh công cụ: tắt -> phải -> trái -> tắt.
    var next: OneHandedMode {
        switch self {
        case .off: return .right
        case .right: return .left
        case .left: return .off
        }
    }

    /// Nút đổi bên trong chế độ một tay; tắt thì giữ nguyên.
    var swapped: OneHandedMode {
        switch self {
        case .off: return .off
        case .left: return .right
        case .right: return .left
        }
    }
}
