package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.chess.AiDifficulty
import com.example.chess.AiStyle
import com.example.chess.AnalyzedMove
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.ChessMoveGenerator
import com.example.chess.ChessSearchEngine
import com.example.chess.GameTermination
import com.example.chess.MoveClassification
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.curriculum.BlackOpeningsData
import com.example.curriculum.WhiteOpeningsData
import com.example.data.AcademyRepository
import com.example.data.AiCoachProvider
import com.example.data.AiCoachService
import com.example.data.LessonStatus
import com.example.data.MoveCoachReview
import com.example.data.SavedGame
import com.example.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

data class PlayUiState(
    val initialFen: String = ChessBoardState.INITIAL_FEN,
    val boardState: ChessBoardState = ChessBoardState.initial(),
    val moveHistory: List<ChessMove> = emptyList(),
    val sanHistory: List<String> = emptyList(),
    val stateSnapshots: List<ChessBoardState> = listOf(ChessBoardState.initial()),
    val playerColor: PieceColor = PieceColor.WHITE,
    val flipped: Boolean = false,
    val vsAiEnabled: Boolean = true,
    val guidedTrainingMode: Boolean = false,
    val aiDifficulty: AiDifficulty = AiDifficulty.INTERMEDIATE,
    val aiStyle: AiStyle = AiStyle.POSITIONAL,
    val isAiThinking: Boolean = false,
    val evalScoreCpWhite: Int = 0,
    val evalMateInMoves: Int? = null,
    val termination: GameTermination = GameTermination.InProgress,
    val guidedWarning: String? = null,
    val pgnStatusMessage: String? = null,
    val gameSaved: Boolean = false,
    // Post-game analysis state
    val isAnalyzingGame: Boolean = false,
    val analyzedMoves: List<AnalyzedMove> = emptyList(),
    val selectedAnalysisPly: Int? = null,
    val coachReviewsByPly: Map<Int, MoveCoachReview> = emptyMap(),
    val isFetchingAiReview: Boolean = false,
    val aiReviewError: String? = null,
    val reviewPly: Int? = null
) {
    val activeSnapshotIndex: Int
        get() = (reviewPly ?: sanHistory.size).coerceIn(0, (stateSnapshots.size - 1).coerceAtLeast(0))

    val displayedPlayBoard: ChessBoardState
        get() = stateSnapshots.getOrElse(activeSnapshotIndex) { boardState }

    val displayedLastMove: ChessMove?
        get() {
            val idx = activeSnapshotIndex
            return if (idx in 1..moveHistory.size) moveHistory[idx - 1] else null
        }

    val isReviewingHistory: Boolean
        get() = reviewPly != null && reviewPly < sanHistory.size

    val detectedOpeningLabel: String
        get() {
            if (sanHistory.isEmpty() || initialFen != ChessBoardState.INITIAL_FEN) return "Standard Starting Position"
            val allOpenings = WhiteOpeningsData.openings + BlackOpeningsData.openings
            var bestName: String? = null
            var bestLen = 0
            for (op in allOpenings) {
                val line = op.moveSteps.map { it.san.trimEnd('+', '#') }
                if (line.size <= sanHistory.size && line.size > bestLen) {
                    val matches = line.indices.all { i -> line[i] == sanHistory[i].trimEnd('+', '#') }
                    if (matches) {
                        bestLen = line.size
                        bestName = "${op.name} (${op.eco})"
                    }
                }
            }
            if (bestName != null) return bestName
            val first = sanHistory.firstOrNull()?.trimEnd('+', '#')
            val second = sanHistory.getOrNull(1)?.trimEnd('+', '#')
            return when {
                first == "e4" && second == "c5" -> "Sicilian Defense (B20)"
                first == "e4" && second == "e6" -> "French Defense (C00)"
                first == "e4" && second == "c6" -> "Caro-Kann Defense (B10)"
                first == "e4" && second == "d5" -> "Scandinavian Defense (B01)"
                first == "e4" && second == "e5" -> "King's Pawn Game (C20)"
                first == "d4" && second == "d5" -> "Queen's Pawn Game (D00)"
                first == "d4" && second == "Nf6" -> "Indian Defense (A45)"
                first == "e4" -> "King's Pawn Opening"
                first == "d4" -> "Queen's Pawn Opening"
                first == "c4" -> "English Opening (A10)"
                first == "Nf3" -> "Réti / King's Indian Attack"
                else -> "Custom Opening Line"
            }
        }

    val lastMove: ChessMove? get() = moveHistory.lastOrNull()

    val selectedAnalyzedMove: AnalyzedMove?
        get() = selectedAnalysisPly?.let { ply -> analyzedMoves.firstOrNull { it.plyIndex == ply } }

    val analysisAccuracyWhite: Int
        get() = computeAccuracy(analyzedMoves.filter { it.mover == PieceColor.WHITE })

    val analysisAccuracyBlack: Int
        get() = computeAccuracy(analyzedMoves.filter { it.mover == PieceColor.BLACK })

    val turningPoints: List<AnalyzedMove>
        get() = analyzedMoves.filter {
            it.classification == MoveClassification.BLUNDER ||
                it.classification == MoveClassification.MISTAKE ||
                it.classification == MoveClassification.MISSED_OPPORTUNITY
        }

    fun exportCurrentPgn(): String = PgnCodec.exportPgn(
        sanMoves = sanHistory,
        initialFen = initialFen,
        headers = mapOf(
            "White" to if (!vsAiEnabled || playerColor == PieceColor.WHITE) "Student" else "Coach Bot (${aiStyle.displayName})",
            "Black" to if (!vsAiEnabled || playerColor == PieceColor.BLACK) "Student" else "Coach Bot (${aiStyle.displayName})"
        ),
        result = termination.resultString()
    )

    private fun computeAccuracy(moves: List<AnalyzedMove>): Int {
        if (moves.isEmpty()) return 100
        val avgLoss = moves.map { it.centipawnLoss.coerceAtMost(400) }.average()
        return (100.0 - (avgLoss / 3.5)).roundToInt().coerceIn(25, 100)
    }
}

class PlayViewModel(
    private val userId: String,
    private val repository: AcademyRepository,
    private val aiCoachService: AiCoachService
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayUiState())
    val uiState: StateFlow<PlayUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null

    fun newGame(
        playerColor: PieceColor = _uiState.value.playerColor,
        vsAi: Boolean = _uiState.value.vsAiEnabled,
        guided: Boolean = _uiState.value.guidedTrainingMode,
        difficulty: AiDifficulty = _uiState.value.aiDifficulty,
        style: AiStyle = _uiState.value.aiStyle,
        startFen: String = ChessBoardState.INITIAL_FEN
    ) {
        aiJob?.cancel()
        val initial = ChessBoardState.fromFen(startFen)
        _uiState.value = PlayUiState(
            initialFen = startFen,
            boardState = initial,
            stateSnapshots = listOf(initial),
            playerColor = playerColor,
            flipped = playerColor == PieceColor.BLACK,
            vsAiEnabled = vsAi,
            guidedTrainingMode = guided,
            aiDifficulty = difficulty,
            aiStyle = style
        )
        if (vsAi && initial.sideToMove != playerColor) {
            triggerAiReply()
        }
    }

    fun updateSettings(
        difficulty: AiDifficulty = _uiState.value.aiDifficulty,
        style: AiStyle = _uiState.value.aiStyle,
        guided: Boolean = _uiState.value.guidedTrainingMode,
        vsAi: Boolean = _uiState.value.vsAiEnabled
    ) {
        _uiState.update {
            it.copy(
                aiDifficulty = difficulty,
                aiStyle = style,
                guidedTrainingMode = guided,
                vsAiEnabled = vsAi
            )
        }
    }

    fun flipBoard() {
        _uiState.update { it.copy(flipped = !it.flipped) }
    }

    fun onPlayerMove(move: ChessMove) {
        val snap = _uiState.value
        if (snap.termination !is GameTermination.InProgress || snap.isAiThinking) return
        if (snap.vsAiEnabled && snap.boardState.sideToMove != snap.playerColor) return

        viewModelScope.launch {
            val prevState = snap.boardState
            val san = PgnCodec.toSan(prevState, move)
            val nextState = prevState.applyMove(move)
            val term = ChessMoveGenerator.gameTermination(nextState)

            var guidedNote: String? = null
            var evalScore = snap.evalScoreCpWhite
            var mateIn: Int? = null

            withContext(Dispatchers.Default) {
                val evalBefore = if (snap.guidedTrainingMode) {
                    ChessSearchEngine.evaluatePosition(prevState, depth = 2, timeLimitMs = 240L)
                } else null
                val evalAfter = ChessSearchEngine.evaluatePosition(nextState, depth = 2, timeLimitMs = 260L)
                evalScore = evalAfter.scoreCpWhite
                mateIn = evalAfter.mateInMoves

                if (evalBefore != null && evalBefore.bestMove?.toUci() != move.toUci()) {
                    val mover = prevState.sideToMove
                    val cpBefore = if (mover == PieceColor.WHITE) evalBefore.scoreCpWhite else -evalBefore.scoreCpWhite
                    val cpAfter = if (mover == PieceColor.WHITE) evalAfter.scoreCpWhite else -evalAfter.scoreCpWhite
                    val loss = max(0, cpBefore - cpAfter)
                    if (loss >= 120) {
                        guidedNote = "Coach Alert: $san drops ~${"%.1f".format(loss / 100.0)} pawns. Stronger was ${evalBefore.bestMoveSan} — check hanging pieces or opponent counterplay before committing."
                    }
                }
            }

            _uiState.update { cur ->
                cur.copy(
                    boardState = nextState,
                    moveHistory = cur.moveHistory + move,
                    sanHistory = cur.sanHistory + san,
                    stateSnapshots = cur.stateSnapshots + nextState,
                    evalScoreCpWhite = evalScore,
                    evalMateInMoves = mateIn,
                    termination = term,
                    guidedWarning = guidedNote,
                    pgnStatusMessage = null,
                    reviewPly = null
                )
            }

            if (term is GameTermination.InProgress && snap.vsAiEnabled) {
                triggerAiReply()
            }
        }
    }

    private fun triggerAiReply() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiThinking = true) }
            val current = _uiState.value
            val aiEval = withContext(Dispatchers.Default) {
                ChessSearchEngine.chooseAiMove(
                    state = current.boardState,
                    difficulty = current.aiDifficulty,
                    style = current.aiStyle
                )
            }
            val move = aiEval.bestMove
            if (move == null) {
                _uiState.update { it.copy(isAiThinking = false) }
                return@launch
            }
            val san = PgnCodec.toSan(current.boardState, move)
            val nextState = current.boardState.applyMove(move)
            val term = ChessMoveGenerator.gameTermination(nextState)

            _uiState.update { cur ->
                cur.copy(
                    boardState = nextState,
                    moveHistory = cur.moveHistory + move,
                    sanHistory = cur.sanHistory + san,
                    stateSnapshots = cur.stateSnapshots + nextState,
                    evalScoreCpWhite = aiEval.scoreCpWhite,
                    evalMateInMoves = aiEval.mateInMoves,
                    termination = term,
                    isAiThinking = false,
                    reviewPly = null
                )
            }
        }
    }

    fun undoMove() {
        aiJob?.cancel()
        val cur = _uiState.value
        if (cur.moveHistory.isEmpty()) return
        val stepsToUndo = if (cur.vsAiEnabled && cur.boardState.sideToMove == cur.playerColor && cur.moveHistory.size >= 2) {
            2
        } else {
            1
        }
        val newMoves = cur.moveHistory.dropLast(stepsToUndo)
        val newSans = cur.sanHistory.dropLast(stepsToUndo)
        val newSnaps = cur.stateSnapshots.dropLast(stepsToUndo)
        val restored = newSnaps.last()
        _uiState.update {
            it.copy(
                boardState = restored,
                moveHistory = newMoves,
                sanHistory = newSans,
                stateSnapshots = newSnaps,
                termination = ChessMoveGenerator.gameTermination(restored),
                isAiThinking = false,
                guidedWarning = null,
                reviewPly = null
            )
        }
    }

    fun jumpToReviewPly(ply: Int?) {
        val total = _uiState.value.sanHistory.size
        val target = ply?.coerceIn(0, total)
        _uiState.update { it.copy(reviewPly = if (target == total) null else target) }
    }

    fun stepReviewPly(delta: Int) {
        val cur = _uiState.value
        if (cur.sanHistory.isEmpty()) return
        val currentIdx = cur.activeSnapshotIndex
        val next = (currentIdx + delta).coerceIn(0, cur.sanHistory.size)
        _uiState.update { it.copy(reviewPly = if (next == cur.sanHistory.size) null else next) }
    }

    fun importFen(fen: String) {
        try {
            val state = ChessBoardState.fromFen(fen)
            aiJob?.cancel()
            _uiState.update {
                it.copy(
                    initialFen = fen.trim(),
                    boardState = state,
                    moveHistory = emptyList(),
                    sanHistory = emptyList(),
                    stateSnapshots = listOf(state),
                    termination = ChessMoveGenerator.gameTermination(state),
                    analyzedMoves = emptyList(),
                    selectedAnalysisPly = null,
                    coachReviewsByPly = emptyMap(),
                    pgnStatusMessage = "Loaded custom FEN position."
                )
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(pgnStatusMessage = "Invalid FEN: ${e.localizedMessage}") }
        }
    }

    fun importPgn(pgn: String) {
        PgnCodec.importPgn(pgn).onSuccess { parsed ->
            aiJob?.cancel()
            var state = ChessBoardState.fromFen(parsed.initialFen)
            val snapshots = mutableListOf(state)
            parsed.moves.forEach { move ->
                state = state.applyMove(move)
                snapshots.add(state)
            }
            _uiState.update {
                it.copy(
                    initialFen = parsed.initialFen,
                    boardState = state,
                    moveHistory = parsed.moves,
                    sanHistory = parsed.sanMoves,
                    stateSnapshots = snapshots,
                    termination = ChessMoveGenerator.gameTermination(state),
                    analyzedMoves = emptyList(),
                    selectedAnalysisPly = null,
                    coachReviewsByPly = emptyMap(),
                    pgnStatusMessage = "Imported ${parsed.sanMoves.size} half-moves from PGN."
                )
            }
        }.onFailure { err ->
            _uiState.update { it.copy(pgnStatusMessage = "PGN import error: ${err.localizedMessage}") }
        }
    }

    fun loadSavedGameForAnalysis(saved: SavedGame, provider: AiCoachProvider) {
        importPgn(saved.pgn)
        runFullGameAnalysis(provider = provider, saveResultToCloud = false)
    }

    fun runFullGameAnalysis(
        provider: AiCoachProvider,
        saveResultToCloud: Boolean = true,
        profile: UserProfile? = null
    ) {
        val snap = _uiState.value
        if (snap.moveHistory.isEmpty()) {
            _uiState.update { it.copy(pgnStatusMessage = "Play or import at least one move to analyze.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingGame = true, aiReviewError = null) }
            val analyzed = withContext(Dispatchers.Default) {
                ChessSearchEngine.analyzeGameMoves(
                    initialFen = snap.initialFen,
                    moves = snap.moveHistory,
                    depth = 2
                )
            }
            val initialFocusPly = analyzed.firstOrNull {
                it.classification == MoveClassification.BLUNDER ||
                    it.classification == MoveClassification.MISTAKE ||
                    it.classification == MoveClassification.MISSED_OPPORTUNITY
            }?.plyIndex ?: analyzed.lastOrNull()?.plyIndex

            _uiState.update {
                it.copy(
                    isAnalyzingGame = false,
                    analyzedMoves = analyzed,
                    selectedAnalysisPly = initialFocusPly
                )
            }

            if (saveResultToCloud && !snap.gameSaved) {
                saveGameInternal(snap, analyzed, profile)
            }

            if (initialFocusPly != null) {
                fetchAiCoachExplanationForPly(initialFocusPly, provider)
            }
        }
    }

    private suspend fun saveGameInternal(
        snap: PlayUiState,
        analyzed: List<AnalyzedMove>,
        profile: UserProfile?
    ) {
        val playerMoves = analyzed.filter { !snap.vsAiEnabled || it.mover == snap.playerColor }
        val blunders = playerMoves.count { it.classification == MoveClassification.BLUNDER }
        val mistakes = playerMoves.count { it.classification == MoveClassification.MISTAKE }
        val inaccuracies = playerMoves.count { it.classification == MoveClassification.INACCURACY }
        val accuracy = if (snap.playerColor == PieceColor.WHITE) _uiState.value.analysisAccuracyWhite else _uiState.value.analysisAccuracyBlack
        val summary = "Accuracy $accuracy% | Blunders: $blunders, Mistakes: $mistakes, Inaccuracies: $inaccuracies"

        val term = snap.termination
        val playerWon = term is GameTermination.Checkmate && term.winner == snap.playerColor
        val playerLost = term is GameTermination.Checkmate && term.winner != snap.playerColor
        val isDraw = term !is GameTermination.InProgress && term !is GameTermination.Checkmate

        repository.saveCompletedGame(
            userId = userId,
            pgn = snap.exportCurrentPgn(),
            initialFen = snap.initialFen,
            playerColor = snap.playerColor.name,
            aiStyle = snap.aiStyle.name,
            aiElo = snap.aiDifficulty.estimatedElo,
            result = term.resultString(),
            terminationReason = term.label(),
            accuracyPercent = accuracy,
            blunderCount = blunders,
            mistakeCount = mistakes,
            inaccuracyCount = inaccuracies,
            analysisSummary = summary
        ).onSuccess {
            _uiState.update { it.copy(gameSaved = true) }
            if (profile != null) {
                val updates = mutableMapOf<String, Any>(
                    "gamesPlayed" to (profile.gamesPlayed + 1L),
                    "wins" to (profile.wins + if (playerWon) 1L else 0L),
                    "losses" to (profile.losses + if (playerLost) 1L else 0L),
                    "draws" to (profile.draws + if (isDraw) 1L else 0L),
                    "todayMinutes" to (profile.todayMinutes + 5L),
                    "totalTrainingMinutes" to (profile.totalTrainingMinutes + 5L)
                )
                if (playerWon && snap.aiDifficulty.tier.toLong() >= profile.aiDifficultyTier) {
                    updates["aiDifficultyTier"] = (snap.aiDifficulty.tier + 1).coerceAtMost(6).toLong()
                }
                repository.updateProfileFields(userId, updates)
            }
            repository.upsertLessonProgress(
                userId = userId,
                topicId = "ana_self",
                branchId = "GAME_ANALYSIS",
                phaseNumber = 8,
                status = LessonStatus.COMPLETED,
                accuracyPercent = accuracy
            )
            if (playerWon && snap.aiDifficulty.tier >= 3) {
                repository.upsertLessonProgress(
                    userId = userId,
                    topicId = "ana_ai_prep",
                    branchId = "GAME_ANALYSIS",
                    phaseNumber = 9,
                    status = LessonStatus.COMPLETED,
                    accuracyPercent = accuracy
                )
            }
        }
    }

    fun selectAnalysisPly(plyIndex: Int, provider: AiCoachProvider) {
        _uiState.update { it.copy(selectedAnalysisPly = plyIndex, aiReviewError = null) }
        if (!_uiState.value.coachReviewsByPly.containsKey(plyIndex)) {
            fetchAiCoachExplanationForPly(plyIndex, provider)
        }
    }

    fun fetchAiCoachExplanationForPly(plyIndex: Int, provider: AiCoachProvider) {
        val move = _uiState.value.analyzedMoves.firstOrNull { it.plyIndex == plyIndex } ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingAiReview = true, aiReviewError = null) }
            aiCoachService.explainAnalyzedMove(provider, move)
                .onSuccess { review ->
                    _uiState.update { cur ->
                        cur.copy(
                            isFetchingAiReview = false,
                            coachReviewsByPly = cur.coachReviewsByPly + (plyIndex to review)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isFetchingAiReview = false,
                            aiReviewError = err.localizedMessage ?: "Coach explanation unavailable."
                        )
                    }
                }
        }
    }

    class Factory(
        private val userId: String,
        private val repository: AcademyRepository,
        private val aiCoachService: AiCoachService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PlayViewModel(userId, repository, aiCoachService) as T
    }
}
