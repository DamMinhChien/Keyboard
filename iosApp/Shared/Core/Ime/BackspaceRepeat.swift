import Foundation

/// Nhịp xoá lặp khi giữ Backspace: lúc đầu xoá từng ký tự, giữ lâu thì xoá cả từ.
enum BackspaceRepeat {
    enum Unit { case char, word }

    static let firstDelay: TimeInterval = 0.4
    static let repeatDelay: TimeInterval = 0.05

    /// Từ lần lặp thứ này (đếm từ 0) trở đi xoá theo từ.
    static let wordAfterRepeats = 10

    /// Chờ bao lâu trước lần lặp thứ [repeatIndex] (đếm từ 0).
    static func delay(forRepeat repeatIndex: Int) -> TimeInterval {
        repeatIndex <= 0 ? firstDelay : repeatDelay
    }

    static func unit(forRepeat repeatIndex: Int) -> Unit {
        repeatIndex >= wordAfterRepeats ? .word : .char
    }
}
