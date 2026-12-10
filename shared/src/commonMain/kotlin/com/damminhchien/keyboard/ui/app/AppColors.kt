package com.damminhchien.keyboard.ui.app

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Bảng màu app: chàm làm màu chính, nền xám lạnh rất nhạt để thumbnail bàn phím nổi lên. */
internal val AppLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF3F4FD8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E3FF),
    onPrimaryContainer = Color(0xFF111B6B),
    secondaryContainer = Color(0xFFE3E5F7),
    onSecondaryContainer = Color(0xFF1B1F3F),
    background = Color(0xFFF7F7FB),
    onBackground = Color(0xFF1A1B24),
    surface = Color(0xFFF7F7FB),
    onSurface = Color(0xFF1A1B24),
    surfaceVariant = Color(0xFFE4E5EE),
    onSurfaceVariant = Color(0xFF4A4C5C),
    surfaceContainer = Color(0xFFEDEEF6),
    surfaceContainerHigh = Color(0xFFE7E8F1),
    outline = Color(0xFF757789),
    outlineVariant = Color(0xFFC9CAD8),
)

internal val AppDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFB9BEFF),
    onPrimary = Color(0xFF1A2090),
    primaryContainer = Color(0xFF2C37B8),
    onPrimaryContainer = Color(0xFFE0E3FF),
    secondaryContainer = Color(0xFF34374F),
    onSecondaryContainer = Color(0xFFE0E1F5),
    background = Color(0xFF111218),
    onBackground = Color(0xFFE4E4EE),
    surface = Color(0xFF111218),
    onSurface = Color(0xFFE4E4EE),
    surfaceVariant = Color(0xFF2E3040),
    onSurfaceVariant = Color(0xFFC4C5D6),
    surfaceContainer = Color(0xFF1B1C25),
    surfaceContainerHigh = Color(0xFF252631),
    outline = Color(0xFF8E90A2),
    outlineVariant = Color(0xFF3F4152),
)
