/// Hai lần bấm Shift cách nhau dưới ngưỡng này (mili giây) thì thành Caps Lock.
let shiftDoubleTapMs = 350

struct KeyboardState: Equatable {
    var shift: ShiftState = .off
    var page: KeyboardPage = .letters
    /// Thời điểm bấm Shift gần nhất đang chờ bấm đúp; nil nếu không có.
    var lastShiftTapAt: Int? = nil

    /// Bấm Shift lúc [now] (mili giây, nguồn đồng hồ nào cũng được miễn nhất quán).
    /// off thành once; once bấm lại trong [shiftDoubleTapMs] thành caps, quá hạn thì tắt; caps bấm thì tắt.
    func tappingShift(now: Int) -> KeyboardState {
        var s = self
        switch shift {
        case .off:
            s.shift = .once
            s.lastShiftTapAt = now
        case .once:
            if let last = lastShiftTapAt, now - last >= 0, now - last < shiftDoubleTapMs {
                s.shift = .caps
            } else {
                s.shift = .off
            }
            s.lastShiftTapAt = nil
        case .caps:
            s.shift = .off
            s.lastShiftTapAt = nil
        }
        return s
    }

    /// Sau khi gõ một chữ: shift một lần tự tắt.
    func afterLetter() -> KeyboardState {
        guard shift == .once else { return self }
        var s = self
        s.shift = .off
        s.lastShiftTapAt = nil
        return s
    }

    func withPage(_ p: KeyboardPage) -> KeyboardState {
        var s = self
        s.page = p
        return s
    }
}

/// Hiển thị phím Shift: [highlighted] đảo màu phím, [underline] là gạch dưới của Caps Lock.
struct ShiftDisplay: Equatable {
    let glyph: String
    let highlighted: Bool
    let underline: Bool

    static func of(_ shift: ShiftState) -> ShiftDisplay {
        switch shift {
        case .off: return ShiftDisplay(glyph: "⇧", highlighted: false, underline: false)
        case .once: return ShiftDisplay(glyph: "⇧", highlighted: true, underline: false)
        case .caps: return ShiftDisplay(glyph: "⇪", highlighted: true, underline: true)
        }
    }
}
