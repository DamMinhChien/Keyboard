package com.damminhchien.keyboard.presentation

/** Trạng thái nhập giọng nói để bảng giọng nói hiển thị. */
sealed interface VoiceUiState {
    data object Idle : VoiceUiState

    /** [level] 0..1 theo âm lượng, [partial] là chữ nhận được tạm thời. */
    data class Listening(val partial: String = "", val level: Float = 0f) : VoiceUiState
    data object NeedsPermission : VoiceUiState
    data class Error(val message: String) : VoiceUiState
}
