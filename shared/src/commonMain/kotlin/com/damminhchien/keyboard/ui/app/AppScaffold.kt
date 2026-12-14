package com.damminhchien.keyboard.ui.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TextFormat
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.settings.SettingsStore
import com.damminhchien.keyboard.settings.withThemeSelected
import com.damminhchien.keyboard.theme.CUSTOM_THEME_ID
import com.damminhchien.keyboard.theme.Themes
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Palette
import com.damminhchien.keyboard.ui.Spacing
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.nav_fonts
import keyboard.shared.generated.resources.nav_settings
import keyboard.shared.generated.resources.nav_themes
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** Khóa tab Cài đặt, trùng `AppIntents.TAB_SETTINGS` bên androidApp. */
private const val TAB_SETTINGS_KEY = "settings"
private val NAV_BAR_HEIGHT = 60.dp
private val NAV_SHADOW_ELEVATION = 8.dp
private val NAV_CORNER_RADIUS = 12.dp
private const val SELECTED_BG_ALPHA = 0.16f

private object HomeTab : Tab {
    override val options: TabOptions
        @Composable get() {
            val title = stringResource(Res.string.nav_themes)
            return remember(title) { TabOptions(0u, title) }
        }

    @Composable
    override fun Content() {
        val store = koinInject<SettingsStore>()
        val settings by store.settings.collectAsState()
        HomeScreen(
            selectedThemeId = settings.themeId,
            recentThemeIds = settings.recentThemeIds,
            customTheme = settings.customTheme,
            onSelectTheme = { id -> store.update { it.withThemeSelected(id) } },
            onSaveCustom = { c -> store.update { it.copy(customTheme = c).withThemeSelected(CUSTOM_THEME_ID) } },
            onDeleteCustom = {
                store.update { s ->
                    s.copy(
                        customTheme = null,
                        themeId = if (s.themeId == CUSTOM_THEME_ID) Themes.default.id else s.themeId,
                        recentThemeIds = s.recentThemeIds - CUSTOM_THEME_ID,
                    )
                }
            },
        )
    }
}

private object FontsTab : Tab {
    override val options: TabOptions
        @Composable get() {
            val title = stringResource(Res.string.nav_fonts)
            return remember(title) { TabOptions(1u, title) }
        }

    @Composable
    override fun Content() {
        val store = koinInject<SettingsStore>()
        val settings by store.settings.collectAsState()
        FontsScreen(settings) { transform -> store.update(transform) }
    }
}

private object SettingsTab : Tab {
    override val options: TabOptions
        @Composable get() {
            val title = stringResource(Res.string.nav_settings)
            return remember(title) { TabOptions(2u, title) }
        }

    @Composable
    override fun Content() {
        val store = koinInject<SettingsStore>()
        val settings by store.settings.collectAsState()
        SettingsScreen(settings) { transform -> store.update(transform) }
    }
}

private fun iconOf(tab: Tab, selected: Boolean) = when {
    tab === HomeTab && selected -> Icons.Filled.Palette
    tab === HomeTab -> Icons.Outlined.Palette
    tab === FontsTab && selected -> Icons.Filled.TextFormat
    tab === FontsTab -> Icons.Outlined.TextFormat
    selected -> Icons.Filled.Settings
    else -> Icons.Outlined.Settings
}

private fun tabOf(key: String): Tab = if (key == TAB_SETTINGS_KEY) SettingsTab else HomeTab

@Composable
fun AppScaffold(
    imeStatus: ImeStatus,
    onOpenImeSettings: () -> Unit,
    onPickIme: () -> Unit,
    startTab: String = "home",
    tabRequest: Int = 0,
) {
    if (!imeStatus.ready) {
        SetupScreen(imeStatus, onOpenImeSettings, onPickIme)
        return
    }
    TabNavigator(tabOf(startTab)) {
        val navigator = LocalTabNavigator.current
        // Bàn phím mở lại app khi app đang mở: chuyển sang tab được yêu cầu.
        LaunchedEffect(tabRequest) { navigator.current = tabOf(startTab) }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            // Mỗi màn tự chừa thanh trạng thái, thanh dưới tự chừa thanh điều hướng: không để Scaffold cộng thêm lần nữa.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                BottomNav(listOf(HomeTab, FontsTab, SettingsTab), navigator.current) { navigator.current = it }
            },
        ) { padding ->
            val tabs = remember { listOf(HomeTab, FontsTab, SettingsTab) }
            // Mỗi tab dựng một lần (khi mở lần đầu) rồi giữ nguyên: chuyển tab chỉ đổi tab hiển thị,
            // không dựng lại lưới thumbnail nặng nên không giật. Tab ẩn có kích thước 0: không vẽ, không nhận chạm.
            val visited = remember { mutableStateListOf<String>() }
            if (navigator.current.key !in visited) visited.add(navigator.current.key)
            Box(Modifier.padding(padding)) {
                tabs.filter { it.key in visited }.forEach { tab ->
                    val current = tab.key == navigator.current.key
                    val alpha by animateFloatAsState(if (current) 1f else 0f, tween(180), label = "tabAlpha")
                    key(tab.key) {
                        Box(
                            Modifier
                                .layout { measurable, constraints ->
                                    if (alpha == 0f && !current) {
                                        layout(0, 0) {}
                                    } else {
                                        val p = measurable.measure(constraints)
                                        layout(p.width, p.height) { p.place(0, 0) }
                                    }
                                }
                                .graphicsLayer { this.alpha = alpha },
                        ) { tab.Content() }
                    }
                }
            }
        }
    }
}

/** Thanh điều hướng dưới phẳng, gọn gàng, mép trên phẳng, hiển thị icon + nhãn cho từng tab. */
@Composable
private fun BottomNav(tabs: List<Tab>, current: Tab, onSelect: (Tab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = navSurface(colors),
        shadowElevation = NAV_SHADOW_ELEVATION,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = bottomInset, top = Spacing.xs, start = Spacing.md, end = Spacing.md)
                .height(NAV_BAR_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val selected = tab == current
                val tint by animateColorAsState(
                    if (selected) colors.primary else colors.onSurfaceVariant,
                    label = "navTint",
                )
                val bgAlpha by animateFloatAsState(
                    if (selected) SELECTED_BG_ALPHA else 0f,
                    label = "navBgAlpha",
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(NAV_CORNER_RADIUS))
                        .background(colors.primary.copy(alpha = bgAlpha))
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onSelect(tab) },
                        )
                        .padding(vertical = Spacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        iconOf(tab, selected),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(IconSize.xl),
                    )
                    Text(
                        tab.options.title,
                        color = tint,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        modifier = Modifier.padding(top = Spacing.xs),
                    )
                }
            }
        }
    }
}

private const val LIGHT_BACKGROUND_LUMINANCE = 0.5f

/** Nền sáng thì thanh trắng hẳn; nền tối dùng bề mặt nâng. */
private fun navSurface(colors: ColorScheme): Color = if (colors.background.luminance() > LIGHT_BACKGROUND_LUMINANCE) {
    Palette.navSurfaceLight
} else {
    colors.surfaceContainerHigh
}
