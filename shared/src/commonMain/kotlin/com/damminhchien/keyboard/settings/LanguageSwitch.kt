package com.damminhchien.keyboard.settings

import com.damminhchien.keyboard.ime.InputMode

/**
 * Chạm quả địa cầu: Tiếng Việt <-> English.
 * Trả null khi chỉ bật một ngôn ngữ: lúc đó service chuyển sang bàn phím kế tiếp của hệ thống.
 */
fun KeyboardSettings.toggledLanguage(): KeyboardSettings? {
    if (!(vietnameseEnabled && englishEnabled)) return null
    return copy(inputMode = if (inputMode == InputMode.ENGLISH) vietnameseMethod else InputMode.ENGLISH)
}

/** Chọn kiểu gõ Tiếng Việt; đang gõ Tiếng Việt thì đổi luôn chế độ hiện tại. ENGLISH bị bỏ qua. */
fun KeyboardSettings.withVietnameseMethod(method: InputMode): KeyboardSettings {
    if (method == InputMode.ENGLISH) return this
    return copy(vietnameseMethod = method, inputMode = if (inputMode == InputMode.ENGLISH) inputMode else method)
}

/** Bật/tắt ngôn ngữ; tắt ngôn ngữ đang dùng thì chuyển sang ngôn ngữ còn lại. Tắt cả hai bị từ chối. */
fun KeyboardSettings.withLanguagesEnabled(vietnamese: Boolean, english: Boolean): KeyboardSettings {
    if (!vietnamese && !english) return this
    val mode = when {
        inputMode == InputMode.ENGLISH && !english -> vietnameseMethod
        inputMode != InputMode.ENGLISH && !vietnamese -> InputMode.ENGLISH
        else -> inputMode
    }
    return copy(vietnameseEnabled = vietnamese, englishEnabled = english, inputMode = mode)
}

/** Chữ hiện trên phím cách. */
fun InputMode.spaceLabel(): String = when (this) {
    InputMode.TELEX -> "Tiếng Việt (Telex)"
    InputMode.VNI -> "Tiếng Việt (VNI)"
    InputMode.ENGLISH -> "English (US)"
}
