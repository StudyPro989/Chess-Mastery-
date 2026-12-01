package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.example.chess.AnalyzedMove
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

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

class AiCoachService {

    private val geminiGeneralModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    private val thinkFeedbackSchema = Schema.obj(
        properties = mapOf(
            "whyMoveGoodOrBad" to Schema.string("Clear strategic evaluation of the player's selected move"),
            "bestAlternativeExplanation" to Schema.string("Explanation of the engine-verified best move and its plan"),
            "missedIdea" to Schema.string("Tactical or positional idea missed or executed"),
            "opponentCounterplay" to Schema.string("What the opponent could do in response"),
            "patternRecognitionTip" to Schema.string("Actionable habit for recognizing this pattern in future games")
        )
    )

    private val geminiThinkModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = thinkFeedbackSchema
            }
        )
    }

    fun isGroqConfigured(): Boolean {
        val key = BuildConfig.GROQ_API_KEY
        return key.isNotBlank() && key != "MY_GROQ_API_KEY"
    }

    private fun isFirebaseReady(): Boolean =
        runCatching { FirebaseApp.getInstance() }.isSuccess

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
            when (provider) {
                AiCoachProvider.GEMINI -> {
                    if (!isFirebaseReady()) {
                        return Result.failure(
                            IllegalStateException("Gemini AI requires Firebase configuration (google-services.json). Switch to Groq or build via AI Studio.")
                        )
                    }
                    val response = withTimeout(60_000L) {
                        geminiThinkModel.generateContent(prompt)
                    }
                    val jsonText = response.text ?: error("Gemini returned empty coaching feedback.")
                    val obj = JSONObject(jsonText)
                    Result.success(
                        ThinkCoachAiFeedback(
                            whyMoveGoodOrBad = obj.optString("whyMoveGoodOrBad"),
                            bestAlternativeExplanation = obj.optString("bestAlternativeExplanation"),
                            missedIdea = obj.optString("missedIdea"),
                            opponentCounterplay = obj.optString("opponentCounterplay"),
                            patternRecognitionTip = obj.optString("patternRecognitionTip")
                        )
                    )
                }
                AiCoachProvider.GROQ -> {
                    if (!isGroqConfigured()) {
                        return Result.failure(
                            IllegalStateException("GROQ_API_KEY is not configured in the AI Studio Secrets panel. Switch to Gemini or add your Groq key.")
                        )
                    }
                    val groqPrompt = "$prompt\nRespond strictly in valid JSON with keys: whyMoveGoodOrBad, bestAlternativeExplanation, missedIdea, opponentCounterplay, patternRecognitionTip."
                    val response = withTimeout(45_000L) {
                        GroqClient.api.createChatCompletion(
                            authorization = "Bearer ${BuildConfig.GROQ_API_KEY}",
                            request = GroqChatRequest(
                                messages = listOf(
                                    GroqMessage("system", "You are an elite chess coach. Output strict JSON only."),
                                    GroqMessage("user", groqPrompt)
                                )
                            )
                        )
                    }
                    val raw = response.choices.firstOrNull()?.message?.content
                        ?: error("Groq returned an empty response.")
                    val cleanJson = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                    val obj = JSONObject(cleanJson)
                    Result.success(
                        ThinkCoachAiFeedback(
                            whyMoveGoodOrBad = obj.optString("whyMoveGoodOrBad"),
                            bestAlternativeExplanation = obj.optString("bestAlternativeExplanation"),
                            missedIdea = obj.optString("missedIdea"),
                            opponentCounterplay = obj.optString("opponentCounterplay"),
                            patternRecognitionTip = obj.optString("patternRecognitionTip")
                        )
                    )
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Coach request timed out", e)
            Result.failure(Exception("Coach response timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Coach generation failed for $provider", e)
            Result.failure(e)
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
            appendLine("Return concise coaching with 3 clear sections: YOUR MOVE, ALTERNATIVE, WHY IT MATTERS.")
        }

        return try {
            val text = when (provider) {
                AiCoachProvider.GEMINI -> {
                    if (!isFirebaseReady()) {
                        return Result.failure(
                            IllegalStateException("Gemini AI requires Firebase configuration (google-services.json). Switch to Groq or build via AI Studio.")
                        )
                    }
                    val schema = Schema.obj(
                        properties = mapOf(
                            "yourMoveNote" to Schema.string("Coaching feedback on the played move"),
                            "alternativeNote" to Schema.string("Why the engine alternative works"),
                            "whyItMatters" to Schema.string("Difference in piece activity, king safety, and strategic plans")
                        )
                    )
                    val structuredModel = Firebase.ai.generativeModel(
                        modelName = "gemini-3.8-flash",
                        generationConfig = generationConfig {
                            responseMimeType = "application/json"
                            responseSchema = schema
                        }
                    )
                    val res = withTimeout(60_000L) { structuredModel.generateContent(prompt) }
                    val obj = JSONObject(res.text ?: error("Empty response from Gemini"))
                    return Result.success(
                        MoveCoachReview(
                            yourMoveNote = obj.optString("yourMoveNote"),
                            alternativeNote = obj.optString("alternativeNote"),
                            whyItMatters = obj.optString("whyItMatters")
                        )
                    )
                }
                AiCoachProvider.GROQ -> {
                    if (!isGroqConfigured()) {
                        return Result.failure(
                            IllegalStateException("GROQ_API_KEY not configured in AI Studio Secrets panel.")
                        )
                    }
                    val res = withTimeout(45_000L) {
                        GroqClient.api.createChatCompletion(
                            authorization = "Bearer ${BuildConfig.GROQ_API_KEY}",
                            request = GroqChatRequest(
                                messages = listOf(
                                    GroqMessage("system", "Return strict JSON with keys: yourMoveNote, alternativeNote, whyItMatters."),
                                    GroqMessage("user", prompt)
                                )
                            )
                        )
                    }
                    val raw = res.choices.firstOrNull()?.message?.content ?: error("Empty response from Groq")
                    val clean = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                    val obj = JSONObject(clean)
                    return Result.success(
                        MoveCoachReview(
                            yourMoveNote = obj.optString("yourMoveNote"),
                            alternativeNote = obj.optString("alternativeNote"),
                            whyItMatters = obj.optString("whyItMatters")
                        )
                    )
                }
            }
            @Suppress("UNREACHABLE_CODE")
            Result.success(MoveCoachReview(text.toString(), "", ""))
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Coach analysis timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "explainAnalyzedMove failed", e)
            Result.failure(e)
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
            when (provider) {
                AiCoachProvider.GEMINI -> {
                    if (!isFirebaseReady()) {
                        return Result.failure(
                            IllegalStateException("Gemini AI requires Firebase configuration (google-services.json). Switch to Groq or build via AI Studio.")
                        )
                    }
                    val res = withTimeout(60_000L) {
                        geminiGeneralModel.generateContent(prompt)
                    }
                    val txt = res.text
                    if (!txt.isNullOrBlank()) Result.success(txt) else Result.failure(Exception("Empty response from Gemini."))
                }
                AiCoachProvider.GROQ -> {
                    if (!isGroqConfigured()) {
                        return Result.failure(IllegalStateException("GROQ_API_KEY is not set in AI Studio Secrets panel."))
                    }
                    val res = withTimeout(45_000L) {
                        GroqClient.api.createChatCompletion(
                            authorization = "Bearer ${BuildConfig.GROQ_API_KEY}",
                            request = GroqChatRequest(
                                messages = listOf(
                                    GroqMessage("system", "You are a concise, insightful grandmaster chess coach."),
                                    GroqMessage("user", prompt)
                                )
                            )
                        )
                    }
                    val txt = res.choices.firstOrNull()?.message?.content
                    if (!txt.isNullOrBlank()) Result.success(txt) else Result.failure(Exception("Empty response from Groq."))
                }
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Coach response timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "AiCoachService"
    }
}
