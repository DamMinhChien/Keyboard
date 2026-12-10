/// Các quy tắc thuần về văn bản trước con trỏ (không đụng UIKit để test được).

/// Có nên viết hoa chữ kế tiếp, dựa vào văn bản đứng trước con trỏ.
func shouldAutoCapitalize(_ textBeforeCursor: String) -> Bool {
    guard let last = textBeforeCursor.last else { return true }
    if last == "\n" { return true }
    if last != " " { return false }
    var trimmed = Substring(textBeforeCursor)
    while trimmed.last == " " { trimmed = trimmed.dropLast() }
    guard let lastNonSpace = trimmed.last else { return true }
    return ".!?\n".contains(lastNonSpace)
}

/// Chạm cách lần hai thì đổi "x␣" thành "x.␣": đúng khi trước con trỏ là chữ/số rồi đúng một dấu cách.
func shouldReplaceDoubleSpace(_ textBeforeCursor: String) -> Bool {
    let chars = Array(textBeforeCursor)
    guard chars.count >= 2, chars[chars.count - 1] == " " else { return false }
    let prev = chars[chars.count - 2]
    return prev.isLetter || prev.isNumber
}

/// Số ký tự (Character) cần xoá để bỏ từ gần con trỏ nhất: khoảng trắng cuối rồi cả từ.
func wordDeleteLength(_ textBefore: String) -> Int {
    let chars = Array(textBefore)
    var i = chars.count
    while i > 0 && chars[i - 1].isWhitespace { i -= 1 }
    while i > 0 && !chars[i - 1].isWhitespace { i -= 1 }
    return chars.count - i
}
