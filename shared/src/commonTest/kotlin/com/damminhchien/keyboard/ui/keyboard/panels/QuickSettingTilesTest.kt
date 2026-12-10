package com.damminhchien.keyboard.ui.keyboard.panels

import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.KeyboardLayoutType
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.ui.keyboard.KeyAction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

class QuickSettingTilesTest {

    private fun apply(id: QuickTileId, s: KeyboardSettings): KeyboardSettings =
        assertIs<KeyAction.ChangeSettings>(quickTileAction(id)).transform(s)

    @Test
    fun thuTuVaNhanVoiCaiDatMacDinh() {
        val tiles = quickTiles(KeyboardSettings())
        assertEquals(QuickTileId.entries.toList(), tiles.map { it.id })
        assertEquals(
            listOf(
                "Chủ đề", "Âm thanh", "Rung", "Hàng số", "Ký tự đặc biệt",
                "Bố cục: QWERTY", "Ngôn ngữ: Tiếng Việt", "Một tay", "Chiều cao: 100%", "Khác",
            ),
            tiles.map { it.label },
        )
    }

    @Test
    fun coBatTatVoiCaiDatMacDinh() {
        val active = quickTiles(KeyboardSettings()).associate { it.id to it.active }
        assertEquals(
            mapOf(
                QuickTileId.THEME to false,
                QuickTileId.SOUND to false,
                QuickTileId.VIBRATE to true,
                QuickTileId.NUMBER_ROW to true,
                QuickTileId.SPECIAL_KEYS to true,
                QuickTileId.LAYOUT to false,
                QuickTileId.LANGUAGE to false,
                QuickTileId.ONE_HANDED to false,
                QuickTileId.HEIGHT to false,
                QuickTileId.MORE to false,
            ),
            active,
        )
    }

    @Test
    fun nhanVaCoKhiDoiCaiDat() {
        val s = KeyboardSettings(
            soundOn = true,
            vibrateOn = false,
            swipeTyping = false,
            showNumberRow = false,
            showSpecialKeys = false,
            layout = KeyboardLayoutType.DVORAK,
            inputMode = InputMode.ENGLISH,
            oneHandedMode = OneHandedMode.LEFT,
            keyboardHeightPercent = 90,
            showSuggestions = false,
        )
        val tiles = quickTiles(s).associateBy { it.id }
        assertEquals(true, tiles.getValue(QuickTileId.SOUND).active)
        assertEquals(false, tiles.getValue(QuickTileId.VIBRATE).active)
        assertEquals(false, tiles.getValue(QuickTileId.NUMBER_ROW).active)
        assertEquals(false, tiles.getValue(QuickTileId.SPECIAL_KEYS).active)
        assertEquals("Bố cục: Dvorak", tiles.getValue(QuickTileId.LAYOUT).label)
        assertEquals(true, tiles.getValue(QuickTileId.LAYOUT).active)
        assertEquals("Ngôn ngữ: English", tiles.getValue(QuickTileId.LANGUAGE).label)
        assertEquals(false, tiles.getValue(QuickTileId.LANGUAGE).active)
        assertEquals("Một tay: Trái", tiles.getValue(QuickTileId.ONE_HANDED).label)
        assertEquals(true, tiles.getValue(QuickTileId.ONE_HANDED).active)
        assertEquals("Chiều cao: 90%", tiles.getValue(QuickTileId.HEIGHT).label)
        assertEquals(true, tiles.getValue(QuickTileId.HEIGHT).active)

        val right = quickTiles(KeyboardSettings(oneHandedMode = OneHandedMode.RIGHT)).associateBy { it.id }
        assertEquals("Một tay: Phải", right.getValue(QuickTileId.ONE_HANDED).label)
        assertEquals(true, right.getValue(QuickTileId.ONE_HANDED).active)
    }

    @Test
    fun moiONutChiDoiDungTruongCuaNo() {
        val s = KeyboardSettings()
        assertEquals(s.copy(soundOn = true), apply(QuickTileId.SOUND, s))
        assertEquals(s.copy(vibrateOn = false), apply(QuickTileId.VIBRATE, s))
        assertEquals(s.copy(showNumberRow = false), apply(QuickTileId.NUMBER_ROW, s))
        assertEquals(s.copy(showSpecialKeys = false), apply(QuickTileId.SPECIAL_KEYS, s))
        assertEquals(s.copy(layout = KeyboardLayoutType.AZERTY), apply(QuickTileId.LAYOUT, s))
        assertEquals(s.copy(inputMode = InputMode.ENGLISH), apply(QuickTileId.LANGUAGE, s))
        assertEquals(s.copy(oneHandedMode = OneHandedMode.RIGHT), apply(QuickTileId.ONE_HANDED, s))
        assertEquals(s.copy(keyboardHeightPercent = 110), apply(QuickTileId.HEIGHT, s))
        // Bật lại về giá trị cũ.
        assertEquals(s, apply(QuickTileId.SOUND, apply(QuickTileId.SOUND, s)))
    }

    @Test
    fun boCucXoayVong() {
        var s = KeyboardSettings()
        s = apply(QuickTileId.LAYOUT, s)
        assertEquals(KeyboardLayoutType.AZERTY, s.layout)
        s = apply(QuickTileId.LAYOUT, s)
        assertEquals(KeyboardLayoutType.DVORAK, s.layout)
        s = apply(QuickTileId.LAYOUT, s)
        assertEquals(KeyboardLayoutType.QWERTY, s.layout)
    }

    @Test
    fun motTayXoayVong() {
        var s = KeyboardSettings()
        s = apply(QuickTileId.ONE_HANDED, s)
        assertEquals(OneHandedMode.RIGHT, s.oneHandedMode)
        s = apply(QuickTileId.ONE_HANDED, s)
        assertEquals(OneHandedMode.LEFT, s.oneHandedMode)
        s = apply(QuickTileId.ONE_HANDED, s)
        assertEquals(OneHandedMode.OFF, s.oneHandedMode)
    }

    @Test
    fun ngonNguDoiQuaLaiVaKhongDoiKhiChiMotNgonNgu() {
        val vi = KeyboardSettings(inputMode = InputMode.TELEX)
        val en = apply(QuickTileId.LANGUAGE, vi)
        assertEquals(InputMode.ENGLISH, en.inputMode)
        assertEquals(InputMode.TELEX, apply(QuickTileId.LANGUAGE, en).inputMode)

        val onlyVi = KeyboardSettings(englishEnabled = false)
        assertEquals(onlyVi, apply(QuickTileId.LANGUAGE, onlyVi))
    }

    @Test
    fun chuDeVaKhacMoApp() {
        assertSame(KeyAction.OpenThemes, quickTileAction(QuickTileId.THEME))
        assertSame(KeyAction.OpenSettings, quickTileAction(QuickTileId.MORE))
    }

    @Test
    fun chieuCaoKeTiep() {
        assertEquals(80, nextHeightPercent(70))
        assertEquals(90, nextHeightPercent(80))
        assertEquals(100, nextHeightPercent(95))
        assertEquals(110, nextHeightPercent(100))
        assertEquals(120, nextHeightPercent(110))
        assertEquals(80, nextHeightPercent(120))
        assertEquals(80, nextHeightPercent(130))
    }
}
