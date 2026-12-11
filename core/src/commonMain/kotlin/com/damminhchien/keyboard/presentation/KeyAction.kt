package com.damminhchien.keyboard.presentation

import com.damminhchien.keyboard.gesture.GesturePoint
import com.damminhchien.keyboard.keyboard.KeyboardPage
import com.damminhchien.keyboard.settings.KeyboardSettings

/** Mọi thứ giao diện bàn phím báo cho service. Giao diện không tự sửa văn bản. */
sealed interface KeyAction {
    data class Char(val c: kotlin.Char) : KeyAction
    data object Shift : KeyAction
    data object Backspace : KeyAction

    /** Giữ Backspace đủ lâu: xoá cả từ trước con trỏ (service dùng `wordDeleteLength` với textBeforeCursor). */
    data object DeleteWord : KeyAction
    data object Space : KeyAction
    data object Enter : KeyAction
    data class GoPage(val page: KeyboardPage) : KeyAction

    /** Chạm quả địa cầu: Tiếng Việt <-> English; chỉ bật một ngôn ngữ thì sang bàn phím kế tiếp. */
    data object ToggleLanguage : KeyAction

    /** Giữ quả địa cầu hoặc phím cách: mở bộ chọn bàn phím của hệ thống. */
    data object ShowImePicker : KeyAction

    /** Mở app ở màn Cài đặt. */
    data object OpenSettings : KeyAction

    /** Mở app ở lưới chủ đề. */
    data object OpenThemes : KeyAction

    /** Chèn nguyên văn: emoji, mục bảng tạm. */
    data class CommitText(val text: String) : KeyAction

    /** Chọn một gợi ý: thay từ đang ghép bằng [word] rồi thêm dấu cách. */
    data class PickSuggestion(val word: String) : KeyAction

    /** Kéo ngang trên phím cách: dời con trỏ [delta] ký tự (âm là sang trái). */
    data class MoveCursor(val delta: Int) : KeyAction

    /** Một nét vuốt trên phím chữ; [path] và [keyCenters] cùng hệ tọa độ px, [keyWidth] là bề rộng một phím chữ. */
    data class Gesture(
        val path: List<GesturePoint>,
        val keyCenters: Map<kotlin.Char, GesturePoint>,
        val keyWidth: Float,
    ) : KeyAction

    data class OpenPanel(val panel: KeyboardPanel) : KeyAction
    data object ClosePanel : KeyAction
    data class Edit(val command: EditCommand) : KeyAction

    /** Thao tác trên một mục bảng tạm; [ClipOp.CLEAR] bỏ qua [text]. */
    data class Clip(val op: ClipOp, val text: String = "") : KeyAction

    /** Đổi cài đặt ngay trên bàn phím (cài đặt nhanh, nút một tay). */
    class ChangeSettings(val transform: (KeyboardSettings) -> KeyboardSettings) : KeyAction

    data object StartVoice : KeyAction

    /** Ngừng nghe, đợi kết quả cuối rồi chèn. */
    data object StopVoice : KeyAction

    /** Hủy nghe, không chèn gì, đóng bảng giọng nói. */
    data object CancelVoice : KeyAction

    /** Mở app để xin quyền micro. */
    data object RequestMicPermission : KeyAction
}

/** Bảng thay cho vùng phím (mở từ thanh công cụ). */
enum class KeyboardPanel { EMOJI, CLIPBOARD, EDIT, SETTINGS, VOICE }

/** Lệnh của bảng sửa văn bản (theo ảnh mẫu, thêm CUT). SELECT bật/tắt chế độ chọn: mũi tên sẽ mở rộng vùng chọn. */
enum class EditCommand { LEFT, RIGHT, UP, DOWN, HOME, END, SELECT, SELECT_ALL, COPY, CUT, PASTE, BACKSPACE }

enum class ClipOp { PIN, UNPIN, DELETE, CLEAR }
