package com.damminhchien.keyboard.ui

import androidx.compose.runtime.Composable
import com.damminhchien.keyboard.clipboard.ClipRetention
import com.damminhchien.keyboard.font.KeyFont
import com.damminhchien.keyboard.font.KeyFonts
import com.damminhchien.keyboard.font.TextFont
import com.damminhchien.keyboard.font.TextFonts
import com.damminhchien.keyboard.presentation.panels.QuickTile
import com.damminhchien.keyboard.presentation.panels.QuickTileId
import com.damminhchien.keyboard.presentation.voiceLanguageLabel
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.settings.UiLanguage
import com.damminhchien.keyboard.theme.CUSTOM_THEME_ID
import com.damminhchien.keyboard.theme.KeyboardTheme
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.font_default
import keyboard.shared.generated.resources.font_mono
import keyboard.shared.generated.resources.font_serif
import keyboard.shared.generated.resources.one_handed
import keyboard.shared.generated.resources.quick_height
import keyboard.shared.generated.resources.quick_language
import keyboard.shared.generated.resources.quick_layout
import keyboard.shared.generated.resources.quick_more
import keyboard.shared.generated.resources.quick_number_row
import keyboard.shared.generated.resources.quick_one_handed_left
import keyboard.shared.generated.resources.quick_one_handed_right
import keyboard.shared.generated.resources.quick_sound
import keyboard.shared.generated.resources.quick_special_keys
import keyboard.shared.generated.resources.quick_ui_language
import keyboard.shared.generated.resources.quick_vibrate
import keyboard.shared.generated.resources.retention_15m
import keyboard.shared.generated.resources.retention_1d
import keyboard.shared.generated.resources.retention_1h
import keyboard.shared.generated.resources.retention_1mo
import keyboard.shared.generated.resources.retention_1w
import keyboard.shared.generated.resources.text_font_circled
import keyboard.shared.generated.resources.text_font_double
import keyboard.shared.generated.resources.text_font_fullwidth
import keyboard.shared.generated.resources.text_font_mono
import keyboard.shared.generated.resources.text_font_normal
import keyboard.shared.generated.resources.text_font_script
import keyboard.shared.generated.resources.text_font_slash
import keyboard.shared.generated.resources.text_font_small_caps
import keyboard.shared.generated.resources.text_font_strike
import keyboard.shared.generated.resources.text_font_underline
import keyboard.shared.generated.resources.theme_blue
import keyboard.shared.generated.resources.theme_custom
import keyboard.shared.generated.resources.theme_dark
import keyboard.shared.generated.resources.theme_green
import keyboard.shared.generated.resources.theme_light
import keyboard.shared.generated.resources.theme_ocean
import keyboard.shared.generated.resources.theme_pink
import keyboard.shared.generated.resources.theme_sunset
import keyboard.shared.generated.resources.toolbar_themes
import keyboard.shared.generated.resources.ui_language_english
import keyboard.shared.generated.resources.ui_language_system
import keyboard.shared.generated.resources.ui_language_vietnamese
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/*
 * Nhãn chữ của dữ liệu ở `core`. `core` không biết ngôn ngữ nên chỉ giữ mã (enum, id);
 * tầng UI đổi sang chuỗi theo ngôn ngữ máy ở đây.
 */

@Composable
internal fun ClipRetention.label(): String = stringResource(
    when (this) {
        ClipRetention.MIN_15 -> Res.string.retention_15m
        ClipRetention.HOUR_1 -> Res.string.retention_1h
        ClipRetention.DAY_1 -> Res.string.retention_1d
        ClipRetention.WEEK_1 -> Res.string.retention_1w
        ClipRetention.MONTH_1 -> Res.string.retention_1mo
    },
)

/** Nhãn ô cài đặt nhanh; một số ô kèm giá trị hiện tại (bố cục, ngôn ngữ, chiều cao). */
@Composable
internal fun QuickTile.label(settings: KeyboardSettings): String = when (id) {
    QuickTileId.THEME -> stringResource(Res.string.toolbar_themes)
    QuickTileId.SOUND -> stringResource(Res.string.quick_sound)
    QuickTileId.VIBRATE -> stringResource(Res.string.quick_vibrate)
    QuickTileId.NUMBER_ROW -> stringResource(Res.string.quick_number_row)
    QuickTileId.SPECIAL_KEYS -> stringResource(Res.string.quick_special_keys)
    QuickTileId.LAYOUT -> stringResource(Res.string.quick_layout, settings.layout.label)
    QuickTileId.LANGUAGE -> stringResource(Res.string.quick_language, voiceLanguageLabel(settings.inputMode))
    QuickTileId.ONE_HANDED -> stringResource(settings.oneHandedMode.tileLabel())
    QuickTileId.HEIGHT -> stringResource(Res.string.quick_height, "${settings.keyboardHeightPercent}%")
    QuickTileId.UI_LANGUAGE -> stringResource(Res.string.quick_ui_language, settings.uiLanguage.label())
    QuickTileId.MORE -> stringResource(Res.string.quick_more)
}

private fun OneHandedMode.tileLabel(): StringResource = when (this) {
    OneHandedMode.OFF -> Res.string.one_handed
    OneHandedMode.LEFT -> Res.string.quick_one_handed_left
    OneHandedMode.RIGHT -> Res.string.quick_one_handed_right
}

/** Tên ngôn ngữ giao diện: "Theo hệ thống" dịch được, hai ngôn ngữ giữ tên riêng của chúng. */
@Composable
internal fun UiLanguage.label(): String = stringResource(
    when (this) {
        UiLanguage.SYSTEM -> Res.string.ui_language_system
        UiLanguage.VIETNAMESE -> Res.string.ui_language_vietnamese
        UiLanguage.ENGLISH -> Res.string.ui_language_english
    },
)

/** Tên font chữ trên phím: font hệ thống có tên dịch được, font nhúng giữ tên riêng của nó. */
@Composable
internal fun KeyFont.displayName(): String = when (id) {
    KeyFonts.DEFAULT_ID -> stringResource(Res.string.font_default)
    "serif" -> stringResource(Res.string.font_serif)
    "mono" -> stringResource(Res.string.font_mono)
    else -> name
}

/** Tên kiểu chữ Unicode (chữ gõ ra); tên Gothic, Sans là tên kiểu nên giữ nguyên. */
@Composable
internal fun TextFont.displayName(): String {
    val res: StringResource? = when (id) {
        TextFonts.NORMAL_ID -> Res.string.text_font_normal
        "script" -> Res.string.text_font_script
        "double" -> Res.string.text_font_double
        "mono" -> Res.string.text_font_mono
        "circled" -> Res.string.text_font_circled
        "fullwidth" -> Res.string.text_font_fullwidth
        "small_caps" -> Res.string.text_font_small_caps
        "strike" -> Res.string.text_font_strike
        "underline" -> Res.string.text_font_underline
        "slash" -> Res.string.text_font_slash
        else -> null
    }
    return if (res != null) stringResource(res) else name
}

/** Tên theme hiển thị: theme dựng sẵn có tên dịch được theo id, theme khác giữ tên riêng. */
@Composable
internal fun KeyboardTheme.displayName(): String {
    val res: StringResource? = when (id) {
        "basic_light" -> Res.string.theme_light
        "basic_dark" -> Res.string.theme_dark
        "basic_blue" -> Res.string.theme_blue
        "basic_pink" -> Res.string.theme_pink
        "basic_green" -> Res.string.theme_green
        "sunset" -> Res.string.theme_sunset
        "ocean" -> Res.string.theme_ocean
        CUSTOM_THEME_ID -> Res.string.theme_custom
        else -> null
    }
    return if (res != null) stringResource(res) else name
}
