package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    suspend fun ensureUserProfileExists(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName?.trim()?.take(80)?.ifBlank { "Academy Student" } ?: "Academy Student"
                val initial = UserProfile(userId = uid, displayName = safeName)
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

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId/lessonProgress"
        emitAll(
            db.collection("users").document(userId).collection("lessonProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePuzzleAttempts(userId: String): Flow<List<PuzzleAttempt>> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId/puzzleAttempts"
        emitAll(
            db.collection("users").document(userId).collection("puzzleAttempts")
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
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedGames(userId: String): Flow<List<SavedGame>> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId/games"
        emitAll(
            db.collection("users").document(userId).collection("games")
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
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeUpdates = updates.toMutableMap()
            safeUpdates["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(uid).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertLessonProgress(
        userId: String,
        topicId: String,
        branchId: String,
        phaseNumber: Int,
        status: LessonStatus,
        accuracyPercent: Int
    ): Result<Unit> {
        val cleanTopicId = topicId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val path = "users/$userId/lessonProgress/$cleanTopicId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid)
                .collection("lessonProgress").document(cleanTopicId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "topicId" to cleanTopicId,
                    "branchId" to branchId.take(50),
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
        val path = "users/$userId/puzzleAttempts"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid)
                .collection("puzzleAttempts").document()
            val payload = mapOf(
                "puzzleId" to puzzleId.take(100),
                "theme" to theme.take(60),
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
        val path = "users/$userId/games"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("games").document()
            val payload = mapOf(
                "pgn" to pgn.take(30000),
                "initialFen" to initialFen.take(200),
                "playerColor" to if (playerColor == "BLACK") "BLACK" else "WHITE",
                "aiStyle" to aiStyle.take(20),
                "aiElo" to aiElo.coerceIn(400, 2600).toLong(),
                "result" to result.take(10),
                "terminationReason" to terminationReason.take(80).ifBlank { "Completed" },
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
}
