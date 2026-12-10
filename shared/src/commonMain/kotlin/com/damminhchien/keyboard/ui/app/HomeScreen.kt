package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.KeyboardState
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.theme.ThemeCategory
import com.damminhchien.keyboard.theme.Themes
import com.damminhchien.keyboard.ui.keyboard.KeyboardContent

private val CategoryLabels = mapOf(
    ThemeCategory.HOT to "Hot",
    ThemeCategory.LED to "LED",
    ThemeCategory.MECHANICAL to "Mechanical",
    ThemeCategory.GRADIENT to "Gradient",
)

// Kích thước tự nhiên của bàn phím để vẽ thumbnail rồi thu nhỏ.
private const val KeyboardDesignWidth = 360
private const val KeyboardDesignHeight = 308

@Composable
fun HomeScreen(selectedThemeId: String, onSelectTheme: (String) -> Unit) {
    var category by rememberSaveable { mutableStateOf(ThemeCategory.HOT) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text(
            "BÀN PHÍM",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
        TabRow(selectedTabIndex = ThemeCategory.entries.indexOf(category)) {
            ThemeCategory.entries.forEach { c ->
                Tab(selected = c == category, onClick = { category = c }, text = { Text(CategoryLabels.getValue(c), maxLines = 1, softWrap = false) })
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(Themes.inCategory(category), key = { it.id }) { theme ->
                ThemeCard(theme, theme.id == selectedThemeId) { onSelectTheme(theme.id) }
            }
        }
    }
}

@Composable
private fun ThemeCard(theme: KeyboardTheme, selected: Boolean, onClick: () -> Unit) {
    Column {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))) {
            // Đo ở kích thước thiết kế rồi thu nhỏ vừa chiều rộng thẻ.
            KeyboardContent(
                theme = theme,
                settings = KeyboardSettings(),
                state = KeyboardState(),
                inputMode = InputMode.TELEX,
                onAction = {},
                modifier = Modifier.layout { measurable, constraints ->
                    val designW = KeyboardDesignWidth.dp.roundToPx()
                    val designH = KeyboardDesignHeight.dp.roundToPx()
                    val scale = constraints.maxWidth.toFloat() / designW
                    val placeable = measurable.measure(Constraints.fixed(designW, designH))
                    layout(constraints.maxWidth, (designH * scale).toInt()) {
                        placeable.placeWithLayer(0, 0) {
                            scaleX = scale
                            scaleY = scale
                            transformOrigin = TransformOrigin(0f, 0f)
                        }
                    }
                },
            )
            // Lớp bắt chạm phủ lên thumbnail (thumbnail không tương tác).
            Box(Modifier.matchParentSize().clickable(onClick = onClick))
            if (selected) {
                Text(
                    "✓ Đang dùng",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        .clip(RoundedCornerShape(50)).background(Color(0xCC000000))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            theme.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
