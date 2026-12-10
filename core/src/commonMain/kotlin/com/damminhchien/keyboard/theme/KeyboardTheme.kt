package com.damminhchien.keyboard.theme

enum class ThemeCategory { HOT, LED, MECHANICAL, GRADIENT }

enum class KeyShape { FLAT, ROUNDED, MECHANICAL }

enum class KeyEffect { NONE, RGB_BORDER, KEY_GLOW, SMOKE, PRESS_BADGE }

/** Màu dạng ARGB (0xAARRGGBB). Dữ liệu thuần để dùng chung cho bàn phím và app. */
data class KeyboardTheme(
    val id: String,
    val name: String,
    val categories: Set<ThemeCategory>,
    val backgroundColors: List<Long>,
    val keyColor: Long,
    val keyPressedColor: Long,
    val keyTextColor: Long,
    val functionKeyColor: Long,
    val toolbarIconColor: Long,
    val keyShape: KeyShape,
    val effect: KeyEffect,
    val accentColors: List<Long> = emptyList(),
    /** Tên tệp ảnh nền (theme tự tạo); null là nền màu. */
    val backgroundImage: String? = null,
    /** Độ tối phủ lên ảnh nền, 0..1. */
    val backgroundDim: Float = 0f,
)
