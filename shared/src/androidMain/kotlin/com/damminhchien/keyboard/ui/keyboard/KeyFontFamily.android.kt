package com.damminhchien.keyboard.ui.keyboard

import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily

actual fun systemFontFamily(name: String?): FontFamily =
    if (name == null) FontFamily.Default else FontFamily(Typeface.create(name, Typeface.NORMAL))
