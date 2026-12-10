package com.damminhchien.keyboard.ui.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.theme.ThemeCategory
import com.damminhchien.keyboard.theme.Themes
import com.damminhchien.keyboard.ui.keyboard.KeyboardContent
import com.damminhchien.keyboard.ui.keyboard.LocalAnimateKeyEffects
import com.damminhchien.keyboard.ui.keyboard.KeyboardUiState

/** Mục lọc theme: "Tất cả", "Gần đây" và từng nhóm; [category] null là mục đặc biệt. */
private enum class ThemeFilter(val label: String, val category: ThemeCategory?) {
    ALL("Tất cả", null),
    RECENT("Gần đây", null),
    HOT("Nổi bật", ThemeCategory.HOT),
    LED("LED", ThemeCategory.LED),
    MECHANICAL("Cơ học", ThemeCategory.MECHANICAL),
    GRADIENT("Chuyển màu", ThemeCategory.GRADIENT),
}

// Kích thước tự nhiên của bàn phím để vẽ thumbnail rồi thu nhỏ.
private const val KeyboardDesignWidth = 360
private const val KeyboardDesignHeight = 308

@Composable
fun HomeScreen(selectedThemeId: String, recentThemeIds: List<String>, onSelectTheme: (String) -> Unit) {
    var filter by rememberSaveable { mutableStateOf(ThemeFilter.ALL) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)) {
            ScreenTitle("Giao diện")
        }
        TypingTestField(Modifier.padding(bottom = 16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(ThemeFilter.entries) { f ->
                CategoryTab(f.label, f == filter) { filter = f }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            val shown = when (filter) {
                ThemeFilter.ALL -> Themes.all
                ThemeFilter.RECENT -> recentThemeIds.mapNotNull { id -> Themes.all.firstOrNull { it.id == id } }
                else -> Themes.inCategory(filter.category!!)
            }
            if (shown.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "Chưa có theme nào. Chọn một theme, nó sẽ hiện ở đây.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
            items(shown, key = { it.id }, contentType = { "theme" }) { theme ->
                ThemeCard(theme, theme.id == selectedThemeId) { onSelectTheme(theme.id) }
            }
        }
    }
}

@Composable
private fun ThemeCard(theme: KeyboardTheme, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    val border = if (selected) BorderStroke(3.dp, colors.primary) else BorderStroke(1.dp, colors.outlineVariant)
    val description = if (selected) "${theme.name}, đang dùng" else theme.name
    Column(
        Modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Box(Modifier.fillMaxWidth().clip(shape).background(colors.surfaceContainer)) {
            // Đo ở kích thước thiết kế rồi thu nhỏ vừa chiều rộng thẻ.
            val previewState = remember(theme) { KeyboardUiState(theme = theme, settings = KeyboardSettings()) }
            CompositionLocalProvider(LocalAnimateKeyEffects provides false) {
            KeyboardContent(
                uiState = previewState,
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
            }
            // Viền vẽ đè lên thumbnail để khung không lệch theo trạng thái chọn.
            // Lớp bắt chạm phủ lên thumbnail (các phím bên trong nuốt cú chạm nếu không có lớp này).
            Box(Modifier.matchParentSize().clickable(role = Role.Button, onClick = onClick))
            Box(Modifier.matchParentSize().border(border, shape))
            if (selected) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(10.dp).size(26.dp)
                        .clip(CircleShape).background(colors.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
        Text(
            theme.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.primary else colors.onSurface,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp),
        )
    }
}

/** Tab chữ tối giản: mục đang chọn đậm, đổi màu và có gạch chân ngắn trượt ra dưới chữ. */
@Composable
internal fun CategoryTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val textColor by animateColorAsState(if (selected) colors.primary else colors.onSurfaceVariant, label = "tabText")
    val underline by animateDpAsState(if (selected) 24.dp else 0.dp, label = "tabUnderline")
    Column(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            color = textColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(underline).height(3.dp).clip(RoundedCornerShape(2.dp)).background(colors.primary))
    }
}
