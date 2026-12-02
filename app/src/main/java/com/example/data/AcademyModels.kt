package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AiCoachProvider(val displayName: String, val subtitle: String) {
    GEMINI("Gemini 3.8 Flash", "Firebase AI Logic"),
    GROQ("Groq Llama 3.3 70B", "Ultra-fast LPU");

    companion object {
        fun fromStored(raw: String?): AiCoachProvider = entries.firstOrNull { it.name == raw } ?: GEMINI
    }
}

enum class LessonStatus {
    LOCKED, IN_PROGRESS, COMPLETED;

    companion object {
        fun fromStored(raw: String?): LessonStatus = entries.firstOrNull { it.name == raw } ?: IN_PROGRESS
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "Academy Student",
    val chessLevel: String = "Tactical Strategist",
    val puzzleRating: Long = 1200L,
    val puzzleStreak: Long = 0L,
    val bestPuzzleStreak: Long = 0L,
    val dailyTargetMinutes: Long = 20L,
    val todayMinutes: Long = 0L,
    val learningStreakDays: Long = 1L,
    val totalTrainingMinutes: Long = 0L,
    val aiDifficultyTier: Long = 2L,
    val preferredAiProvider: String = AiCoachProvider.GEMINI.name,
    val preferredBoardTheme: String = "OBSIDIAN_GOLD",
    val gamesPlayed: Long = 0L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val puzzlesSolved: Long = 0L,
    val puzzlesAttempted: Long = 0L,
    val checkmatesSolved: Long = 0L,
    val checkmatesAttempted: Long = 0L,
    val endgamesCompleted: Long = 0L,
    val calculationExercisesCompleted: Long = 0L,
    val weakTacticalThemes: List<String> = listOf("Zwischenzug", "Deflection"),
    val masteredTacticalThemes: List<String> = emptyList(),
    val commonMistakes: List<String> = listOf("Check opponent threats before candidate moves"),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.take(80).ifBlank { "Academy Student" },
        "chessLevel" to chessLevel.take(50).ifBlank { "Tactical Strategist" },
        "puzzleRating" to puzzleRating.coerceIn(100L, 4000L),
        "puzzleStreak" to puzzleStreak.coerceIn(0L, 10000L),
        "bestPuzzleStreak" to bestPuzzleStreak.coerceIn(0L, 10000L),
        "dailyTargetMinutes" to dailyTargetMinutes.coerceIn(5L, 300L),
        "todayMinutes" to todayMinutes.coerceIn(0L, 1440L),
        "learningStreakDays" to learningStreakDays.coerceIn(0L, 36500L),
        "totalTrainingMinutes" to totalTrainingMinutes.coerceIn(0L, 1000000L),
        "aiDifficultyTier" to aiDifficultyTier.coerceIn(1L, 6L),
        "preferredAiProvider" to AiCoachProvider.fromStored(preferredAiProvider).name,
        "preferredBoardTheme" to com.example.ui.theme.ChessBoardTheme.fromStored(preferredBoardTheme).name,
        "gamesPlayed" to gamesPlayed.coerceAtLeast(0L),
        "wins" to wins.coerceAtLeast(0L),
        "losses" to losses.coerceAtLeast(0L),
        "draws" to draws.coerceAtLeast(0L),
        "puzzlesSolved" to puzzlesSolved.coerceAtLeast(0L),
        "puzzlesAttempted" to puzzlesAttempted.coerceAtLeast(0L),
        "checkmatesSolved" to checkmatesSolved.coerceAtLeast(0L),
        "checkmatesAttempted" to checkmatesAttempted.coerceAtLeast(0L),
        "endgamesCompleted" to endgamesCompleted.coerceAtLeast(0L),
        "calculationExercisesCompleted" to calculationExercisesCompleted.coerceAtLeast(0L),
        "weakTacticalThemes" to weakTacticalThemes.take(20).map { it.take(80) },
        "masteredTacticalThemes" to masteredTacticalThemes.take(20).map { it.take(80) },
        "commonMistakes" to commonMistakes.take(20).map { it.take(80) },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val topicId: String = "",
    val branchId: String = "",
    val phaseNumber: Long = 1L,
    val status: String = LessonStatus.IN_PROGRESS.name,
    val accuracyPercent: Long = 0L,
    val attempts: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): LessonStatus = LessonStatus.fromStored(status)
}

@Keep
@IgnoreExtraProperties
data class PuzzleAttempt(
    @DocumentId val id: String = "",
    val puzzleId: String = "",
    val theme: String = "",
    val difficulty: Long = 1L,
    val solved: Boolean = false,
    val timeTakenMs: Long = 0L,
    val hintsUsed: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedGame(
    @DocumentId val id: String = "",
    val pgn: String = "",
    val initialFen: String = "",
    val playerColor: String = "WHITE",
    val aiStyle: String = "POSITIONAL",
    val aiElo: Long = 1200L,
    val result: String = "*",
    val terminationReason: String = "Completed",
    val accuracyPercent: Long = 0L,
    val blunderCount: Long = 0L,
    val mistakeCount: Long = 0L,
    val inaccuracyCount: Long = 0L,
    val analysisSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
