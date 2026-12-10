package com.damminhchien.keyboard.keyboard

enum class ShiftState { OFF, ONCE, CAPS }

enum class KeyboardPage { LETTERS, SYMBOLS1, SYMBOLS2 }

/** Hai lần bấm Shift cách nhau dưới ngưỡng này ms thì thành Caps Lock. */
const val SHIFT_DOUBLE_TAP_MS = 350L

data class KeyboardState(
    val shift: ShiftState = ShiftState.OFF,
    val page: KeyboardPage = KeyboardPage.LETTERS,
    /** Thời điểm bấm Shift gần nhất đang chờ bấm đúp; null nếu không có. */
    val lastShiftTapAt: Long? = null,
) {
    /** Bản cũ: người gọi tự báo đã bấm đúp hay chưa. */
    fun tapShift(doubleTap: Boolean): KeyboardState = copy(
        shift = when (shift) {
            ShiftState.CAPS -> ShiftState.OFF
            ShiftState.OFF, ShiftState.ONCE ->
                if (doubleTap) ShiftState.CAPS else if (shift == ShiftState.OFF) ShiftState.ONCE else ShiftState.OFF
        },
    )

    /**
     * Bấm Shift lúc [now] (ms, nguồn đồng hồ nào cũng được miễn nhất quán).
     * OFF thành ONCE; ONCE bấm lại trong [SHIFT_DOUBLE_TAP_MS] thành CAPS, quá hạn thì tắt; CAPS bấm thì tắt.
     */
    fun tapShift(now: Long): KeyboardState {
        val last = lastShiftTapAt
        return when (shift) {
            ShiftState.OFF -> copy(shift = ShiftState.ONCE, lastShiftTapAt = now)
            ShiftState.ONCE ->
                if (last != null && now - last in 0 until SHIFT_DOUBLE_TAP_MS) {
                    copy(shift = ShiftState.CAPS, lastShiftTapAt = null)
                } else {
                    copy(shift = ShiftState.OFF, lastShiftTapAt = null)
                }
            ShiftState.CAPS -> copy(shift = ShiftState.OFF, lastShiftTapAt = null)
        }
    }

    fun afterLetter(): KeyboardState =
        if (shift == ShiftState.ONCE) copy(shift = ShiftState.OFF, lastShiftTapAt = null) else this

    fun withPage(p: KeyboardPage): KeyboardState = copy(page = p)
}
