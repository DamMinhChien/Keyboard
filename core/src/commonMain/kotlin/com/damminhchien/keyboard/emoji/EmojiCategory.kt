package com.damminhchien.keyboard.emoji

/** Thứ tự các tab trong bảng emoji (theo ảnh mẫu). RECENT không có dữ liệu tĩnh. */
enum class EmojiCategory(val label: String) {
    RECENT("Gần đây"),
    SMILEYS("Mặt cười"),
    PEOPLE("Con người"),
    NATURE("Thiên nhiên"),
    FOOD("Đồ ăn"),
    TRAVEL("Du lịch"),
    ACTIVITIES("Hoạt động"),
    OBJECTS("Đồ vật"),
    SYMBOLS("Ký hiệu"),
    FLAGS("Cờ"),
    EMOTICONS("Biểu tượng chữ"),
}
