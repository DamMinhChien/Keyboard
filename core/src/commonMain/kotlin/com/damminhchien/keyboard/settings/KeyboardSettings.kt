package com.damminhchien.keyboard.settings

import com.damminhchien.keyboard.clipboard.ClipRetention
import com.damminhchien.keyboard.font.KeyFonts
import com.damminhchien.keyboard.font.TextFonts
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.KeyboardLayoutType
import com.damminhchien.keyboard.theme.CUSTOM_THEME_ID
import com.damminhchien.keyboard.theme.CustomTheme
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.theme.Themes
import com.damminhchien.keyboard.theme.decodeCustomTheme
import com.damminhchien.keyboard.theme.encode
import com.damminhchien.keyboard.theme.toTheme

const val MIN_KEYBOARD_HEIGHT_PERCENT = 70
const val MAX_KEYBOARD_HEIGHT_PERCENT = 130

/** Thời gian giữ phím để ra ký tự phụ (ms); mặc định ngắn hơn mức 400 ms của Android. */
const val MIN_LONG_PRESS_MILLIS = 150
const val MAX_LONG_PRESS_MILLIS = 600
const val DEFAULT_LONG_PRESS_MILLIS = 300

data class KeyboardSettings(
    val showNumberRow: Boolean = true,
    val showSpecialKeys: Boolean = true,
    val showToolbar: Boolean = true,
    /** Chế độ gõ đang dùng: TELEX/VNI là Tiếng Việt, ENGLISH là tiếng Anh. */
    val inputMode: InputMode = InputMode.TELEX,
    val soundOn: Boolean = false,
    val vibrateOn: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    /** Từ không phải âm tiết tiếng Việt (android, text) được giữ nguyên, không bỏ dấu. */
    val vietnameseSpellCheck: Boolean = true,
    /** Tự hỏi GitHub xem có bản mới không (tối đa mỗi ngày một lần, chỉ khi mở app). */
    val autoCheckUpdate: Boolean = true,
    /** Báo bằng thông báo khi có bản mới, kể cả lúc không mở app (kiểm tra ngầm khoảng 12 giờ một lần). */
    val notifyUpdate: Boolean = false,
    val autoCapitalize: Boolean = true,
    val themeId: String = Themes.default.id,
    val layout: KeyboardLayoutType = KeyboardLayoutType.QWERTY,
    /** Kiểu gõ Tiếng Việt để quay về khi chạm quả địa cầu từ English (chỉ TELEX hoặc VNI). */
    val vietnameseMethod: InputMode = InputMode.TELEX,
    val vietnameseEnabled: Boolean = true,
    val englishEnabled: Boolean = true,
    /** Gợi ý từ khi gõ tiếng Anh. */
    val showSuggestions: Boolean = true,
    /** Gõ vuốt (chỉ tiếng Anh, cần từ điển). */
    val swipeTyping: Boolean = true,
    /** Nhớ nội dung đã sao chép (lưu trên máy, mục chưa ghim hết hạn theo [clipboardRetention]). */
    val clipboardHistory: Boolean = true,
    /** Thời gian giữ mục bảng tạm chưa ghim. */
    val clipboardRetention: ClipRetention = ClipRetention.MONTH_1,
    /** Lưu cả ảnh đã sao chép vào bảng tạm. */
    val clipboardImages: Boolean = true,
    /** Bong bóng phóng to phím khi chạm. */
    val keyPreview: Boolean = true,
    val keyboardHeightPercent: Int = 100,
    val oneHandedMode: OneHandedMode = OneHandedMode.OFF,
    /** Ngôn ngữ giao diện; mặc định theo hệ thống. */
    val uiLanguage: UiLanguage = UiLanguage.SYSTEM,
    /** Giữ phím bao lâu thì ra ký tự phụ. */
    val longPressMillis: Int = DEFAULT_LONG_PRESS_MILLIS,
    /** true: giữ đủ lâu rồi thả tay mới gõ ký tự phụ; false: giữ đủ lâu là gõ ngay. */
    val longPressOnRelease: Boolean = true,
    /** Kiểu phông chữ Unicode áp cho chữ gõ ra (id trong TextFonts, "normal" là không đổi). */
    val fontId: String = TextFonts.NORMAL_ID,
    /** Font thật của chữ trên phím (id trong KeyFonts). */
    val keyFontId: String = KeyFonts.DEFAULT_ID,
    /** Giao diện của app (không phải bàn phím): "system", "light" hoặc "dark". */
    val appDarkMode: String = "system",
    /** Id các theme đã chọn gần đây, mới nhất đứng đầu (tối đa [MAX_RECENT_THEMES]). */
    val recentThemeIds: List<String> = emptyList(),
    /** Theme tự tạo (id [CUSTOM_THEME_ID]); null là chưa tạo. */
    val customTheme: CustomTheme? = null,
)

fun KeyboardSettings.toMap(): Map<String, Any> = mapOf(
    "showNumberRow" to showNumberRow,
    "showSpecialKeys" to showSpecialKeys,
    "showToolbar" to showToolbar,
    "inputMode" to inputMode.name,
    "soundOn" to soundOn,
    "vibrateOn" to vibrateOn,
    "doubleSpacePeriod" to doubleSpacePeriod,
    "vietnameseSpellCheck" to vietnameseSpellCheck,
    "autoCheckUpdate" to autoCheckUpdate,
    "notifyUpdate" to notifyUpdate,
    "autoCapitalize" to autoCapitalize,
    "themeId" to themeId,
    "layout" to layout.name,
    "vietnameseMethod" to vietnameseMethod.name,
    "vietnameseEnabled" to vietnameseEnabled,
    "englishEnabled" to englishEnabled,
    "showSuggestions" to showSuggestions,
    "swipeTyping" to swipeTyping,
    "clipboardHistory" to clipboardHistory,
    "clipboardRetention" to clipboardRetention.name,
    "clipboardImages" to clipboardImages,
    "keyPreview" to keyPreview,
    "keyboardHeightPercent" to keyboardHeightPercent,
    "oneHandedMode" to oneHandedMode.name,
    "uiLanguage" to uiLanguage.name,
    "longPressMillis" to longPressMillis,
    "longPressOnRelease" to longPressOnRelease,
    "fontId" to fontId,
    "keyFontId" to keyFontId,
    "appDarkMode" to appDarkMode,
    "recentThemeIds" to recentThemeIds.joinToString(","),
    "customTheme" to (customTheme?.encode() ?: ""),
)

/** Giá trị thiếu, sai kiểu hoặc lạ rơi về mặc định; các trường mâu thuẫn được chỉnh cho nhất quán. */
fun settingsFromMap(m: Map<String, Any?>): KeyboardSettings {
    val d = KeyboardSettings()
    fun bool(key: String, default: Boolean) = m[key] as? Boolean ?: default
    fun <E : Enum<E>> enumOf(key: String, values: List<E>, default: E): E =
        (m[key] as? String)?.let { n -> values.firstOrNull { it.name == n } } ?: default

    var inputMode = enumOf("inputMode", InputMode.entries, d.inputMode)
    val storedMethod = enumOf("vietnameseMethod", InputMode.entries, d.vietnameseMethod)
    // Đang gõ Tiếng Việt thì chế độ hiện tại là kiểu gõ; bản cài đặt cũ chưa có khóa này cũng giữ được VNI.
    val vietnameseMethod = when {
        inputMode != InputMode.ENGLISH -> inputMode
        storedMethod != InputMode.ENGLISH -> storedMethod
        else -> InputMode.TELEX
    }
    var vietnameseEnabled = bool("vietnameseEnabled", d.vietnameseEnabled)
    val englishEnabled = bool("englishEnabled", d.englishEnabled)
    if (!vietnameseEnabled && !englishEnabled) vietnameseEnabled = true
    if (inputMode == InputMode.ENGLISH && !englishEnabled) inputMode = vietnameseMethod
    if (inputMode != InputMode.ENGLISH && !vietnameseEnabled) inputMode = InputMode.ENGLISH

    return KeyboardSettings(
        showNumberRow = bool("showNumberRow", d.showNumberRow),
        showSpecialKeys = bool("showSpecialKeys", d.showSpecialKeys),
        showToolbar = bool("showToolbar", d.showToolbar),
        inputMode = inputMode,
        soundOn = bool("soundOn", d.soundOn),
        vibrateOn = bool("vibrateOn", d.vibrateOn),
        doubleSpacePeriod = bool("doubleSpacePeriod", d.doubleSpacePeriod),
        vietnameseSpellCheck = bool("vietnameseSpellCheck", d.vietnameseSpellCheck),
        autoCheckUpdate = bool("autoCheckUpdate", d.autoCheckUpdate),
        notifyUpdate = bool("notifyUpdate", d.notifyUpdate),
        autoCapitalize = bool("autoCapitalize", d.autoCapitalize),
        themeId = m["themeId"] as? String ?: d.themeId,
        layout = enumOf("layout", KeyboardLayoutType.entries, d.layout),
        vietnameseMethod = vietnameseMethod,
        vietnameseEnabled = vietnameseEnabled,
        englishEnabled = englishEnabled,
        showSuggestions = bool("showSuggestions", d.showSuggestions),
        swipeTyping = bool("swipeTyping", d.swipeTyping),
        clipboardHistory = bool("clipboardHistory", d.clipboardHistory),
        clipboardRetention = enumOf("clipboardRetention", ClipRetention.entries, d.clipboardRetention),
        clipboardImages = bool("clipboardImages", d.clipboardImages),
        keyPreview = bool("keyPreview", d.keyPreview),
        keyboardHeightPercent = ((m["keyboardHeightPercent"] as? Int) ?: d.keyboardHeightPercent)
            .coerceIn(MIN_KEYBOARD_HEIGHT_PERCENT, MAX_KEYBOARD_HEIGHT_PERCENT),
        oneHandedMode = enumOf("oneHandedMode", OneHandedMode.entries, d.oneHandedMode),
        uiLanguage = enumOf("uiLanguage", UiLanguage.entries, d.uiLanguage),
        longPressMillis = ((m["longPressMillis"] as? Int) ?: d.longPressMillis)
            .coerceIn(MIN_LONG_PRESS_MILLIS, MAX_LONG_PRESS_MILLIS),
        longPressOnRelease = bool("longPressOnRelease", d.longPressOnRelease),
        recentThemeIds = (m["recentThemeIds"] as? String).orEmpty().split(",")
            .filter { id -> id.isNotEmpty() && (id == CUSTOM_THEME_ID || Themes.all.any { it.id == id }) }.distinct().take(MAX_RECENT_THEMES),
        appDarkMode = (m["appDarkMode"] as? String)?.takeIf { it in listOf("system", "light", "dark") } ?: d.appDarkMode,
        keyFontId = (m["keyFontId"] as? String)?.takeIf { id -> KeyFonts.all.any { it.id == id } } ?: d.keyFontId,
        customTheme = decodeCustomTheme(m["customTheme"] as? String),
        fontId = (m["fontId"] as? String)?.takeIf { id -> TextFonts.all.any { it.id == id } } ?: d.fontId,
    )
}

const val MAX_RECENT_THEMES = 8

/** Chọn theme [id] và đưa lên đầu danh sách gần đây. */
fun KeyboardSettings.withThemeSelected(id: String): KeyboardSettings =
    copy(themeId = id, recentThemeIds = (listOf(id) + recentThemeIds.filter { it != id }).take(MAX_RECENT_THEMES))

/** Theme đang dùng: theme tự tạo nếu đã chọn và còn tồn tại, không thì theme có sẵn theo [KeyboardSettings.themeId]. */
fun KeyboardSettings.activeTheme(): KeyboardTheme =
    if (themeId == CUSTOM_THEME_ID) customTheme?.toTheme() ?: Themes.default else Themes.byId(themeId)
