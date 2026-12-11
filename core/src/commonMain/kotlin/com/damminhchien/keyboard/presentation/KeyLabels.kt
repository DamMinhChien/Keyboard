package com.damminhchien.keyboard.presentation

import com.damminhchien.keyboard.ime.EnterKind
import com.damminhchien.keyboard.ime.InputMode
import com.damminhchien.keyboard.keyboard.Key
import com.damminhchien.keyboard.keyboard.ShiftState

/** Biểu tượng vẽ bằng icon thay cho chữ trên phím Enter. */
enum class EnterIcon { SEARCH, SEND }

/** Chữ trên phím Enter; bản dịch do tầng UI lấy theo giá trị này. */
enum class EnterWord { GO, NEXT }

/** Hiển thị phím Enter: đúng một trong [text] (ký hiệu), [icon] hoặc [word] khác null. */
data class EnterDisplay(val text: String?, val icon: EnterIcon?, val word: EnterWord? = null)

fun enterDisplay(kind: EnterKind): EnterDisplay = when (kind) {
    EnterKind.NEWLINE -> EnterDisplay("↵", null)
    EnterKind.GO -> EnterDisplay(null, null, EnterWord.GO)
    EnterKind.SEARCH -> EnterDisplay(null, EnterIcon.SEARCH)
    EnterKind.SEND -> EnterDisplay(null, EnterIcon.SEND)
    EnterKind.NEXT -> EnterDisplay(null, null, EnterWord.NEXT)
    EnterKind.DONE -> EnterDisplay("✓", null)
}

/** Hiển thị phím Shift: [highlighted] đảo màu phím, [underline] là gạch dưới của Caps Lock. */
data class ShiftDisplay(val glyph: String, val highlighted: Boolean, val underline: Boolean)

fun shiftDisplay(shift: ShiftState): ShiftDisplay = when (shift) {
    ShiftState.OFF -> ShiftDisplay("⇧", highlighted = false, underline = false)
    ShiftState.ONCE -> ShiftDisplay("⇧", highlighted = true, underline = false)
    ShiftState.CAPS -> ShiftDisplay("⇪", highlighted = true, underline = true)
}

/** Chỉ phím chữ và ký tự mới có bong bóng phóng to. */
fun showsPreview(key: Key): Boolean = key is Key.Letter || key == Key.Comma || key == Key.Period

/** Tên ngôn ngữ trên tiêu đề bảng giọng nói. */
fun voiceLanguageLabel(mode: InputMode): String = if (mode == InputMode.ENGLISH) "English" else "Tiếng Việt"
