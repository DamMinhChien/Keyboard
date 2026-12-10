// Chép từ tenextractor/VietIME (MIT) qua bản Kotlin, xem LICENSE-VietIME.txt

/// Chữ thường của một ký tự (giữ nguyên nếu việc hạ chữ cho ra nhiều ký tự).
func lowerChar(_ c: Character) -> Character {
    let s = c.lowercased()
    return s.count == 1 ? s.first! : c
}

/// Mã chữ số ASCII 0...9 của ký tự, nil nếu không phải.
func asciiDigit(_ c: Character) -> Int? {
    guard c.isASCII, let v = c.wholeNumberValue else { return nil }
    return v
}

/// Phần dùng chung cho Telex và VNI.
enum VietCommon {
    /// Vị trí đặt dấu thanh trong âm tiết (`outputWithoutTone`), xem get_tone_mark_placement() của vi-rs.
    /// Trả -1 nếu tham số không hợp lệ (bản Kotlin ném lỗi và Composer quay về chữ thô).
    static func getToneMarkPosition(_ outputWithoutTone: [Character], firstVowelIndex: Int, vowelCount: Int) -> Int {
        guard firstVowelIndex >= 0, vowelCount > 0, firstVowelIndex + vowelCount <= outputWithoutTone.count else {
            return -1
        }
        let specialVowelPairs = ["oa", "oe", "oo", "uy", "uo", "ie"]

        // Chỉ có một nguyên âm thì dấu chắc chắn nằm ở đó.
        if vowelCount == 1 { return firstVowelIndex }

        for i in firstVowelIndex..<(firstVowelIndex + vowelCount) {
            switch outputWithoutTone[i] {
            case "ơ", "Ơ", "ê", "Ê", "â", "Â": return i
            default: break
            }
        }

        let vowel = Array(outputWithoutTone[firstVowelIndex..<(firstVowelIndex + vowelCount)])

        // Chỉ có một nguyên âm mang dấu phụ (mũ, móc, trăng) thì dấu thanh đặt ở đó.
        let withDiacritics = vowel.enumerated().filter { !vowels.contains($0.element) }
        if withDiacritics.count == 1 {
            return firstVowelIndex + withDiacritics[0].offset
        }

        // Các cặp đặc biệt: dấu ở ký tự thứ hai.
        let lowered = String(vowel.map(lowerChar))
        if specialVowelPairs.contains(where: { lowered.contains($0) }) {
            return firstVowelIndex + 1
        }

        // Âm tiết kết thúc bằng nguyên âm đôi: dấu ở ký tự đầu.
        if firstVowelIndex + vowelCount == outputWithoutTone.count && vowelCount == 2 {
            return firstVowelIndex
        }

        return firstVowelIndex + 1
    }

    static let consonants: Set<Character> = [
        "b", "c", "d", "f", "g", "h", "j", "k", "l", "m", "n",
        "p", "q", "r", "s", "t", "v", "w", "x", "z",
    ]

    static let vowels: Set<Character> = ["a", "e", "i", "o", "u", "y", "A", "E", "I", "O", "U", "Y"]

    /// Nguyên âm chưa dấu sang nguyên âm có mũ.
    static let circumflexMap: [Character: Character] = [
        "a": "â", "e": "ê", "o": "ô",
        "A": "Â", "E": "Ê", "O": "Ô",
    ]

    /// d sang đ.
    static let strokeMap: [Character: Character] = ["d": "đ", "D": "Đ"]

    /// Nguyên âm sang nguyên âm có móc.
    static let hornMap: [Character: Character] = [
        "u": "ư", "o": "ơ",
        "U": "Ư", "O": "Ơ",
    ]

    /// a sang ă.
    static let breveMap: [Character: Character] = ["a": "ă", "A": "Ă"]
}
