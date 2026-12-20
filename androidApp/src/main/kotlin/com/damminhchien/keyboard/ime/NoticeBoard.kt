package com.damminhchien.keyboard.ime

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/** Thông báo ngắn hiện trong bảng đang mở, tự tắt sau [DURATION]. Chạy trên [scope] (luồng chính). */
internal class NoticeBoard(private val scope: CoroutineScope) {
    var text by mutableStateOf<String?>(null)
        private set

    private var dismissJob: Job? = null

    fun show(message: String) {
        text = message
        dismissJob?.cancel()
        dismissJob = scope.launch {
            delay(DURATION)
            text = null
        }
    }

    fun clear() {
        dismissJob?.cancel()
    }

    private companion object {
        val DURATION = 4.seconds
    }
}
