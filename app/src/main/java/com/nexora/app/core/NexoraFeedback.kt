package com.nexora.app.core

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Small premium feedback layer: short haptics and low-volume system tones.
 * Both channels can be turned off from Settings. Tones follow system volume and silent mode.
 */
class NexoraFeedback(context: Context) {
    private val app = context.applicationContext
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile var soundEnabled: Boolean = true

    private val tone: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_SYSTEM, 24)
    } catch (_: Throwable) {
        null
    }

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            app.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            app.getSystemService(Vibrator::class.java)
        }
    } catch (_: Throwable) {
        null
    }

    /** Very light tick for tab changes. Haptic only, no sound. */
    fun tick() = vibrate(10)

    /** Habit logged. */
    fun selection() {
        vibrate(16)
        play(ToneGenerator.TONE_PROP_ACK, 24)
    }

    /** Task completed. */
    fun success() {
        vibrate(28)
        play(ToneGenerator.TONE_PROP_BEEP2, 42)
    }

    private fun play(toneType: Int, durationMs: Int) {
        if (!soundEnabled) return
        try {
            tone?.startTone(toneType, durationMs)
        } catch (_: Throwable) {
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long) {
        if (!hapticsEnabled) return
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try {
            tone?.release()
        } catch (_: Throwable) {
        }
    }
}

@Composable
fun rememberNexoraFeedback(hapticsEnabled: Boolean = true, soundEnabled: Boolean = true): NexoraFeedback {
    val context = LocalContext.current
    val feedback = remember(context) { NexoraFeedback(context) }
    SideEffect {
        feedback.hapticsEnabled = hapticsEnabled
        feedback.soundEnabled = soundEnabled
    }
    DisposableEffect(feedback) { onDispose { feedback.release() } }
    return feedback
}
