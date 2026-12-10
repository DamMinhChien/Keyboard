package com.damminhchien.keyboard.ui.keyboard

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.positionChange
import com.damminhchien.keyboard.ime.BackspaceRepeat
import kotlin.math.abs
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Đổi quãng kéo tích luỹ [accumulated] (px) thành số bước ký tự (cắt về 0) và phần dư. */
fun dragSteps(accumulated: Float, stepPx: Float): Pair<Int, Float> {
    if (stepPx <= 0f) return 0 to accumulated
    val steps = (accumulated / stepPx).toInt()
    return steps to (accumulated - steps * stepPx)
}

/**
 * Chạm thường: [onTap] khi nhả trước [longPressMillis]. Giữ đủ lâu thì gọi [onLongPressArmed] (để đổi bong bóng),
 * rồi [onLongPress] ngay ([commitOnRelease] = false) hoặc khi thả tay ([commitOnRelease] = true, kéo ra ngoài phím thì huỷ).
 * [onLongPress] null nghĩa là phím không có giữ lâu.
 */
internal suspend fun PointerInputScope.detectKeyTap(
    onPressedChange: (Boolean) -> Unit,
    onTap: () -> Unit,
    onLongPress: (() -> Unit)?,
    longPressMillis: Long = 400L,
    commitOnRelease: Boolean = false,
    onLongPressArmed: () -> Unit = {},
) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        onPressedChange(true)
        try {
            if (onLongPress == null) {
                val up = waitForUpOrCancellation()
                if (up != null) {
                    up.consume()
                    onTap()
                }
            } else {
                var finished = false
                var up: PointerInputChange? = null
                withTimeoutOrNull(longPressMillis) {
                    up = waitForUpOrCancellation()
                    finished = true
                }
                if (finished) {
                    up?.let {
                        it.consume()
                        onTap()
                    }
                } else {
                    onLongPressArmed()
                    if (!commitOnRelease) onLongPress()
                    val end = waitForUpOrCancellation()
                    if (commitOnRelease && end != null) {
                        end.consume()
                        onLongPress()
                    }
                }
            }
        } finally {
            onPressedChange(false)
        }
    }
}

/**
 * Giữ Backspace: xoá ngay một ký tự, giữ thì lặp theo [BackspaceRepeat]
 * (đủ [BackspaceRepeat.WORD_AFTER_REPEATS] lần thì xoá theo từ). Nhả hoặc bị huỷ thì dừng.
 */
internal suspend fun PointerInputScope.detectBackspaceHold(
    onPressedChange: (Boolean) -> Unit,
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit,
) {
    detectTapGestures(
        onPress = {
            onPressedChange(true)
            onBackspace()
            coroutineScope {
                val repeater = launch {
                    var i = 0
                    while (isActive) {
                        delay(BackspaceRepeat.delayMillis(i))
                        when (BackspaceRepeat.unitFor(i)) {
                            BackspaceRepeat.Unit.CHAR -> onBackspace()
                            BackspaceRepeat.Unit.WORD -> onDeleteWord()
                        }
                        i++
                    }
                }
                try {
                    tryAwaitRelease()
                } finally {
                    repeater.cancel()
                    onPressedChange(false)
                }
            }
        },
    )
}

private enum class SpaceOutcome { TAP, DRAG, CANCEL }

/**
 * Phím cách: chạm ngắn gọi [onTap]; kéo ngang gọi [onMoveCursor] mỗi [stepPx] (dương là sang phải);
 * giữ yên đến hết thời gian giữ lâu thì gọi [onLongPress].
 */
internal suspend fun PointerInputScope.detectSpaceGestures(
    stepPx: Float,
    onPressedChange: (Boolean) -> Unit,
    onTap: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onLongPress: () -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        onPressedChange(true)
        try {
            var outcome: SpaceOutcome? = null
            var dragStart = 0f
            val finishedInTime = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                while (outcome == null) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id }
                    if (change == null) {
                        outcome = SpaceOutcome.CANCEL
                    } else if (change.changedToUpIgnoreConsumed()) {
                        outcome = SpaceOutcome.TAP
                    } else if (!change.pressed) {
                        outcome = SpaceOutcome.CANCEL
                    } else {
                        val dx = change.position.x - down.position.x
                        if (abs(dx) > viewConfiguration.touchSlop) {
                            dragStart = dx
                            outcome = SpaceOutcome.DRAG
                        }
                    }
                }
            }
            if (finishedInTime == null) {
                // Hết thời gian mà chưa nhả, chưa kéo: giữ lâu.
                onLongPress()
                waitForUpOrCancellation()
            } else if (outcome == SpaceOutcome.TAP) {
                onTap()
            } else if (outcome == SpaceOutcome.DRAG) {
                var accum = dragStart
                while (true) {
                    val (first, firstRest) = dragSteps(accum, stepPx)
                    if (first != 0) onMoveCursor(first)
                    accum = firstRest
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    accum += change.positionChange().x
                    change.consume()
                }
            }
        } finally {
            onPressedChange(false)
        }
    }
}
