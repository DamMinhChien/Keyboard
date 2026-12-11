package com.damminhchien.keyboard.ime

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import com.damminhchien.keyboard.presentation.KeyAction
import com.damminhchien.keyboard.settings.KeyboardSettings

/** Âm thanh và rung khi bấm phím, theo cài đặt hiện tại. */
internal class KeyFeedback(
    private val context: Context,
    private val settings: () -> KeyboardSettings,
) {
    private var lastBackspaceAt = 0L

    fun onAction(action: KeyAction) {
        if (!isAudible(action)) return
        if (action == KeyAction.Backspace) {
            // Giữ Backspace gửi liên tục: chỉ rung/kêu thưa ra.
            val now = SystemClock.uptimeMillis()
            if (now - lastBackspaceAt < BACKSPACE_INTERVAL_MS) return
            lastBackspaceAt = now
        }
        val current = settings()
        if (current.soundOn) playSound(action)
        if (current.vibrateOn) vibrate()
    }

    private fun isAudible(action: KeyAction): Boolean =
        action is KeyAction.Char || action == KeyAction.Space || action == KeyAction.Enter ||
            action == KeyAction.Backspace || action is KeyAction.GoPage || action == KeyAction.ToggleLanguage

    private fun playSound(action: KeyAction) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val effect = if (action == KeyAction.Space) AudioManager.FX_KEYPRESS_SPACEBAR else AudioManager.FX_KEYPRESS_STANDARD
        audio.playSoundEffect(effect)
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.vibrate(VibrationEffect.createOneShot(VIBRATE_MS, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private companion object {
        const val BACKSPACE_INTERVAL_MS = 150L
        const val VIBRATE_MS = 12L
    }
}
