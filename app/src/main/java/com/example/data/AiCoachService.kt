package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.BuildConfig
import com.example.chess.AnalyzedMove
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import retrofit2.HttpException

data class ThinkCoachAiFeedback(
    val whyMoveGoodOrBad: String,
    val bestAlternativeExplanation: String,
    val missedIdea: String,
    val opponentCounterplay: String,
    val patternRecognitionTip: String
)

data class MoveCoachReview(
    val yourMoveNote: String,
    val alternativeNote: String,
    val whyItMatters: String
)

class AiCoachService(context: Context? = null) {

    private val prefs: SharedPreferences? = context
        ?.applicationContext
        ?.getSharedPreferences("chess_mastery_ai_keys", Context.MODE_PRIVATE)

    private val thinkFeedbackSchema = Schema.obj(
        properties = mapOf(
            "whyMoveGoodOrBad" to Schema.string("Clear strategic evaluation of the player's selected move"),
            "bestAlternativeExplanation" to Schema.string("Explanation of the engine-verified best move and its plan"),
            "missedIdea" to Schema.string("Tactical or positional idea missed or executed"),
            "opponentCounterplay" to Schema.string("What the opponent could do in response"),
            "patternRecognitionTip" to Schema.string("Actionable habit for recognizing this pattern in future games")
        )
    )

    private val analysisReviewSchema = Schema.obj(
        properties = mapOf(
            "yourMoveNote" to Schema.string("Coaching feedback on the played move"),
            "alternativeNote" to Schema.string("Why the engine alternative works"),
            "whyItMatters" to Schema.string("Difference in piece activity, king safety, and strategic plans")
        )
    )

    fun getGroqApiKey(): String {
        val saved = prefs?.getString(KEY_GROQ, null)?.trim().orEmpty()
        if (saved.isNotBlank()) return saved
        val builtIn = BuildConfig.GROQ_API_KEY.trim()
        return if (builtIn != "MY_GROQ_API_KEY") builtIn else ""
    }

    fun getGeminiApiKey(): String =
        prefs?.getString(KEY_GEMINI, null)?.trim().orEmpty()

    fun saveApiKeys(groqKey: String?, geminiKey: String?) {
        val editor = prefs?.edit() ?: return
        val gq = groqKey?.trim().orEmpty()
        val gm = geminiKey?.trim().orEmpty()
        if (gq.isEmpty()) editor.remove(KEY_GROQ) else editor.putString(KEY_GROQ, gq)
        if (gm.isEmpty()) editor.remove(KEY_GEMINI) else editor.putString(KEY_GEMINI, gm)
        editor.apply()
    }

    fun getSelectedGroqModel(): String =
        prefs?.getString(KEY_GROQ_MODEL, null)?.trim().takeUnless { it.isNullOrBlank() }
            ?: DEFAULT_GROQ_MODEL

    fun getSelectedGeminiModel(): String =
        prefs?.getString(KEY_GEMINI_MODEL, null)?.trim().takeUnless { it.isNullOrBlank() }
            ?: if (getGeminiApiKey().isNotBlank() && !isFirebaseReady()) GeminiDirectRestClient.DEFAULT_MODEL else DEFAULT_FIREBASE_GEMINI_MODEL

    fun setSelectedModel(provider: AiCoachProvider, modelId: String) {
        val clean = modelId.trim()
        if (clean.isBlank()) return
        val editor = prefs?.edit() ?: return
        when (provider) {
            AiCoachProvider.GROQ -> editor.putString(KEY_GROQ_MODEL, clean)
            AiCoachProvider.GEMINI -> editor.putString(KEY_GEMINI_MODEL, clean)
        }
        editor.apply()
    }

    fun getLoadedGroqModels(): List<String> =
        prefs?.getString(KEY_GROQ_MODELS_LIST, null)
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_GROQ_MODELS

    fun getLoadedGeminiModels(): List<String> =
        prefs?.getString(KEY_GEMINI_MODELS_LIST, null)
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_GEMINI_MODELS

    private fun saveLoadedModels(provider: AiCoachProvider, models: List<String>) {
        val editor = prefs?.edit() ?: return
        val key = if (provider == AiCoachProvider.GROQ) KEY_GROQ_MODELS_LIST else KEY_GEMINI_MODELS_LIST
        editor.putString(key, models.distinct().joinToString("\n")).apply()
    }

    fun getBoardSizePresetName(): String =
        prefs?.getString(KEY_BOARD_SIZE_PRESET, null)?.trim().takeUnless { it.isNullOrBlank() } ?: "MEDIUM"

    fun setBoardSizePresetName(name: String) {
        prefs?.edit()?.putString(KEY_BOARD_SIZE_PRESET, name)?.apply()
    }

    suspend fun loadAvailableModels(
        provider: AiCoachProvider,
        apiKeyInput: String? = null
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        when (provider) {
            AiCoachProvider.GROQ -> {
                val key = apiKeyInput?.trim()?.takeIf { it.isNotBlank() } ?: getGroqApiKey()
                val res = GroqModelsClient.fetchModels(key)
                res.onSuccess { list ->
                    saveLoadedModels(AiCoachProvider.GROQ, list)
                    if (getSelectedGroqModel() !in list && list.isNotEmpty()) {
                        setSelectedModel(AiCoachProvider.GROQ, list.first())
                    }
                }
                res
            }
            AiCoachProvider.GEMINI -> {
                val key = apiKeyInput?.trim()?.takeIf { it.isNotBlank() } ?: getGeminiApiKey()
                if (key.isNotBlank()) {
                    val res = GeminiDirectRestClient.fetchModels(key)
                    res.onSuccess { list ->
                        saveLoadedModels(AiCoachProvider.GEMINI, list)
                        if (getSelectedGeminiModel() !in list && list.isNotEmpty()) {
                            setSelectedModel(AiCoachProvider.GEMINI, list.first())
                        }
                    }
                    res
                } else if (isFirebaseReady()) {
                    val firebaseModels = DEFAULT_GEMINI_MODELS
                    saveLoadedModels(AiCoachProvider.GEMINI, firebaseModels)
                    Result.success(firebaseModels)
                } else {
                    Result.failure(
                        IllegalArgumentException("Enter your Gemini API key first to load models.")
                    )
                }
            }
        }
    }

    fun isGroqConfigured(): Boolean = getGroqApiKey().isNotBlank()

    fun isGeminiAvailable(): Boolean = isFirebaseReady() || getGeminiApiKey().isNotBlank()

    private fun isFirebaseReady(): Boolean =
        runCatching { FirebaseApp.getInstance() }.isSuccess

    private fun extractJsonObject(raw: String): JSONObject {
        val trimmed = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        val jsonSlice = if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
        return JSONObject(jsonSlice)
    }

    private fun readableError(e: Exception): String {
        if (e is HttpException) {
            val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull().orEmpty()
            val apiMsg = runCatching {
                JSONObject(body).optJSONObject("error")?.optString("message")
            }.getOrNull()
            if (!apiMsg.isNullOrBlank()) return apiMsg
            return "HTTP ${e.code()}: ${e.message()}"
        }
        return e.localizedMessage ?: "AI Coach request failed."
    }

    private suspend fun callGeminiTextOrFallback(
        prompt: String,
        expectJson: Boolean,
        schema: Schema? = null
    ): String {
        val manualKey = getGeminiApiKey()
        val selectedModel = getSelectedGeminiModel()
        if (isFirebaseReady()) {
            try {
                val model = if (expectJson && schema != null) {
                    Firebase.ai.generativeModel(
                        modelName = selectedModel,
                        generationConfig = generationConfig {
                            responseMimeType = "application/json"
                            responseSchema = schema
                        }
                    )
                } else {
                    Firebase.ai.generativeModel(modelName = selectedModel)
                }
                val text = model.generateContent(prompt).text
                if (!text.isNullOrBlank()) return text
                error("Gemini returned an empty response.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (manualKey.isNotBlank()) {
                    Log.w(TAG, "Firebase AI Logic failed, falling back to user Gemini key: ${e.message}")
                    return withContext(Dispatchers.IO) {
                        GeminiDirectRestClient.generateContent(manualKey, prompt, expectJson, selectedModel)
                    }
                }
                throw e
            }
        }
        if (manualKey.isNotBlank()) {
            return withContext(Dispatchers.IO) {
                GeminiDirectRestClient.generateContent(manualKey, prompt, expectJson, selectedModel)
            }
        }
        throw IllegalStateException(
            "Gemini requires Firebase (google-services.json) or a Gemini API key. Tap 'Keys & Models' to add your key."
        )
    }

    suspend fun generateThinkStepFeedback(
        provider: AiCoachProvider,
        fen: String,
        playerMoveSan: String,
        bestMoveSan: String,
        engineEvalFormatted: String,
        playerReasoning: String,
        candidateMoves: List<String>,
        modeName: String
    ): Result<ThinkCoachAiFeedback> {
        val prompt = buildString {
            appendLine("You are a Grandmaster Chess Coach inside Chess Mastery Academy.")
            appendLine("Principle: TEACH THE PLAYER HOW TO THINK, NOT JUST WHAT MOVE TO PLAY.")
            appendLine("Training Mode: $modeName")
            appendLine("Position FEN: $fen")
            appendLine("Engine Objective Best Move: $bestMoveSan (Eval: $engineEvalFormatted)")
            appendLine("Player's Candidate Moves: ${candidateMoves.joinToString(", ").ifBlank { "None listed" }}")
            appendLine("Player's Chosen Move: $playerMoveSan")
            appendLine("Player's Stated Reasoning: ${playerReasoning.ifBlank { "No notes entered" }}")
            appendLine("Be accurate to the exact FEN and engine-verified move $bestMoveSan. Never invent illegal moves.")
        }

        return try {
            val jsonText = when (provider) {
                AiCoachProvider.GEMINI -> {
                    withTimeout(60_000L) {
                        callGeminiTextOrFallback(
                            prompt = "$prompt\nReturn valid JSON with keys: whyMoveGoodOrBad, bestAlternativeExplanation, missedIdea, opponentCounterplay, patternRecognitionTip.",
                            expectJson = true,
                            schema = thinkFeedbackSchema
                        )
                    }
                }
                AiCoachProvider.GROQ -> {
                    val groqKey = getGroqApiKey()
                    if (groqKey.isBlank()) {
                        return Result.failure(
                            IllegalStateException("Groq API key not set. Tap 'Keys & Models' to paste your Groq key.")
                        )
                    }
                    val groqPrompt = "$prompt\nRespond strictly in valid JSON with keys: whyMoveGoodOrBad, bestAlternativeExplanation, missedIdea, opponentCounterplay, patternRecognitionTip."
                    val response = withTimeout(45_000L) {
                        GroqClient.api.createChatCompletion(
                            authorization = "Bearer $groqKey",
                            request = GroqChatRequest(
                                model = getSelectedGroqModel(),
                                messages = listOf(
                                    GroqMessage("system", "You are an elite chess coach. Output strict JSON only."),
                                    GroqMessage("user", groqPrompt)
                                ),
                                response_format = GroqResponseFormat("json_object")
                            )
                        )
                    }
                    response.choices.firstOrNull()?.message?.content
                        ?: error("Groq returned an empty response.")
                }
            }
            val obj = extractJsonObject(jsonText)
            Result.success(
                ThinkCoachAiFeedback(
                    whyMoveGoodOrBad = obj.optString("whyMoveGoodOrBad"),
                    bestAlternativeExplanation = obj.optString("bestAlternativeExplanation"),
                    missedIdea = obj.optString("missedIdea"),
                    opponentCounterplay = obj.optString("opponentCounterplay"),
                    patternRecognitionTip = obj.optString("patternRecognitionTip")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Coach request timed out", e)
            Result.failure(Exception("Coach response timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Coach generation failed for $provider", e)
            Result.failure(Exception(readableError(e)))
        }
    }

    suspend fun explainAnalyzedMove(
        provider: AiCoachProvider,
        move: AnalyzedMove
    ): Result<MoveCoachReview> {
        val prompt = buildString {
            appendLine("Explain this chess move clearly for an intermediate player improving toward advanced chess.")
            appendLine("Phase: ${move.phase}")
            appendLine("Position FEN before move: ${move.fenBefore}")
            appendLine("Move Played (${move.mover}): ${move.san} (Classification: ${move.classification.label}, Centipawn loss: ${move.centipawnLoss})")
            appendLine("Objective Engine Best Alternative: ${move.bestAlternativeSan}")
            appendLine("Eval shift (White perspective): ${move.evalBeforeCpWhite}cp -> ${move.evalAfterCpWhite}cp")
            appendLine("Return concise coaching JSON with keys: yourMoveNote, alternativeNote, whyItMatters.")
        }

        return try {
            val jsonText = when (provider) {
                AiCoachProvider.GEMINI -> {
                    withTimeout(60_000L) {
                        callGeminiTextOrFallback(
                            prompt = prompt,
                            expectJson = true,
                            schema = analysisReviewSchema
                        )
                    }
                }
                AiCoachProvider.GROQ -> {
                    val groqKey = getGroqApiKey()
                    if (groqKey.isBlank()) {
                        return Result.failure(
                            IllegalStateException("Groq API key not set. Tap 'Keys & Models' to paste your Groq key.")
                        )
                    }
                    val res = withTimeout(45_000L) {
                        GroqClient.api.createChatCompletion(
                            authorization = "Bearer $groqKey",
                            request = GroqChatRequest(
                                model = getSelectedGroqModel(),
                                messages = listOf(
                                    GroqMessage("system", "Return strict JSON with keys: yourMoveNote, alternativeNote, whyItMatters."),
                                    GroqMessage("user", prompt)
                                ),
                                response_format = GroqResponseFormat("json_object")
                            )
                        )
                    }
                    res.choices.firstOrNull()?.message?.content ?: error("Empty response from Groq")
                }
            }
            val obj = extractJsonObject(jsonText)
            Result.success(
                MoveCoachReview(
                    yourMoveNote = obj.optString("yourMoveNote"),
                    alternativeNote = obj.optString("alternativeNote"),
                    whyItMatters = obj.optString("whyItMatters")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Coach analysis timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "explainAnalyzedMove failed", e)
            Result.failure(Exception(readableError(e)))
        }
    }

    suspend fun askCoachQuestion(
        provider: AiCoachProvider,
        fen: String,
        question: String
    ): Result<String> {
        val prompt = """
            Position FEN: $fen
            Student Question: $question
            Respond concisely like a master chess coach explaining the thinking process, plans, threats, and pawn structure.
        """.trimIndent()
        return try {
            val txt = when (provider) {
                AiCoachProvider.GEMINI -> {
                    withTimeout(60_000L) {
                        callGeminiTextOrFallback(
                            prompt = prompt,
                            expectJson = false
                        )
                    }
                }
                AiCoachProvider.GROQ -> {
                    val groqKey = getGroqApiKey()
                    if (groqKey.isBlank()) {
                        return Result.failure(
                            IllegalStateException("Groq API key not set. Tap 'Keys & Models' to paste your Groq key.")
                        )
                    }
                    val res = withTimeout(45_000L) {
                        GroqClient.api.createChatCompletion(
                            authorization = "Bearer $groqKey",
                            request = GroqChatRequest(
                                model = getSelectedGroqModel(),
                                messages = listOf(
                                    GroqMessage("system", "You are a concise, insightful grandmaster chess coach."),
                                    GroqMessage("user", prompt)
                                )
                            )
                        )
                    }
                    res.choices.firstOrNull()?.message?.content
                        ?: error("Empty response from Groq.")
                }
            }
            if (txt.isNotBlank()) Result.success(txt) else Result.failure(Exception("Empty response from AI Coach."))
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Coach response timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "askCoachQuestion failed", e)
            Result.failure(Exception(readableError(e)))
        }
    }

    private companion object {
        const val TAG = "AiCoachService"
        const val KEY_GROQ = "groq_api_key"
        const val KEY_GEMINI = "gemini_api_key"
        const val KEY_GROQ_MODEL = "selected_groq_model"
        const val KEY_GEMINI_MODEL = "selected_gemini_model"
        const val KEY_GROQ_MODELS_LIST = "loaded_groq_models"
        const val KEY_GEMINI_MODELS_LIST = "loaded_gemini_models"
        const val KEY_BOARD_SIZE_PRESET = "board_size_preset"

        const val DEFAULT_GROQ_MODEL = "llama-3.3-70b-versatile"
        const val DEFAULT_FIREBASE_GEMINI_MODEL = "gemini-3.8-flash"

        val DEFAULT_GROQ_MODELS = listOf(
            "llama-3.3-70b-versatile",
            "llama-3.1-8b-instant",
            "qwen/qwen3-32b"
        )
        val DEFAULT_GEMINI_MODELS = listOf(
            "gemini-2.5-flash",
            "gemini-2.5-pro",
            "gemini-3.8-flash"
        )
    }
}
