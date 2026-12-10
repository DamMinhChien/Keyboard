package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import com.damminhchien.keyboard.font.KeyFont

/** FontFamily thật của [font]: file font nhúng trong app, hoặc font hệ thống; không nạp được thì dùng font mặc định. */
@Composable
expect fun rememberKeyFontFamily(font: KeyFont): FontFamily
