import Foundation
import KeyboardCore

/// Bọc `KeyboardCore.Composer` (Telex/VNI/English) cho API theo `Character` của Swift.
/// Kotlin dùng `Char` UTF-16 và `append` ném lỗi với ký tự không nhận, nên chỉ chuyển ký tự một đơn vị UTF-16 đã được `accepts`.
final class ComposerAdapter {
    private let core: KeyboardCore.Composer

    init(mode: InputMode) {
        core = KeyboardCore.Composer(mode: mode.core)
    }

    var mode: InputMode {
        get { InputMode(core: core.mode) }
        set { core.mode = newValue.core }
    }

    var isComposing: Bool { core.isComposing }

    var display: String { core.display }

    func accepts(_ c: Character) -> Bool {
        guard let u = ComposerAdapter.unit(c) else { return false }
        return core.accepts(c: u)
    }

    func append(_ c: Character) {
        guard let u = ComposerAdapter.unit(c), core.accepts(c: u) else { return }
        core.append(c: u)
    }

    /// Xoá một chữ hiển thị. False nếu đang rỗng.
    @discardableResult
    func backspace() -> Bool { core.backspace() }

    /// Thay cả từ đang ghép. Chỉ dùng cho tiếng Anh.
    func setText(_ text: String) { core.setText(text: text) }

    /// Lấy chữ hiển thị rồi dọn sạch.
    func take() -> String { core.take() }

    func clear() { core.clear() }

    private static func unit(_ c: Character) -> UInt16? {
        let u = Array(c.utf16)
        return u.count == 1 ? u[0] : nil
    }
}

/// Quy tắc văn bản trước con trỏ, do Kotlin quyết định.
func shouldAutoCapitalize(_ textBeforeCursor: String) -> Bool {
    AutoCapitalizeKt.shouldAutoCapitalize(textBeforeCursor: textBeforeCursor)
}

func shouldReplaceDoubleSpace(_ textBeforeCursor: String) -> Bool {
    DoubleSpaceKt.shouldReplaceDoubleSpace(textBeforeCursor: textBeforeCursor)
}

/// Số lần `deleteBackward()` (mỗi lần xoá một Character) để bỏ từ gần con trỏ nhất.
/// Kotlin trả số đơn vị UTF-16; ở đây quy về số Character của phần bị xoá.
func wordDeleteLength(_ textBefore: String) -> Int {
    let units = Int(BackspaceRepeatKt.wordDeleteLength(textBefore: textBefore))
    if units <= 0 { return 0 }
    let utf16 = textBefore.utf16
    guard let start = utf16.index(utf16.endIndex, offsetBy: -units, limitedBy: utf16.startIndex) else { return 0 }
    return String(Substring(utf16[start...])).count
}

/// Nhịp xoá lặp khi giữ Backspace, lấy từ Kotlin (`KeyboardCore.BackspaceRepeat`).
enum BackspaceRepeat {
    enum Unit { case char, word }

    /// Chờ bao lâu (giây) trước lần lặp thứ [repeatIndex] (đếm từ 0).
    static func delay(forRepeat repeatIndex: Int) -> TimeInterval {
        TimeInterval(KeyboardCore.BackspaceRepeat.shared.delayMillis(repeatIndex: Int32(repeatIndex))) / 1000
    }

    static func unit(forRepeat repeatIndex: Int) -> Unit {
        KeyboardCore.BackspaceRepeat.shared.unitFor(repeatIndex: Int32(repeatIndex)).name == "WORD" ? .word : .char
    }
}
