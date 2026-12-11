package com.damminhchien.keyboard.ime

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Thông báo ngắn hiện trong bảng đang mở, tự tắt sau [DURATION_MS]. */
internal class NoticeBoard {
    var text by mutableStateOf<String?>(null)
        private set

    private val handler = Handler(Looper.getMainLooper())

    fun show(message: String) {
        text = message
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ text = null }, DURATION_MS)
    }

    fun clear() = handler.removeCallbacksAndMessages(null)

    private companion object {
        const val DURATION_MS = 4000L
    }
}
