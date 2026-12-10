package com.damminhchien.keyboard.font

/**
 * Font thật cho chữ trên phím (không đổi chữ gõ ra).
 * [fontFile] là tên file font đã nhúng trong app (Android: assets/fonts/<tên>.ttf), ưu tiên dùng;
 * [systemFamily] là tên họ font có sẵn của hệ điều hành; cả hai null là font mặc định của giao diện.
 */
class KeyFont(
    val id: String,
    val name: String,
    val systemFamily: String? = null,
    val fontFile: String? = null,
)

object KeyFonts {
    const val DEFAULT_ID = "default"

    val default = KeyFont(DEFAULT_ID, "Mặc định")

    // Font nhúng đều là Google Fonts (giấy phép SIL OFL) có đủ chữ Việt; xem docs/fonts.md.
    val all: List<KeyFont> = listOf(
        default,
        KeyFont("be_vietnam_pro", "Be Vietnam Pro", fontFile = "be_vietnam_pro"),
        KeyFont("nunito", "Nunito", fontFile = "nunito"),
        KeyFont("lexend", "Lexend", fontFile = "lexend"),
        KeyFont("montserrat", "Montserrat", fontFile = "montserrat"),
        KeyFont("quicksand", "Quicksand", fontFile = "quicksand"),
        KeyFont("oswald", "Oswald", fontFile = "oswald"),
        KeyFont("playfair_display", "Playfair Display", fontFile = "playfair_display"),
        KeyFont("pacifico", "Pacifico", fontFile = "pacifico"),
        KeyFont("dancing_script", "Dancing Script", fontFile = "dancing_script"),
        KeyFont("lobster", "Lobster", fontFile = "lobster"),
        KeyFont("patrick_hand", "Patrick Hand", fontFile = "patrick_hand"),
        KeyFont("serif", "Có chân", systemFamily = "serif"),
        KeyFont("mono", "Đơn cách", systemFamily = "monospace"),
    )

    fun byId(id: String): KeyFont = all.firstOrNull { it.id == id } ?: default
}
