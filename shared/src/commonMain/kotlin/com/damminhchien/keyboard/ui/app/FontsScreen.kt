package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.AppInfo
import com.damminhchien.keyboard.font.KeyFonts
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.ui.BorderWidth
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.keyboard.rememberKeyFontFamily
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import com.damminhchien.keyboard.font.TextFonts

private const val SAMPLE = "Gõ thử ${AppInfo.NAME} 123"

/**
 * Tab Phông chữ có hai phần: font thật cho chữ trên phím (đổi giao diện bàn phím), và kiểu chữ Unicode
 * (đổi chữ gõ ra, hiện được ở mọi app).
 */
@Composable
fun FontsScreen(settings: KeyboardSettings, onChange: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    var section by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.padding(start = Spacing.xxl, end = Spacing.xxl, top = Spacing.md, bottom = Spacing.xl)) {
            ScreenTitle("Phông chữ")
        }
        TypingTestField(Modifier.padding(bottom = Spacing.xl))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.xxl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xxxl),
        ) {
            item { CategoryTab("Chữ trên phím", section == 0) { section = 0 } }
            item { CategoryTab("Chữ gõ ra", section == 1) { section = 1 } }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = Spacing.xxl,
                end = Spacing.xxl,
                top = Spacing.xl,
                bottom = Spacing.xxxl,
            ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            if (section == 0) {
                items(KeyFonts.all, key = { "k" + it.id }) { font ->
                    FontCard(
                        name = font.name,
                        sample = SAMPLE,
                        family = rememberKeyFontFamily(font),
                        selected = font.id == settings.keyFontId,
                    ) { onChange { it.copy(keyFontId = font.id) } }
                }
            } else {
                items(TextFonts.all, key = { "t" + it.id }) { font ->
                    FontCard(
                        name = font.name,
                        sample = font.apply(SAMPLE),
                        family = FontFamily.Default,
                        selected = font.id == settings.fontId,
                    ) { onChange { it.copy(fontId = font.id) } }
                }
            }
        }
    }
}

@Composable
private fun FontCard(name: String, sample: String, family: FontFamily, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(Corner.xl)
    val border = if (selected) {
        BorderStroke(BorderWidth.thick, colors.primary)
    } else {
        BorderStroke(BorderWidth.thin, colors.outlineVariant)
    }
    Surface(
        shape = shape,
        color = colors.surface,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(Modifier.padding(Spacing.xl)) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    name,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    sample,
                    fontFamily = family,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = Spacing.md),
                )
            }
            if (selected) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(IconSize.lg).background(colors.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Đang dùng",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(IconSize.sm),
                    )
                }
            }
        }
    }
}
