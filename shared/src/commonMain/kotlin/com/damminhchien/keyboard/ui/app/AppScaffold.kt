package com.damminhchien.keyboard.ui.app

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

private object SettingsTab : Tab {
    override val options: TabOptions
        @Composable get() = remember { TabOptions(1u, "Cài đặt") }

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
                // Thanh điều hướng nổi: mục đang chọn nở ra thành viên thuốc có chữ, các mục khác chỉ còn icon.
                Surface(
                    modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 6.dp,
                ) {
                    Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TabItem(HomeTab)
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

@Composable
private fun RowScope.TabItem(tab: Tab) {
    val navigator = LocalTabNavigator.current
    val selected = navigator.current == tab
    val colors = MaterialTheme.colorScheme
    val spec = tween<Float>(280, easing = FastOutSlowInEasing)
    val weight by animateFloatAsState(if (selected) 1.7f else 1f, spec, label = "navWeight")
    val pill by animateColorAsState(if (selected) colors.primaryContainer else Color.Transparent, label = "navPill")
    val tint by animateColorAsState(if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant, label = "navTint")
    Row(
        Modifier
            .weight(weight)
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(pill)
            .selectable(selected = selected, role = Role.Tab, onClick = { navigator.current = tab })
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(iconOf(tab, selected), contentDescription = if (selected) null else tab.options.title, tint = tint)
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(200, delayMillis = 80)) + expandHorizontally(tween(280, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(100)) + shrinkHorizontally(tween(200)),
        ) {
            Text(
                tab.options.title,
                color = tint,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}
