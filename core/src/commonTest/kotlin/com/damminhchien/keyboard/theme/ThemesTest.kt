package com.damminhchien.keyboard.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemesTest {
    @Test fun ids_areUnique() = assertEquals(Themes.all.size, Themes.all.map { it.id }.toSet().size)

    @Test fun all_hasTwentyTwoThemes() = assertEquals(22, Themes.all.size)

    @Test fun byId_unknown_returnsDefault() = assertEquals(Themes.default, Themes.byId("khong-co"))

    @Test fun byId_known_returnsThatTheme() = assertEquals("rgb_ninja", Themes.byId("rgb_ninja").id)

    @Test fun default_isBlack() = assertEquals("black", Themes.default.id)

    @Test fun everyCategoryHasAtLeastOneTheme() {
        for (c in ThemeCategory.entries) assertTrue(Themes.inCategory(c).isNotEmpty(), "Thiếu theme cho $c")
    }

    @Test fun everyTheme_hasAtLeastOneBackgroundColor() {
        for (t in Themes.all) assertTrue(t.backgroundColors.isNotEmpty(), "${t.id} thiếu màu nền")
    }

    @Test fun hot_containsAll() = assertEquals(Themes.all.size, Themes.inCategory(ThemeCategory.HOT).size)

    @Test fun expectedIds_present() {
        val ids = Themes.all.map { it.id }.toSet()
        assertEquals(
            setOf(
                "basic_light", "basic_dark", "basic_blue", "basic_pink", "basic_green", "basic_beige",
                "black", "white", "midnight_rgb", "rgb_circle", "cyber_glow", "rgb_smoke", "frost_ice", "rgb_ninja",
                "dracula", "nord", "gruvbox", "solarized_light", "amoled", "sakura", "sunset", "ocean",
            ),
            ids,
        )
    }
}
