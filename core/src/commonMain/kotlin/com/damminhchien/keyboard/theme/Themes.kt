package com.damminhchien.keyboard.theme

import com.damminhchien.keyboard.theme.ThemeCategory.GRADIENT
import com.damminhchien.keyboard.theme.ThemeCategory.HOT
import com.damminhchien.keyboard.theme.ThemeCategory.LED
import com.damminhchien.keyboard.theme.ThemeCategory.MECHANICAL

object Themes {
    private const val CLEAR = 0x00000000L
    private val rainbow = listOf(0xFFFF3B30, 0xFFFF9500, 0xFFFFD60A, 0xFF34C759, 0xFF00E5FF, 0xFF0A84FF, 0xFFBF5AF2)

    val black = KeyboardTheme(
        id = "black", name = "Black", categories = setOf(HOT, MECHANICAL),
        backgroundColors = listOf(0xFF2B2B2B), keyColor = 0xFF3F3F3F, keyPressedColor = 0xFF5A5A5A,
        keyTextColor = 0xFFFFFFFF, functionKeyColor = 0xFF333333, toolbarIconColor = 0xFFB0B0B0,
        keyShape = KeyShape.ROUNDED, effect = KeyEffect.NONE,
    )
    val white = KeyboardTheme(
        id = "white", name = "White", categories = setOf(HOT, MECHANICAL),
        backgroundColors = listOf(0xFFF2F2F2), keyColor = 0xFFFFFFFF, keyPressedColor = 0xFFDDDDDD,
        keyTextColor = 0xFF666666, functionKeyColor = 0xFFD0D0D0, toolbarIconColor = 0xFF888888,
        keyShape = KeyShape.ROUNDED, effect = KeyEffect.NONE,
    )
    val midnightRgb = KeyboardTheme(
        id = "midnight_rgb", name = "Midnight RGB", categories = setOf(HOT, LED),
        backgroundColors = listOf(0xFF1E1E1E, 0xFF111111), keyColor = 0xFF2A2A2A, keyPressedColor = 0xFF444444,
        keyTextColor = 0xFFEEEEEE, functionKeyColor = 0xFF222222, toolbarIconColor = 0xFF9E9E9E,
        keyShape = KeyShape.MECHANICAL, effect = KeyEffect.KEY_GLOW, accentColors = rainbow,
    )
    val rgbCircle = KeyboardTheme(
        id = "rgb_circle", name = "RGB Circle", categories = setOf(HOT, LED),
        backgroundColors = listOf(0xFF05030F, 0xFF0A0620), keyColor = CLEAR, keyPressedColor = 0x33FFFFFF,
        keyTextColor = 0xFF00E5FF, functionKeyColor = CLEAR, toolbarIconColor = 0xFF5A4A9A,
        keyShape = KeyShape.FLAT, effect = KeyEffect.PRESS_BADGE,
        accentColors = listOf(0xFFFF2DAA, 0xFF00E5FF, 0xFF8B5CF6),
    )
    val cyberGlow = KeyboardTheme(
        id = "cyber_glow", name = "CyberGlow", categories = setOf(HOT, LED, GRADIENT),
        backgroundColors = listOf(0xFF0B1030, 0xFF2A0B4A), keyColor = 0xFF1A1A2E, keyPressedColor = 0xFF33335A,
        keyTextColor = 0xFFFFFFFF, functionKeyColor = 0xFF14142A, toolbarIconColor = 0xFF8A8AC0,
        keyShape = KeyShape.MECHANICAL, effect = KeyEffect.RGB_BORDER, accentColors = rainbow,
    )
    val rgbSmoke = KeyboardTheme(
        id = "rgb_smoke", name = "RGB Smoke", categories = setOf(HOT, GRADIENT),
        backgroundColors = listOf(0xFF0A0A0F, 0xFF1B1B2A), keyColor = CLEAR, keyPressedColor = 0x33FFFFFF,
        keyTextColor = 0xFFFFFFFF, functionKeyColor = CLEAR, toolbarIconColor = 0xFFCCCCCC,
        keyShape = KeyShape.FLAT, effect = KeyEffect.SMOKE,
        accentColors = listOf(0xFF00E5FF, 0xFFFF2DAA, 0xFF34C759),
    )
    val frostIce = KeyboardTheme(
        id = "frost_ice", name = "Frost Ice", categories = setOf(HOT, MECHANICAL),
        backgroundColors = listOf(0xFF9CC9EE, 0xFF6FA8DC), keyColor = 0xFFE8F4FD, keyPressedColor = 0xFFC7E3F7,
        keyTextColor = 0xFF4A7BA6, functionKeyColor = 0xFF5B97CC, toolbarIconColor = 0xFF2F6193,
        keyShape = KeyShape.MECHANICAL, effect = KeyEffect.NONE,
    )
    val rgbNinja = KeyboardTheme(
        id = "rgb_ninja", name = "RGB Ninja", categories = setOf(HOT, GRADIENT),
        backgroundColors = listOf(0xFF050505, 0xFF101820), keyColor = CLEAR, keyPressedColor = 0x3300E5A0,
        keyTextColor = 0xFF00E5A0, functionKeyColor = CLEAR, toolbarIconColor = 0xFF9E9E9E,
        keyShape = KeyShape.FLAT, effect = KeyEffect.PRESS_BADGE, accentColors = listOf(0xFF00FF40),
    )

    // 6 theme phẳng cơ bản, không hiệu ứng; chữ/phím đạt tương phản >= 4.5:1 (có test).
    private fun basicTheme(
        id: String,
        name: String,
        background: Long,
        key: Long,
        keyPressed: Long,
        text: Long,
        functionKey: Long,
        toolbarIcon: Long,
    ) = KeyboardTheme(
        id = id, name = name, categories = setOf(HOT),
        backgroundColors = listOf(background), keyColor = key, keyPressedColor = keyPressed,
        keyTextColor = text, functionKeyColor = functionKey, toolbarIconColor = toolbarIcon,
        keyShape = KeyShape.ROUNDED, effect = KeyEffect.NONE,
    )

    val basicLight = basicTheme(
        "basic_light", "Sáng", 0xFFF1F3F4, 0xFFFFFFFF, 0xFFD9DCDF, 0xFF202124, 0xFFD3D6DA, 0xFF5F6368,
    )
    val basicDark = basicTheme(
        "basic_dark", "Tối", 0xFF202124, 0xFF3C4043, 0xFF5F6368, 0xFFF1F3F4, 0xFF2E3134, 0xFF9AA0A6,
    )
    val basicBlue = basicTheme(
        "basic_blue", "Xanh dương", 0xFFBBD6F5, 0xFFFFFFFF, 0xFFD6E6FA, 0xFF0B2E5F, 0xFF8DB8EA, 0xFF1B4F94,
    )
    val basicPink = basicTheme(
        "basic_pink", "Hồng", 0xFFF8C8DC, 0xFFFFFFFF, 0xFFFBDFEA, 0xFF5A0F33, 0xFFF3A6C6, 0xFF8A1F57,
    )
    val basicGreen = basicTheme(
        "basic_green", "Xanh lá", 0xFFC5E8CB, 0xFFFFFFFF, 0xFFDDF2E0, 0xFF0F3D1C, 0xFF8FCB9B, 0xFF1E5E31,
    )
    val basicBeige = basicTheme(
        "basic_beige", "Be", 0xFFE6DCC8, 0xFFF7EFE0, 0xFFDDD0B8, 0xFF3E2F23, 0xFFB8A898, 0xFF5E4E3F,
    )

    // Bảng màu phổ biến của dân lập trình và các nền gradient dễ nhìn; phẳng, không hiệu ứng.
    private fun popular(
        id: String,
        name: String,
        bg: List<Long>,
        key: Long,
        keyPressed: Long,
        text: Long,
        functionKey: Long,
        toolbarIcon: Long,
        extra: ThemeCategory,
    ) = KeyboardTheme(
        id = id, name = name, categories = setOf(HOT, extra),
        backgroundColors = bg, keyColor = key, keyPressedColor = keyPressed,
        keyTextColor = text, functionKeyColor = functionKey, toolbarIconColor = toolbarIcon,
        keyShape = KeyShape.ROUNDED, effect = KeyEffect.NONE,
    )

    val dracula = popular(
        "dracula", "Dracula", listOf(0xFF282A36), 0xFF44475A, 0xFF6272A4,
        0xFFF8F8F2, 0xFF343746, 0xFFBD93F9, MECHANICAL,
    )
    val nord = popular(
        "nord", "Nord", listOf(0xFF2E3440), 0xFF3B4252, 0xFF4C566A,
        0xFFECEFF4, 0xFF343B49, 0xFF88C0D0, MECHANICAL,
    )
    val gruvbox = popular(
        "gruvbox", "Gruvbox", listOf(0xFF282828), 0xFF3C3836, 0xFF504945,
        0xFFEBDBB2, 0xFF32302F, 0xFFFABD2F, MECHANICAL,
    )
    val solarizedLight = popular(
        "solarized_light", "Solarized", listOf(0xFFEEE8D5), 0xFFFDF6E3, 0xFFE0D9C0,
        0xFF073642, 0xFFD6CFB8, 0xFF586E75, MECHANICAL,
    )
    val amoled = popular(
        "amoled", "AMOLED", listOf(0xFF000000), 0xFF1A1A1A, 0xFF333333,
        0xFFFFFFFF, 0xFF0F0F0F, 0xFF9E9E9E, MECHANICAL,
    )
    val sakura = popular(
        "sakura", "Sakura", listOf(0xFFF9D5E5, 0xFFE8B4D4), 0xFFFFFFFF, 0xFFFBDFEA,
        0xFF6B1F45, 0xFFF0A6C8, 0xFF8A2F5E, GRADIENT,
    )
    val sunset = popular(
        "sunset", "Hoàng hôn", listOf(0xFFFF9A8B, 0xFFFF6A88), 0xFFFFF1EE, 0xFFFFD9D2,
        0xFF5A1A1A, 0xFFFFB3A7, 0xFF7A2A2A, GRADIENT,
    )
    val ocean = popular(
        "ocean", "Đại dương", listOf(0xFF2193B0, 0xFF6DD5ED), 0xFFEAF9FF, 0xFFC6EAF6,
        0xFF05324A, 0xFF8FD3EA, 0xFF0B4A6B, GRADIENT,
    )

    /** Theme cơ bản, đứng đầu danh sách để người mới thấy trước. */
    val basic: List<KeyboardTheme> = listOf(basicLight, basicDark, basicBlue, basicPink, basicGreen, basicBeige)

    val all: List<KeyboardTheme> = basic +
        listOf(black, white, midnightRgb, rgbCircle, cyberGlow, rgbSmoke, frostIce, rgbNinja) +
        listOf(dracula, nord, gruvbox, solarizedLight, amoled, sakura, sunset, ocean)
    val default: KeyboardTheme = black

    fun byId(id: String): KeyboardTheme = all.firstOrNull { it.id == id } ?: default
    fun inCategory(c: ThemeCategory): List<KeyboardTheme> = all.filter { c in it.categories }
}
