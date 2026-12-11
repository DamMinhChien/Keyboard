package com.damminhchien.keyboard.presentation

import com.damminhchien.keyboard.clipboard.ClipItem
import com.damminhchien.keyboard.emoji.EmojiCategory
import com.damminhchien.keyboard.ime.EnterKind
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.KeyboardState
import com.damminhchien.keyboard.settings.KeyboardSettings
import com.damminhchien.keyboard.theme.KeyboardTheme

/** Toàn bộ dữ liệu giao diện bàn phím cần; service dựng, giao diện chỉ đọc. */
data class KeyboardUiState(
    val theme: KeyboardTheme,
    val settings: KeyboardSettings,
    val keyboardState: KeyboardState = KeyboardState(),
    /** Chế độ gõ thật đang áp dụng (ô mật khẩu/số luôn là ENGLISH, không ghép từ). */
    val inputMode: InputMode = settings.inputMode,
    val panel: KeyboardPanel? = null,
    /** Gợi ý theo thứ tự ưu tiên: [0] là tốt nhất. Rỗng thì hiện thanh công cụ. */
    val suggestions: List<String> = emptyList(),
    val clipboard: List<ClipItem> = emptyList(),
    /** Emoji đã lọc theo font của máy; rỗng khi chưa nạp xong. */
    val emojiCategories: Map<EmojiCategory, List<String>> = emptyMap(),
    val recentEmojis: List<String> = emptyList(),
    val voice: VoiceUiState = VoiceUiState.Idle,
    /** Bảng sửa văn bản đang ở chế độ CHỌN. */
    val selecting: Boolean = false,
    /** Cho phép gõ vuốt lúc này (tiếng Anh, trang chữ, ô cho ghép từ, từ điển đã nạp). */
    val swipeEnabled: Boolean = false,
    val landscape: Boolean = false,
    /** Biểu tượng phím Enter theo ô nhập hiện tại. Caps lock nằm ở keyboardState.shift == CAPS. */
    val enterKind: EnterKind = EnterKind.NEWLINE,
    /** Thông báo ngắn hiện trong bảng đang mở (Toast bị hệ thống chặn khi app chưa có quyền thông báo). */
    val notice: String? = null,
    /** Tên các sticker/GIF người dùng đã thêm, mới nhất trước. */
    val stickers: List<String> = emptyList(),
)
