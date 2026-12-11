package com.damminhchien.keyboard

/**
 * Thông tin nhận diện app. Tên hiển thị trên launcher nằm ở `strings.xml` (`app_name`); đây là bản dùng trong code.
 * Khóa lưu trữ như alias Keystore, tên file dữ liệu KHÔNG lấy từ đây: đổi chúng là mất dữ liệu đã lưu.
 */
object AppInfo {
    const val NAME = "Keyboard"
    const val GITHUB_REPO = "DamMinhChien/Keyboard"
    const val GITHUB_URL = "https://github.com/$GITHUB_REPO"
    const val WEBSITE_URL = "https://keyboard.devtoools.tech/"

    /** Thông tin liên hệ chỉ ghi ở trang web (site/index.html, mục `lien-he`); app mở link này, không chép lại. */
    const val CONTACT_URL = "${WEBSITE_URL}#lien-he"
    const val USER_AGENT = "$NAME-Android"
}
