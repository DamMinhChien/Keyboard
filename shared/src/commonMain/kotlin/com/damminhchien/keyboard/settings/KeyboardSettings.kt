package com.damminhchien.keyboard.settings

import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.theme.Themes

data class KeyboardSettings(
    val showNumberRow: Boolean = true,
    val showSpecialKeys: Boolean = true,
    val showToolbar: Boolean = true,
    val inputMode: InputMode = InputMode.TELEX,
    val soundOn: Boolean = false,
    val vibrateOn: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val autoCapitalize: Boolean = true,
    val themeId: String = Themes.default.id,
)

fun KeyboardSettings.toMap(): Map<String, Any> = mapOf(
    "showNumberRow" to showNumberRow,
    "showSpecialKeys" to showSpecialKeys,
    "showToolbar" to showToolbar,
    "inputMode" to inputMode.name,
    "soundOn" to soundOn,
    "vibrateOn" to vibrateOn,
    "doubleSpacePeriod" to doubleSpacePeriod,
    "autoCapitalize" to autoCapitalize,
    "themeId" to themeId,
)

/** Giá trị thiếu, sai kiểu hoặc lạ rơi về mặc định. */
fun settingsFromMap(m: Map<String, Any?>): KeyboardSettings {
    val d = KeyboardSettings()
    fun bool(key: String, default: Boolean) = m[key] as? Boolean ?: default
    return KeyboardSettings(
        showNumberRow = bool("showNumberRow", d.showNumberRow),
        showSpecialKeys = bool("showSpecialKeys", d.showSpecialKeys),
        showToolbar = bool("showToolbar", d.showToolbar),
        inputMode = (m["inputMode"] as? String)?.let { n -> InputMode.entries.firstOrNull { it.name == n } } ?: d.inputMode,
        soundOn = bool("soundOn", d.soundOn),
        vibrateOn = bool("vibrateOn", d.vibrateOn),
        doubleSpacePeriod = bool("doubleSpacePeriod", d.doubleSpacePeriod),
        autoCapitalize = bool("autoCapitalize", d.autoCapitalize),
        themeId = m["themeId"] as? String ?: d.themeId,
    )
}
