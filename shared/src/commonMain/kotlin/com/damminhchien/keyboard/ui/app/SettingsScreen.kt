package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.damminhchien.keyboard.AppInfo
import com.damminhchien.keyboard.clipboard.ClipRetention
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.KeyboardLayoutType
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.settings.MAX_KEYBOARD_HEIGHT_PERCENT
import com.damminhchien.keyboard.settings.MAX_LONG_PRESS_MILLIS
import com.damminhchien.keyboard.settings.MIN_KEYBOARD_HEIGHT_PERCENT
import com.damminhchien.keyboard.settings.MIN_LONG_PRESS_MILLIS
import com.damminhchien.keyboard.settings.OneHandedMode
import com.damminhchien.keyboard.settings.withLanguagesEnabled
import com.damminhchien.keyboard.settings.withVietnameseMethod
import com.damminhchien.keyboard.ui.Alpha
import com.damminhchien.keyboard.ui.ControlSize
import com.damminhchien.keyboard.ui.Corner
import com.damminhchien.keyboard.ui.IconSize
import com.damminhchien.keyboard.ui.Spacing
import com.damminhchien.keyboard.ui.label
import com.damminhchien.keyboard.update.ReleaseInfo
import com.damminhchien.keyboard.update.UpdateResult
import keyboard.shared.generated.resources.Res
import keyboard.shared.generated.resources.about_1
import keyboard.shared.generated.resources.about_2
import keyboard.shared.generated.resources.about_3
import keyboard.shared.generated.resources.about_4
import keyboard.shared.generated.resources.about_5
import keyboard.shared.generated.resources.clipboard_title
import keyboard.shared.generated.resources.common_close
import keyboard.shared.generated.resources.common_grant_permission
import keyboard.shared.generated.resources.nav_settings
import keyboard.shared.generated.resources.one_handed
import keyboard.shared.generated.resources.privacy_1
import keyboard.shared.generated.resources.privacy_2
import keyboard.shared.generated.resources.privacy_3
import keyboard.shared.generated.resources.privacy_4
import keyboard.shared.generated.resources.settings_about
import keyboard.shared.generated.resources.settings_auto_capitalize
import keyboard.shared.generated.resources.settings_auto_check
import keyboard.shared.generated.resources.settings_check_failed
import keyboard.shared.generated.resources.settings_check_update
import keyboard.shared.generated.resources.settings_checking
import keyboard.shared.generated.resources.settings_clip_history
import keyboard.shared.generated.resources.settings_clip_images
import keyboard.shared.generated.resources.settings_double_space
import keyboard.shared.generated.resources.settings_granted
import keyboard.shared.generated.resources.settings_height
import keyboard.shared.generated.resources.settings_hold_time
import keyboard.shared.generated.resources.settings_keep_foreign
import keyboard.shared.generated.resources.settings_key_preview
import keyboard.shared.generated.resources.settings_languages
import keyboard.shared.generated.resources.settings_layout
import keyboard.shared.generated.resources.settings_left
import keyboard.shared.generated.resources.settings_long_press_hint_hold
import keyboard.shared.generated.resources.settings_long_press_hint_release
import keyboard.shared.generated.resources.settings_long_press_release
import keyboard.shared.generated.resources.settings_mic_permission
import keyboard.shared.generated.resources.settings_ms
import keyboard.shared.generated.resources.settings_notify_update
import keyboard.shared.generated.resources.settings_number_row
import keyboard.shared.generated.resources.settings_off
import keyboard.shared.generated.resources.settings_pinned_hint
import keyboard.shared.generated.resources.settings_privacy_policy
import keyboard.shared.generated.resources.settings_privacy_title
import keyboard.shared.generated.resources.settings_retention
import keyboard.shared.generated.resources.settings_right
import keyboard.shared.generated.resources.settings_section_input
import keyboard.shared.generated.resources.settings_section_keyboard
import keyboard.shared.generated.resources.settings_section_smart
import keyboard.shared.generated.resources.settings_section_support
import keyboard.shared.generated.resources.settings_section_update
import keyboard.shared.generated.resources.settings_show_toolbar
import keyboard.shared.generated.resources.settings_sound
import keyboard.shared.generated.resources.settings_source_code
import keyboard.shared.generated.resources.settings_special_keys
import keyboard.shared.generated.resources.settings_up_to_date
import keyboard.shared.generated.resources.settings_version
import keyboard.shared.generated.resources.settings_vibrate
import keyboard.shared.generated.resources.settings_vietnamese
import keyboard.shared.generated.resources.settings_vietnamese_method
import keyboard.shared.generated.resources.voice
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Hàm sửa cài đặt: nhận bản biến đổi, lưu kết quả. */
private typealias SettingsChange = ((KeyboardSettings) -> KeyboardSettings) -> Unit

@Composable
private fun privacyText(): String = listOf(
    stringResource(Res.string.privacy_1),
    stringResource(Res.string.privacy_2),
    stringResource(Res.string.privacy_3),
    stringResource(Res.string.privacy_4),
).joinToString("\n")

@Composable
private fun aboutText(): String = listOf(
    stringResource(Res.string.about_1),
    stringResource(Res.string.about_2),
    stringResource(Res.string.about_3),
    stringResource(Res.string.about_4),
    stringResource(Res.string.about_5, AppInfo.GITHUB_URL),
).joinToString("\n\n")

/** Bước 5% của thanh trượt chiều cao: 70..130 có 11 điểm dừng ở giữa. */
private const val HEIGHT_STEP = 5

/** Bước 50 ms của thanh trượt thời gian giữ phím: 150..600 có 8 điểm dừng ở giữa. */
private const val LONG_PRESS_STEP = 50

@Composable
fun SettingsScreen(settings: KeyboardSettings, onChange: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    val dark = LocalAppDark.current
    val pageColor = if (dark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer
    Column(
        Modifier.fillMaxSize().background(pageColor).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(top = Spacing.md, bottom = Spacing.xxxl),
    ) {
        ScreenTitle(
            stringResource(Res.string.nav_settings),
            Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.xs),
        )
        TypingTestField()
        KeyboardSection(settings, onChange)
        InputSection(settings, onChange)
        SmartSection(settings, onChange)
        ClipboardSection(settings, onChange)
        VoiceSection()
        UpdateSection(settings, onChange)
        SupportSection()
    }
}

@Composable
private fun KeyboardSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.settings_section_keyboard).uppercase()) {
        item {
            ChoiceRow(
                Icons.Outlined.Dashboard,
                stringResource(Res.string.settings_layout),
                KeyboardLayoutType.entries.map { it to it.label },
                settings.layout,
            ) { layout -> onChange { it.copy(layout = layout) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Tag,
                stringResource(Res.string.settings_number_row),
                settings.showNumberRow,
            ) { v -> onChange { it.copy(showNumberRow = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.AlternateEmail,
                stringResource(Res.string.settings_special_keys),
                settings.showSpecialKeys,
            ) { v -> onChange { it.copy(showSpecialKeys = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Tune,
                stringResource(Res.string.settings_show_toolbar),
                settings.showToolbar,
            ) { v -> onChange { it.copy(showToolbar = v) } }
        }
        item { HeightSlider(settings.keyboardHeightPercent) { percent -> onChange { it.copy(keyboardHeightPercent = percent) } } }
        item {
            val modes = listOf(
                OneHandedMode.OFF to stringResource(Res.string.settings_off),
                OneHandedMode.LEFT to stringResource(Res.string.settings_left),
                OneHandedMode.RIGHT to stringResource(Res.string.settings_right),
            )
            ChoiceRow(
                Icons.Outlined.PanTool,
                stringResource(Res.string.one_handed),
                modes,
                settings.oneHandedMode,
            ) { mode ->
                onChange { it.copy(oneHandedMode = mode) }
            }
        }
    }
}

@Composable
private fun InputSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.settings_section_input).uppercase()) {
        item {
            val onlyVietnamese = settings.vietnameseEnabled && !settings.englishEnabled
            val onlyEnglish = settings.englishEnabled && !settings.vietnameseEnabled
            BlockRow(Icons.Outlined.Language, stringResource(Res.string.settings_languages)) {
                // Ô của ngôn ngữ duy nhất còn bật bị khóa để luôn có ít nhất một ngôn ngữ.
                CheckboxRow(
                    stringResource(Res.string.settings_vietnamese),
                    settings.vietnameseEnabled,
                    enabled = !onlyVietnamese,
                ) { v ->
                    onChange { it.withLanguagesEnabled(vietnamese = v, english = it.englishEnabled) }
                }
                CheckboxRow("English (US)", settings.englishEnabled, enabled = !onlyEnglish) { v ->
                    onChange { it.withLanguagesEnabled(vietnamese = it.vietnameseEnabled, english = v) }
                }
            }
        }
        item {
            ChoiceRow(
                Icons.Outlined.Keyboard,
                stringResource(Res.string.settings_vietnamese_method),
                listOf(InputMode.TELEX to "Telex", InputMode.VNI to "VNI"),
                settings.vietnameseMethod,
            ) { method -> onChange { it.withVietnameseMethod(method) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Keyboard,
                stringResource(Res.string.settings_keep_foreign),
                settings.vietnameseSpellCheck,
            ) { v -> onChange { it.copy(vietnameseSpellCheck = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Notifications,
                stringResource(Res.string.settings_sound),
                settings.soundOn,
            ) { v -> onChange { it.copy(soundOn = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Vibration,
                stringResource(Res.string.settings_vibrate),
                settings.vibrateOn,
            ) { v -> onChange { it.copy(vibrateOn = v) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.MoreHoriz,
                stringResource(Res.string.settings_double_space),
                settings.doubleSpacePeriod,
            ) { v -> onChange { it.copy(doubleSpacePeriod = v) } }
        }
        item { LongPressSlider(settings.longPressMillis) { ms -> onChange { it.copy(longPressMillis = ms) } } }
        item {
            SwitchRow(
                Icons.Outlined.TouchApp,
                stringResource(Res.string.settings_long_press_release),
                settings.longPressOnRelease,
            ) { v -> onChange { it.copy(longPressOnRelease = v) } }
        }
    }
    CardHint(
        if (settings.longPressOnRelease) {
            stringResource(Res.string.settings_long_press_hint_release)
        } else {
            stringResource(Res.string.settings_long_press_hint_hold)
        },
    )
}

@Composable
private fun SmartSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.settings_section_smart).uppercase()) {
        item {
            SwitchRow(
                Icons.Outlined.TextFields,
                stringResource(Res.string.settings_auto_capitalize),
                settings.autoCapitalize,
            ) { v -> onChange { it.copy(autoCapitalize = v) } }
        }
        // Gợi ý từ và gõ vuốt đang hoãn nên ẩn công tắc (giá trị vẫn nằm trong cài đặt).
    }
}

@Composable
private fun ClipboardSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard(stringResource(Res.string.clipboard_title).uppercase()) {
        item {
            SwitchRow(
                Icons.Outlined.ContentPaste,
                stringResource(Res.string.settings_clip_history),
                settings.clipboardHistory,
            ) { v -> onChange { it.copy(clipboardHistory = v) } }
        }
        if (settings.clipboardHistory) {
            item {
                ChoiceRow(
                    Icons.Outlined.Schedule,
                    stringResource(Res.string.settings_retention),
                    ClipRetention.entries.map { it to it.label() },
                    settings.clipboardRetention,
                ) { r -> onChange { it.copy(clipboardRetention = r) } }
            }
            item {
                SwitchRow(
                    Icons.Outlined.Image,
                    stringResource(Res.string.settings_clip_images),
                    settings.clipboardImages,
                ) { v -> onChange { it.copy(clipboardImages = v) } }
            }
        }
        item {
            SwitchRow(
                Icons.Outlined.ZoomIn,
                stringResource(Res.string.settings_key_preview),
                settings.keyPreview,
            ) { v -> onChange { it.copy(keyPreview = v) } }
        }
    }
    if (settings.clipboardHistory) CardHint(stringResource(Res.string.settings_pinned_hint))
}

@Composable
private fun VoiceSection() {
    val actions = LocalAppActions.current
    SettingsCard(stringResource(Res.string.voice).uppercase()) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RowIcon(Icons.Outlined.Mic)
                Text(
                    stringResource(Res.string.settings_mic_permission),
                    modifier = Modifier.weight(1f).padding(start = Spacing.xl),
                )
                if (actions.micGranted) {
                    Text(stringResource(Res.string.settings_granted), color = MaterialTheme.colorScheme.primary)
                } else {
                    Button(onClick = actions.onRequestMic) { Text(stringResource(Res.string.common_grant_permission)) }
                }
            }
        }
    }
}

/** Trạng thái dòng "Kiểm tra cập nhật" để hiện chữ bên phải. */
private sealed interface CheckState {
    data object Idle : CheckState
    data object Checking : CheckState
    data object UpToDate : CheckState
    data object Failed : CheckState
}

@Composable
private fun UpdateSection(settings: KeyboardSettings, onChange: SettingsChange) {
    val actions = LocalAppActions.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<CheckState>(CheckState.Idle) }
    var found by remember { mutableStateOf<ReleaseInfo?>(null) }
    SettingsCard(stringResource(Res.string.settings_section_update).uppercase()) {
        item {
            val status = when (state) {
                CheckState.Idle -> stringResource(Res.string.settings_version, actions.appVersion)
                CheckState.Checking -> stringResource(Res.string.settings_checking)
                CheckState.UpToDate -> stringResource(Res.string.settings_up_to_date)
                CheckState.Failed -> stringResource(Res.string.settings_check_failed)
            }
            LinkRow(Icons.Outlined.SystemUpdate, stringResource(Res.string.settings_check_update), status) {
                if (state != CheckState.Checking) {
                    state = CheckState.Checking
                    scope.launch {
                        when (val result = actions.checkUpdate()) {
                            is UpdateResult.Available -> { found = result.release; state = CheckState.Idle }
                            UpdateResult.UpToDate -> state = CheckState.UpToDate
                            UpdateResult.Failed -> state = CheckState.Failed
                        }
                    }
                }
            }
        }
        item {
            SwitchRow(
                Icons.Outlined.Sync,
                stringResource(Res.string.settings_auto_check),
                settings.autoCheckUpdate,
            ) { v ->
                onChange { it.copy(autoCheckUpdate = v) }
            }
        }
        item {
            SwitchRow(
                Icons.Outlined.NotificationsActive,
                stringResource(Res.string.settings_notify_update),
                settings.notifyUpdate,
            ) { v ->
                onChange { it.copy(notifyUpdate = v) }
            }
        }
    }
    found?.let { UpdateDialog(it, actions.openUrl) { found = null } }
}

@Composable
private fun SupportSection() {
    val openUrl = LocalAppActions.current.openUrl
    var showPrivacy by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    SettingsCard(stringResource(Res.string.settings_section_support).uppercase()) {
        item {
            LinkRow(
                Icons.Outlined.PrivacyTip,
                stringResource(Res.string.settings_privacy_policy),
            ) { showPrivacy = true }
        }
        item { LinkRow(Icons.Outlined.Info, stringResource(Res.string.settings_about)) { showAbout = true } }
        item {
            LinkRow(Icons.Outlined.Code, stringResource(Res.string.settings_source_code)) { openUrl(AppInfo.GITHUB_URL) }
        }
    }
    if (showPrivacy) InfoDialog(
        stringResource(Res.string.settings_privacy_title),
        privacyText(),
    ) { showPrivacy = false }
    if (showAbout) InfoDialog(stringResource(Res.string.settings_about), aboutText()) { showAbout = false }
}

@Composable
private fun LinkRow(icon: ImageVector, label: String, value: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.xl, vertical = Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon)
        Text(label, modifier = Modifier.weight(1f).padding(start = Spacing.xl))
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.md),
            )
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InfoDialog(title: String, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_close)) } },
        title = { Text(title) },
        text = { Text(text) },
    )
}

/** Thanh trượt chiều cao: giữ giá trị tạm khi kéo, chỉ lưu khi thả tay. */
@Composable
private fun HeightSlider(percent: Int, onFinished: (Int) -> Unit) {
    var dragging by remember(percent) { mutableFloatStateOf(percent.toFloat()) }
    BlockRow(Icons.Outlined.Height, stringResource(Res.string.settings_height), value = "${dragging.roundToInt()}%") {
        Slider(
            value = dragging,
            onValueChange = { dragging = it },
            onValueChangeFinished = { onFinished(snapHeight(dragging)) },
            valueRange = MIN_KEYBOARD_HEIGHT_PERCENT.toFloat()..MAX_KEYBOARD_HEIGHT_PERCENT.toFloat(),
            steps = (MAX_KEYBOARD_HEIGHT_PERCENT - MIN_KEYBOARD_HEIGHT_PERCENT) / HEIGHT_STEP - 1,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Thanh trượt thời gian giữ phím, bước 50 ms. */
@Composable
private fun LongPressSlider(millis: Int, onFinished: (Int) -> Unit) {
    var dragging by remember(millis) { mutableFloatStateOf(millis.toFloat()) }
    BlockRow(
        Icons.Outlined.Gesture,
        stringResource(Res.string.settings_hold_time),
        value = stringResource(Res.string.settings_ms, (dragging / LONG_PRESS_STEP).roundToInt() * LONG_PRESS_STEP),
    ) {
        Slider(
            value = dragging,
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                onFinished(
                    ((dragging / LONG_PRESS_STEP).roundToInt() * LONG_PRESS_STEP)
                        .coerceIn(MIN_LONG_PRESS_MILLIS, MAX_LONG_PRESS_MILLIS),
                )
            },
            valueRange = MIN_LONG_PRESS_MILLIS.toFloat()..MAX_LONG_PRESS_MILLIS.toFloat(),
            steps = (MAX_LONG_PRESS_MILLIS - MIN_LONG_PRESS_MILLIS) / LONG_PRESS_STEP - 1,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Làm tròn về bội số 5 gần nhất trong khoảng cho phép. */
private fun snapHeight(value: Float): Int =
    ((value / HEIGHT_STEP).roundToInt() * HEIGHT_STEP).coerceIn(MIN_KEYBOARD_HEIGHT_PERCENT, MAX_KEYBOARD_HEIGHT_PERCENT)

/** Dòng chọn một trong nhiều mục: giá trị hiện tại nằm bên phải, chạm vào thì hộp cuộn dọc mở ngay dưới dòng. */
@Composable
private fun <T> ChoiceRow(
    icon: ImageVector,
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedIndex = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(Spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RowIcon(icon)
            Text(title, modifier = Modifier.weight(1f).padding(start = Spacing.xl))
            Text(
                options[selectedIndex].second,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = Spacing.md),
            )
            Icon(
                if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.UnfoldMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (expanded) {
            WheelPicker(
                labels = options.map { it.second },
                selectedIndex = selectedIndex,
                onSelect = { index -> onSelect(options[index].first) },
                modifier = Modifier.padding(start = 72.dp, end = Spacing.xl, bottom = Spacing.md),
            )
        }
    }
}

/** Tiêu đề nhóm, chữ nhỏ xám nằm trên thẻ. */
@Composable
private fun Group(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 36.dp, top = Spacing.xxxl, bottom = Spacing.md),
    )
}

/** Chú thích nhỏ ngay dưới một thẻ. */
@Composable
private fun CardHint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 36.dp, end = 36.dp, top = Spacing.md),
    )
}

/** Các mục của một thẻ; [SettingsCard] vẽ vạch ngăn giữa các mục. */
private class CardItems {
    val list = mutableListOf<@Composable () -> Unit>()
    fun item(content: @Composable () -> Unit) {
        list += content
    }
}

/** Thẻ bo góc chứa một nhóm cài đặt, các mục cách nhau bằng vạch mảnh. */
@Composable
private fun SettingsCard(title: String, build: CardItems.() -> Unit) {
    val items = CardItems().apply(build).list
    val dark = LocalAppDark.current
    // Tiêu đề nhóm và thẻ gói chung một Column để mỗi mục cài đặt chỉ là một khối UI gốc.
    Column {
        Group(title)
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xl),
            shape = RoundedCornerShape(Corner.xxl),
            color = if (dark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
        ) {
            Column {
                items.forEachIndexed { index, content ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = Alpha.MUTED_TEXT),
                        )
                    }
                    content()
                }
            }
        }
    }
}

/** Ô vuông bo góc chứa biểu tượng đầu mỗi dòng. */
@Composable
private fun RowIcon(icon: ImageVector) {
    Box(
        Modifier.size(ControlSize.iconBox).clip(RoundedCornerShape(Corner.md))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(IconSize.lg),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Dòng có tiêu đề (và giá trị bên phải) với phần điều khiển (chip, thanh trượt, ô chọn) nằm bên dưới. */
@Composable
private fun BlockRow(icon: ImageVector, title: String, value: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowIcon(icon)
            Text(title, modifier = Modifier.weight(1f).padding(start = Spacing.xl))
            if (value != null) Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(Modifier.padding(top = Spacing.md)) { content() }
    }
}

@Composable
private fun SwitchRow(icon: ImageVector, label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChecked(!checked) }
            .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon)
        Text(label, modifier = Modifier.weight(1f).padding(horizontal = Spacing.xl))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun CheckboxRow(label: String, checked: Boolean, enabled: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled) { onChecked(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChecked, enabled = enabled)
        Text(label, modifier = Modifier.weight(1f))
    }
}
