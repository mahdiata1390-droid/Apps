package com.nexora.app.core

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import java.io.File

/**
 * Offline speech-to-text on the phone with the bundled Persian Vosk model.
 * Nothing leaves the device. The model is copied once from assets to app storage
 * and loaded lazily the first time the microphone is used.
 */
class VoiceInput(private val context: Context) {
    private var model: Model? = null
    private var service: SpeechService? = null

    val listening: Boolean get() = service != null

    private suspend fun ensureModel(): Model = withContext(Dispatchers.IO) {
        model?.let { return@withContext it }
        val target = File(context.filesDir, "model-fa")
        val marker = File(target, ".ready-${ASSET_VERSION}")
        if (!marker.exists()) {
            target.deleteRecursively()
            copyAssetDir("model-fa", target)
            marker.writeText("ok")
        }
        Model(target.absolutePath).also { model = it }
    }

    private fun copyAssetDir(assetPath: String, out: File) {
        val children = context.assets.list(assetPath).orEmpty()
        if (children.isEmpty()) {
            out.parentFile?.mkdirs()
            context.assets.open(assetPath).use { input -> out.outputStream().use { input.copyTo(it) } }
            return
        }
        out.mkdirs()
        children.forEach { copyAssetDir("$assetPath/$it", File(out, it)) }
    }

    /**
     * Starts listening. [onPartial] receives live text, [onFinal] the finished sentence.
     * Returns false and reports through [onError] when the model or microphone is unavailable.
     */
    suspend fun start(onPartial: (String) -> Unit, onFinal: (String) -> Unit, onError: (String) -> Unit): Boolean {
        stop()
        return try {
            val loaded = ensureModel()
            val recognizer = Recognizer(loaded, SAMPLE_RATE)
            val speech = SpeechService(recognizer, SAMPLE_RATE)
            service = speech
            speech.startListening(object : RecognitionListener {
                override fun onPartialResult(hypothesis: String?) { parse(hypothesis, "partial")?.let(onPartial) }
                override fun onResult(hypothesis: String?) { parse(hypothesis, "text")?.let(onPartial) }
                override fun onFinalResult(hypothesis: String?) { onFinal(parse(hypothesis, "text").orEmpty()); release() }
                override fun onError(exception: Exception?) { onError(exception?.message ?: "voice error"); release() }
                override fun onTimeout() { release() }
            })
            true
        } catch (t: Throwable) {
            Log.w("NexoraVoice", "voice start failed", t)
            release()
            onError(t.message ?: "voice unavailable")
            false
        }
    }

    /** Stops the microphone; the recognizer delivers the final sentence through onFinalResult. */
    fun stop() {
        runCatching { service?.stop() }
    }

    private fun release() {
        runCatching { service?.shutdown() }
        service = null
    }

    fun close() {
        release()
        runCatching { model?.close() }
        model = null
    }

    private fun parse(json: String?, key: String): String? =
        runCatching { JSONObject(json ?: return null).optString(key).trim() }.getOrNull()?.takeIf { it.isNotEmpty() }

    private companion object {
        const val SAMPLE_RATE = 16000f
        const val ASSET_VERSION = "fa-0.42"
    }
}
