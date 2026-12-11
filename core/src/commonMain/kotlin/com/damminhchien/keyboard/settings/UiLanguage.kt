package com.damminhchien.keyboard.settings

/** Ngôn ngữ giao diện của app và bàn phím; mặc định theo hệ thống. [tag] là mã BCP 47, null là theo hệ thống. */
enum class UiLanguage(val tag: String?) {
    SYSTEM(null),
    VIETNAMESE("vi"),
    ENGLISH("en"),
    ;

    /** Vòng chọn nhanh: Hệ thống, Việt, Anh, rồi lại Hệ thống. */
    fun next(): UiLanguage = entries[(ordinal + 1) % entries.size]
}
