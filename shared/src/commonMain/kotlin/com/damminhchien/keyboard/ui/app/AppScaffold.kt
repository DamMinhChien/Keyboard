package com.damminhchien.keyboard.ui.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.math.roundToInt

/** Khóa tab Cài đặt, trùng `AppIntents.TAB_SETTINGS` bên androidApp. */
private const val TAB_SETTINGS_KEY = "settings"

private val NavHump = 26.dp
private val NavHeight = 92.dp
private val NavCircle = 56.dp
private val NavHumpHalfWidth = 46.dp
private val NavCorner = 18.dp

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
            var visited by remember { mutableStateOf(setOf(navigator.current.key)) }
            if (navigator.current.key !in visited) {
                visited = visited + navigator.current.key
            }
            // Chỉ chừa padding bên dưới bằng phần thanh bar thấp (NavHeight - NavHump) để nội dung cuộn xuống
            // nhìn thấy xuyên qua khoảng trong suốt 2 bên của gò nhô lên.
            val bottomPadding = (padding.calculateBottomPadding() - NavHump).coerceAtLeast(0.dp)
            Box(Modifier.padding(bottom = bottomPadding)) {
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

/** Mép trên của thanh có một gò tròn nhô lên quanh mục đang chọn; [centerX] (px) là tâm gò, trượt theo mục chọn. */
private class HumpShape(private val centerX: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val h = with(density) { NavHump.toPx() }
        val r = with(density) { NavCorner.toPx() }
        val w = with(density) { NavHumpHalfWidth.toPx() }
        val cx = centerX.coerceIn(r + w, size.width - r - w)
        val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, h + r)
            arcTo(Rect(0f, h, 2 * r, h + 2 * r), 180f, 90f, false)
            lineTo(cx - w, h)
            cubicTo(cx - w * 0.5f, h, cx - w * 0.62f, 0f, cx, 0f)
            cubicTo(cx + w * 0.62f, 0f, cx + w * 0.5f, h, cx + w, h)
            lineTo(size.width - r, h)
            arcTo(Rect(size.width - 2 * r, h, size.width, h + 2 * r), 270f, 90f, false)
            lineTo(size.width, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Thanh dưới hình học: gò tròn trượt tới mục đang chọn, vòng tròn viền sáng nằm trong gò, nhãn chữ dưới icon. */
@Composable
private fun BottomNav(tabs: List<Tab>, current: Tab, onSelect: (Tab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    var widthPx by remember { mutableFloatStateOf(0f) }
    val index = tabs.indexOf(current).coerceAtLeast(0)
    val fraction by animateFloatAsState((index + 0.5f) / tabs.size, tween(340, easing = FastOutSlowInEasing), label = "navHump")
    val minCenter = with(density) { (NavCorner + NavHumpHalfWidth).toPx() }
    val centerX = if (widthPx <= 0f) 0f else (fraction * widthPx).coerceIn(minCenter, widthPx - minCenter)
    val ring = remember {
        Brush.sweepGradient(Palette.brandRing)
    }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Container ngoài cùng TRONG SUỐT HOÀN TOÀN (Color.Transparent).
    // Chỉ tô màu cho Surface hình HumpShape bên trong và hình tròn nổi NavCircle.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(NavHeight + bottomInset)
            .background(Color.Transparent)
            .onSizeChanged { widthPx = it.width.toFloat() },
    ) {
        Surface(
            modifier = Modifier.matchParentSize(),
            shape = HumpShape(centerX),
            color = navSurface(colors),
        ) {}
        Row(Modifier.matchParentSize().padding(top = NavHump, bottom = bottomInset)) {
            tabs.forEach { tab ->
                val selected = tab == current
                val tint by animateColorAsState(if (selected) colors.primary else colors.onSurfaceVariant, label = "navTint")
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(Spacing.lg))
                    // Mục đang chọn: icon nằm trong vòng tròn nổi, chỗ này chừa trống.
                    Box(Modifier.size(IconSize.xxl), contentAlignment = Alignment.Center) {
                        if (!selected) Icon(iconOf(tab, false), contentDescription = null, tint = tint)
                    }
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
        if (widthPx > 0f) {
            Box(
                Modifier
                    .offset { IntOffset((centerX - NavCircle.toPx() / 2f).roundToInt(), Spacing.xs.roundToPx()) }
                    .size(NavCircle)
                    .drawBehind { drawRainbowGlow(ring) }
                    .background(navSurface(colors), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(current, label = "navIcon") { t ->
                    Icon(iconOf(t, true), contentDescription = t.options.title, tint = colors.primary)
                }
            }
        }
    }
}

private val NavGlowWidth = 12.dp
private const val GLOW_STEPS = 12
private const val GLOW_MAX_ALPHA = 0.6f

/** Quầng sáng cầu vồng mềm quanh vòng tròn: các vành mảnh xếp ngoài vòng, càng xa càng nhạt. */
private fun DrawScope.drawRainbowGlow(brush: Brush) {
    val step = NavGlowWidth.toPx() / GLOW_STEPS
    val inner = size.minDimension / 2f
    repeat(GLOW_STEPS) { i ->
        val fade = 1f - i / GLOW_STEPS.toFloat()
        drawCircle(
            brush = brush,
            radius = inner + step * (i + 0.5f),
            style = Stroke(width = step),
            alpha = GLOW_MAX_ALPHA * fade * fade,
        )
    }
}

private const val LIGHT_BACKGROUND_LUMINANCE = 0.5f

/** Nền sáng thì thanh trắng hẳn để gò nổi rõ trên nền; nền tối dùng bề mặt nâng. */
private fun navSurface(colors: ColorScheme): Color = if (colors.background.luminance() > LIGHT_BACKGROUND_LUMINANCE) {
    Palette.navSurfaceLight
} else {
    colors.surfaceContainerHigh
}
