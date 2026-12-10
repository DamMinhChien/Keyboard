package com.damminhchien.keyboard.theme

import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.activeTheme
import com.damminhchien.keyboard.settings.settingsFromMap
import com.damminhchien.keyboard.settings.toMap
import com.damminhchien.keyboard.settings.withThemeSelected
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CustomThemeTest {
    @Test fun solid_hasOneBackgroundColor_andNoImage() {
        val t = CustomTheme(color1 = 0xFF112233).toTheme()
        assertEquals(listOf(0xFF112233L), t.backgroundColors)
        assertNull(t.backgroundImage)
        assertEquals(CUSTOM_THEME_ID, t.id)
    }

    @Test fun gradient_hasTwoColors() {
        val t = CustomTheme(background = CustomBackground.GRADIENT, color1 = 0xFF000011, color2 = 0xFF110000).toTheme()
        assertEquals(listOf(0xFF000011L, 0xFF110000L), t.backgroundColors)
    }

    @Test fun image_setsImageAndDim_andBlackFallbackBackground() {
        val t = CustomTheme(background = CustomBackground.IMAGE, imageName = "bg_1.jpg", imageDim = 40).toTheme()
        assertEquals("bg_1.jpg", t.backgroundImage)
        assertEquals(0.4f, t.backgroundDim)
        assertEquals(listOf(0xFF000000L), t.backgroundColors)
    }

    @Test fun imageMode_withoutFile_fallsBackToSolidColor() {
        val t = CustomTheme(background = CustomBackground.IMAGE, imageName = null, color1 = 0xFF445566).toTheme()
        assertNull(t.backgroundImage)
        assertEquals(listOf(0xFF445566L), t.backgroundColors)
        assertEquals(0f, t.backgroundDim)
    }

    @Test fun keyOpacity_setsAlphaOfKeys_andClamps() {
        val half = CustomTheme(keyColor = 0xFF3F3F3F, keyOpacity = 50).toTheme()
        assertEquals(0x7F, (half.keyColor shr 24) and 0xFF)
        assertEquals(0x3F3F3FL, half.keyColor and 0xFFFFFF)
        val tooLow = CustomTheme(keyOpacity = 0).toTheme()
        assertEquals(MIN_KEY_OPACITY * 255 / 100, ((tooLow.keyColor shr 24) and 0xFF).toInt())
    }

    @Test fun pressedKey_isMoreOpaqueAndLighterTowardText() {
        val t = CustomTheme(keyColor = 0xFF000000, keyTextColor = 0xFFFFFFFF, keyOpacity = 40).toTheme()
        assertTrue(((t.keyPressedColor shr 24) and 0xFF) > ((t.keyColor shr 24) and 0xFF))
        assertTrue((t.keyPressedColor and 0xFF) > 0)
    }

    @Test fun encodeDecode_roundTrips() {
        val c = CustomTheme(CustomBackground.IMAGE, 0xFF010203, 0xFF0A0B0C, "bg_9.jpg", 55, 0xFFAABBCC, 0xFF102030, 65)
        assertEquals(c, decodeCustomTheme(c.encode()))
    }

    @Test fun decode_rejectsGarbage() {
        assertNull(decodeCustomTheme(null))
        assertNull(decodeCustomTheme(""))
        assertNull(decodeCustomTheme("a,b,c"))
        assertNull(decodeCustomTheme("SOLID,zz,zz,,30,zz,zz,100"))
        assertNull(decodeCustomTheme("LAVA,ff000000,ff000000,,30,ff000000,ffffffff,100"))
    }

    @Test fun decode_clampsOutOfRangeNumbers() {
        val c = decodeCustomTheme("SOLID,ff000000,ff000000,,999,ff000000,ffffffff,1")!!
        assertEquals(MAX_IMAGE_DIM, c.imageDim)
        assertEquals(MIN_KEY_OPACITY, c.keyOpacity)
    }

    @Test fun decode_dropsUnsafeImageNames() {
        for (bad in listOf("../x.jpg", "a/b.jpg", "..", "a b.jpg")) {
            val c = decodeCustomTheme("IMAGE,ff000000,ff000000,$bad,30,ff000000,ffffffff,100")!!
            assertNull(c.imageName, bad)
        }
        assertTrue(isSafeImageName("custom_bg_123.jpg"))
        assertFalse(isSafeImageName(""))
    }

    @Test fun settings_roundTripCustomTheme() {
        val s = KeyboardSettings(themeId = CUSTOM_THEME_ID, customTheme = CustomTheme(color1 = 0xFF123456))
        assertEquals(s, settingsFromMap(s.toMap()))
    }

    @Test fun settings_withoutCustomThemeIsNull() {
        assertNull(settingsFromMap(KeyboardSettings().toMap()).customTheme)
    }

    @Test fun activeTheme_usesCustomWhenSelected() {
        val s = KeyboardSettings(themeId = CUSTOM_THEME_ID, customTheme = CustomTheme(color1 = 0xFF123456))
        assertEquals(CUSTOM_THEME_ID, s.activeTheme().id)
        assertEquals(listOf(0xFF123456L), s.activeTheme().backgroundColors)
    }

    @Test fun activeTheme_customSelectedButMissing_fallsBackToDefault() {
        assertEquals(Themes.default, KeyboardSettings(themeId = CUSTOM_THEME_ID, customTheme = null).activeTheme())
    }

    @Test fun activeTheme_builtInStillWorks() {
        assertEquals("black", KeyboardSettings(themeId = "black").activeTheme().id)
    }

    @Test fun recentThemes_keepCustomId() {
        val s = KeyboardSettings().withThemeSelected(CUSTOM_THEME_ID)
        assertEquals(listOf(CUSTOM_THEME_ID), settingsFromMap(s.toMap()).recentThemeIds)
    }

    @Test fun hsv_roundTripsPrimaryColors() {
        for (argb in listOf(0xFFFF0000L, 0xFF00FF00L, 0xFF0000FFL, 0xFF808080L, 0xFF000000L, 0xFFFFFFFFL, 0xFF3F51B5L)) {
            val (h, s, v) = argbToHsv(argb)
            assertEquals(argb, hsvToArgb(h, s, v), "màu ${argb.toString(16)}")
        }
    }

    @Test fun hsv_knownValues() {
        assertEquals(0xFFFF0000L, hsvToArgb(0f, 1f, 1f))
        assertEquals(0xFF00FF00L, hsvToArgb(120f, 1f, 1f))
        assertEquals(0xFF0000FFL, hsvToArgb(240f, 1f, 1f))
        assertEquals(0xFF000000L, hsvToArgb(200f, 0.5f, 0f))
    }

    @Test fun mixRgb_endpointsAndMiddle() {
        assertEquals(0xFF000000L, mixRgb(0xFF000000, 0xFFFFFFFF, 0f))
        assertEquals(0xFFFFFFFFL, mixRgb(0xFF000000, 0xFFFFFFFF, 1f))
        assertEquals(0xFF808080L, mixRgb(0xFF000000, 0xFFFFFFFF, 0.5f))
    }
}
