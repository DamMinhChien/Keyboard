package com.damminhchien.keyboard.presentation.panels

import com.damminhchien.keyboard.keyboard.KeyboardLayoutType
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.settings.UiLanguage
import com.damminhchien.keyboard.settings.toggledLanguage

/** Các ô của bảng cài đặt nhanh, theo thứ tự hiển thị. */
enum class QuickTileId { THEME, SOUND, VIBRATE, NUMBER_ROW, SPECIAL_KEYS, LAYOUT, LANGUAGE, ONE_HANDED, HEIGHT, UI_LANGUAGE, MORE }

/** Một ô cài đặt nhanh; [active] là đang bật (tô màu nhấn). Nhãn chữ do tầng UI dịch theo [id] và cài đặt. */
data class QuickTile(val id: QuickTileId, val active: Boolean)

private val HeightSteps = listOf(80, 90, 100, 110, 120)
private const val DEFAULT_HEIGHT_PERCENT = 100

/** Bậc chiều cao kế tiếp: bậc nhỏ nhất lớn hơn [current]; đã ở bậc cao nhất thì quay về 80. */
fun nextHeightPercent(current: Int): Int = HeightSteps.firstOrNull { it > current } ?: HeightSteps.first()

/** Danh sách ô theo thứ tự của [QuickTileId]. */
fun quickTiles(settings: KeyboardSettings): List<QuickTile> = QuickTileId.entries.map { id ->
    val active = when (id) {
        QuickTileId.SOUND -> settings.soundOn
        QuickTileId.VIBRATE -> settings.vibrateOn
        QuickTileId.NUMBER_ROW -> settings.showNumberRow
        QuickTileId.SPECIAL_KEYS -> settings.showSpecialKeys
        QuickTileId.LAYOUT -> settings.layout != KeyboardLayoutType.QWERTY
        QuickTileId.ONE_HANDED -> settings.oneHandedMode != OneHandedMode.OFF
        QuickTileId.HEIGHT -> settings.keyboardHeightPercent != DEFAULT_HEIGHT_PERCENT
        QuickTileId.UI_LANGUAGE -> settings.uiLanguage != UiLanguage.SYSTEM
        QuickTileId.THEME, QuickTileId.LANGUAGE, QuickTileId.MORE -> false
    }
    QuickTile(id, active)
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
    QuickTileId.UI_LANGUAGE -> KeyAction.ChangeSettings { it.copy(uiLanguage = it.uiLanguage.next()) }
}
