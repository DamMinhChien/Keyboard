package com.damminhchien.keyboard.ime

import android.speech.SpeechRecognizer
import com.damminhchien.keyboard.R
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VoiceInputTest {
    private val notHeard = R.string.voice_err_not_heard
    private val network = R.string.voice_err_network

    @Test fun noMatch() = assertEquals(notHeard, voiceErrorRes(SpeechRecognizer.ERROR_NO_MATCH))

    @Test fun speechTimeout() = assertEquals(notHeard, voiceErrorRes(SpeechRecognizer.ERROR_SPEECH_TIMEOUT))

    @Test fun networkError() = assertEquals(network, voiceErrorRes(SpeechRecognizer.ERROR_NETWORK))

    @Test fun networkTimeout() = assertEquals(network, voiceErrorRes(SpeechRecognizer.ERROR_NETWORK_TIMEOUT))

    @Test fun serverError() = assertEquals(network, voiceErrorRes(SpeechRecognizer.ERROR_SERVER))

    @Test fun audioError() =
        assertEquals(R.string.voice_err_audio, voiceErrorRes(SpeechRecognizer.ERROR_AUDIO))

    @Test fun recognizerBusy() =
        assertEquals(R.string.voice_err_busy, voiceErrorRes(SpeechRecognizer.ERROR_RECOGNIZER_BUSY))

    @Test fun insufficientPermissions() =
        assertEquals(R.string.voice_err_permission, voiceErrorRes(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS))

    @Test fun clientError() = assertEquals(R.string.voice_err_stopped, voiceErrorRes(SpeechRecognizer.ERROR_CLIENT))

    @Test fun unknownCode() = assertEquals(R.string.voice_err_unknown, voiceErrorRes(9999))

    @Test fun rmsBelowRange_isZero() = assertEquals(0f, normalizedRms(-10f))

    @Test fun rmsAboveRange_isOne() = assertEquals(1f, normalizedRms(20f))

    @Test fun rmsMiddle_isHalf() = assertEquals(0.5f, normalizedRms(4f))

    @Test fun rmsIsMonotonic() {
        val levels = listOf(-5f, -2f, 0f, 2f, 4f, 6f, 8f, 10f, 12f).map { normalizedRms(it) }
        levels.zipWithNext().forEach { (a, b) -> assertTrue(a <= b, "$a > $b") }
    }
}
