package com.damminhchien.keyboard.ui.app

import androidx.compose.runtime.compositionLocalOf

/** Việc chỉ Activity làm được (xin quyền), đưa xuống màn hình qua [LocalAppActions]. */
data class AppActions(val micGranted: Boolean = false, val onRequestMic: () -> Unit = {})

val LocalAppActions = compositionLocalOf { AppActions() }
