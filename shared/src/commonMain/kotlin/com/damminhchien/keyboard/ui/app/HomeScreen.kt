package com.damminhchien.keyboard.ui.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.damminhchien.keyboard.presentation.KeyboardUiState
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.theme.CUSTOM_THEME_ID
import com.damminhchien.keyboard.theme.CustomTheme
import com.damminhchien.keyboard.theme.KeyboardTheme
import com.damminhchien.keyboard.theme.ThemeCategory
import com.damminhchien.keyboard.theme.Themes
import com.damminhchien.keyboard.theme.toTheme
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.BorderWidth
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.displayName
import com.damminhchien.keyboard.ui.keyboard.KeyboardContent
import com.damminhchien.keyboard.ui.keyboard.LocalAnimateKeyEffects
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.filter_all
import keyboard.shared.generated.resources.filter_hot
import keyboard.shared.generated.resources.filter_led
import keyboard.shared.generated.resources.filter_mechanical
import keyboard.shared.generated.resources.filter_recent
import keyboard.shared.generated.resources.home_create_theme
import keyboard.shared.generated.resources.home_edit_my_theme
import keyboard.shared.generated.resources.home_recent_empty
import keyboard.shared.generated.resources.home_theme_selected
import keyboard.shared.generated.resources.nav_themes
import keyboard.shared.generated.resources.theme_gradient
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Mục lọc theme: "Tất cả", "Gần đây" và từng nhóm; [category] null là mục đặc biệt. */
private enum class ThemeFilter(val label: StringResource, val category: ThemeCategory?) {
    ALL(Res.string.filter_all, null),
    RECENT(Res.string.filter_recent, null),
    HOT(Res.string.filter_hot, ThemeCategory.HOT),
    LED(Res.string.filter_led, ThemeCategory.LED),
    MECHANICAL(Res.string.filter_mechanical, ThemeCategory.MECHANICAL),
    GRADIENT(Res.string.theme_gradient, ThemeCategory.GRADIENT),
}

// Kích thước tự nhiên của bàn phím để vẽ thumbnail rồi thu nhỏ.
private const val KeyboardDesignWidth = 360
private const val KeyboardDesignHeight = 308

@Composable
fun HomeScreen(
    selectedThemeId: String,
    recentThemeIds: List<String>,
    customTheme: CustomTheme?,
    onSelectTheme: (String) -> Unit,
    onSaveCustom: (CustomTheme) -> Unit,
    onDeleteCustom: () -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(ThemeFilter.ALL) }
    var editing by remember { mutableStateOf(false) }
    if (editing) {
        CustomThemeEditor(
            initial = customTheme,
            onSave = { editing = false; onSaveCustom(it) },
            onDelete = customTheme?.let { { editing = false; onDeleteCustom() } },
            onDismiss = { editing = false },
        )
    }
    val custom = remember(customTheme) { customTheme?.toTheme() }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.padding(start = Spacing.xxl, end = Spacing.xxl, top = Spacing.md, bottom = Spacing.xl)) {
            ScreenTitle(stringResource(Res.string.nav_themes))
        }
        TypingTestField(Modifier.padding(bottom = Spacing.xl))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.xxl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xxxl),
        ) {
            items(ThemeFilter.entries) { f ->
                CategoryTab(stringResource(f.label), f == filter) { filter = f }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = Spacing.xxl,
                end = Spacing.xxl,
                top = Spacing.xxl,
                bottom = Spacing.xxxl,
            ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxl),
        ) {
            val shown = when (filter) {
                ThemeFilter.ALL -> listOfNotNull(custom) + Themes.all
                ThemeFilter.RECENT -> recentThemeIds.mapNotNull { id ->
                    if (id == CUSTOM_THEME_ID) custom else Themes.all.firstOrNull { it.id == id }
                }
                else -> Themes.inCategory(filter.category!!)
            }
            if (filter == ThemeFilter.ALL && custom == null) {
                item(key = "create_custom", contentType = "create") { CreateThemeCard { editing = true } }
            }
            if (shown.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        stringResource(Res.string.home_recent_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = Spacing.xxxl),
                    )
                }
            }
            items(shown, key = { it.id }, contentType = { "theme" }) { theme ->
                ThemeCard(
                    theme, theme.id == selectedThemeId,
                    onEdit = if (theme.id == CUSTOM_THEME_ID) ({ editing = true }) else null,
                ) { onSelectTheme(theme.id) }
            }
        }
    }
}

@Composable
private fun ThemeCard(theme: KeyboardTheme, selected: Boolean, onEdit: (() -> Unit)? = null, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(Corner.xl)
    val border = if (selected) {
        BorderStroke(BorderWidth.thick, colors.primary)
    } else {
        BorderStroke(BorderWidth.thin, colors.outlineVariant)
    }
    val editDescription = stringResource(Res.string.home_edit_my_theme)
    val themeName = theme.displayName()
    val description = if (selected) stringResource(Res.string.home_theme_selected, themeName) else themeName
    Column(
        Modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Box(Modifier.fillMaxWidth().clip(shape).background(colors.surfaceContainer)) {
            ThemePreview(theme)
            // Viền vẽ đè lên thumbnail để khung không lệch theo trạng thái chọn.
            // Lớp bắt chạm phủ lên thumbnail (các phím bên trong nuốt cú chạm nếu không có lớp này).
            Box(Modifier.matchParentSize().clickable(role = Role.Button, onClick = onClick))
            Box(Modifier.matchParentSize().border(border, shape))
            if (onEdit != null) {
                Box(
                    Modifier.align(Alignment.TopStart).padding(Spacing.lg).size(ControlSize.badgeLarge)
                        .clip(CircleShape).background(colors.surface.copy(alpha = Alpha.EMPHASIS))
                        .clickable(role = Role.Button, onClick = onEdit)
                        .semantics { contentDescription = editDescription },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(IconSize.md),
                    )
                }
            }
            if (selected) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(Spacing.lg).size(ControlSize.badgeSmall)
                        .clip(CircleShape).background(colors.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(IconSize.md),
                    )
                }
            }
        }
        Text(
            themeName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.primary else colors.onSurface,
            modifier = Modifier.padding(start = Spacing.xs, top = Spacing.md),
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
            .clip(RoundedCornerShape(Corner.sm))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            color = textColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
        Spacer(Modifier.height(Spacing.xs))
        Box(
            Modifier.width(underline).height(BorderWidth.thick)
                .clip(RoundedCornerShape(Corner.xxs)).background(colors.primary),
        )
    }
}

/** Bàn phím thu nhỏ của [theme]: đo ở kích thước thiết kế rồi thu nhỏ vừa chiều rộng. */
@Composable
internal fun ThemePreview(theme: KeyboardTheme) {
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
}

/** Ô mời tạo theme riêng, cùng tỉ lệ với thẻ theme. */
@Composable
private fun CreateThemeCard(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(Corner.xl)
    Column(Modifier.clip(shape).clickable(role = Role.Button, onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(KeyboardDesignWidth.toFloat() / KeyboardDesignHeight)
                .clip(shape).background(colors.surfaceContainer).border(BorderStroke(BorderWidth.thin, colors.outlineVariant), shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(ControlSize.iconBox),
            )
        }
        Text(
            stringResource(Res.string.home_create_theme),
            style = MaterialTheme.typography.titleMedium,
            color = colors.primary,
            modifier = Modifier.padding(start = Spacing.xs, top = Spacing.md),
        )
    }
}
