package com.damminhchien.keyboard.ime

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Thông báo ngắn hiện trong bảng đang mở, tự tắt sau [DURATION_MS]. Chạy trên [scope] (luồng chính). */
internal class NoticeBoard(private val scope: CoroutineScope) {
    var text by mutableStateOf<String?>(null)
        private set

    private var dismissJob: Job? = null

    fun show(message: String) {
        text = message
        dismissJob?.cancel()
        dismissJob = scope.launch {
            delay(DURATION_MS)
            text = null
        }
    }

    fun clear() {
        dismissJob?.cancel()
    }

    private companion object {
        const val DURATION_MS = 4000L
    }
}
