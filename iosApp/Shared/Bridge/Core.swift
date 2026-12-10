import Foundation
import KeyboardCore

// Cầu nối sang lõi Kotlin (framework KeyboardCore, module core/ của repo).
// Mọi chỗ gọi Kotlin nằm trong thư mục Bridge/; giao diện SwiftUI chỉ dùng các kiểu Swift ở đây.
// Các kiểu Swift trùng tên với kiểu Kotlin (InputMode, KeyboardSettings...) che kiểu Kotlin trong module này,
// nên mã gọi Kotlin luôn viết đủ `KeyboardCore.` ở phía trước.

/// Tra enum Kotlin theo tên (`name` là nguồn sự thật, không phụ thuộc cách Kotlin/Native đặt tên case).
/// Không thấy thì lấy phần tử đầu.
func coreEnum<E: KotlinEnum<E>>(_ values: KotlinArray<E>, named name: String) -> E {
    for i in 0..<Int(values.size) {
        if let v = values.get(index: Int32(i)), v.name == name { return v }
    }
    return values.get(index: 0)!
}
