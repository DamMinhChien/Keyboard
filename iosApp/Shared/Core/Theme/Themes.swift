enum Themes {
    private static let clear: UInt32 = 0x0000_0000
    private static let rainbow: [UInt32] = [0xFFFF3B30, 0xFFFF9500, 0xFFFFD60A, 0xFF34C759, 0xFF00E5FF, 0xFF0A84FF, 0xFFBF5AF2]

    static let black = KeyboardTheme(
        id: "black", name: "Black", categories: [.hot, .mechanical],
        backgroundColors: [0xFF2B2B2B], keyColor: 0xFF3F3F3F, keyPressedColor: 0xFF5A5A5A,
        keyTextColor: 0xFFFFFFFF, functionKeyColor: 0xFF333333, toolbarIconColor: 0xFFB0B0B0,
        keyShape: .rounded, effect: .none
    )
    static let white = KeyboardTheme(
        id: "white", name: "White", categories: [.hot, .mechanical],
        backgroundColors: [0xFFF2F2F2], keyColor: 0xFFFFFFFF, keyPressedColor: 0xFFDDDDDD,
        keyTextColor: 0xFF666666, functionKeyColor: 0xFFD0D0D0, toolbarIconColor: 0xFF888888,
        keyShape: .rounded, effect: .none
    )
    static let midnightRgb = KeyboardTheme(
        id: "midnight_rgb", name: "Midnight RGB", categories: [.hot, .led],
        backgroundColors: [0xFF1E1E1E, 0xFF111111], keyColor: 0xFF2A2A2A, keyPressedColor: 0xFF444444,
        keyTextColor: 0xFFEEEEEE, functionKeyColor: 0xFF222222, toolbarIconColor: 0xFF9E9E9E,
        keyShape: .mechanical, effect: .keyGlow, accentColors: rainbow
    )
    static let rgbCircle = KeyboardTheme(
        id: "rgb_circle", name: "RGB Circle", categories: [.hot, .led],
        backgroundColors: [0xFF05030F, 0xFF0A0620], keyColor: clear, keyPressedColor: 0x33FFFFFF,
        keyTextColor: 0xFF00E5FF, functionKeyColor: clear, toolbarIconColor: 0xFF5A4A9A,
        keyShape: .flat, effect: .pressBadge,
        accentColors: [0xFFFF2DAA, 0xFF00E5FF, 0xFF8B5CF6]
    )
    static let cyberGlow = KeyboardTheme(
        id: "cyber_glow", name: "CyberGlow", categories: [.hot, .led, .gradient],
        backgroundColors: [0xFF0B1030, 0xFF2A0B4A], keyColor: 0xFF1A1A2E, keyPressedColor: 0xFF33335A,
        keyTextColor: 0xFFFFFFFF, functionKeyColor: 0xFF14142A, toolbarIconColor: 0xFF8A8AC0,
        keyShape: .mechanical, effect: .rgbBorder, accentColors: rainbow
    )
    static let rgbSmoke = KeyboardTheme(
        id: "rgb_smoke", name: "RGB Smoke", categories: [.hot, .gradient],
        backgroundColors: [0xFF0A0A0F, 0xFF1B1B2A], keyColor: clear, keyPressedColor: 0x33FFFFFF,
        keyTextColor: 0xFFFFFFFF, functionKeyColor: clear, toolbarIconColor: 0xFFCCCCCC,
        keyShape: .flat, effect: .smoke,
        accentColors: [0xFF00E5FF, 0xFFFF2DAA, 0xFF34C759]
    )
    static let frostIce = KeyboardTheme(
        id: "frost_ice", name: "Frost Ice", categories: [.hot, .mechanical],
        backgroundColors: [0xFF9CC9EE, 0xFF6FA8DC], keyColor: 0xFFE8F4FD, keyPressedColor: 0xFFC7E3F7,
        keyTextColor: 0xFF4A7BA6, functionKeyColor: 0xFF5B97CC, toolbarIconColor: 0xFF2F6193,
        keyShape: .mechanical, effect: .none
    )
    static let rgbNinja = KeyboardTheme(
        id: "rgb_ninja", name: "RGB Ninja", categories: [.hot, .gradient],
        backgroundColors: [0xFF050505, 0xFF101820], keyColor: clear, keyPressedColor: 0x3300E5A0,
        keyTextColor: 0xFF00E5A0, functionKeyColor: clear, toolbarIconColor: 0xFF9E9E9E,
        keyShape: .flat, effect: .pressBadge, accentColors: [0xFF00FF40]
    )

    // 6 theme phẳng cơ bản, không hiệu ứng; chữ/phím đạt tương phản >= 4.5:1.
    private static func basicTheme(
        _ id: String, _ name: String, background: UInt32, key: UInt32, keyPressed: UInt32,
        text: UInt32, functionKey: UInt32, toolbarIcon: UInt32
    ) -> KeyboardTheme {
        KeyboardTheme(
            id: id, name: name, categories: [.hot],
            backgroundColors: [background], keyColor: key, keyPressedColor: keyPressed,
            keyTextColor: text, functionKeyColor: functionKey, toolbarIconColor: toolbarIcon,
            keyShape: .rounded, effect: .none
        )
    }

    static let basicLight = basicTheme(
        "basic_light", "Sáng", background: 0xFFF1F3F4, key: 0xFFFFFFFF, keyPressed: 0xFFD9DCDF,
        text: 0xFF202124, functionKey: 0xFFD3D6DA, toolbarIcon: 0xFF5F6368
    )
    static let basicDark = basicTheme(
        "basic_dark", "Tối", background: 0xFF202124, key: 0xFF3C4043, keyPressed: 0xFF5F6368,
        text: 0xFFF1F3F4, functionKey: 0xFF2E3134, toolbarIcon: 0xFF9AA0A6
    )
    static let basicBlue = basicTheme(
        "basic_blue", "Xanh dương", background: 0xFFBBD6F5, key: 0xFFFFFFFF, keyPressed: 0xFFD6E6FA,
        text: 0xFF0B2E5F, functionKey: 0xFF8DB8EA, toolbarIcon: 0xFF1B4F94
    )
    static let basicPink = basicTheme(
        "basic_pink", "Hồng", background: 0xFFF8C8DC, key: 0xFFFFFFFF, keyPressed: 0xFFFBDFEA,
        text: 0xFF5A0F33, functionKey: 0xFFF3A6C6, toolbarIcon: 0xFF8A1F57
    )
    static let basicGreen = basicTheme(
        "basic_green", "Xanh lá", background: 0xFFC5E8CB, key: 0xFFFFFFFF, keyPressed: 0xFFDDF2E0,
        text: 0xFF0F3D1C, functionKey: 0xFF8FCB9B, toolbarIcon: 0xFF1E5E31
    )
    static let basicBeige = basicTheme(
        "basic_beige", "Be", background: 0xFFE6DCC8, key: 0xFFF7EFE0, keyPressed: 0xFFDDD0B8,
        text: 0xFF3E2F23, functionKey: 0xFFB8A898, toolbarIcon: 0xFF5E4E3F
    )

    /// Theme cơ bản, đứng đầu danh sách để người mới thấy trước.
    static let basic: [KeyboardTheme] = [basicLight, basicDark, basicBlue, basicPink, basicGreen, basicBeige]

    static let all: [KeyboardTheme] =
        basic + [black, white, midnightRgb, rgbCircle, cyberGlow, rgbSmoke, frostIce, rgbNinja]

    static let defaultTheme: KeyboardTheme = black

    static func byId(_ id: String) -> KeyboardTheme {
        all.first { $0.id == id } ?? defaultTheme
    }

    static func inCategory(_ c: ThemeCategory) -> [KeyboardTheme] {
        all.filter { $0.categories.contains(c) }
    }
}
