package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.unit.dp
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
import com.damminhchien.keyboard.update.ReleaseInfo
import com.damminhchien.keyboard.update.UpdateResult
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Hàm sửa cài đặt: nhận bản biến đổi, lưu kết quả. */
private typealias SettingsChange = ((KeyboardSettings) -> KeyboardSettings) -> Unit

private val PRIVACY_TEXT = listOf(
    "1. Không thu thập, không lưu, không gửi nội dung bạn gõ.",
    "2. Bàn phím không dùng mạng. Màn hình ứng dụng chỉ hỏi GitHub xem có bản mới không " +
        "(không gửi dữ liệu cá nhân), bạn có thể tắt ở mục Cập nhật.",
    "3. Bảng tạm chỉ lưu trên máy và được mã hóa; mục chưa ghim tự xóa theo thời gian bạn chọn.",
    "4. Nhập giọng nói do dịch vụ của hệ thống xử lý, âm thanh có thể được gửi tới nhà cung cấp dịch vụ đó.",
).joinToString("\n")

private val ABOUT_TEXT = listOf(
    "Bàn phím Android gõ tiếng Việt Telex/VNI và tiếng Anh, có giao diện LED, phông chữ, emoji, " +
        "sticker, bảng tạm mã hóa và gõ vuốt. Chạy ngoại tuyến, không thu thập nội dung bạn gõ.",
    "Tác giả: Đàm Minh Chiến",
    "Giấy phép: MIT, tự do sử dụng, sửa và phát hành lại.",
    "Bộ gõ tiếng Việt dựa trên VietIME (tenextractor, MIT).",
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
        ScreenTitle("Cài đặt", Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.xs))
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
    SettingsCard("BÀN PHÍM") {
        item {
            ChoiceRow(
                Icons.Outlined.Dashboard,
                "Bố cục bàn phím",
                KeyboardLayoutType.entries.map { it to it.label },
                settings.layout,
            ) { layout -> onChange { it.copy(layout = layout) } }
        }
        item { SwitchRow(Icons.Outlined.Tag, "Hiển thị hàng phím số", settings.showNumberRow) { v -> onChange { it.copy(showNumberRow = v) } } }
        item { SwitchRow(Icons.Outlined.AlternateEmail, "Hiển thị phím ký tự đặc biệt", settings.showSpecialKeys) { v -> onChange { it.copy(showSpecialKeys = v) } } }
        item { SwitchRow(Icons.Outlined.Tune, "Hiển thị thanh công cụ", settings.showToolbar) { v -> onChange { it.copy(showToolbar = v) } } }
        item { HeightSlider(settings.keyboardHeightPercent) { percent -> onChange { it.copy(keyboardHeightPercent = percent) } } }
        item {
            val modes = listOf(OneHandedMode.OFF to "Tắt", OneHandedMode.LEFT to "Trái", OneHandedMode.RIGHT to "Phải")
            ChoiceRow(Icons.Outlined.PanTool, "Chế độ một tay", modes, settings.oneHandedMode) { mode ->
                onChange { it.copy(oneHandedMode = mode) }
            }
        }
    }
}

@Composable
private fun InputSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard("PHƯƠNG PHÁP NHẬP") {
        item {
            val onlyVietnamese = settings.vietnameseEnabled && !settings.englishEnabled
            val onlyEnglish = settings.englishEnabled && !settings.vietnameseEnabled
            BlockRow(Icons.Outlined.Language, "Ngôn ngữ bàn phím") {
                // Ô của ngôn ngữ duy nhất còn bật bị khóa để luôn có ít nhất một ngôn ngữ.
                CheckboxRow("Tiếng Việt", settings.vietnameseEnabled, enabled = !onlyVietnamese) { v ->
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
                "Kiểu gõ Tiếng Việt",
                listOf(InputMode.TELEX to "Telex", InputMode.VNI to "VNI"),
                settings.vietnameseMethod,
            ) { method -> onChange { it.withVietnameseMethod(method) } }
        }
        item {
            SwitchRow(
                Icons.Outlined.Keyboard,
                "Giữ nguyên từ không phải tiếng Việt",
                settings.vietnameseSpellCheck,
            ) { v -> onChange { it.copy(vietnameseSpellCheck = v) } }
        }
        item { SwitchRow(Icons.Outlined.Notifications, "Âm thanh khi nhấn phím", settings.soundOn) { v -> onChange { it.copy(soundOn = v) } } }
        item { SwitchRow(Icons.Outlined.Vibration, "Rung khi gõ phím", settings.vibrateOn) { v -> onChange { it.copy(vibrateOn = v) } } }
        item { SwitchRow(Icons.Outlined.MoreHoriz, "Đúp phím cách chèn dấu chấm", settings.doubleSpacePeriod) { v -> onChange { it.copy(doubleSpacePeriod = v) } } }
        item { LongPressSlider(settings.longPressMillis) { ms -> onChange { it.copy(longPressMillis = ms) } } }
        item { SwitchRow(Icons.Outlined.TouchApp, "Thả tay mới gõ ký tự giữ", settings.longPressOnRelease) { v -> onChange { it.copy(longPressOnRelease = v) } } }
    }
    CardHint(
        if (settings.longPressOnRelease) "Giữ phím tới khi bong bóng đổi ký tự rồi thả tay thì ký tự đó mới được gõ (kể cả mở bảng emoji ở dấu phẩy)."
        else "Giữ phím đủ lâu là ký tự phụ hoặc bảng emoji hiện ngay, không cần thả tay.",
    )
}

@Composable
private fun SmartSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard("BÀN PHÍM THÔNG MINH") {
        item { SwitchRow(Icons.Outlined.TextFields, "Tự động viết hoa", settings.autoCapitalize) { v -> onChange { it.copy(autoCapitalize = v) } } }
        // Gợi ý từ và gõ vuốt đang hoãn nên ẩn công tắc (giá trị vẫn nằm trong cài đặt).
    }
}

@Composable
private fun ClipboardSection(settings: KeyboardSettings, onChange: SettingsChange) {
    SettingsCard("BẢNG TẠM") {
        item { SwitchRow(Icons.Outlined.ContentPaste, "Lưu lịch sử bảng tạm", settings.clipboardHistory) { v -> onChange { it.copy(clipboardHistory = v) } } }
        if (settings.clipboardHistory) {
            item {
                ChoiceRow(
                    Icons.Outlined.Schedule,
                    "Thời gian lưu",
                    ClipRetention.entries.map { it to it.label },
                    settings.clipboardRetention,
                ) { r -> onChange { it.copy(clipboardRetention = r) } }
            }
            item { SwitchRow(Icons.Outlined.Image, "Lưu ảnh đã sao chép", settings.clipboardImages) { v -> onChange { it.copy(clipboardImages = v) } } }
        }
        item { SwitchRow(Icons.Outlined.ZoomIn, "Phóng to phím khi chạm", settings.keyPreview) { v -> onChange { it.copy(keyPreview = v) } } }
    }
    if (settings.clipboardHistory) CardHint("Mục đã ghim không bao giờ tự xoá.")
}

@Composable
private fun VoiceSection() {
    val actions = LocalAppActions.current
    SettingsCard("GIỌNG NÓI") {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RowIcon(Icons.Outlined.Mic)
                Text("Quyền micro", modifier = Modifier.weight(1f).padding(start = Spacing.xl))
                if (actions.micGranted) {
                    Text("Đã cấp", color = MaterialTheme.colorScheme.primary)
                } else {
                    Button(onClick = actions.onRequestMic) { Text("Cấp quyền") }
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
    SettingsCard("CẬP NHẬT") {
        item {
            val status = when (state) {
                CheckState.Idle -> "Phiên bản ${actions.appVersion}"
                CheckState.Checking -> "Đang kiểm tra…"
                CheckState.UpToDate -> "Đã mới nhất"
                CheckState.Failed -> "Lỗi, thử lại"
            }
            LinkRow(Icons.Outlined.SystemUpdate, "Kiểm tra cập nhật", status) {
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
            SwitchRow(Icons.Outlined.Sync, "Tự kiểm tra khi mở ứng dụng", settings.autoCheckUpdate) { v ->
                onChange { it.copy(autoCheckUpdate = v) }
            }
        }
    }
    found?.let { UpdateDialog(it, actions.openUrl) { found = null } }
}

@Composable
private fun SupportSection() {
    var showPrivacy by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    SettingsCard("HỖ TRỢ") {
        item { LinkRow(Icons.Outlined.PrivacyTip, "Chính sách quyền riêng tư") { showPrivacy = true } }
        item { LinkRow(Icons.Outlined.Info, "Giới thiệu") { showAbout = true } }
    }
    if (showPrivacy) InfoDialog("Quyền riêng tư", PRIVACY_TEXT) { showPrivacy = false }
    if (showAbout) InfoDialog("Giới thiệu", ABOUT_TEXT) { showAbout = false }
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
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
        title = { Text(title) },
        text = { Text(text) },
    )
}

/** Thanh trượt chiều cao: giữ giá trị tạm khi kéo, chỉ lưu khi thả tay. */
@Composable
private fun HeightSlider(percent: Int, onFinished: (Int) -> Unit) {
    var dragging by remember(percent) { mutableFloatStateOf(percent.toFloat()) }
    BlockRow(Icons.Outlined.Height, "Chiều cao bàn phím", value = "${dragging.roundToInt()}%") {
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
    BlockRow(Icons.Outlined.Gesture, "Thời gian giữ phím", value = "${(dragging / LONG_PRESS_STEP).roundToInt() * LONG_PRESS_STEP} ms") {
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
