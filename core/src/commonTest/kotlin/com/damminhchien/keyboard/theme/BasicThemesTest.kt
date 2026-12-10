package com.damminhchien.keyboard.theme

import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Kiểm tra 6 theme phẳng cơ bản: thứ tự, không hiệu ứng, đủ tương phản (WCAG >= 4.5:1). */
class BasicThemesTest {
    private fun channel(c: Long): Double {
        val v = c / 255.0
        return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    /** Độ sáng tương đối theo WCAG, màu dạng 0xAARRGGBB (bỏ qua alpha). */
    private fun luminance(argb: Long): Double {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    private fun contrast(a: Long, b: Long): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test fun luminance_blackAndWhite() {
        assertEquals(21.0, contrast(0xFF000000, 0xFFFFFFFF), 0.01)
    }

    @Test fun basicThemes_areFirstSixInList() {
        assertEquals(6, Themes.basic.size)
        assertEquals(Themes.basic, Themes.all.take(6))
    }

    @Test fun basicThemes_expectedIdsInOrder() {
        assertEquals(
            listOf("basic_light", "basic_dark", "basic_blue", "basic_pink", "basic_green", "basic_beige"),
            Themes.basic.map { it.id },
        )
    }

    @Test fun basicThemes_areFlatWithoutEffects() {
        for (t in Themes.basic) {
            assertEquals(KeyEffect.NONE, t.effect, "${t.id} không được có hiệu ứng")
            assertEquals(KeyShape.ROUNDED, t.keyShape, "${t.id} phải là phím bo tròn")
            assertEquals(1, t.backgroundColors.size, "${t.id} nền phải một màu")
            assertTrue(t.accentColors.isEmpty(), "${t.id} không có màu nhấn")
        }
    }

    @Test fun basicThemes_textContrastOnKeys() {
        for (t in Themes.basic) {
            assertTrue(contrast(t.keyTextColor, t.keyColor) >= 4.5, "${t.id}: chữ/phím thường")
            assertTrue(contrast(t.keyTextColor, t.functionKeyColor) >= 4.5, "${t.id}: chữ/phím chức năng")
        }
    }

    @Test fun basicThemes_toolbarIconContrastOnBackground() {
        for (t in Themes.basic) {
            assertTrue(contrast(t.toolbarIconColor, t.backgroundColors.first()) >= 4.5, "${t.id}: biểu tượng/nền")
        }
    }

    @Test fun basicThemes_keysAreOpaqueAndDistinctFromBackground() {
        for (t in Themes.basic) {
            assertEquals(0xFFL, (t.keyColor shr 24) and 0xFF, "${t.id}: phím phải đặc")
            assertTrue(t.keyColor != t.backgroundColors.first(), "${t.id}: phím phải khác nền")
        }
    }

    @Test fun basicThemes_inHotCategory() {
        assertTrue(Themes.basic.all { ThemeCategory.HOT in it.categories })
    }
}
