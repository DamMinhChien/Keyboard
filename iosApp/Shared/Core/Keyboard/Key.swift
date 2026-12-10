enum Key: Equatable {
    case letter(Character, hint: Character? = nil)
    case shift
    case backspace
    /// Chuyển sang trang số/ký tự (?123).
    case symbols
    /// Từ trang ký tự về chữ (ABC).
    case letters
    /// Chuyển giữa hai trang ký tự.
    case more
    case comma
    /// Đổi Tiếng Việt <-> English.
    case language
    /// Quả địa cầu chuyển bàn phím kế tiếp của hệ thống; chỉ có khi `needsInputModeSwitchKey` bật.
    case nextKeyboard
    case space
    case period
    case enter
}
