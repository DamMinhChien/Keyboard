package com.damminhchien.keyboard

/** Hằng số dùng chung giữa bàn phím (service) và app (MainActivity). */
object AppIntents {
    /** Tab cần mở khi bàn phím mở app: [TAB_HOME] hoặc [TAB_SETTINGS]. */
    const val EXTRA_TAB = "com.damminhchien.keyboard.extra.TAB"
    const val TAB_HOME = "home"
    const val TAB_SETTINGS = "settings"

    /** Bàn phím cần quyền micro: app mở hộp xin quyền ngay. */
    const val EXTRA_REQUEST_MIC = "com.damminhchien.keyboard.extra.REQUEST_MIC"

    /** Thông báo "có bản mới" được chạm: app kiểm tra ngay và mở hộp thoại cập nhật. */
    const val EXTRA_CHECK_UPDATE = "com.damminhchien.keyboard.extra.CHECK_UPDATE"

    /** Từ điển tiếng Anh trong assets: mỗi dòng "từ<TAB>tần suất". */
    const val ASSET_DICTIONARY = "dict/en_words.txt"
}
