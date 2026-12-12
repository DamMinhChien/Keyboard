package com.damminhchien.keyboard.ime

import android.text.InputType

/**
 * Ô nhập nào được gõ tiếng Việt có gạch chân composing; mật khẩu, số, email thì không.
 * URL vẫn cho gõ vì thanh địa chỉ Chrome (kiểu URI) dùng để tìm kiếm bằng tiếng Việt.
 * Ô chỉ đặt cờ (ví dụ MULTI_LINE) mà không khai báo lớp, như ô tìm kiếm Shopee (0x20000), coi là văn bản;
 * `TYPE_NULL` (0) là không có ô nhập thật.
 */
fun isTextInputWithComposition(inputType: Int): Boolean {
    if (inputType == InputType.TYPE_NULL) return false
    val inputClass = inputType and InputType.TYPE_MASK_CLASS
    if (inputClass != InputType.TYPE_CLASS_TEXT && inputClass != InputType.TYPE_NULL) return false
    return when (inputType and InputType.TYPE_MASK_VARIATION) {
        InputType.TYPE_TEXT_VARIATION_PASSWORD,
        InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
        InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
        InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
        InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
        -> false
        else -> true
    }
}
