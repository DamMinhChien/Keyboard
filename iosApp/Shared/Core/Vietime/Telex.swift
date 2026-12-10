// Chép từ tenextractor/VietIME (MIT) qua bản Kotlin, xem LICENSE-VietIME.txt

enum Telex {
    static let tones: [Character: ToneMark] = [
        "f": .grave,
        "j": .dot,
        "r": .hook,
        "s": .acute,
        "x": .tilde,
    ]

    /// Các phím biến đổi chỉ có tác dụng khi đứng sau nguyên âm đầu tiên.
    /// Ví dụ "sao" không ra dấu nhưng "aso" ra "áo".
    static let afterVowelModifiers: Set<Character> = ["f", "j", "r", "s", "w", "x"]

    /// Đổi một âm tiết gõ theo Telex ([input]) sang chữ Việt. Ví dụ "vietej" -> "việt".
    static func telexToVietnamese(_ input: String) -> String {
        let inp = Array(input)
        let lower = inp.map(lowerChar)
        let lowerPrefix2 = String(lower.prefix(2))

        // GIAI ĐOẠN 1: modifierIndices, firstVowelIndex, startedFinal, lowercaseVowel.
        var startedVowel = false
        var startedFinal = false
        var firstVowelIndex = -1
        var lowercaseVowel: [Character] = []

        var modifierIndices: [Character: [Int]] = [
            "a": [], "d": [], "e": [], "f": [], "j": [],
            "o": [], "r": [], "s": [], "w": [], "x": [],
        ]

        for (index, ch) in lower.enumerated() {
            if !startedVowel {
                if VietCommon.vowels.contains(ch) {
                    firstVowelIndex = index
                    startedVowel = true
                }
            }

            if startedVowel && !startedFinal && !afterVowelModifiers.contains(ch) {
                if VietCommon.consonants.contains(ch) {
                    startedFinal = true
                } else {
                    lowercaseVowel.append(ch)
                }
            }

            if afterVowelModifiers.contains(ch) {
                if startedVowel { modifierIndices[ch]!.append(index) }
            } else if modifierIndices[ch] != nil {
                modifierIndices[ch]!.append(index)
            }
        }

        // GIAI ĐOẠN 1.5: "ddi" -> "đi", "dddi" -> "ddi": một chữ d bị bỏ nên firstVowelIndex lùi một.
        if modifierIndices["d"]!.count > 1 && modifierIndices["d"]!.last! < firstVowelIndex {
            firstVowelIndex -= 1
        }

        // "gi" (khi còn nguyên âm khác) và "qu" tính là phụ âm.
        if lowercaseVowel.count > 1 && (lowerPrefix2 == "gi" || lowerPrefix2 == "qu") {
            lowercaseVowel.removeFirst()
        }

        // GIAI ĐOẠN 2: áp dấu phụ (trừ dấu thanh).
        var output: [Character] = []
        var tone: ToneMark? = nil
        var doNotOutputNextChar = false // ca "uwow"
        var vowelCount = 0
        var wHasBeenUsed = false

        for (index, ch) in inp.enumerated() {
            if doNotOutputNextChar {
                doNotOutputNextChar = false
                continue
            }

            let lc = lower[index]

            switch lc {
            case "a", "d", "e", "o":
                // Các chữ có thể gõ đôi.
                let thisIndices = modifierIndices[lc]!

                // "ddi" -> "đi", "dddi" -> "ddi": chữ cuối của nhóm bị bỏ.
                if thisIndices.count >= 2 && index == thisIndices.last! { continue }

                // "ddi": chữ d đầu mang dấu.
                if thisIndices.count == 2 && index == thisIndices[0] {
                    if lc == "d" {
                        output.append(VietCommon.strokeMap[ch] ?? ch)
                    } else if lc == "o" && String(lowercaseVowel) == "oeo" {
                        // Ca "oeo": giữ nguyên "oeo", không thành "ôe".
                        modifierIndices["o"]!.removeLast()
                        output.append(ch)
                    } else {
                        output.append(VietCommon.circumflexMap[ch] ?? ch)
                        vowelCount += 1
                    }
                    continue
                }

                let wIndices = modifierIndices["w"]!
                let vowelString = String(lowercaseVowel)

                if wIndices.count == 1 && lc == "a" && !wHasBeenUsed {
                    output.append(VietCommon.breveMap[ch] ?? ch)
                    wHasBeenUsed = true
                    vowelCount += 1
                    continue
                }

                // "oaw" ra "oă" (không phải "ơa"); phụ âm đầu + "ou" + w ra "oư" (không phải "ơư").
                if wIndices.count == 1 && lc == "o"
                    && vowelString != "oa"
                    && !(firstVowelIndex != 0 && vowelString == "ou") {
                    output.append(VietCommon.hornMap[ch] ?? ch)
                    wHasBeenUsed = true
                    vowelCount += 1
                    continue
                }

            case "f", "j", "r", "s", "x":
                let thisIndices = modifierIndices[lc]!

                if thisIndices.count == 1 { tone = tones[lc]! }

                if thisIndices.count >= 1 && index == thisIndices.last! { continue }

            case "u":
                // Ca "uwow" -> "ươ": chữ w đầu bị bỏ.
                if lower.count >= index + 4 {
                    if String(lower[index..<(index + 4)]) == "uwow" && modifierIndices["w"]!.count == 2 {
                        modifierIndices["w"]!.removeFirst()
                        doNotOutputNextChar = true
                    }
                }

                // "huow" -> "huơ" (không phải "hươ") khi có phụ âm đầu, chỉ có "uo" và không có phụ âm cuối.
                var uowIsNotUwow = false
                if firstVowelIndex > 0 && !startedFinal && !doNotOutputNextChar
                    && modifierIndices["w"]!.count == 1 && String(lowercaseVowel) == "uo" {
                    uowIsNotUwow = true
                }

                if modifierIndices["w"]!.count == 1 && !wHasBeenUsed
                    && !(lower[0] == "q" && index == 1) && !uowIsNotUwow {
                    output.append(VietCommon.hornMap[ch] ?? ch)
                    vowelCount += 1
                    wHasBeenUsed = true
                    continue
                }

            case "w":
                if modifierIndices["w"]!.count >= 1 && index == modifierIndices["w"]!.last!
                    && lowercaseVowel.contains(where: { $0 == "a" || $0 == "o" || $0 == "u" }) {
                    continue
                }

            default:
                break
            }

            output.append(ch) // mặc định: giữ nguyên ký tự gõ vào
            if VietCommon.vowels.contains(lc) { vowelCount += 1 }
        }

        // GIAI ĐOẠN 3: đặt dấu thanh.
        guard let toneMark = tone else { return String(output) }

        // Ca "gija" -> "gịa".
        if String(lower) == "gija" {
            if output.count > 1 { output[1] = toneMark.map[output[1]] ?? output[1] }
            return String(output)
        }

        // "gi" (khi còn nguyên âm khác) và "qu" là phụ âm.
        if vowelCount > 1 && (lowerPrefix2 == "gi" || lowerPrefix2 == "qu") {
            vowelCount -= 1
            firstVowelIndex += 1
        }

        if vowelCount <= 0 || firstVowelIndex < 0 || firstVowelIndex + vowelCount - 1 >= output.count {
            return String(output)
        }

        let pos = VietCommon.getToneMarkPosition(output, firstVowelIndex: firstVowelIndex, vowelCount: vowelCount)
        if pos < 0 || pos >= output.count { return String(output) }
        output[pos] = toneMark.map[output[pos]] ?? output[pos]

        return String(output)
    }
}
