// Chép từ tenextractor/VietIME (MIT) qua bản Kotlin, xem LICENSE-VietIME.txt

enum VNI {
    static let tones: [Character: ToneMark] = [
        "1": .acute,
        "2": .grave,
        "3": .hook,
        "4": .tilde,
        "5": .dot,
    ]

    /// Đổi một âm tiết gõ theo VNI sang chữ Việt. Ví dụ "viet65" -> "việt".
    static func vniToVietnamese(_ input: String) -> String {
        let inp = Array(input)
        let lower = inp.map(lowerChar)

        var modifierExists = [Bool](repeating: false, count: 10)

        var lowercaseInitial: [Character] = []
        var lowercaseVowel: [Character] = []

        var hasLetters = false
        var startedVowel = false
        var startedFinal = false
        var tone: ToneMark? = nil

        // GIAI ĐOẠN 1: modifierExists, lowercaseInitial, lowercaseVowel.
        for ch in lower {
            if ch.isLetter { hasLetters = true }

            if let d = asciiDigit(ch), !modifierExists[d] { modifierExists[d] = true }

            if !startedVowel && VietCommon.consonants.contains(ch) { lowercaseInitial.append(ch) }

            if !startedFinal && VietCommon.vowels.contains(ch) {
                if !startedVowel { startedVowel = true }
                lowercaseVowel.append(ch)
            }

            if startedVowel && VietCommon.consonants.contains(ch) { startedFinal = true }

            switch ch {
            case "1", "2", "3", "4", "5": tone = tones[ch]!
            default: break
            }
        }

        // "qu" và "gi" (khi còn nguyên âm khác) tính là phụ âm đầu.
        if lowercaseVowel.count > 1
            && ((lowercaseInitial == ["q"] && lowercaseVowel[0] == "u")
                || (lowercaseInitial == ["g"] && lowercaseVowel[0] == "i")) {
            lowercaseInitial.append(lowercaseVowel[0])
            lowercaseVowel.removeFirst()
        }

        if !hasLetters { return input }

        // GIAI ĐOẠN 2: bỏ chữ số, thêm dấu phụ.
        var output: [Character] = []

        // Chỉ chữ u đầu tiên đổi thành ư: "uou7" -> "ươu", "uu7" -> "ưu".
        var uHornOutputted = false
        let vowelString = String(lowercaseVowel)

        for (index, ch) in lower.enumerated() {
            let original = inp[index]
            switch ch {
            case "0", "1", "2", "3", "4", "5", "6", "7", "8", "9":
                continue

            case "a":
                if modifierExists[8] {
                    output.append(VietCommon.breveMap[original] ?? original)
                    continue
                }
                if modifierExists[6] {
                    output.append(VietCommon.circumflexMap[original] ?? original)
                    continue
                }

            case "d":
                if modifierExists[9] {
                    output.append(VietCommon.strokeMap[original] ?? original)
                    continue
                }

            case "e", "o":
                if modifierExists[6] {
                    output.append(VietCommon.circumflexMap[original] ?? original)
                    continue
                }
                if ch == "o" && modifierExists[7]
                    && !(!output.isEmpty && vowelString == "ou" && !startedFinal) {
                    output.append(VietCommon.hornMap[original] ?? original)
                    continue
                }

            case "u":
                if modifierExists[7]
                    && !uHornOutputted
                    && !(output.first.map(lowerChar) == "q" && output.count == 1)
                    && !(!output.isEmpty && vowelString == "uo" && !startedFinal) {
                    output.append(VietCommon.hornMap[original] ?? original)
                    uHornOutputted = true
                    continue
                }

            default:
                break
            }

            output.append(original) // mặc định: giữ nguyên ký tự gõ vào
        }

        // GIAI ĐOẠN 3: đặt dấu thanh.
        guard let toneMark = tone else { return String(output) }

        // Ca "gi5a" -> "gịa".
        if String(lower) == "gi5a" {
            if output.count > 1 { output[1] = toneMark.map[output[1]] ?? output[1] }
            return String(output)
        }

        if lowercaseVowel.isEmpty || lowercaseInitial.count + lowercaseVowel.count - 1 >= output.count {
            return String(output)
        }

        let pos = VietCommon.getToneMarkPosition(
            output, firstVowelIndex: lowercaseInitial.count, vowelCount: lowercaseVowel.count
        )
        if pos < 0 || pos >= output.count { return String(output) }
        output[pos] = toneMark.map[output[pos]] ?? output[pos]

        return String(output)
    }
}
