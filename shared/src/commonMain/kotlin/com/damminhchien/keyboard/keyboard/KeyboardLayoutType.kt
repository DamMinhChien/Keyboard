package com.damminhchien.keyboard.keyboard

/** Bố cục hàng chữ. Telex/VNI vẫn dùng được vì engine chỉ nhìn ký tự, không nhìn vị trí phím. */
enum class KeyboardLayoutType(val label: String) {
    QWERTY("QWERTY"),
    AZERTY("AZERTY"),
    DVORAK("Dvorak"),
}
