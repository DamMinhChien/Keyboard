// Chép từ tenextractor/VietIME (MIT) qua bản Kotlin, xem LICENSE-VietIME.txt
// Bảng dấu thanh: khoá là nguyên âm chưa dấu thanh, giá trị là nguyên âm đã có dấu.
enum ToneMark: CaseIterable {
    case acute, grave, hook, tilde, dot

    /// Bảng thay nguyên âm bằng nguyên âm mang dấu thanh này.
    var map: [Character: Character] {
        switch self {
        case .acute: return ToneMark.acuteMap
        case .grave: return ToneMark.graveMap
        case .hook: return ToneMark.hookMap
        case .tilde: return ToneMark.tildeMap
        case .dot: return ToneMark.dotMap
        }
    }

    private static let acuteMap: [Character: Character] = [
        "a": "á",
        "â": "ấ",
        "ă": "ắ",
        "e": "é",
        "ê": "ế",
        "i": "í",
        "o": "ó",
        "ô": "ố",
        "ơ": "ớ",
        "u": "ú",
        "ư": "ứ",
        "y": "ý",
        "A": "Á",
        "Â": "Ấ",
        "Ă": "Ắ",
        "E": "É",
        "Ê": "Ế",
        "I": "Í",
        "O": "Ó",
        "Ô": "Ố",
        "Ơ": "Ớ",
        "U": "Ú",
        "Ư": "Ứ",
        "Y": "Ý",
    ]

    private static let graveMap: [Character: Character] = [
        "a": "à",
        "â": "ầ",
        "ă": "ằ",
        "e": "è",
        "ê": "ề",
        "i": "ì",
        "o": "ò",
        "ô": "ồ",
        "ơ": "ờ",
        "u": "ù",
        "ư": "ừ",
        "y": "ỳ",
        "A": "À",
        "Â": "Ầ",
        "Ă": "Ằ",
        "E": "È",
        "Ê": "Ề",
        "I": "Ì",
        "O": "Ò",
        "Ô": "Ồ",
        "Ơ": "Ờ",
        "U": "Ù",
        "Ư": "Ừ",
        "Y": "Ỳ",
    ]

    private static let hookMap: [Character: Character] = [
        "a": "ả",
        "â": "ẩ",
        "ă": "ẳ",
        "e": "ẻ",
        "ê": "ể",
        "i": "ỉ",
        "o": "ỏ",
        "ô": "ổ",
        "ơ": "ở",
        "u": "ủ",
        "ư": "ử",
        "y": "ỷ",
        "A": "Ả",
        "Ă": "Ẳ",
        "Â": "Ẩ",
        "E": "Ẻ",
        "Ê": "Ể",
        "O": "Ỏ",
        "Ô": "Ổ",
        "Ơ": "Ở",
        "I": "Ỉ",
        "U": "Ủ",
        "Ư": "Ử",
        "Y": "Ỷ",
    ]

    private static let tildeMap: [Character: Character] = [
        "a": "ã",
        "ă": "ẵ",
        "â": "ẫ",
        "e": "ẽ",
        "ê": "ễ",
        "o": "õ",
        "ô": "ỗ",
        "ơ": "ỡ",
        "i": "ĩ",
        "u": "ũ",
        "ư": "ữ",
        "y": "ỹ",
        "A": "Ã",
        "Ă": "Ẵ",
        "Â": "Ẫ",
        "E": "Ẽ",
        "Ê": "Ễ",
        "O": "Õ",
        "Ô": "Ỗ",
        "Ơ": "Ỡ",
        "I": "Ĩ",
        "U": "Ũ",
        "Ư": "Ữ",
        "Y": "Ỹ",
    ]

    private static let dotMap: [Character: Character] = [
        "a": "ạ",
        "ă": "ặ",
        "â": "ậ",
        "e": "ẹ",
        "ê": "ệ",
        "o": "ọ",
        "ô": "ộ",
        "ơ": "ợ",
        "i": "ị",
        "u": "ụ",
        "ư": "ự",
        "y": "ỵ",
        "A": "Ạ",
        "Ă": "Ặ",
        "Â": "Ậ",
        "E": "Ẹ",
        "Ê": "Ệ",
        "O": "Ọ",
        "Ô": "Ộ",
        "Ơ": "Ợ",
        "I": "Ị",
        "U": "Ụ",
        "Ư": "Ự",
        "Y": "Ỵ",
    ]
}
