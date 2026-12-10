package com.damminhchien.keyboard.ime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.damminhchien.keyboard.ui.keyboard.VoiceUiState
import kotlin.math.abs

/**
 * Bọc [SpeechRecognizer] cho bàn phím: báo trạng thái qua [onState], trả chữ cuối cùng qua [onResult].
 * Mọi lời gọi chạy trên luồng chính (dịch vụ bàn phím gọi từ luồng chính).
 */
class VoiceInput(
    private val context: Context,
    private val onState: (VoiceUiState) -> Unit,
    private val onResult: (String) -> Unit,
) {
    private var recognizer: SpeechRecognizer? = null

    /** Đang trong một phiên nghe; sau khi hủy hoặc có kết quả thì bỏ qua callback cũ. */
    private var active = false
    private var partial = ""
    private var level = 0f

    /** Bắt đầu nghe với [languageTag] ("vi-VN" hoặc "en-US"). */
    fun start(languageTag: String) {
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            onState(VoiceUiState.NeedsPermission)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onState(VoiceUiState.Error("Máy chưa có dịch vụ nhận giọng nói"))
            return
        }
        val speech = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also {
            it.setRecognitionListener(listener)
            recognizer = it
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }
        partial = ""
        level = 0f
        active = true
        speech.startListening(intent)
        onState(VoiceUiState.Listening())
    }

    /** Dừng thu âm; kết quả cuối cùng vẫn về sau qua [onResult]. */
    fun stop() {
        recognizer?.stopListening()
    }

    /** Hủy phiên nghe, không lấy kết quả. */
    fun cancel() {
        active = false
        recognizer?.cancel()
        onState(VoiceUiState.Idle)
    }

    /** Giải phóng bộ nhận giọng nói. */
    fun destroy() {
        active = false
        recognizer?.destroy()
        recognizer = null
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            if (active) onState(VoiceUiState.Listening(partial, level))
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {
            if (!active) return
            val newLevel = normalizedRms(rmsdB)
            if (abs(newLevel - level) > 0.05f) {
                level = newLevel
                onState(VoiceUiState.Listening(partial, level))
            }
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {}

        override fun onError(error: Int) {
            if (!active) return
            active = false
            if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                onState(VoiceUiState.NeedsPermission)
            } else {
                onState(VoiceUiState.Error(voiceErrorMessage(error)))
            }
        }

        override fun onResults(results: Bundle?) {
            if (!active) return
            active = false
            val text = firstText(results)
            if (text.isNotBlank()) {
                onResult(text)
                onState(VoiceUiState.Idle)
            } else {
                onState(VoiceUiState.Error(voiceErrorMessage(SpeechRecognizer.ERROR_NO_MATCH)))
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            if (!active) return
            partial = firstText(partialResults)
            onState(VoiceUiState.Listening(partial, level))
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    private fun firstText(bundle: Bundle?): String =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
}

/** Đổi mã lỗi `SpeechRecognizer.ERROR_*` thành câu ngắn tiếng Việt. */
fun voiceErrorMessage(code: Int): String = when (code) {
    SpeechRecognizer.ERROR_NO_MATCH,
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Chưa nghe rõ, thử lại nhé"
    SpeechRecognizer.ERROR_NETWORK,
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
    SpeechRecognizer.ERROR_SERVER -> "Dịch vụ nhận giọng nói cần mạng hoặc đang lỗi"
    SpeechRecognizer.ERROR_AUDIO -> "Không mở được micro"
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Dịch vụ đang bận, thử lại sau"
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Cần quyền micro"
    SpeechRecognizer.ERROR_CLIENT -> "Đã dừng nghe"
    else -> "Không nhận được giọng nói"
}

/** Đổi âm lượng khoảng -2..10 dB thành 0..1 (kẹp hai đầu). */
fun normalizedRms(rmsdB: Float): Float = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
