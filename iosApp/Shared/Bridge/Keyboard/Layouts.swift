import Foundation
import KeyboardCore

extension Key {
    /// Đổi phím Kotlin (`KeyboardCore.Key`) sang phím Swift. Phím lạ thì coi là chữ cách (không xảy ra với bản core hiện tại).
    init(core k: KeyboardCore.Key) {
        if let l = k as? KeyboardCore.Key.Letter {
            let ch = Character(UnicodeScalar(l.char_) ?? " ")
            let hint: Character? = {
                if let h = l.hint {
                    return Character(UnicodeScalar(h.uint16Value) ?? " ")
                }
                return nil
            }()
            self = .letter(ch, hint: hint)
        } else if k is KeyboardCore.Key.Shift {
            self = .shift
        } else if k is KeyboardCore.Key.Backspace {
            self = .backspace
        } else if k is KeyboardCore.Key.Symbols {
            self = .symbols
        } else if k is KeyboardCore.Key.Letters {
            self = .letters
        } else if k is KeyboardCore.Key.More {
            self = .more
        } else if k is KeyboardCore.Key.Comma {
            self = .comma
        } else if k is KeyboardCore.Key.Language {
            self = .language
        } else if k is KeyboardCore.Key.Period {
            self = .period
        } else if k is KeyboardCore.Key.Enter {
            self = .enter
        } else {
            self = .space
        }
    }
}

/// Các hàng phím lấy từ Kotlin (`KeyboardCore.Layouts`). Chỉ thêm nút quả địa cầu của iOS vào hàng dưới cùng.
enum Layouts {
    static let numberRow: [Key] = KeyboardCore.Layouts.shared.numberRow.map { Key(core: $0) }

    /// Bốn hàng của trang chữ theo bố cục đã chọn.
    static func letters(_ layout: KeyboardLayoutType, nextKeyboard: Bool = false) -> [[Key]] {
        withGlobe(KeyboardCore.Layouts.shared.letters(layout: layout.core), nextKeyboard)
    }

    /// Bốn hàng của trang ký tự [page] (symbols1 hoặc symbols2).
    static func symbols(_ page: KeyboardPage, numberRowShown: Bool, nextKeyboard: Bool = false) -> [[Key]] {
        withGlobe(KeyboardCore.Layouts.shared.symbols(page: page.core, numberRowShown: numberRowShown), nextKeyboard)
    }

    /// Hàng dưới cùng bắt đầu bằng phím chuyển trang; nút quả địa cầu nằm ngay sau nó.
    private static func withGlobe(_ rows: [[KeyboardCore.Key]], _ nextKeyboard: Bool) -> [[Key]] {
        var result = rows.map { row in row.map { Key(core: $0) } }
        if nextKeyboard, var last = result.popLast(), !last.isEmpty {
            last.insert(.nextKeyboard, at: 1)
            result.append(last)
        }
        return result
    }
}

/// Trạng thái Shift/trang; quy tắc chuyển trạng thái do Kotlin (`KeyboardCore.KeyboardState`) quyết định.
struct KeyboardState: Equatable {
    var shift: ShiftState = .off
    var page: KeyboardPage = .letters
    /// Thời điểm bấm Shift gần nhất đang chờ bấm đúp (mili giây); nil nếu không có.
    var lastShiftTapAt: Int? = nil

    init() {}

    init(core c: KeyboardCore.KeyboardState) {
        shift = ShiftState(core: c.shift)
        page = KeyboardPage(core: c.page)
        lastShiftTapAt = c.lastShiftTapAt.map { Int($0.int64Value) }
    }

    private var core: KeyboardCore.KeyboardState {
        KeyboardCore.KeyboardState(
            shift: shift.core,
            page: page.core,
            lastShiftTapAt: lastShiftTapAt.map { KotlinLong(longLong: Int64($0)) }
        )
    }

    /// Bấm Shift lúc [now] (mili giây): tắt -> một lần; bấm lại trong 350 ms -> Caps Lock; Caps -> tắt.
    func tappingShift(now: Int) -> KeyboardState { KeyboardState(core: core.tapShift(now: Int64(now))) }

    /// Sau khi gõ một chữ: shift một lần tự tắt.
    func afterLetter() -> KeyboardState { KeyboardState(core: core.afterLetter()) }

    func withPage(_ p: KeyboardPage) -> KeyboardState { KeyboardState(core: core.withPage(p: p.core)) }
}

/// Hiển thị phím Shift (Kotlin `shiftDisplay`).
struct ShiftDisplay: Equatable {
    let glyph: String
    let highlighted: Bool
    let underline: Bool

    static func of(_ shift: ShiftState) -> ShiftDisplay {
        let d = KeyLabelsKt.shiftDisplay(shift: shift.core)
        return ShiftDisplay(glyph: d.glyph, highlighted: d.highlighted, underline: d.underline)
    }
}

/// Số đo bàn phím: phần dùng chung lấy từ Kotlin (`KeyboardCore.KeyboardMetrics`, đơn vị dp tương đương point), phần riêng iOS khai ở đây.
enum KeyboardMetrics {
    private static var core: KeyboardCore.KeyboardMetrics { KeyboardCore.KeyboardMetrics.shared }

    static let landscapeFactor = CGFloat(core.LANDSCAPE_FACTOR)

    /// Chiều cao hàng trên cùng (thanh công cụ, tiêu đề bảng).
    static let topRowHeight: CGFloat = 40

    /// Đệm dọc 4 + 4 quanh cột nội dung.
    static let verticalPadding: CGFloat = 8

    /// Chế độ một tay: vùng phím chiếm phần này của bề rộng.
    static let oneHandedKeyFraction = CGFloat(core.ONE_HANDED_KEY_FRACTION)

    /// Kéo ngang trên phím cách: mỗi bấy nhiêu point thì dời con trỏ một ký tự.
    static let cursorStep = CGFloat(core.CURSOR_STEP_DP)

    /// Bong bóng phóng to phím so với phím.
    static let previewScale = CGFloat(core.PREVIEW_SCALE)

    static func keyHeight(heightPercent: Int, landscape: Bool) -> CGFloat {
        CGFloat(core.keyHeightDp(heightPercent: Int32(heightPercent), landscape: landscape))
    }

    static func bodyRowCount(numberRowShown: Bool) -> Int {
        Int(core.bodyRowCount(numberRowShown: numberRowShown))
    }

    static func bodyHeight(heightPercent: Int, landscape: Bool, numberRowShown: Bool) -> CGFloat {
        CGFloat(core.bodyHeightDp(heightPercent: Int32(heightPercent), landscape: landscape, numberRowShown: numberRowShown))
    }

    /// Chiều cao toàn bộ bàn phím (hàng trên + thân + đệm). [hasTop] là có thanh công cụ hoặc đang mở bảng.
    static func totalHeight(settings: KeyboardSettings, landscape: Bool, hasTop: Bool) -> CGFloat {
        (hasTop ? topRowHeight : 0)
            + bodyHeight(heightPercent: settings.keyboardHeightPercent, landscape: landscape, numberRowShown: settings.showNumberRow)
            + verticalPadding
    }

    /// Bậc chiều cao kế tiếp (Kotlin `nextHeightPercent`).
    static func nextHeightPercent(_ current: Int) -> Int {
        Int(QuickSettingTilesKt.nextHeightPercent(current: Int32(current)))
    }
}
