package com.damminhchien.keyboard

/**
 * Thông tin nhận diện app. Tên hiển thị trên launcher nằm ở `strings.xml` (`app_name`); đây là bản dùng trong code.
 * Khóa lưu trữ như alias Keystore, tên file dữ liệu KHÔNG lấy từ đây: đổi chúng là mất dữ liệu đã lưu.
 */
object AppInfo {
    const val NAME = "Keyboard"
    const val GITHUB_REPO = "DamMinhChien/Keyboard"
    const val GITHUB_URL = "https://github.com/$GITHUB_REPO"
    const val USER_AGENT = "$NAME-Android"
}
