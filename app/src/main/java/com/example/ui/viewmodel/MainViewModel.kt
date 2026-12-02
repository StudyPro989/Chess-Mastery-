package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.curriculum.CheckmatePatternEntry
import com.example.curriculum.EndgameAndCoachData
import com.example.curriculum.EndgameLessonEntry
import com.example.curriculum.KnowledgeConcept
import com.example.curriculum.MindMapTopic
import com.example.curriculum.OpeningEntry
import com.example.curriculum.TacticalPuzzleEntry
import com.example.curriculum.TacticsAndCheckmatesData
import com.example.data.AcademyRepository
import com.example.data.AiCoachProvider
import com.example.data.AiCoachService
import com.example.data.LessonProgress
import com.example.data.LessonStatus
import com.example.data.PuzzleAttempt
import com.example.data.SavedGame
import com.example.data.UserProfile
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChessBoardTheme
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

data class AcademyUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val lessonProgress: Map<String, LessonProgress> = emptyMap(),
    val puzzleAttempts: List<PuzzleAttempt> = emptyList(),
    val savedGames: List<SavedGame> = emptyList(),
    val boardTheme: ChessBoardTheme = ChessBoardTheme.OBSIDIAN_GOLD,
    val boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM,
    val aiProvider: AiCoachProvider = AiCoachProvider.GEMINI,
    val groqConfigured: Boolean = false,
    val geminiConfigured: Boolean = true,
    val selectedGroqModel: String = "llama-3.3-70b-versatile",
    val selectedGeminiModel: String = "gemini-2.5-flash",
    val loadedGroqModels: List<String> = emptyList(),
    val loadedGeminiModels: List<String> = emptyList(),
    val isLoadingGroqModels: Boolean = false,
    val isLoadingGeminiModels: Boolean = false,
    val modelLoadMessage: String? = null,
    val errorMessage: String? = null,
    val statusBanner: String? = null
) {
    val openingCompletionRatio: Float
        get() {
            val openingTopics = EndgameAndCoachData.mindMapBranches
                .firstOrNull { it.id == "OPENING_MASTERY" }?.topics.orEmpty()
            if (openingTopics.isEmpty()) return 0f
            val done = openingTopics.count { lessonProgress[it.id]?.resolvedStatus() == LessonStatus.COMPLETED }
            return done.toFloat() / openingTopics.size.toFloat()
        }

    val endgameCompletionRatio: Float
        get() {
            val endTopics = EndgameAndCoachData.mindMapBranches
                .firstOrNull { it.id == "ENDGAME_MASTERY" }?.topics.orEmpty()
            if (endTopics.isEmpty()) return 0f
            val done = endTopics.count { lessonProgress[it.id]?.resolvedStatus() == LessonStatus.COMPLETED }
            return done.toFloat() / endTopics.size.toFloat()
        }

    val allTopics: List<MindMapTopic>
        get() = EndgameAndCoachData.mindMapBranches.flatMap { it.topics }

    val recommendedNextTopic: MindMapTopic
        get() {
            val weakTheme = profile.weakTacticalThemes.firstOrNull()?.lowercase()
            if (!weakTheme.isNullOrBlank()) {
                val matchingWeak = allTopics.firstOrNull { topic ->
                    lessonProgress[topic.id]?.resolvedStatus() != LessonStatus.COMPLETED &&
                        (topic.title.lowercase().contains(weakTheme) || topic.summary.lowercase().contains(weakTheme))
                }
                if (matchingWeak != null) return matchingWeak
            }
            return allTopics
                .sortedBy { it.phaseNumber }
                .firstOrNull { lessonProgress[it.id]?.resolvedStatus() != LessonStatus.COMPLETED }
                ?: allTopics.first()
        }

    val dailyImprovementSummary: Pair<String, String>
        get() {
            val improved = buildString {
                if (profile.puzzlesSolved > 0) {
                    append("You have solved ${profile.puzzlesSolved} tactical exercises (${profile.puzzleStreak} current streak)")
                } else {
                    append("Your Phase 1 fundamentals and Think-Before-You-Move trainer are active")
                }
                val mastered = profile.masteredTacticalThemes.take(2)
                if (mastered.isNotEmpty()) {
                    append(" with strong recognition in ${mastered.joinToString(" & ")}.")
                } else {
                    append(".")
                }
            }
            val attention = buildString {
                val weak = profile.weakTacticalThemes.take(2)
                if (weak.isNotEmpty()) {
                    append("Focus next on ${weak.joinToString(" & ")} patterns")
                } else {
                    append("Keep scanning opponent threats before choosing candidate moves")
                }
                val recentMistake = profile.commonMistakes.firstOrNull()
                if (!recentMistake.isNullOrBlank()) {
                    append(" — Coach note: $recentMistake.")
                } else {
                    append(".")
                }
            }
            return improved to attention
        }
}

class MainViewModel(
    private val userId: String,
    private val displayName: String?,
    private val repository: AcademyRepository,
    val aiCoachService: AiCoachService
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AcademyUiState(
            boardSizePreset = BoardSizePreset.fromStored(aiCoachService.getBoardSizePresetName()),
            groqConfigured = aiCoachService.isGroqConfigured(),
            geminiConfigured = aiCoachService.isGeminiAvailable(),
            selectedGroqModel = aiCoachService.getSelectedGroqModel(),
            selectedGeminiModel = aiCoachService.getSelectedGeminiModel(),
            loadedGroqModels = aiCoachService.getLoadedGroqModels(),
            loadedGeminiModels = aiCoachService.getLoadedGeminiModels()
        )
    )
    val uiState: StateFlow<AcademyUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        bootstrapAndObserve()
    }

    fun retryCloudSync() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        bootstrapAndObserve()
    }

    private fun unwrapFirestoreErrorMessage(error: Throwable, fallback: String): String {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: error
        return root.localizedMessage ?: root.message ?: fallback
    }

    private fun bootstrapAndObserve() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            var bootstrapError: String? = null
            repository.ensureUserProfileExists(userId, displayName).onFailure { err ->
                bootstrapError = err.localizedMessage ?: "Failed to initialize cloud profile."
                _uiState.update { it.copy(errorMessage = bootstrapError) }
            }

            val profileFlow = repository.observeUserProfile(userId)
                .map<UserProfile?, Pair<UserProfile?, String?>> { it to null }
                .catch { error ->
                    val msg = unwrapFirestoreErrorMessage(error, "Failed to sync profile.")
                    emit(_uiState.value.profile to msg)
                }

            val lessonsFlow = repository.observeLessonProgress(userId)
                .map<List<LessonProgress>, Pair<List<LessonProgress>, String?>> { it to null }
                .catch { error ->
                    val msg = unwrapFirestoreErrorMessage(error, "Failed to sync lesson progress.")
                    emit(_uiState.value.lessonProgress.values.toList() to msg)
                }

            val attemptsFlow = repository.observePuzzleAttempts(userId)
                .map<List<PuzzleAttempt>, Pair<List<PuzzleAttempt>, String?>> { it to null }
                .catch { error ->
                    val msg = unwrapFirestoreErrorMessage(error, "Failed to sync puzzle attempts.")
                    emit(_uiState.value.puzzleAttempts to msg)
                }

            val gamesFlow = repository.observeSavedGames(userId)
                .map<List<SavedGame>, Pair<List<SavedGame>, String?>> { it to null }
                .catch { error ->
                    val msg = unwrapFirestoreErrorMessage(error, "Failed to sync saved games.")
                    emit(_uiState.value.savedGames to msg)
                }

            combine(profileFlow, lessonsFlow, attemptsFlow, gamesFlow) { profRes, lesRes, attRes, gameRes ->
                val profile = profRes.first
                val resolvedProfile = profile ?: UserProfile(
                    userId = userId,
                    displayName = displayName?.takeIf { it.isNotBlank() } ?: "Academy Student"
                )
                val map = lesRes.first.associateBy { it.topicId }
                val streamError = profRes.second ?: lesRes.second ?: attRes.second ?: gameRes.second
                    ?: if (profile == null) bootstrapError else null
                SyncedAcademySnapshot(
                    profile = resolvedProfile,
                    lessonMap = map,
                    attempts = attRes.first,
                    games = gameRes.first,
                    error = streamError
                )
            }
                .catch { error ->
                    val msg = unwrapFirestoreErrorMessage(error, "Failed to sync academy profile.")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = msg
                        )
                    }
                }
                .collect { snap ->
                    if (snap.error == null) {
                        bootstrapError = null
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = snap.profile,
                            lessonProgress = snap.lessonMap,
                            puzzleAttempts = snap.attempts,
                            savedGames = snap.games,
                            boardTheme = ChessBoardTheme.fromStored(snap.profile.preferredBoardTheme),
                            aiProvider = AiCoachProvider.fromStored(snap.profile.preferredAiProvider),
                            errorMessage = snap.error
                        )
                    }
                }
        }
    }

    private data class SyncedAcademySnapshot(
        val profile: UserProfile,
        val lessonMap: Map<String, LessonProgress>,
        val attempts: List<PuzzleAttempt>,
        val games: List<SavedGame>,
        val error: String?
    )

    fun topicStatus(topic: MindMapTopic): LessonStatus {
        val state = _uiState.value
        val stored = state.lessonProgress[topic.id]?.resolvedStatus()
        if (stored == LessonStatus.COMPLETED) return LessonStatus.COMPLETED
        if (stored == LessonStatus.IN_PROGRESS) return LessonStatus.IN_PROGRESS

        val completedPhases = state.lessonProgress.values
            .filter { it.resolvedStatus() == LessonStatus.COMPLETED }
            .map { it.phaseNumber.toInt() }
            .maxOrNull() ?: 0
        val unlockedPhase = max(2, completedPhases + 1)
        return if (topic.phaseNumber <= unlockedPhase) LessonStatus.IN_PROGRESS else LessonStatus.LOCKED
    }

    fun setBoardTheme(theme: ChessBoardTheme) {
        _uiState.update { it.copy(boardTheme = theme) }
        viewModelScope.launch {
            repository.updateProfileFields(userId, mapOf("preferredBoardTheme" to theme.name))
                .onFailure { err -> reportSaveError("board theme", err) }
        }
    }

    fun setBoardSizePreset(preset: BoardSizePreset) {
        aiCoachService.setBoardSizePresetName(preset.name)
        _uiState.update { it.copy(boardSizePreset = preset) }
    }

    fun cycleBoardSizePreset() {
        setBoardSizePreset(_uiState.value.boardSizePreset.next())
    }

    fun setAiProvider(provider: AiCoachProvider) {
        _uiState.update { it.copy(aiProvider = provider) }
        viewModelScope.launch {
            repository.updateProfileFields(userId, mapOf("preferredAiProvider" to provider.name))
                .onFailure { err -> reportSaveError("AI coach preference", err) }
        }
    }

    fun currentGroqKey(): String = aiCoachService.getGroqApiKey()

    fun currentGeminiKey(): String = aiCoachService.getGeminiApiKey()

    fun saveAiKeys(groqKey: String, geminiKey: String) {
        aiCoachService.saveApiKeys(groqKey, geminiKey)
        _uiState.update {
            it.copy(
                groqConfigured = aiCoachService.isGroqConfigured(),
                geminiConfigured = aiCoachService.isGeminiAvailable(),
                selectedGroqModel = aiCoachService.getSelectedGroqModel(),
                selectedGeminiModel = aiCoachService.getSelectedGeminiModel(),
                statusBanner = "AI coach keys & model settings saved."
            )
        }
    }

    fun selectAiModel(provider: AiCoachProvider, modelId: String) {
        aiCoachService.setSelectedModel(provider, modelId)
        _uiState.update {
            when (provider) {
                AiCoachProvider.GROQ -> it.copy(
                    selectedGroqModel = modelId,
                    modelLoadMessage = "Active Groq model: $modelId"
                )
                AiCoachProvider.GEMINI -> it.copy(
                    selectedGeminiModel = modelId,
                    modelLoadMessage = "Active Gemini model: $modelId"
                )
            }
        }
    }

    fun loadModelsForProvider(provider: AiCoachProvider, apiKeyInput: String? = null) {
        _uiState.update {
            when (provider) {
                AiCoachProvider.GROQ -> it.copy(isLoadingGroqModels = true, modelLoadMessage = null)
                AiCoachProvider.GEMINI -> it.copy(isLoadingGeminiModels = true, modelLoadMessage = null)
            }
        }
        viewModelScope.launch {
            val result = aiCoachService.loadAvailableModels(provider, apiKeyInput)
            result.fold(
                onSuccess = { models ->
                    _uiState.update {
                        when (provider) {
                            AiCoachProvider.GROQ -> it.copy(
                                isLoadingGroqModels = false,
                                loadedGroqModels = models,
                                selectedGroqModel = aiCoachService.getSelectedGroqModel(),
                                modelLoadMessage = "Loaded ${models.size} Groq models."
                            )
                            AiCoachProvider.GEMINI -> it.copy(
                                isLoadingGeminiModels = false,
                                loadedGeminiModels = models,
                                selectedGeminiModel = aiCoachService.getSelectedGeminiModel(),
                                modelLoadMessage = "Loaded ${models.size} Gemini models."
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        when (provider) {
                            AiCoachProvider.GROQ -> it.copy(
                                isLoadingGroqModels = false,
                                modelLoadMessage = err.localizedMessage ?: "Failed to load Groq models."
                            )
                            AiCoachProvider.GEMINI -> it.copy(
                                isLoadingGeminiModels = false,
                                modelLoadMessage = err.localizedMessage ?: "Failed to load Gemini models."
                            )
                        }
                    }
                }
            )
        }
    }

    fun clearModelLoadMessage() {
        _uiState.update { it.copy(modelLoadMessage = null) }
    }

    fun setDailyTargetMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(5, 180).toLong()
        viewModelScope.launch {
            repository.updateProfileFields(userId, mapOf("dailyTargetMinutes" to clamped))
                .onFailure { err -> reportSaveError("daily goal", err) }
        }
    }

    fun completeLessonVerification(
        topicId: String,
        branchId: String,
        phaseNumber: Int,
        accuracyPercent: Int,
        minutesSpent: Int = 3
    ) {
        viewModelScope.launch {
            val lessonResult = repository.upsertLessonProgress(
                userId = userId,
                topicId = topicId,
                branchId = branchId,
                phaseNumber = phaseNumber,
                status = LessonStatus.COMPLETED,
                accuracyPercent = accuracyPercent
            )
            val minsResult = addTrainingMinutes(minutesSpent)
            val err = lessonResult.exceptionOrNull() ?: minsResult.exceptionOrNull()
            if (err != null) {
                reportSaveError("lesson progress", err)
            } else {
                _uiState.update { it.copy(statusBanner = "Topic verified & saved to cloud!") }
            }
        }
    }

    fun recordOpeningMastered(opening: OpeningEntry, accuracyPercent: Int) {
        val targetTopicId = if (opening.side.name == "WHITE") "open_white" else "open_black"
        viewModelScope.launch {
            val r1 = repository.upsertLessonProgress(
                userId = userId,
                topicId = opening.id,
                branchId = "OPENING_MASTERY",
                phaseNumber = 2,
                status = LessonStatus.COMPLETED,
                accuracyPercent = accuracyPercent
            )
            val r2 = repository.upsertLessonProgress(
                userId = userId,
                topicId = targetTopicId,
                branchId = "OPENING_MASTERY",
                phaseNumber = 2,
                status = LessonStatus.COMPLETED,
                accuracyPercent = accuracyPercent
            )
            val r3 = addTrainingMinutes(4)
            val err = r1.exceptionOrNull() ?: r2.exceptionOrNull() ?: r3.exceptionOrNull()
            if (err != null) {
                reportSaveError("opening progress", err)
            } else {
                _uiState.update { it.copy(statusBanner = "${opening.name} verified & saved!") }
            }
        }
    }

    fun recordTacticalPuzzleResult(
        puzzle: TacticalPuzzleEntry,
        solved: Boolean,
        timeTakenMs: Long,
        hintsUsed: Int
    ) {
        viewModelScope.launch {
            val attemptRes = repository.recordPuzzleAttempt(
                userId = userId,
                puzzleId = puzzle.id,
                theme = puzzle.theme,
                difficulty = puzzle.difficulty,
                solved = solved,
                timeTakenMs = timeTakenMs,
                hintsUsed = hintsUsed
            )
            val profile = _uiState.value.profile
            val kFactor = 28.0
            val expected = 1.0 / (1.0 + Math.pow(10.0, (puzzle.ratingEstimate - profile.puzzleRating) / 400.0))
            val actual = if (solved && hintsUsed == 0) 1.0 else if (solved) 0.6 else 0.0
            val newRating = (profile.puzzleRating + (kFactor * (actual - expected)).roundToInt())
                .coerceIn(400L, 2800L)
            val newStreak = if (solved) profile.puzzleStreak + 1 else 0L
            val newBest = max(profile.bestPuzzleStreak, newStreak)

            val weak = profile.weakTacticalThemes.toMutableList()
            val mastered = profile.masteredTacticalThemes.toMutableList()
            if (solved && hintsUsed == 0) {
                weak.remove(puzzle.theme)
                if (!mastered.contains(puzzle.theme)) mastered.add(0, puzzle.theme)
            } else if (!solved) {
                mastered.remove(puzzle.theme)
                if (!weak.contains(puzzle.theme)) weak.add(0, puzzle.theme)
            }

            val minutesEarned = max(1L, (timeTakenMs / 60000L) + 1L)
            val updates = mapOf(
                "puzzleRating" to newRating,
                "puzzleStreak" to newStreak,
                "bestPuzzleStreak" to newBest,
                "puzzlesAttempted" to (profile.puzzlesAttempted + 1L),
                "puzzlesSolved" to (profile.puzzlesSolved + if (solved) 1L else 0L),
                "weakTacticalThemes" to weak.take(8),
                "masteredTacticalThemes" to mastered.take(8),
                "todayMinutes" to (profile.todayMinutes + minutesEarned),
                "totalTrainingMinutes" to (profile.totalTrainingMinutes + minutesEarned),
                "chessLevel" to deriveLevelLabel(newRating, _uiState.value.lessonProgress.size)
            )
            val profileRes = repository.updateProfileFields(userId, updates)

            val lessonRes = if (solved) {
                val topicId = when (puzzle.theme) {
                    "Fork" -> "tac_forks"
                    "Pin", "Skewer" -> "tac_pins"
                    "Discovered Attack", "Double Attack" -> "tac_discovered"
                    "Deflection", "Attraction" -> "tac_deflection"
                    "Removing the Defender" -> "tac_remover"
                    else -> "tac_zwischenzug"
                }
                val phase = if (topicId == "tac_zwischenzug") 5 else 3
                repository.upsertLessonProgress(
                    userId = userId,
                    topicId = topicId,
                    branchId = "TACTICAL_CALCULATION",
                    phaseNumber = phase,
                    status = LessonStatus.COMPLETED,
                    accuracyPercent = if (hintsUsed == 0) 100 else 80
                )
            } else {
                Result.success(Unit)
            }

            val err = attemptRes.exceptionOrNull() ?: profileRes.exceptionOrNull() ?: lessonRes.exceptionOrNull()
            if (err != null) {
                reportSaveError("puzzle result", err)
            }
        }
    }

    fun recordCheckmateResult(pattern: CheckmatePatternEntry, solved: Boolean) {
        viewModelScope.launch {
            val profile = _uiState.value.profile
            val profileRes = repository.updateProfileFields(
                userId,
                mapOf(
                    "checkmatesAttempted" to (profile.checkmatesAttempted + 1L),
                    "checkmatesSolved" to (profile.checkmatesSolved + if (solved) 1L else 0L),
                    "todayMinutes" to (profile.todayMinutes + 2L),
                    "totalTrainingMinutes" to (profile.totalTrainingMinutes + 2L)
                )
            )
            val lessonRes = if (solved) {
                val topicId = when (pattern.id) {
                    "mate_back_rank", "mate_scholars", "mate_defend_threat" -> "cm_back_rank"
                    "mate_anastasia", "mate_arabian" -> "cm_anastasia"
                    "mate_smothered", "mate_boden", "mate_epaulette" -> "cm_smothered"
                    else -> "cm_basic"
                }
                repository.upsertLessonProgress(
                    userId = userId,
                    topicId = topicId,
                    branchId = "CHECKMATE_TECHNIQUES",
                    phaseNumber = 6,
                    status = LessonStatus.COMPLETED,
                    accuracyPercent = 100
                )
            } else {
                Result.success(Unit)
            }
            val err = profileRes.exceptionOrNull() ?: lessonRes.exceptionOrNull()
            if (err != null) {
                reportSaveError("checkmate drill", err)
            }
        }
    }

    fun recordEndgameCompleted(lesson: EndgameLessonEntry) {
        viewModelScope.launch {
            val profile = _uiState.value.profile
            val profileRes = repository.updateProfileFields(
                userId,
                mapOf(
                    "endgamesCompleted" to (profile.endgamesCompleted + 1L),
                    "todayMinutes" to (profile.todayMinutes + 3L),
                    "totalTrainingMinutes" to (profile.totalTrainingMinutes + 3L)
                )
            )
            val topicId = when (lesson.category) {
                "King & Pawn" -> "end_kp"
                "Passed Pawns" -> "end_square"
                "Rook Endings" -> "end_rook"
                else -> "end_queen_minor"
            }
            val lessonRes = repository.upsertLessonProgress(
                userId = userId,
                topicId = topicId,
                branchId = "ENDGAME_MASTERY",
                phaseNumber = 7,
                status = LessonStatus.COMPLETED,
                accuracyPercent = 100
            )
            val err = profileRes.exceptionOrNull() ?: lessonRes.exceptionOrNull()
            if (err != null) {
                reportSaveError("endgame progress", err)
            } else {
                _uiState.update { it.copy(statusBanner = "${lesson.title} completed & saved!") }
            }
        }
    }

    fun recordCalculationCompleted(topicId: String = "think_candidates") {
        viewModelScope.launch {
            val profile = _uiState.value.profile
            val profileRes = repository.updateProfileFields(
                userId,
                mapOf(
                    "calculationExercisesCompleted" to (profile.calculationExercisesCompleted + 1L),
                    "todayMinutes" to (profile.todayMinutes + 4L),
                    "totalTrainingMinutes" to (profile.totalTrainingMinutes + 4L)
                )
            )
            val phase = if (topicId == "think_threats") 1 else 5
            val lessonRes = repository.upsertLessonProgress(
                userId = userId,
                topicId = topicId,
                branchId = "CHESS_THINKING",
                phaseNumber = phase,
                status = LessonStatus.COMPLETED,
                accuracyPercent = 95
            )
            val err = profileRes.exceptionOrNull() ?: lessonRes.exceptionOrNull()
            if (err != null) {
                reportSaveError("thinking exercise", err)
            }
        }
    }

    fun recordKnowledgeExerciseCompleted(concept: KnowledgeConcept) {
        viewModelScope.launch {
            val topicId = when (concept.id) {
                "lib_opening_principles" -> "open_principles"
                "lib_center_control" -> "open_center"
                "lib_pawn_structure" -> "pos_pawns"
                "lib_outposts" -> "pos_weak"
                "lib_open_files" -> "pos_files"
                "lib_prophylaxis" -> "pos_prophylaxis"
                else -> "open_principles"
            }
            val branch = if (topicId.startsWith("open_")) "OPENING_MASTERY" else "POSITIONAL_UNDERSTANDING"
            val phase = if (branch == "OPENING_MASTERY") 1 else 4
            val r1 = repository.upsertLessonProgress(userId, topicId, branch, phase, LessonStatus.COMPLETED, 100)
            val r2 = addTrainingMinutes(2)
            val err = r1.exceptionOrNull() ?: r2.exceptionOrNull()
            if (err != null) {
                reportSaveError("concept verification", err)
            }
        }
    }

    fun adaptiveRecommendedPuzzle(): TacticalPuzzleEntry {
        val weak = _uiState.value.profile.weakTacticalThemes
        val all = TacticsAndCheckmatesData.tacticalPuzzles
        return all.firstOrNull { it.theme in weak } ?: all.first()
    }

    private suspend fun addTrainingMinutes(minutes: Int): Result<Unit> {
        val profile = _uiState.value.profile
        return repository.updateProfileFields(
            userId,
            mapOf(
                "todayMinutes" to (profile.todayMinutes + minutes),
                "totalTrainingMinutes" to (profile.totalTrainingMinutes + minutes)
            )
        )
    }

    private fun reportSaveError(actionLabel: String, error: Throwable) {
        _uiState.update {
            it.copy(
                statusBanner = "Could not save $actionLabel to Firebase: ${error.localizedMessage ?: "Check connection & sign-in."}"
            )
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun deriveLevelLabel(rating: Long, completedCount: Int): String = when {
        rating >= 1800 && completedCount >= 18 -> "Master Candidate"
        rating >= 1550 || completedCount >= 12 -> "Advanced Tactician"
        rating >= 1300 || completedCount >= 6 -> "Positional Club Player"
        else -> "Tactical Strategist"
    }

    class Factory(
        private val userId: String,
        private val displayName: String?,
        private val repository: AcademyRepository,
        private val aiCoachService: AiCoachService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MainViewModel(userId, displayName, repository, aiCoachService) as T
    }
}
