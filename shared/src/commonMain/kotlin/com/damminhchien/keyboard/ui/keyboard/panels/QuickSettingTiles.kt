package com.damminhchien.keyboard.ui.keyboard.panels

import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.KeyboardLayoutType
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.settings.toggledLanguage
import com.damminhchien.keyboard.ui.keyboard.KeyAction

/** Các ô của bảng cài đặt nhanh, theo thứ tự hiển thị. */
enum class QuickTileId { THEME, SOUND, VIBRATE, NUMBER_ROW, SPECIAL_KEYS, LAYOUT, LANGUAGE, ONE_HANDED, HEIGHT, MORE }

/** Một ô cài đặt nhanh; [active] là đang bật (tô màu nhấn). */
data class QuickTile(val id: QuickTileId, val label: String, val active: Boolean)

private val HeightSteps = listOf(80, 90, 100, 110, 120)

/** Bậc chiều cao kế tiếp: bậc nhỏ nhất lớn hơn [current]; đã ở bậc cao nhất thì quay về 80. */
fun nextHeightPercent(current: Int): Int = HeightSteps.firstOrNull { it > current } ?: HeightSteps.first()

/** Danh sách ô theo thứ tự của [QuickTileId]. */
fun quickTiles(settings: KeyboardSettings): List<QuickTile> = QuickTileId.entries.map { id ->
    when (id) {
        QuickTileId.THEME -> QuickTile(id, "Chủ đề", false)
        QuickTileId.SOUND -> QuickTile(id, "Âm thanh", settings.soundOn)
        QuickTileId.VIBRATE -> QuickTile(id, "Rung", settings.vibrateOn)
        QuickTileId.NUMBER_ROW -> QuickTile(id, "Hàng số", settings.showNumberRow)
        QuickTileId.SPECIAL_KEYS -> QuickTile(id, "Ký tự đặc biệt", settings.showSpecialKeys)
        QuickTileId.LAYOUT -> QuickTile(
            id, "Bố cục: " + settings.layout.label, settings.layout != KeyboardLayoutType.QWERTY,
        )
        QuickTileId.LANGUAGE -> QuickTile(
            id, "Ngôn ngữ: " + (if (settings.inputMode == InputMode.ENGLISH) "English" else "Tiếng Việt"), false,
        )
        QuickTileId.ONE_HANDED -> QuickTile(
            id,
            "Một tay" + when (settings.oneHandedMode) {
                OneHandedMode.OFF -> ""
                OneHandedMode.LEFT -> ": Trái"
                OneHandedMode.RIGHT -> ": Phải"
            },
            settings.oneHandedMode != OneHandedMode.OFF,
        )
        QuickTileId.HEIGHT -> QuickTile(
            id, "Chiều cao: ${settings.keyboardHeightPercent}%", settings.keyboardHeightPercent != 100,
        )
        QuickTileId.MORE -> QuickTile(id, "Khác", false)
    }
}

/** Thao tác khi chạm một ô. */
fun quickTileAction(id: QuickTileId): KeyAction = when (id) {
    QuickTileId.THEME -> KeyAction.OpenThemes
    QuickTileId.MORE -> KeyAction.OpenSettings
    QuickTileId.SOUND -> KeyAction.ChangeSettings { it.copy(soundOn = !it.soundOn) }
    QuickTileId.VIBRATE -> KeyAction.ChangeSettings { it.copy(vibrateOn = !it.vibrateOn) }
    QuickTileId.NUMBER_ROW -> KeyAction.ChangeSettings { it.copy(showNumberRow = !it.showNumberRow) }
    QuickTileId.SPECIAL_KEYS -> KeyAction.ChangeSettings { it.copy(showSpecialKeys = !it.showSpecialKeys) }
    QuickTileId.LAYOUT -> KeyAction.ChangeSettings {
        it.copy(
            layout = when (it.layout) {
                KeyboardLayoutType.QWERTY -> KeyboardLayoutType.AZERTY
                KeyboardLayoutType.AZERTY -> KeyboardLayoutType.DVORAK
                KeyboardLayoutType.DVORAK -> KeyboardLayoutType.QWERTY
            },
        )
    }
    QuickTileId.LANGUAGE -> KeyAction.ChangeSettings { it.toggledLanguage() ?: it }
    QuickTileId.ONE_HANDED -> KeyAction.ChangeSettings {
        it.copy(
            oneHandedMode = when (it.oneHandedMode) {
                OneHandedMode.OFF -> OneHandedMode.RIGHT
                OneHandedMode.RIGHT -> OneHandedMode.LEFT
                OneHandedMode.LEFT -> OneHandedMode.OFF
            },
        )
    }
    QuickTileId.HEIGHT -> KeyAction.ChangeSettings { it.copy(keyboardHeightPercent = nextHeightPercent(it.keyboardHeightPercent)) }
}
