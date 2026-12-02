package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class AcademyRepository(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth?,
    localContext: Context? = null
) {
    private val prefs: SharedPreferences? = localContext
        ?.applicationContext
        ?.getSharedPreferences("chess_mastery_local_cache", Context.MODE_PRIVATE)

    private val localProfileFlow = MutableStateFlow<UserProfile?>(loadLocalProfile())
    private val localLessonsFlow = MutableStateFlow<List<LessonProgress>>(loadLocalLessons())
    private val localAttemptsFlow = MutableStateFlow<List<PuzzleAttempt>>(loadLocalAttempts())
    private val localGamesFlow = MutableStateFlow<List<SavedGame>>(loadLocalGames())

    constructor(context: Context) : this(
        db = if (isFirebaseAvailable(context)) {
            runCatching {
                FirebaseFirestore.getInstance(
                    context.applicationContext.getString(R.string.firestore_database_id)
                )
            }.onFailure { err ->
                android.util.Log.e("AcademyRepo", "Failed to obtain named Firestore instance", err)
            }.getOrNull()
        } else null,
        auth = if (isFirebaseAvailable(context)) {
            runCatching { Firebase.auth }
                .onFailure { err -> android.util.Log.e("AcademyRepo", "Failed to obtain FirebaseAuth", err) }
                .getOrNull()
        } else null,
        localContext = context.applicationContext
    )

    private fun isCloudEnabled(): Boolean = db != null && auth != null

    private fun requireUserId(): String =
        auth?.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    suspend fun ensureUserProfileExists(userId: String, displayName: String?): Result<Unit> {
        if (!isCloudEnabled()) {
            if (localProfileFlow.value == null) {
                val safeName = displayName?.trim()?.take(80)?.ifBlank { "Academy Student" } ?: "Academy Student"
                val initial = UserProfile(userId = userId, displayName = safeName)
                localProfileFlow.value = initial
                saveLocalProfile(initial)
            }
            return Result.success(Unit)
        }

        val firestore = db!!
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = firestore.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val fallbackName = displayName?.trim()?.take(80)?.ifBlank { null }
                    ?: auth?.currentUser?.displayName?.trim()?.take(80)?.ifBlank { null }
                    ?: "Academy Student"
                val initial = UserProfile(userId = uid, displayName = fallbackName)
                docRef.set(initial.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        if (!isCloudEnabled()) return localProfileFlow
        val firestore = db!!
        val currentAuth = auth!!
        return flow {
            require(userId.isNotBlank())
            val path = "users/$userId"
            emitAll(
                firestore.collection("users").document(userId)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .catch { error ->
                        val fsError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && error is CancellationException) throw error
                        if (currentAuth.currentUser?.uid == userId) {
                            handleFirestoreError(fsError ?: error, OperationType.GET, path)
                        }
                        throw error
                    }
            )
        }
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> {
        if (!isCloudEnabled()) return localLessonsFlow
        val firestore = db!!
        val currentAuth = auth!!
        return flow {
            require(userId.isNotBlank())
            val path = "users/$userId/lessonProgress"
            emitAll(
                firestore.collection("users").document(userId).collection("lessonProgress")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .catch { error ->
                        val fsError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && error is CancellationException) throw error
                        if (currentAuth.currentUser?.uid == userId) {
                            handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                        }
                        throw error
                    }
            )
        }
    }

    fun observePuzzleAttempts(userId: String): Flow<List<PuzzleAttempt>> {
        if (!isCloudEnabled()) return localAttemptsFlow
        val firestore = db!!
        val currentAuth = auth!!
        return flow {
            require(userId.isNotBlank())
            val path = "users/$userId/puzzleAttempts"
            emitAll(
                firestore.collection("users").document(userId).collection("puzzleAttempts")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(50)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(PuzzleAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .catch { error ->
                        val fsError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && error is CancellationException) throw error
                        if (currentAuth.currentUser?.uid == userId) {
                            handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                        }
                        throw error
                    }
            )
        }
    }

    fun observeSavedGames(userId: String): Flow<List<SavedGame>> {
        if (!isCloudEnabled()) return localGamesFlow
        val firestore = db!!
        val currentAuth = auth!!
        return flow {
            require(userId.isNotBlank())
            val path = "users/$userId/games"
            emitAll(
                firestore.collection("users").document(userId).collection("games")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(30)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(SavedGame::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .catch { error ->
                        val fsError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && error is CancellationException) throw error
                        if (currentAuth.currentUser?.uid == userId) {
                            handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                        }
                        throw error
                    }
            )
        }
    }

    suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val sanitizedUpdates = sanitizeProfileUpdates(updates)
        if (!isCloudEnabled()) {
            val base = localProfileFlow.value ?: UserProfile(userId = userId)
            val updated = applyUpdatesToLocalProfile(base, sanitizedUpdates)
            localProfileFlow.value = updated
            saveLocalProfile(updated)
            return Result.success(Unit)
        }

        val firestore = db!!
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = firestore.collection("users").document(uid)
            val safeUpdates = sanitizedUpdates.toMutableMap()
            safeUpdates["updatedAt"] = FieldValue.serverTimestamp()
            try {
                docRef.update(safeUpdates).await()
            } catch (notFound: FirebaseFirestoreException) {
                if (notFound.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                    val fallbackName = auth?.currentUser?.displayName?.trim()?.take(80)?.ifBlank { null }
                        ?: "Academy Student"
                    docRef.set(UserProfile(userId = uid, displayName = fallbackName).toCreateMap(uid)).await()
                    docRef.update(safeUpdates).await()
                } else {
                    throw notFound
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun sanitizeProfileUpdates(raw: Map<String, Any>): Map<String, Any> {
        val out = mutableMapOf<String, Any>()
        raw.forEach { (key, value) ->
            when (key) {
                "displayName" -> if (value is String) out[key] = value.trim().take(80).ifBlank { "Academy Student" }
                "chessLevel" -> if (value is String) out[key] = value.trim().take(50).ifBlank { "Tactical Strategist" }
                "puzzleRating" -> if (value is Number) out[key] = value.toLong().coerceIn(100L, 4000L)
                "puzzleStreak" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 10000L)
                "bestPuzzleStreak" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 10000L)
                "dailyTargetMinutes" -> if (value is Number) out[key] = value.toLong().coerceIn(5L, 300L)
                "todayMinutes" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 1440L)
                "learningStreakDays" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 36500L)
                "totalTrainingMinutes" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 1000000L)
                "aiDifficultyTier" -> if (value is Number) out[key] = value.toLong().coerceIn(1L, 6L)
                "preferredAiProvider" -> if (value is String) out[key] = AiCoachProvider.fromStored(value).name
                "preferredBoardTheme" -> if (value is String) out[key] = com.example.ui.theme.ChessBoardTheme.fromStored(value).name
                "gamesPlayed" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "wins" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "losses" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "draws" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "puzzlesSolved" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "puzzlesAttempted" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "checkmatesSolved" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "checkmatesAttempted" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 100000L)
                "endgamesCompleted" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 1000L)
                "calculationExercisesCompleted" -> if (value is Number) out[key] = value.toLong().coerceIn(0L, 10000L)
                "weakTacticalThemes", "masteredTacticalThemes", "commonMistakes" -> {
                    if (value is List<*>) {
                        out[key] = value.filterIsInstance<String>()
                            .map { it.trim().take(80) }
                            .filter { it.isNotEmpty() }
                            .take(20)
                    }
                }
            }
        }
        return out
    }

    suspend fun upsertLessonProgress(
        userId: String,
        topicId: String,
        branchId: String,
        phaseNumber: Int,
        status: LessonStatus,
        accuracyPercent: Int
    ): Result<Unit> {
        val cleanTopicId = topicId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "topic_general" }
        val cleanBranchId = branchId.trim().take(50).ifBlank { "GENERAL" }
        if (!isCloudEnabled()) {
            localLessonsFlow.update { current ->
                val idx = current.indexOfFirst { it.topicId == cleanTopicId }
                val updatedList = current.toMutableList()
                if (idx < 0) {
                    updatedList.add(
                        LessonProgress(
                            id = cleanTopicId,
                            topicId = cleanTopicId,
                            branchId = cleanBranchId,
                            phaseNumber = phaseNumber.coerceIn(1, 10).toLong(),
                            status = status.name,
                            accuracyPercent = accuracyPercent.coerceIn(0, 100).toLong(),
                            attempts = 1L
                        )
                    )
                } else {
                    val prev = updatedList[idx]
                    val finalStatus = if (prev.status == LessonStatus.COMPLETED.name) LessonStatus.COMPLETED.name else status.name
                    updatedList[idx] = prev.copy(
                        status = finalStatus,
                        accuracyPercent = maxOf(prev.accuracyPercent, accuracyPercent.coerceIn(0, 100).toLong()),
                        attempts = (prev.attempts + 1L).coerceAtMost(10000L)
                    )
                }
                saveLocalLessons(updatedList)
                updatedList
            }
            return Result.success(Unit)
        }

        val firestore = db!!
        val path = "users/$userId/lessonProgress/$cleanTopicId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = firestore.collection("users").document(uid)
                .collection("lessonProgress").document(cleanTopicId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "topicId" to cleanTopicId,
                    "branchId" to cleanBranchId,
                    "phaseNumber" to phaseNumber.coerceIn(1, 10).toLong(),
                    "status" to status.name,
                    "accuracyPercent" to accuracyPercent.coerceIn(0, 100).toLong(),
                    "attempts" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val prevAcc = existing.getLong("accuracyPercent") ?: 0L
                val prevAttempts = existing.getLong("attempts") ?: 0L
                val prevStatus = existing.getString("status")
                val finalStatus = if (prevStatus == LessonStatus.COMPLETED.name) LessonStatus.COMPLETED.name else status.name
                val payload = mapOf(
                    "status" to finalStatus,
                    "accuracyPercent" to maxOf(prevAcc, accuracyPercent.coerceIn(0, 100).toLong()),
                    "attempts" to (prevAttempts + 1L).coerceAtMost(10000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordPuzzleAttempt(
        userId: String,
        puzzleId: String,
        theme: String,
        difficulty: Int,
        solved: Boolean,
        timeTakenMs: Long,
        hintsUsed: Int
    ): Result<Unit> {
        val safePuzzleId = puzzleId.trim().take(100).ifBlank { "puzzle" }
        val safeTheme = theme.trim().take(60).ifBlank { "Tactics" }
        if (!isCloudEnabled()) {
            localAttemptsFlow.update { current ->
                val entry = PuzzleAttempt(
                    id = UUID.randomUUID().toString(),
                    puzzleId = safePuzzleId,
                    theme = safeTheme,
                    difficulty = difficulty.coerceIn(1, 5).toLong(),
                    solved = solved,
                    timeTakenMs = timeTakenMs.coerceIn(0L, 3600000L),
                    hintsUsed = hintsUsed.coerceIn(0, 10).toLong(),
                    createdAt = Timestamp.now()
                )
                val updated = (listOf(entry) + current).take(50)
                saveLocalAttempts(updated)
                updated
            }
            return Result.success(Unit)
        }

        val firestore = db!!
        val path = "users/$userId/puzzleAttempts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = firestore.collection("users").document(uid)
                .collection("puzzleAttempts").document()
            val payload = mapOf(
                "puzzleId" to safePuzzleId,
                "theme" to safeTheme,
                "difficulty" to difficulty.coerceIn(1, 5).toLong(),
                "solved" to solved,
                "timeTakenMs" to timeTakenMs.coerceIn(0L, 3600000L),
                "hintsUsed" to hintsUsed.coerceIn(0, 10).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCompletedGame(
        userId: String,
        pgn: String,
        initialFen: String,
        playerColor: String,
        aiStyle: String,
        aiElo: Int,
        result: String,
        terminationReason: String,
        accuracyPercent: Int,
        blunderCount: Int,
        mistakeCount: Int,
        inaccuracyCount: Int,
        analysisSummary: String
    ): Result<String> {
        val safeFen = initialFen.trim().take(200).let {
            if (it.length >= 10) it else "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        }
        val safeColor = if (playerColor == "BLACK") "BLACK" else "WHITE"
        val safeStyle = if (aiStyle in listOf("AGGRESSIVE", "DEFENSIVE", "POSITIONAL", "TACTICAL", "ANALYSIS")) {
            aiStyle
        } else {
            "POSITIONAL"
        }
        val safeResult = if (result in listOf("1-0", "0-1", "1/2-1/2", "*")) result else "*"
        val safeReason = terminationReason.trim().take(80).ifBlank { "Completed" }

        if (!isCloudEnabled()) {
            val id = UUID.randomUUID().toString()
            localGamesFlow.update { current ->
                val entry = SavedGame(
                    id = id,
                    pgn = pgn.take(30000),
                    initialFen = safeFen,
                    playerColor = safeColor,
                    aiStyle = safeStyle,
                    aiElo = aiElo.coerceIn(400, 2600).toLong(),
                    result = safeResult,
                    terminationReason = safeReason,
                    accuracyPercent = accuracyPercent.coerceIn(0, 100).toLong(),
                    blunderCount = blunderCount.coerceIn(0, 200).toLong(),
                    mistakeCount = mistakeCount.coerceIn(0, 200).toLong(),
                    inaccuracyCount = inaccuracyCount.coerceIn(0, 200).toLong(),
                    analysisSummary = analysisSummary.take(4000),
                    createdAt = Timestamp.now()
                )
                val updated = (listOf(entry) + current).take(30)
                saveLocalGames(updated)
                updated
            }
            return Result.success(id)
        }

        val firestore = db!!
        val path = "users/$userId/games"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = firestore.collection("users").document(uid).collection("games").document()
            val payload = mapOf(
                "pgn" to pgn.take(30000),
                "initialFen" to safeFen,
                "playerColor" to safeColor,
                "aiStyle" to safeStyle,
                "aiElo" to aiElo.coerceIn(400, 2600).toLong(),
                "result" to safeResult,
                "terminationReason" to safeReason,
                "accuracyPercent" to accuracyPercent.coerceIn(0, 100).toLong(),
                "blunderCount" to blunderCount.coerceIn(0, 200).toLong(),
                "mistakeCount" to mistakeCount.coerceIn(0, 200).toLong(),
                "inaccuracyCount" to inaccuracyCount.coerceIn(0, 200).toLong(),
                "analysisSummary" to analysisSummary.take(4000),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSavedGameAnalysis(
        userId: String,
        gameId: String,
        accuracyPercent: Int,
        blunderCount: Int,
        mistakeCount: Int,
        inaccuracyCount: Int,
        analysisSummary: String
    ): Result<Unit> {
        if (gameId.isBlank()) return Result.failure(IllegalArgumentException("Blank game ID"))
        if (!isCloudEnabled()) {
            localGamesFlow.update { current ->
                val updated = current.map { g ->
                    if (g.id == gameId) {
                        g.copy(
                            accuracyPercent = accuracyPercent.coerceIn(0, 100).toLong(),
                            blunderCount = blunderCount.coerceIn(0, 200).toLong(),
                            mistakeCount = mistakeCount.coerceIn(0, 200).toLong(),
                            inaccuracyCount = inaccuracyCount.coerceIn(0, 200).toLong(),
                            analysisSummary = analysisSummary.take(4000)
                        )
                    } else g
                }
                saveLocalGames(updated)
                updated
            }
            return Result.success(Unit)
        }

        val firestore = db!!
        val path = "users/$userId/games/$gameId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val payload = mapOf(
                "accuracyPercent" to accuracyPercent.coerceIn(0, 100).toLong(),
                "blunderCount" to blunderCount.coerceIn(0, 200).toLong(),
                "mistakeCount" to mistakeCount.coerceIn(0, 200).toLong(),
                "inaccuracyCount" to inaccuracyCount.coerceIn(0, 200).toLong(),
                "analysisSummary" to analysisSummary.take(4000)
            )
            firestore.collection("users").document(uid).collection("games").document(gameId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun applyUpdatesToLocalProfile(base: UserProfile, updates: Map<String, Any>): UserProfile {
        var next = base
        updates.forEach { (key, value) ->
            when (key) {
                "displayName" -> if (value is String) next = next.copy(displayName = value)
                "chessLevel" -> if (value is String) next = next.copy(chessLevel = value)
                "puzzleRating" -> if (value is Number) next = next.copy(puzzleRating = value.toLong())
                "puzzleStreak" -> if (value is Number) next = next.copy(puzzleStreak = value.toLong())
                "bestPuzzleStreak" -> if (value is Number) next = next.copy(bestPuzzleStreak = value.toLong())
                "dailyTargetMinutes" -> if (value is Number) next = next.copy(dailyTargetMinutes = value.toLong())
                "todayMinutes" -> if (value is Number) next = next.copy(todayMinutes = value.toLong())
                "learningStreakDays" -> if (value is Number) next = next.copy(learningStreakDays = value.toLong())
                "totalTrainingMinutes" -> if (value is Number) next = next.copy(totalTrainingMinutes = value.toLong())
                "aiDifficultyTier" -> if (value is Number) next = next.copy(aiDifficultyTier = value.toLong())
                "preferredAiProvider" -> if (value is String) next = next.copy(preferredAiProvider = value)
                "preferredBoardTheme" -> if (value is String) next = next.copy(preferredBoardTheme = value)
                "gamesPlayed" -> if (value is Number) next = next.copy(gamesPlayed = value.toLong())
                "wins" -> if (value is Number) next = next.copy(wins = value.toLong())
                "losses" -> if (value is Number) next = next.copy(losses = value.toLong())
                "draws" -> if (value is Number) next = next.copy(draws = value.toLong())
                "puzzlesSolved" -> if (value is Number) next = next.copy(puzzlesSolved = value.toLong())
                "puzzlesAttempted" -> if (value is Number) next = next.copy(puzzlesAttempted = value.toLong())
                "checkmatesSolved" -> if (value is Number) next = next.copy(checkmatesSolved = value.toLong())
                "checkmatesAttempted" -> if (value is Number) next = next.copy(checkmatesAttempted = value.toLong())
                "endgamesCompleted" -> if (value is Number) next = next.copy(endgamesCompleted = value.toLong())
                "calculationExercisesCompleted" -> if (value is Number) next = next.copy(calculationExercisesCompleted = value.toLong())
                "weakTacticalThemes" -> if (value is List<*>) next = next.copy(weakTacticalThemes = value.filterIsInstance<String>())
                "masteredTacticalThemes" -> if (value is List<*>) next = next.copy(masteredTacticalThemes = value.filterIsInstance<String>())
                "commonMistakes" -> if (value is List<*>) next = next.copy(commonMistakes = value.filterIsInstance<String>())
            }
        }
        return next
    }

    private fun loadLocalProfile(): UserProfile? {
        val raw = prefs?.getString("profile_json", null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            UserProfile(
                userId = o.optString("userId", "local_student"),
                displayName = o.optString("displayName", "Academy Student"),
                chessLevel = o.optString("chessLevel", "Tactical Strategist"),
                puzzleRating = o.optLong("puzzleRating", 1200L),
                puzzleStreak = o.optLong("puzzleStreak", 0L),
                bestPuzzleStreak = o.optLong("bestPuzzleStreak", 0L),
                dailyTargetMinutes = o.optLong("dailyTargetMinutes", 20L),
                todayMinutes = o.optLong("todayMinutes", 0L),
                learningStreakDays = o.optLong("learningStreakDays", 1L),
                totalTrainingMinutes = o.optLong("totalTrainingMinutes", 0L),
                aiDifficultyTier = o.optLong("aiDifficultyTier", 2L),
                preferredAiProvider = o.optString("preferredAiProvider", AiCoachProvider.GEMINI.name),
                preferredBoardTheme = o.optString("preferredBoardTheme", "OBSIDIAN_GOLD"),
                gamesPlayed = o.optLong("gamesPlayed", 0L),
                wins = o.optLong("wins", 0L),
                losses = o.optLong("losses", 0L),
                draws = o.optLong("draws", 0L),
                puzzlesSolved = o.optLong("puzzlesSolved", 0L),
                puzzlesAttempted = o.optLong("puzzlesAttempted", 0L),
                checkmatesSolved = o.optLong("checkmatesSolved", 0L),
                checkmatesAttempted = o.optLong("checkmatesAttempted", 0L),
                endgamesCompleted = o.optLong("endgamesCompleted", 0L),
                calculationExercisesCompleted = o.optLong("calculationExercisesCompleted", 0L),
                weakTacticalThemes = jsonArrayToStrings(o.optJSONArray("weakTacticalThemes")).ifEmpty { listOf("Zwischenzug", "Deflection") },
                masteredTacticalThemes = jsonArrayToStrings(o.optJSONArray("masteredTacticalThemes")),
                commonMistakes = jsonArrayToStrings(o.optJSONArray("commonMistakes")).ifEmpty { listOf("Check opponent threats before candidate moves") }
            )
        }.getOrNull()
    }

    private fun saveLocalProfile(p: UserProfile) {
        prefs ?: return
        val o = JSONObject().apply {
            put("userId", p.userId)
            put("displayName", p.displayName)
            put("chessLevel", p.chessLevel)
            put("puzzleRating", p.puzzleRating)
            put("puzzleStreak", p.puzzleStreak)
            put("bestPuzzleStreak", p.bestPuzzleStreak)
            put("dailyTargetMinutes", p.dailyTargetMinutes)
            put("todayMinutes", p.todayMinutes)
            put("learningStreakDays", p.learningStreakDays)
            put("totalTrainingMinutes", p.totalTrainingMinutes)
            put("aiDifficultyTier", p.aiDifficultyTier)
            put("preferredAiProvider", p.preferredAiProvider)
            put("preferredBoardTheme", p.preferredBoardTheme)
            put("gamesPlayed", p.gamesPlayed)
            put("wins", p.wins)
            put("losses", p.losses)
            put("draws", p.draws)
            put("puzzlesSolved", p.puzzlesSolved)
            put("puzzlesAttempted", p.puzzlesAttempted)
            put("checkmatesSolved", p.checkmatesSolved)
            put("checkmatesAttempted", p.checkmatesAttempted)
            put("endgamesCompleted", p.endgamesCompleted)
            put("calculationExercisesCompleted", p.calculationExercisesCompleted)
            put("weakTacticalThemes", JSONArray(p.weakTacticalThemes))
            put("masteredTacticalThemes", JSONArray(p.masteredTacticalThemes))
            put("commonMistakes", JSONArray(p.commonMistakes))
        }
        prefs.edit().putString("profile_json", o.toString()).apply()
    }

    private fun loadLocalLessons(): List<LessonProgress> {
        val raw = prefs?.getString("lessons_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                LessonProgress(
                    id = o.optString("id"),
                    topicId = o.optString("topicId"),
                    branchId = o.optString("branchId"),
                    phaseNumber = o.optLong("phaseNumber", 1L),
                    status = o.optString("status", LessonStatus.IN_PROGRESS.name),
                    accuracyPercent = o.optLong("accuracyPercent", 0L),
                    attempts = o.optLong("attempts", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveLocalLessons(items: List<LessonProgress>) {
        prefs ?: return
        val arr = JSONArray()
        items.forEach { lp ->
            arr.put(JSONObject().apply {
                put("id", lp.id)
                put("topicId", lp.topicId)
                put("branchId", lp.branchId)
                put("phaseNumber", lp.phaseNumber)
                put("status", lp.status)
                put("accuracyPercent", lp.accuracyPercent)
                put("attempts", lp.attempts)
            })
        }
        prefs.edit().putString("lessons_json", arr.toString()).apply()
    }

    private fun loadLocalAttempts(): List<PuzzleAttempt> {
        val raw = prefs?.getString("attempts_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                PuzzleAttempt(
                    id = o.optString("id"),
                    puzzleId = o.optString("puzzleId"),
                    theme = o.optString("theme"),
                    difficulty = o.optLong("difficulty", 1L),
                    solved = o.optBoolean("solved", false),
                    timeTakenMs = o.optLong("timeTakenMs", 0L),
                    hintsUsed = o.optLong("hintsUsed", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveLocalAttempts(items: List<PuzzleAttempt>) {
        prefs ?: return
        val arr = JSONArray()
        items.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("puzzleId", a.puzzleId)
                put("theme", a.theme)
                put("difficulty", a.difficulty)
                put("solved", a.solved)
                put("timeTakenMs", a.timeTakenMs)
                put("hintsUsed", a.hintsUsed)
            })
        }
        prefs.edit().putString("attempts_json", arr.toString()).apply()
    }

    private fun loadLocalGames(): List<SavedGame> {
        val raw = prefs?.getString("games_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SavedGame(
                    id = o.optString("id"),
                    pgn = o.optString("pgn"),
                    initialFen = o.optString("initialFen"),
                    playerColor = o.optString("playerColor", "WHITE"),
                    aiStyle = o.optString("aiStyle", "POSITIONAL"),
                    aiElo = o.optLong("aiElo", 1200L),
                    result = o.optString("result", "*"),
                    terminationReason = o.optString("terminationReason", "Completed"),
                    accuracyPercent = o.optLong("accuracyPercent", 0L),
                    blunderCount = o.optLong("blunderCount", 0L),
                    mistakeCount = o.optLong("mistakeCount", 0L),
                    inaccuracyCount = o.optLong("inaccuracyCount", 0L),
                    analysisSummary = o.optString("analysisSummary")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveLocalGames(items: List<SavedGame>) {
        prefs ?: return
        val arr = JSONArray()
        items.forEach { g ->
            arr.put(JSONObject().apply {
                put("id", g.id)
                put("pgn", g.pgn)
                put("initialFen", g.initialFen)
                put("playerColor", g.playerColor)
                put("aiStyle", g.aiStyle)
                put("aiElo", g.aiElo)
                put("result", g.result)
                put("terminationReason", g.terminationReason)
                put("accuracyPercent", g.accuracyPercent)
                put("blunderCount", g.blunderCount)
                put("mistakeCount", g.mistakeCount)
                put("inaccuracyCount", g.inaccuracyCount)
                put("analysisSummary", g.analysisSummary)
            })
        }
        prefs.edit().putString("games_json", arr.toString()).apply()
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { idx -> arr.optString(idx).takeIf { it.isNotBlank() } }
    }
}
