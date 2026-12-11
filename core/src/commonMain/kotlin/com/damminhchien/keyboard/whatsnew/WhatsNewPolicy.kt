package com.damminhchien.keyboard.whatsnew

/**
 * Có hiện bảng "Có gì mới" cho phiên bản [current] không. [lastSeen] là phiên bản đã báo lần trước (null nếu chưa
 * từng ghi); [upgraded] cho biết máy đã có app từ trước phiên bản này. Cài mới hoàn toàn thì không hiện, vì người
 * dùng chưa có gì để so sánh; riêng lần cập nhật đầu tiên sau khi có tính năng này, [lastSeen] còn trống nhưng
 * [upgraded] đúng nên vẫn hiện.
 */
fun shouldShowWhatsNew(lastSeen: String?, current: String, upgraded: Boolean): Boolean = when {
    current.isBlank() || lastSeen == current -> false
    lastSeen != null -> true
    else -> upgraded
}
