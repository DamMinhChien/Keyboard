package com.damminhchien.keyboard.ime

import android.os.SystemClock
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import com.damminhchien.keyboard.font.TextFonts
import com.damminhchien.keyboard.keyboard.shouldReplaceDoubleSpace
import com.damminhchien.keyboard.presentation.EditCommand
import com.damminhchien.keyboard.settings.KeyboardSettings
import kotlin.math.abs

/**
 * Các thao tác sửa văn bản trên [InputConnection]: gõ chữ (có bỏ dấu qua [Composer]), xóa, dời con trỏ, Enter.
 * Không giữ trạng thái giao diện; những gì cần biết từ bàn phím truyền vào từng hàm.
 */
internal class TextEditor(
    private val composer: Composer,
    private val settings: () -> KeyboardSettings,
    private val pressKey: (Int) -> Unit,
) {
    /** Gõ [c]; trả về true nếu là chữ cái (để bàn phím tắt Shift một lần). */
    fun typeChar(ic: InputConnection, c: Char, composingAllowed: Boolean): Boolean {
        if (resumeWordBeforeCursor(ic, c, composingAllowed)) return true
        if (composingAllowed && composer.accepts(c)) {
            composer.append(c)
            ic.setComposingText(styled(composer.display), 1)
        } else {
            commitComposing(ic)
            ic.commitText(styled(c.toString()), 1)
        }
        return c.isLetter()
    }

    fun typeSpace(ic: InputConnection, composingAllowed: Boolean) {
        val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
        if (settings().doubleSpacePeriod && composingAllowed && shouldReplaceDoubleSpace(before)) {
            ic.beginBatchEdit()
            ic.deleteSurroundingText(1, 0)
            ic.commitText(". ", 1)
            ic.endBatchEdit()
        } else {
            ic.commitText(" ", 1)
        }
    }

    fun commitComposing(ic: InputConnection) {
        if (composer.isComposing) ic.commitText(styled(composer.take()), 1)
    }

    fun backspace(ic: InputConnection) {
        if (composer.isComposing) {
            composer.backspace()
            if (composer.isComposing) ic.setComposingText(styled(composer.display), 1) else ic.commitText("", 1)
        } else {
            pressKey(KeyEvent.KEYCODE_DEL)
        }
    }

    /** Giữ Backspace lâu: xoá cả từ trước con trỏ (hoặc vùng đang chọn). */
    fun deleteWord(ic: InputConnection) {
        if (composer.isComposing) {
            // Đang ghép từ: từ đó chính là thứ cần xoá.
            composer.clear()
            ic.commitText("", 1)
            return
        }
        if (!ic.getSelectedText(0).isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }
        val before = ic.getTextBeforeCursor(WORD_LOOKBEHIND, 0)?.toString().orEmpty()
        val n = wordDeleteLength(before)
        if (n > 0) ic.deleteSurroundingText(n, 0) else pressKey(KeyEvent.KEYCODE_DEL)
    }

    /**
     * Dời con trỏ bằng phím mũi tên (ổn định ở mọi loại ô nhập, kể cả WebView),
     * số bước bị giới hạn bởi lượng chữ còn lại hai bên để không nhảy sang ô khác.
     */
    fun moveCursor(ic: InputConnection, delta: Int) {
        commitComposing(ic)
        val wanted = delta.coerceIn(-MAX_CURSOR_STEPS, MAX_CURSOR_STEPS)
        if (wanted == 0) return
        val before = if (wanted < 0) ic.getTextBeforeCursor(-wanted, 0)?.length ?: 0 else 0
        val after = if (wanted > 0) ic.getTextAfterCursor(wanted, 0)?.length ?: 0 else 0
        val steps = clampCursorDelta(wanted, before, after)
        val key = if (steps < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        repeat(abs(steps)) { sendKey(ic, key) }
    }

    /** Lệnh ở bảng sửa văn bản; [extend] là đang bật chế độ chọn. [EditCommand.SELECT] do bàn phím tự xử lý. */
    fun edit(ic: InputConnection, command: EditCommand, extend: Boolean) {
        commitComposing(ic)
        when (command) {
            EditCommand.LEFT -> sendKey(ic, KeyEvent.KEYCODE_DPAD_LEFT, extend)
            EditCommand.RIGHT -> sendKey(ic, KeyEvent.KEYCODE_DPAD_RIGHT, extend)
            EditCommand.UP -> sendKey(ic, KeyEvent.KEYCODE_DPAD_UP, extend)
            EditCommand.DOWN -> sendKey(ic, KeyEvent.KEYCODE_DPAD_DOWN, extend)
            EditCommand.HOME -> sendKey(ic, KeyEvent.KEYCODE_MOVE_HOME, extend)
            EditCommand.END -> sendKey(ic, KeyEvent.KEYCODE_MOVE_END, extend)
            EditCommand.SELECT -> Unit
            EditCommand.SELECT_ALL -> ic.performContextMenuAction(android.R.id.selectAll)
            EditCommand.COPY -> ic.performContextMenuAction(android.R.id.copy)
            EditCommand.CUT -> ic.performContextMenuAction(android.R.id.cut)
            EditCommand.PASTE -> ic.performContextMenuAction(android.R.id.paste)
            EditCommand.BACKSPACE -> backspace(ic)
        }
    }

    /** Enter theo ô nhập: có hành động (Tìm kiếm, Gửi, Đi...) thì thực hiện hành động, không thì xuống dòng. */
    fun sendEnter(ic: InputConnection, info: EditorInfo?) {
        val options = info?.imeOptions ?: 0
        if (enterKind(options, info?.inputType ?: 0) == EnterKind.NEWLINE) {
            pressKey(KeyEvent.KEYCODE_ENTER)
        } else {
            ic.performEditorAction(options and EditorInfo.IME_MASK_ACTION)
        }
    }

    /** Gửi một phím; [extend] giữ Shift để mở rộng vùng chọn. */
    private fun sendKey(ic: InputConnection, keyCode: Int, extend: Boolean = false) {
        val t = SystemClock.uptimeMillis()
        val meta = if (extend) KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON else 0
        if (extend) ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, 0, meta))
        ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, keyCode, 0, meta))
        ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_UP, keyCode, 0, meta))
        if (extend) ic.sendKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, 0, 0))
    }

    /**
     * Con trỏ nằm ngay sau một từ đã có sẵn (không có chữ chọn, sau con trỏ không dính chữ) và [c] là phím bỏ dấu:
     * nhặt lại từ đó thành từ đang soạn để "chao" + f ra "chào" thay vì chèn chữ f rời. True nếu đã xử lý.
     */
    private fun resumeWordBeforeCursor(ic: InputConnection, c: Char, composingAllowed: Boolean): Boolean {
        if (!composingAllowed || composer.isComposing || composer.mode == InputMode.ENGLISH) return false
        if (!ic.getSelectedText(0).isNullOrEmpty()) return false
        if (ic.getTextAfterCursor(1, 0)?.firstOrNull()?.isLetter() == true) return false
        val before = ic.getTextBeforeCursor(WORD_LOOKBEHIND, 0)?.toString().orEmpty()
        val word = before.takeLastWhile { it.isLetter() }
        // Từ dài hơn vùng đọc được thì có thể bị cắt đầu: bỏ qua cho chắc.
        if (word.isEmpty() || word.length >= WORD_LOOKBEHIND) return false
        // setComposingRegion nhận vị trí tuyệt đối: lấy vị trí con trỏ; ô nhập không cho biết thì thôi.
        val cursor = ic.getExtractedText(ExtractedTextRequest(), 0)?.let { it.startOffset + it.selectionStart } ?: return false
        if (cursor < word.length) return false
        if (!composer.resume(word, c)) return false
        ic.beginBatchEdit()
        ic.setComposingRegion(cursor - word.length, cursor)
        ic.setComposingText(styled(composer.display), 1)
        ic.endBatchEdit()
        return true
    }

    /** Áp phông chữ Unicode người dùng chọn (mặc định không đổi) cho chữ sắp đưa vào ô nhập. */
    private fun styled(text: String): String = TextFonts.byId(settings().fontId).apply(text)

    private companion object {
        /** Mỗi lần kéo phím cách dời tối đa bấy nhiêu ký tự. */
        const val MAX_CURSOR_STEPS = 40

        /** Số ký tự đọc lùi để tìm từ cần xoá. */
        const val WORD_LOOKBEHIND = 50
    }
}
