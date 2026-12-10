package com.damminhchien.keyboard.ime

import android.speech.SpeechRecognizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VoiceInputTest {
    private val notHeard = "Chưa nghe rõ, thử lại nhé"
    private val network = "Dịch vụ nhận giọng nói cần mạng hoặc đang lỗi"

    @Test fun noMatch() = assertEquals(notHeard, voiceErrorMessage(SpeechRecognizer.ERROR_NO_MATCH))

    @Test fun speechTimeout() = assertEquals(notHeard, voiceErrorMessage(SpeechRecognizer.ERROR_SPEECH_TIMEOUT))

    @Test fun networkError() = assertEquals(network, voiceErrorMessage(SpeechRecognizer.ERROR_NETWORK))

    @Test fun networkTimeout() = assertEquals(network, voiceErrorMessage(SpeechRecognizer.ERROR_NETWORK_TIMEOUT))

    @Test fun serverError() = assertEquals(network, voiceErrorMessage(SpeechRecognizer.ERROR_SERVER))

    @Test fun audioError() =
        assertEquals("Không mở được micro", voiceErrorMessage(SpeechRecognizer.ERROR_AUDIO))

    @Test fun recognizerBusy() =
        assertEquals("Dịch vụ đang bận, thử lại sau", voiceErrorMessage(SpeechRecognizer.ERROR_RECOGNIZER_BUSY))

    @Test fun insufficientPermissions() =
        assertEquals("Cần quyền micro", voiceErrorMessage(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS))

    @Test fun clientError() = assertEquals("Đã dừng nghe", voiceErrorMessage(SpeechRecognizer.ERROR_CLIENT))

    @Test fun unknownCode() = assertEquals("Không nhận được giọng nói", voiceErrorMessage(9999))

    @Test fun rmsBelowRange_isZero() = assertEquals(0f, normalizedRms(-10f))

    @Test fun rmsAboveRange_isOne() = assertEquals(1f, normalizedRms(20f))

    @Test fun rmsMiddle_isHalf() = assertEquals(0.5f, normalizedRms(4f))

    @Test fun rmsIsMonotonic() {
        val levels = listOf(-5f, -2f, 0f, 2f, 4f, 6f, 8f, 10f, 12f).map { normalizedRms(it) }
        levels.zipWithNext().forEach { (a, b) -> assertTrue(a <= b, "$a > $b") }
    }
}
