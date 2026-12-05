package com.nexora.app.ai

import com.nexora.app.data.prefs.AppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Minimal OpenAI-compatible chat client. It is only used when the user has configured a provider,
 * base URL, model and API key in Settings and explicitly enabled cloud mode.
 * Requests go straight from the device to the provider; nothing is proxied by NEXORA.
 */
class CloudAssistant(private val settings: AppSettings) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun complete(systemPrompt: String, userPrompt: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = settings.aiBaseUrl.trim().trimEnd('/') + "/chat/completions"
            val payload = JSONObject().apply {
                put("model", settings.aiModel)
                put("temperature", 0.4)
                put(
                    "messages",
                    JSONArray().apply {
                        put(JSONObject().put("role", "system").put("content", systemPrompt))
                        put(JSONObject().put("role", "user").put("content", userPrompt))
                    }
                )
            }.toString()

            val request = Request.Builder()
                .url(endpoint)
                .addHeader("Authorization", "Bearer ${settings.aiApiKey}")
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}: ${raw.take(180)}")
                }
                val content = JSONObject(raw)
                    .optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    .orEmpty()
                if (content.isBlank()) error("Empty assistant response")
                content.trim()
            }
        }
    }
}
