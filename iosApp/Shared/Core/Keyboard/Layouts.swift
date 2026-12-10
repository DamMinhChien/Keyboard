/// Các hàng phím của bàn phím: hàng chữ theo bố cục và hai trang ký tự.
enum Layouts {
    private static func letterRow(_ chars: String, hints: String) -> [Key] {
        let hintChars = Array(hints)
        return chars.enumerated().map { i, c in
            .letter(c, hint: i < hintChars.count ? hintChars[i] : nil)
        }
    }

    private static func plainRow(_ chars: String) -> [Key] {
        chars.map { .letter($0, hint: nil) }
    }

    static let numberRow: [Key] = plainRow("1234567890")

    private static let row1Hints = "1234567890"
    private static let row2Hints = "@#$%&-+()"
    private static let row3Hints = "*\"':;!?"

    /// Hàng dưới trang chữ. [nextKeyboard] chỉ thêm khi hệ thống đòi nút chuyển bàn phím.
    private static func bottomLetters(nextKeyboard: Bool) -> [Key] {
        var row: [Key] = [.symbols]
        if nextKeyboard { row.append(.nextKeyboard) }
        row += [.comma, .language, .space, .period, .enter]
        return row
    }

    private static func bottomSymbols(nextKeyboard: Bool) -> [Key] {
        var row: [Key] = [.letters]
        if nextKeyboard { row.append(.nextKeyboard) }
        row += [.comma, .letter("_", hint: nil), .space, .letter("/", hint: nil), .period, .enter]
        return row
    }

    private static func letterRows(_ row1: String, _ row2: String, _ row3: String, nextKeyboard: Bool) -> [[Key]] {
        var third: [Key] = [.shift]
        third += letterRow(row3, hints: row3Hints)
        third.append(.backspace)
        return [
            letterRow(row1, hints: row1Hints),
            letterRow(row2, hints: row2Hints),
            third,
            bottomLetters(nextKeyboard: nextKeyboard),
        ]
    }

    /// Bốn hàng của trang chữ theo bố cục đã chọn.
    static func letters(_ layout: KeyboardLayoutType, nextKeyboard: Bool = false) -> [[Key]] {
        switch layout {
        case .qwerty: return letterRows("qwertyuiop", "asdfghjkl", "zxcvbnm", nextKeyboard: nextKeyboard)
        case .azerty: return letterRows("azertyuiop", "qsdfghjklm", "wxcvbn'", nextKeyboard: nextKeyboard)
        case .dvorak: return letterRows("',.pyfgcrl", "aoeuidhtns", "qjkxbmwvz", nextKeyboard: nextKeyboard)
        }
    }

    /// Hàng 3 của trang ký tự: More, các ký tự, Backspace.
    private static func symbolRow3(_ chars: String) -> [Key] {
        var row: [Key] = [.more]
        row += plainRow(chars)
        row.append(.backspace)
        return row
    }

    private static let mathRow = "~`|•√π÷×¶∆"
    private static let currencyRow = "£€¥¢^°={}\\"

    /// Bốn hàng của trang ký tự [page] (symbols1 hoặc symbols2).
    /// Khi hàng số đang hiện ở trên ([numberRowShown]) thì trang không lặp lại chữ số.
    static func symbols(_ page: KeyboardPage, numberRowShown: Bool, nextKeyboard: Bool = false) -> [[Key]] {
        let bottom = bottomSymbols(nextKeyboard: nextKeyboard)
        switch page {
        case .symbols1:
            return [
                plainRow(numberRowShown ? mathRow : "1234567890"),
                plainRow("@#₫%&-+()"), // ₫ là đồng Việt Nam
                symbolRow3("*\"':;!?"),
                bottom,
            ]
        case .symbols2:
            if numberRowShown {
                return [plainRow(currencyRow), plainRow("©®™✓[]<>§"), symbolRow3("¿¡«»‰…¬"), bottom]
            }
            return [plainRow(mathRow), plainRow(currencyRow), symbolRow3("©®™✓[]<>"), bottom]
        case .letters:
            preconditionFailure("Trang chữ không có hàng ký tự")
        }
    }
}
