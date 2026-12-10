package com.damminhchien.keyboard.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
import kotlin.math.roundToInt

/** Hàm sửa cài đặt: nhận bản biến đổi, lưu kết quả. */
private typealias SettingsChange = ((KeyboardSettings) -> KeyboardSettings) -> Unit

private const val PRIVACY_TEXT =
    "Bàn phím không thu thập, lưu hay gửi nội dung bạn gõ, và ứng dụng không dùng mạng. " +
        "Bảng tạm lưu trên máy (kể cả ảnh bạn sao chép, nằm trong thư mục riêng của ứng dụng); " +
        "mục chưa ghim tự xoá sau thời gian bạn chọn, mục đã ghim được giữ cho tới khi bạn xoá. " +
        "Khi nhập bằng giọng nói, âm thanh do dịch vụ nhận giọng nói của hệ thống xử lý " +
        "và có thể được gửi tới nhà cung cấp dịch vụ đó."

/** Bước 5% của thanh trượt chiều cao: 70..130 có 11 điểm dừng ở giữa. */
private const val HEIGHT_STEP = 5

/** Bước 50 ms của thanh trượt thời gian giữ phím: 150..600 có 8 điểm dừng ở giữa. */
private const val LONG_PRESS_STEP = 50

@Composable
fun SettingsScreen(settings: KeyboardSettings, onChange: ((KeyboardSettings) -> KeyboardSettings) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
        Text("Cài đặt", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        TypingTestField()
        KeyboardSection(settings, onChange)
        InputSection(settings, onChange)
        SmartSection(settings, onChange)
        ClipboardSection(settings, onChange)
        VoiceSection()
        SupportSection()
    }
}

@Composable
private fun KeyboardSection(settings: KeyboardSettings, onChange: SettingsChange) {
    Group("BÀN PHÍM")
    Label("Bố cục bàn phím")
    ChipRow(KeyboardLayoutType.entries.map { it to it.label }, settings.layout) { layout ->
        onChange { it.copy(layout = layout) }
    }
    SwitchRow("Hàng số", settings.showNumberRow) { v -> onChange { it.copy(showNumberRow = v) } }
    SwitchRow("Phím ký tự đặc biệt", settings.showSpecialKeys) { v -> onChange { it.copy(showSpecialKeys = v) } }
    SwitchRow("Thanh công cụ", settings.showToolbar) { v -> onChange { it.copy(showToolbar = v) } }
    HeightSlider(settings.keyboardHeightPercent) { percent -> onChange { it.copy(keyboardHeightPercent = percent) } }
    Label("Chế độ một tay")
    val modes = listOf(OneHandedMode.OFF to "Tắt", OneHandedMode.LEFT to "Trái", OneHandedMode.RIGHT to "Phải")
    ChipRow(modes, settings.oneHandedMode) { mode -> onChange { it.copy(oneHandedMode = mode) } }
}

@Composable
private fun InputSection(settings: KeyboardSettings, onChange: SettingsChange) {
    Group("PHƯƠNG PHÁP NHẬP")
    Label("Ngôn ngữ bàn phím")
    val onlyVietnamese = settings.vietnameseEnabled && !settings.englishEnabled
    val onlyEnglish = settings.englishEnabled && !settings.vietnameseEnabled
    // Ô của ngôn ngữ duy nhất còn bật bị khóa để luôn có ít nhất một ngôn ngữ.
    CheckboxRow("Tiếng Việt", settings.vietnameseEnabled, enabled = !onlyVietnamese) { v ->
        onChange { it.withLanguagesEnabled(vietnamese = v, english = it.englishEnabled) }
    }
    CheckboxRow("English (US)", settings.englishEnabled, enabled = !onlyEnglish) { v ->
        onChange { it.withLanguagesEnabled(vietnamese = it.vietnameseEnabled, english = v) }
    }
    Label("Kiểu gõ Tiếng Việt")
    ChipRow(listOf(InputMode.TELEX to "Telex", InputMode.VNI to "VNI"), settings.vietnameseMethod) { method ->
        onChange { it.withVietnameseMethod(method) }
    }
    SwitchRow("Âm thanh khi gõ", settings.soundOn) { v -> onChange { it.copy(soundOn = v) } }
    SwitchRow("Rung khi gõ", settings.vibrateOn) { v -> onChange { it.copy(vibrateOn = v) } }
    SwitchRow("Nhấn cách hai lần thành dấu chấm", settings.doubleSpacePeriod) { v -> onChange { it.copy(doubleSpacePeriod = v) } }
    LongPressSlider(settings.longPressMillis) { ms -> onChange { it.copy(longPressMillis = ms) } }
    SwitchRow("Thả tay mới gõ ký tự giữ", settings.longPressOnRelease) { v -> onChange { it.copy(longPressOnRelease = v) } }
    Text(
        if (settings.longPressOnRelease) "Giữ phím tới khi bong bóng đổi ký tự rồi thả tay thì ký tự đó mới được gõ (kể cả mở bảng emoji ở dấu phẩy)."
        else "Giữ phím đủ lâu là ký tự phụ hoặc bảng emoji hiện ngay, không cần thả tay.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp),
    )
}

@Composable
private fun SmartSection(settings: KeyboardSettings, onChange: SettingsChange) {
    Group("BÀN PHÍM THÔNG MINH")
    SwitchRow("Tự động viết hoa", settings.autoCapitalize) { v -> onChange { it.copy(autoCapitalize = v) } }
    // Gợi ý từ và gõ vuốt đang hoãn nên ẩn công tắc (giá trị vẫn nằm trong cài đặt).
}

@Composable
private fun ClipboardSection(settings: KeyboardSettings, onChange: SettingsChange) {
    Group("BẢNG TẠM")
    SwitchRow("Lưu lịch sử bảng tạm", settings.clipboardHistory) { v -> onChange { it.copy(clipboardHistory = v) } }
    if (settings.clipboardHistory) {
        Label("Thời gian lưu")
        ChipRow(ClipRetention.entries.map { it to it.label }, settings.clipboardRetention) { r ->
            onChange { it.copy(clipboardRetention = r) }
        }
        Text(
            "Mục đã ghim không bao giờ tự xoá.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
        )
        SwitchRow("Lưu ảnh đã sao chép", settings.clipboardImages) { v -> onChange { it.copy(clipboardImages = v) } }
    }
    SwitchRow("Phóng to phím khi chạm", settings.keyPreview) { v -> onChange { it.copy(keyPreview = v) } }
}

@Composable
private fun VoiceSection() {
    val actions = LocalAppActions.current
    Group("GIỌNG NÓI")
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Quyền micro", modifier = Modifier.weight(1f))
        if (actions.micGranted) {
            Text("Đã cấp", color = MaterialTheme.colorScheme.primary)
        } else {
            Button(onClick = actions.onRequestMic) { Text("Cấp quyền") }
        }
    }
}

@Composable
private fun SupportSection() {
    var showPrivacy by remember { mutableStateOf(false) }
    Group("HỖ TRỢ")
    Text("Chính sách quyền riêng tư", modifier = Modifier.fillMaxWidth().clickable { showPrivacy = true }.padding(horizontal = 20.dp, vertical = 14.dp))
    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            confirmButton = { TextButton(onClick = { showPrivacy = false }) { Text("Đóng") } },
            title = { Text("Quyền riêng tư") },
            text = { Text(PRIVACY_TEXT) },
        )
    }
}

/** Thanh trượt chiều cao: giữ giá trị tạm khi kéo, chỉ lưu khi thả tay. */
@Composable
private fun HeightSlider(percent: Int, onFinished: (Int) -> Unit) {
    var dragging by remember(percent) { mutableFloatStateOf(percent.toFloat()) }
    val shown = dragging.roundToInt()
    Label("Chiều cao bàn phím: $shown%")
    Slider(
        value = dragging,
        onValueChange = { dragging = it },
        onValueChangeFinished = { onFinished(snapHeight(dragging)) },
        valueRange = MIN_KEYBOARD_HEIGHT_PERCENT.toFloat()..MAX_KEYBOARD_HEIGHT_PERCENT.toFloat(),
        steps = (MAX_KEYBOARD_HEIGHT_PERCENT - MIN_KEYBOARD_HEIGHT_PERCENT) / HEIGHT_STEP - 1,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
    )
}

/** Thanh trượt thời gian giữ phím, bước 50 ms. */
@Composable
private fun LongPressSlider(millis: Int, onFinished: (Int) -> Unit) {
    var dragging by remember(millis) { mutableFloatStateOf(millis.toFloat()) }
    Label("Thời gian giữ phím: ${(dragging / LONG_PRESS_STEP).roundToInt() * LONG_PRESS_STEP} ms")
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
    )
}

/** Làm tròn về bội số 5 gần nhất trong khoảng cho phép. */
private fun snapHeight(value: Float): Int =
    ((value / HEIGHT_STEP).roundToInt() * HEIGHT_STEP).coerceIn(MIN_KEYBOARD_HEIGHT_PERCENT, MAX_KEYBOARD_HEIGHT_PERCENT)

@Composable
private fun <T> ChipRow(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (value, label) ->
            FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
        }
    }
}

@Composable
private fun Group(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 6.dp))
}

/** Nhãn nhỏ đặt trên hàng chip hoặc thanh trượt. */
@Composable
private fun Label(text: String) {
    Text(text, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp))
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChecked(!checked) }.padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun CheckboxRow(label: String, checked: Boolean, enabled: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled) { onChecked(!checked) }.padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChecked, enabled = enabled)
        Text(label, modifier = Modifier.weight(1f))
    }
}
