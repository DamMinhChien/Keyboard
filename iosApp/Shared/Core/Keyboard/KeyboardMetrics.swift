import Foundation

/// Số đo thuần của bàn phím (đơn vị point).
enum KeyboardMetrics {
    static let baseKeyHeight: CGFloat = 52
    static let landscapeFactor: CGFloat = 0.72

    /// Chiều cao hàng trên cùng (thanh công cụ, tiêu đề bảng).
    static let topRowHeight: CGFloat = 40

    /// Đệm dọc 4 + 4 quanh cột nội dung.
    static let verticalPadding: CGFloat = 8

    /// Chế độ một tay: vùng phím chiếm phần này của bề rộng, phần còn lại là cột nút.
    static let oneHandedKeyFraction: CGFloat = 0.82

    /// Kéo ngang trên phím cách: mỗi bấy nhiêu point thì dời con trỏ một ký tự.
    static let cursorStep: CGFloat = 10

    /// Bong bóng phóng to phím so với phím.
    static let previewScale: CGFloat = 1.6

    /// Chiều cao một phím: 52 x phần trăm chiều cao, ngang thì x 0.72.
    static func keyHeight(heightPercent: Int, landscape: Bool) -> CGFloat {
        baseKeyHeight * CGFloat(heightPercent) / 100 * (landscape ? landscapeFactor : 1)
    }

    /// Số hàng phím của thân: 4 hàng chính cộng hàng số (nếu bật).
    static func bodyRowCount(numberRowShown: Bool) -> Int { numberRowShown ? 5 : 4 }

    static func bodyHeight(heightPercent: Int, landscape: Bool, numberRowShown: Bool) -> CGFloat {
        CGFloat(bodyRowCount(numberRowShown: numberRowShown)) * keyHeight(heightPercent: heightPercent, landscape: landscape)
    }

    /// Chiều cao toàn bộ bàn phím (hàng trên + thân + đệm). [hasTop] là có thanh công cụ hoặc đang mở bảng.
    static func totalHeight(settings: KeyboardSettings, landscape: Bool, hasTop: Bool) -> CGFloat {
        (hasTop ? topRowHeight : 0)
            + bodyHeight(heightPercent: settings.keyboardHeightPercent, landscape: landscape, numberRowShown: settings.showNumberRow)
            + verticalPadding
    }

    private static let heightSteps = [80, 90, 100, 110, 120]

    /// Bậc chiều cao kế tiếp: bậc nhỏ nhất lớn hơn [current]; đã ở bậc cao nhất thì quay về 80.
    static func nextHeightPercent(_ current: Int) -> Int {
        heightSteps.first { $0 > current } ?? heightSteps[0]
    }
}
