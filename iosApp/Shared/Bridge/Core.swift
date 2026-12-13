import Foundation
import KeyboardCore

// Cầu nối sang lõi Kotlin (framework KeyboardCore, module core/ của repo).
// Mọi chỗ gọi Kotlin nằm trong thư mục Bridge/; giao diện SwiftUI chỉ dùng các kiểu Swift ở đây.
// Các kiểu Swift trùng tên với kiểu Kotlin (InputMode, KeyboardSettings...) che kiểu Kotlin trong module này,
// nên mã gọi Kotlin luôn viết đủ `KeyboardCore.` ở phía trước.
