package dev.marinweis.splashtempo.feedback

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dev.marinweis.splashtempo.domain.TimerCue

/**
 * Plays crisp poolside audio beeps and haptic pulses on countdown and rep start.
 */
class AudioHapticCue(context: Context) {

    private val toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
    }.getOrNull()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun play(cue: TimerCue, audioEnabled: Boolean, hapticsEnabled: Boolean) {
        when (cue) {
            is TimerCue.CountdownTick -> {
                if (audioEnabled) {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 110)
                }
                if (hapticsEnabled) {
                    vibrate(60L)
                }
            }

            TimerCue.RepStart -> {
                if (audioEnabled) {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
                }
                if (hapticsEnabled) {
                    vibrate(180L)
                }
            }

            TimerCue.WorkoutFinished -> {
                if (audioEnabled) {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 350)
                }
                if (hapticsEnabled) {
                    vibrate(300L)
                }
            }
        }
    }

    private fun vibrate(durationMs: Long) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun release() {
        toneGenerator?.release()
    }
}
