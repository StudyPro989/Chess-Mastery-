package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GroqMessage(
    val role: String,
    val content: String
)

@JsonClass(generateAdapter = true)
data class GroqResponseFormat(
    val type: String = "json_object"
)

@JsonClass(generateAdapter = true)
data class GroqChatRequest(
    val model: String = "llama-3.3-70b-versatile",
    val messages: List<GroqMessage>,
    val temperature: Double = 0.35,
    val max_tokens: Int = 900,
    val response_format: GroqResponseFormat? = null
)

@JsonClass(generateAdapter = true)
data class GroqChoice(
    val index: Int = 0,
    val message: GroqMessage? = null
)

@JsonClass(generateAdapter = true)
data class GroqChatResponse(
    val id: String? = null,
    val choices: List<GroqChoice> = emptyList()
)

interface GroqApi {
    @POST("openai/v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: GroqChatRequest
    ): GroqChatResponse
}

object GroqClient {
    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val api: GroqApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.groq.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GroqApi::class.java)
    }
}

object GroqModelsClient {
    fun fetchModels(apiKey: String): Result<List<String>> {
        val key = apiKey.trim()
        if (key.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter your Groq API key first to load models."))
        }
        return runCatching {
            val request = Request.Builder()
                .url("https://api.groq.com/openai/v1/models")
                .addHeader("Authorization", "Bearer $key")
                .get()
                .build()
            GroqClient.okHttp.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val apiMsg = runCatching {
                        JSONObject(raw).optJSONObject("error")?.optString("message")
                    }.getOrNull()
                    error(apiMsg?.takeIf { it.isNotBlank() } ?: "Groq HTTP ${response.code}")
                }
                val data = JSONObject(raw).optJSONArray("data") ?: JSONArray()
                val ids = mutableListOf<String>()
                for (i in 0 until data.length()) {
                    val item = data.optJSONObject(i) ?: continue
                    val id = item.optString("id").trim()
                    val lower = id.lowercase()
                    if (id.isNotBlank() &&
                        !lower.contains("whisper") &&
                        !lower.contains("tts") &&
                        !lower.contains("guard")
                    ) {
                        ids.add(id)
                    }
                }
                if (ids.isEmpty()) error("No text models returned by Groq.")
                ids.sortedWith(
                    compareByDescending<String> { it.contains("70b") }
                        .thenByDescending { it.contains("llama-3.3") || it.contains("qwen") }
                        .thenBy { it }
                )
            }
        }
    }
}

/**
 * Fallback REST client used only when running a standalone build without Firebase
 * (e.g. a GitHub-compiled APK without google-services.json) and the user provides
 * their own Gemini API key in Academy Settings.
 */
object GeminiDirectRestClient {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    const val DEFAULT_MODEL = "gemini-2.5-flash"

    fun fetchModels(apiKey: String): Result<List<String>> {
        val key = apiKey.trim()
        if (key.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter your Gemini API key first to load models."))
        }
        return runCatching {
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models?key=$key")
                .get()
                .build()
            GroqClient.okHttp.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val apiMsg = runCatching {
                        JSONObject(raw).optJSONObject("error")?.optString("message")
                    }.getOrNull()
                    error(apiMsg?.takeIf { it.isNotBlank() } ?: "Gemini HTTP ${response.code}")
                }
                val models = JSONObject(raw).optJSONArray("models") ?: JSONArray()
                val ids = mutableListOf<String>()
                for (i in 0 until models.length()) {
                    val item = models.optJSONObject(i) ?: continue
                    val methods = item.optJSONArray("supportedGenerationMethods")
                    var supportsGenerate = false
                    if (methods != null) {
                        for (j in 0 until methods.length()) {
                            if (methods.optString(j) == "generateContent") {
                                supportsGenerate = true
                                break
                            }
                        }
                    }
                    val cleanName = item.optString("name").removePrefix("models/").trim()
                    if (supportsGenerate && cleanName.contains("gemini") &&
                        !cleanName.contains("embedding") && !cleanName.contains("imagen")
                    ) {
                        ids.add(cleanName)
                    }
                }
                if (ids.isEmpty()) error("No generative Gemini models found for this key.")
                ids.sortedWith(
                    compareByDescending<String> { it.contains("2.5-flash") || it.contains("3.") }
                        .thenByDescending { it.contains("flash") }
                        .thenBy { it }
                )
            }
        }
    }

    fun generateContent(
        apiKey: String,
        prompt: String,
        expectJson: Boolean,
        modelName: String = DEFAULT_MODEL
    ): String {
        val resolvedModel = modelName.trim().removePrefix("models/").ifBlank { DEFAULT_MODEL }
        val bodyJson = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )
            if (expectJson) {
                put(
                    "generationConfig",
                    JSONObject().put("responseMimeType", "application/json")
                )
            }
        }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$resolvedModel:generateContent?key=${apiKey.trim()}"
        val request = Request.Builder()
            .url(url)
            .post(bodyJson.toString().toRequestBody(jsonMedia))
            .build()

        GroqClient.okHttp.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val apiMsg = runCatching {
                    JSONObject(raw).optJSONObject("error")?.optString("message")
                }.getOrNull()
                error(apiMsg?.takeIf { it.isNotBlank() } ?: "Gemini HTTP ${response.code}")
            }
            val parsed = JSONObject(raw)
            val text = parsed.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
            return text?.takeIf { it.isNotBlank() } ?: error("Gemini returned an empty response.")
        }
    }
}
