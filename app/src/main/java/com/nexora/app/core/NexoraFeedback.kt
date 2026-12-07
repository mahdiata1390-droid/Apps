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
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Small premium feedback layer: short haptics + low-volume system tones, no heavy audio assets. */
class NexoraFeedback(context: Context) {
    private val app = context.applicationContext
    private val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 24)

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        app.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        app.getSystemService(Vibrator::class.java)
    }

    fun selection() {
        vibrate(16, VibrationEffect.DEFAULT_AMPLITUDE)
        tone.startTone(ToneGenerator.TONE_PROP_ACK, 24)
    }

    fun success() {
        vibrate(28, VibrationEffect.DEFAULT_AMPLITUDE)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 42)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        } else {
            v.vibrate(durationMs)
        }
    }

    fun release() = tone.release()
}

@Composable
fun rememberNexoraFeedback(): NexoraFeedback {
    val context = LocalContext.current
    val feedback = remember(context) { NexoraFeedback(context) }
    DisposableEffect(feedback) { onDispose { feedback.release() } }
    return feedback
}
