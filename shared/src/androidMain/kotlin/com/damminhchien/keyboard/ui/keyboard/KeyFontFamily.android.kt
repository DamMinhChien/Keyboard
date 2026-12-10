package com.damminhchien.keyboard.ui.keyboard

import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.damminhchien.keyboard.font.KeyFont

@Composable
actual fun rememberKeyFontFamily(font: KeyFont): FontFamily {
    val context = LocalContext.current
    return remember(font.id) {
        val file = font.fontFile
        val system = font.systemFamily
        when {
            file != null -> {
                // Font biến thiên (Montserrat, Quicksand...) có trục độ đậm mặc định rất mảnh: ép về 400.
                runCatching {
                    val typeface = Typeface.Builder(context.assets, "fonts/$file.ttf")
                        .setFontVariationSettings("'wght' 400")
                        .build()
                    FontFamily(typeface ?: error("không nạp được $file"))
                }.getOrDefault(FontFamily.Default)
            }
            system != null -> FontFamily(Typeface.create(system, Typeface.NORMAL))
            else -> FontFamily.Default
        }
    }
}
