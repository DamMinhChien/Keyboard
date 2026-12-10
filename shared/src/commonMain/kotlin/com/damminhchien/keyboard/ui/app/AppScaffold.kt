package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.outlined.TextFormat
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.damminhchien.keyboard.ime.ImeStatus
import com.damminhchien.keyboard.settings.SettingsStore
import org.koin.compose.koinInject

/** Khóa tab Cài đặt, trùng `AppIntents.TAB_SETTINGS` bên androidApp. */
private const val TAB_SETTINGS_KEY = "settings"

private object HomeTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(0u, "Giao diện") }

    @Composable
    override fun Content() {
        val store = koinInject<SettingsStore>()
        val settings by store.settings.collectAsState()
        HomeScreen(settings.themeId) { id -> store.update { it.copy(themeId = id) } }
    }
}

private object FontsTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(1u, "Phông chữ") }

    @Composable
    override fun Content() {
        val store = koinInject<SettingsStore>()
        val settings by store.settings.collectAsState()
        FontsScreen(settings.fontId) { id -> store.update { it.copy(fontId = id) } }
    }
}

private object SettingsTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(2u, "Cài đặt") }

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
            bottomBar = {
                // Thanh dưới kiểu cong: mục đang chọn nổi lên thành vòng tròn có viền sáng, nhãn chữ nằm dưới icon.
                Box(Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier.matchParentSize().padding(top = NavLift),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 12.dp,
                    ) {}
                    Row(Modifier.navigationBarsPadding().fillMaxWidth().height(NavHeight)) {
                        TabItem(HomeTab)
                        TabItem(FontsTab)
                        TabItem(SettingsTab)
                    }
                }
            },
        ) { padding ->
            val holder = rememberSaveableStateHolder()
            Box(Modifier.padding(padding)) {
                // Chuyển tab: tab mới mờ dần hiện lên, trượt nhẹ từ dưới; trạng thái mỗi tab được giữ lại.
                AnimatedContent(
                    targetState = navigator.current,
                    transitionSpec = {
                        (fadeIn(tween(240, delayMillis = 60)) + slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 24 }) togetherWith
                            fadeOut(tween(120))
                    },
                    label = "tab",
                ) { tab ->
                    holder.SaveableStateProvider(tab.key) { tab.Content() }
                }
            }
        }
    }
}

private val NavLift = 24.dp
private val NavHeight = 90.dp
private val NavCircle = 56.dp

@Composable
private fun RowScope.TabItem(tab: Tab) {
    val navigator = LocalTabNavigator.current
    val selected = navigator.current == tab
    val colors = MaterialTheme.colorScheme
    val lift by animateFloatAsState(if (selected) 1f else 0f, tween(300, easing = FastOutSlowInEasing), label = "navLift")
    val tint by animateColorAsState(if (selected) colors.primary else colors.onSurfaceVariant, label = "navTint")
    val ring = remember {
        Brush.sweepGradient(listOf(Color(0xFF00E5FF), Color(0xFFBF5AF2), Color(0xFFFF2DAA), Color(0xFFFFD60A), Color(0xFF00E5FF)))
    }
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(selected = selected, role = Role.Tab, onClick = { navigator.current = tab }),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(NavCircle + 4.dp), contentAlignment = Alignment.Center) {
            if (lift > 0f) {
                Box(
                    Modifier
                        .size(NavCircle)
                        .graphicsLayer { scaleX = lift; scaleY = lift; alpha = lift }
                        .shadow(10.dp, CircleShape, ambientColor = colors.primary, spotColor = colors.primary)
                        .background(colors.surface, CircleShape)
                        .border(2.5.dp, ring, CircleShape),
                )
            }
            Icon(
                iconOf(tab, selected),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.offset(y = (10 * (1f - lift)).dp),
            )
        }
        Text(
            tab.options.title,
            color = tint,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
