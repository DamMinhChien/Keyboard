package com.damminhchien.keyboard.font

/**
 * Font thật cho chữ trên phím (không đổi chữ gõ ra). [systemFamily] là tên họ font có sẵn của hệ điều hành
 * (Android: "serif", "casual"...); null là font mặc định của giao diện.
 */
class KeyFont(val id: String, val name: String, val systemFamily: String?)

object KeyFonts {
    const val DEFAULT_ID = "default"

    val default = KeyFont(DEFAULT_ID, "Mặc định", null)

    val all: List<KeyFont> = listOf(
        default,
        KeyFont("serif", "Có chân", "serif"),
        KeyFont("mono", "Đơn cách", "monospace"),
        KeyFont("serif_mono", "Máy chữ", "serif-monospace"),
        KeyFont("cursive", "Viết tay", "cursive"),
        KeyFont("casual", "Thân mật", "casual"),
        KeyFont("condensed", "Hẹp", "sans-serif-condensed"),
        KeyFont("medium", "Vừa đậm", "sans-serif-medium"),
        KeyFont("black", "Rất đậm", "sans-serif-black"),
        KeyFont("thin", "Mảnh", "sans-serif-thin"),
        KeyFont("light", "Nhẹ", "sans-serif-light"),
    )

    fun byId(id: String): KeyFont = all.firstOrNull { it.id == id } ?: default
}
