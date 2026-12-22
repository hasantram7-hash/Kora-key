package app.korakeys.sound

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import app.korakeys.engine.KeyKind
import app.korakeys.engine.SoundProfile

class KeyFeedbackManager(context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playKeyFeedback(
        kind: KeyKind,
        soundEnabled: Boolean,
        soundProfile: SoundProfile,
        volume: Float,
        hapticEnabled: Boolean,
        hapticIntensity: Float,
    ) {
        if (soundEnabled && soundProfile != SoundProfile.SILENT && volume > 0.01f) {
            val effect = when (kind) {
                KeyKind.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
                KeyKind.ENTER -> AudioManager.FX_KEYPRESS_RETURN
                KeyKind.BACKSPACE -> AudioManager.FX_KEYPRESS_DELETE
                else -> AudioManager.FX_KEYPRESS_STANDARD
            }
            val scaledVol = when (soundProfile) {
                SoundProfile.SOFT -> volume * 0.65f
                SoundProfile.MECHANICAL -> volume * 1.0f
                SoundProfile.BUBBLE -> volume * 0.5f
                SoundProfile.SYSTEM -> -1f
                SoundProfile.SILENT -> 0f
            }
            runCatching {
                audioManager?.playSoundEffect(effect, scaledVol)
            }
        }

        if (hapticEnabled) {
            vibrator?.let { activeVibrator ->
                if (activeVibrator.hasVibrator()) {
                    val amp = (hapticIntensity.coerceIn(0.15f, 1f) * 255).toInt().coerceIn(1, 255)
                    val durationMs = if (kind == KeyKind.ENTER || kind == KeyKind.BACKSPACE) 14L else 9L
                    runCatching {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            activeVibrator.vibrate(VibrationEffect.createOneShot(durationMs, amp))
                        } else {
                            @Suppress("DEPRECATION")
                            activeVibrator.vibrate(durationMs)
                        }
                    }
                }
            }
        }
    }
}
