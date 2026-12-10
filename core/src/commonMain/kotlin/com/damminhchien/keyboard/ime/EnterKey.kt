package com.damminhchien.keyboard.ime

/** Hành vi phím Enter theo ngữ cảnh ô nhập. */
enum class EnterKind { NEWLINE, GO, SEARCH, SEND, NEXT, DONE }

// Hằng lấy từ android.view.inputmethod.EditorInfo và android.text.InputType (shared không import android).
private const val IME_MASK_ACTION = 0xff
private const val IME_ACTION_NONE = 1
private const val IME_ACTION_GO = 2
private const val IME_ACTION_SEARCH = 3
private const val IME_ACTION_SEND = 4
private const val IME_ACTION_NEXT = 5
private const val IME_ACTION_DONE = 6
private const val IME_ACTION_PREVIOUS = 7
private const val IME_FLAG_NO_ENTER_ACTION = 0x40000000
private const val TYPE_MASK_CLASS = 0xf
private const val TYPE_CLASS_TEXT = 1
private const val TYPE_TEXT_FLAG_MULTI_LINE = 0x20000

/**
 * Chọn loại Enter từ `EditorInfo.imeOptions` và `EditorInfo.inputType`.
 * Ô nhiều dòng, cờ NO_ENTER_ACTION, hoặc action none/chưa chỉ định thì xuống dòng.
 */
fun enterKind(imeOptions: Int, inputType: Int): EnterKind {
    val multiLine = (inputType and TYPE_MASK_CLASS) == TYPE_CLASS_TEXT &&
        (inputType and TYPE_TEXT_FLAG_MULTI_LINE) != 0
    if (multiLine || (imeOptions and IME_FLAG_NO_ENTER_ACTION) != 0) return EnterKind.NEWLINE
    return when (imeOptions and IME_MASK_ACTION) {
        IME_ACTION_GO -> EnterKind.GO
        IME_ACTION_SEARCH -> EnterKind.SEARCH
        IME_ACTION_SEND -> EnterKind.SEND
        IME_ACTION_NEXT, IME_ACTION_PREVIOUS -> EnterKind.NEXT
        IME_ACTION_DONE -> EnterKind.DONE
        else -> EnterKind.NEWLINE // none, unspecified, giá trị lạ
    }
}

/** Mã IME_ACTION để gọi `performEditorAction`; null nghĩa là gửi ký tự xuống dòng. */
fun EnterKind.editorAction(): Int? = when (this) {
    EnterKind.NEWLINE -> null
    EnterKind.GO -> IME_ACTION_GO
    EnterKind.SEARCH -> IME_ACTION_SEARCH
    EnterKind.SEND -> IME_ACTION_SEND
    EnterKind.NEXT -> IME_ACTION_NEXT
    EnterKind.DONE -> IME_ACTION_DONE
}
