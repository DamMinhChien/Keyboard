/// Giữ chuỗi phím thô của từ đang gõ và cho ra dạng đã bỏ dấu.
final class Composer {
    var mode: InputMode
    private var raw: [Character] = []

    init(mode: InputMode) {
        self.mode = mode
    }

    var isComposing: Bool { !raw.isEmpty }

    var display: String { displayOf(raw) }

    private func displayOf(_ chars: [Character]) -> String {
        if chars.isEmpty { return "" }
        let s = String(chars)
        let result: String
        switch mode {
        case .telex: result = Telex.telexToVietnamese(s)
        case .vni: result = VNI.vniToVietnamese(s)
        case .english: result = s
        }
        return result.isEmpty ? s : result
    }

    func accepts(_ c: Character) -> Bool {
        switch mode {
        // Tiếng Anh cũng ghép từ; dấu nháy chỉ ghép khi đã có chữ: "don't".
        case .english: return Composer.isAsciiLetter(c) || (c == "'" && !raw.isEmpty)
        case .telex: return Composer.isAsciiLetter(c)
        case .vni: return Composer.isAsciiLetter(c) || (asciiDigit(c) != nil && !raw.isEmpty)
        }
    }

    func append(_ c: Character) {
        precondition(accepts(c), "Ký tự không được nhận: \(c)")
        raw.append(c)
    }

    /// Xoá một chữ hiển thị: ưu tiên bỏ ký tự thô (từ cuối về đầu) cho ra đúng chữ hiển thị bớt một ký tự,
    /// để "toans" -> "toá"; không có thì bỏ dần tới khi chữ ngắn đi. False nếu đang rỗng.
    @discardableResult
    func backspace() -> Bool {
        if raw.isEmpty { return false }
        let current = display
        let target = String(current.dropLast())
        let original = raw
        for i in original.indices.reversed() {
            var candidate = original
            candidate.remove(at: i)
            if displayOf(candidate) == target {
                raw = candidate
                return true
            }
        }
        repeat {
            raw.removeLast()
        } while !raw.isEmpty && display.count >= current.count
        return true
    }

    /// Thay cả từ đang ghép. Chỉ dùng cho tiếng Anh, nơi chữ hiển thị chính là chuỗi thô.
    func setText(_ text: String) {
        raw = Array(text)
    }

    /// Lấy chữ hiển thị rồi dọn sạch.
    func take() -> String {
        let d = display
        clear()
        return d
    }

    func clear() {
        raw.removeAll()
    }

    private static func isAsciiLetter(_ c: Character) -> Bool {
        guard c.isASCII else { return false }
        return c.isLetter
    }
}
