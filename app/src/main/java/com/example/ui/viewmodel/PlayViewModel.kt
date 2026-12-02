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
import com.example.chess.ChessVariant
import com.example.chess.GameTermination
import com.example.chess.MoveClassification
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.chess.TimeControlPreset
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

data class PlayUiState(
    val variant: ChessVariant = ChessVariant.STANDARD,
    val timeControl: TimeControlPreset = TimeControlPreset.UNLIMITED,
    val chess360Id: Int? = null,
    val whiteTimeMs: Long = 0L,
    val blackTimeMs: Long = 0L,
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
    val savedGameId: String? = null,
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

    val variantBoardHighlights: Set<Square>
        get() = if (variant == ChessVariant.KING_OF_THE_HILL) KOTH_HILL_SQUARES else emptySet()

    val detectedOpeningLabel: String
        get() {
            if (variant != ChessVariant.STANDARD && variant != ChessVariant.RAPID_FIRE) {
                val idSuffix = if (variant == ChessVariant.CHESS_360 && chess360Id != null) " (#$chess360Id)" else ""
                val tcSuffix = if (timeControl.isTimed) " • ${timeControl.shortLabel}" else ""
                return "${variant.displayName}$idSuffix$tcSuffix"
            }
            if (sanHistory.isEmpty() || initialFen != ChessBoardState.INITIAL_FEN) {
                return if (timeControl.isTimed) "${variant.displayName} • ${timeControl.displayName}" else "Standard Starting Position"
            }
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
        headers = buildMap {
            put("White", if (!vsAiEnabled || playerColor == PieceColor.WHITE) "Student" else "Coach Bot (${aiStyle.displayName})")
            put("Black", if (!vsAiEnabled || playerColor == PieceColor.BLACK) "Student" else "Coach Bot (${aiStyle.displayName})")
            if (variant != ChessVariant.STANDARD) {
                put("Variant", variant.displayName)
            }
        },
        result = termination.resultString()
    )

    private fun computeAccuracy(moves: List<AnalyzedMove>): Int {
        if (moves.isEmpty()) return 100
        val avgLoss = moves.map { it.centipawnLoss.coerceAtMost(400) }.average()
        return (100.0 - (avgLoss / 3.5)).roundToInt().coerceIn(25, 100)
    }

    companion object {
        val KOTH_HILL_SQUARES: Set<Square> = setOf(
            Square.of(3, 3), // d4
            Square.of(4, 3), // e4
            Square.of(3, 4), // d5
            Square.of(4, 4)  // e5
        )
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
    private var clockJob: Job? = null

    fun newGame(
        playerColor: PieceColor = _uiState.value.playerColor,
        vsAi: Boolean = _uiState.value.vsAiEnabled,
        guided: Boolean = _uiState.value.guidedTrainingMode,
        difficulty: AiDifficulty = _uiState.value.aiDifficulty,
        style: AiStyle = _uiState.value.aiStyle,
        startFen: String? = null,
        variant: ChessVariant = _uiState.value.variant,
        timeControl: TimeControlPreset = _uiState.value.timeControl,
        chess360Seed: Int? = null
    ) {
        aiJob?.cancel()
        clockJob?.cancel()

        val resolvedTimeControl = if (variant == ChessVariant.RAPID_FIRE && !timeControl.isTimed) {
            TimeControlPreset.RAPID_FIRE_3_0
        } else {
            timeControl
        }

        val resolved360Id = if (variant == ChessVariant.CHESS_360 && startFen == null) {
            chess360Seed ?: Random.nextInt(960)
        } else null

        val initial = when {
            startFen != null -> ChessBoardState.fromFen(startFen, variant = variant)
            variant == ChessVariant.CHESS_360 -> ChessBoardState.createChess360State(resolved360Id ?: 518)
            else -> ChessBoardState.initial(variant)
        }

        // For Horde, playing as White keeps Pawns at bottom; for Odds/Others align with chosen side.
        val resolvedColor = if (variant == ChessVariant.HORDE && vsAi) playerColor else playerColor

        _uiState.value = PlayUiState(
            variant = variant,
            timeControl = resolvedTimeControl,
            chess360Id = resolved360Id,
            whiteTimeMs = resolvedTimeControl.initialTimeMs,
            blackTimeMs = resolvedTimeControl.initialTimeMs,
            initialFen = initial.toFen(),
            boardState = initial,
            stateSnapshots = listOf(initial),
            playerColor = resolvedColor,
            flipped = resolvedColor == PieceColor.BLACK,
            vsAiEnabled = vsAi,
            guidedTrainingMode = guided,
            aiDifficulty = difficulty,
            aiStyle = style
        )
        if (vsAi && initial.sideToMove != resolvedColor) {
            triggerAiReply()
        }
    }

    fun startTableGame(
        variant: ChessVariant,
        timeControl: TimeControlPreset = if (variant == ChessVariant.RAPID_FIRE) TimeControlPreset.RAPID_FIRE_3_0 else TimeControlPreset.UNLIMITED,
        playerColor: PieceColor = _uiState.value.playerColor,
        vsAi: Boolean = _uiState.value.vsAiEnabled,
        guided: Boolean = false
    ) {
        newGame(
            playerColor = playerColor,
            vsAi = vsAi,
            guided = guided,
            variant = variant,
            timeControl = timeControl
        )
    }

    fun updateSettings(
        difficulty: AiDifficulty = _uiState.value.aiDifficulty,
        style: AiStyle = _uiState.value.aiStyle,
        guided: Boolean = _uiState.value.guidedTrainingMode,
        vsAi: Boolean = _uiState.value.vsAiEnabled,
        timeControl: TimeControlPreset = _uiState.value.timeControl
    ) {
        val current = _uiState.value
        val tcChanged = timeControl != current.timeControl
        _uiState.update {
            it.copy(
                aiDifficulty = difficulty,
                aiStyle = style,
                guidedTrainingMode = guided,
                vsAiEnabled = vsAi,
                timeControl = timeControl,
                whiteTimeMs = if (tcChanged && it.moveHistory.isEmpty()) timeControl.initialTimeMs else it.whiteTimeMs,
                blackTimeMs = if (tcChanged && it.moveHistory.isEmpty()) timeControl.initialTimeMs else it.blackTimeMs
            )
        }
    }

    fun flipBoard() {
        _uiState.update { it.copy(flipped = !it.flipped) }
    }

    private fun ensureClockRunning() {
        val snap = _uiState.value
        if (!snap.timeControl.isTimed || snap.termination !is GameTermination.InProgress) {
            clockJob?.cancel()
            return
        }
        if (clockJob?.isActive == true) return
        clockJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive) {
                delay(100L)
                val now = System.currentTimeMillis()
                val elapsed = (now - lastTick).coerceIn(0L, 1000L)
                lastTick = now

                var timedOutWinner: PieceColor? = null
                _uiState.update { cur ->
                    if (cur.termination !is GameTermination.InProgress || !cur.timeControl.isTimed) {
                        return@update cur
                    }
                    if (cur.boardState.sideToMove == PieceColor.WHITE) {
                        val rem = (cur.whiteTimeMs - elapsed).coerceAtLeast(0L)
                        if (rem == 0L) timedOutWinner = PieceColor.BLACK
                        cur.copy(
                            whiteTimeMs = rem,
                            termination = if (rem == 0L) GameTermination.Timeout(PieceColor.BLACK) else cur.termination
                        )
                    } else {
                        val rem = (cur.blackTimeMs - elapsed).coerceAtLeast(0L)
                        if (rem == 0L) timedOutWinner = PieceColor.WHITE
                        cur.copy(
                            blackTimeMs = rem,
                            termination = if (rem == 0L) GameTermination.Timeout(PieceColor.WHITE) else cur.termination
                        )
                    }
                }
                if (timedOutWinner != null) {
                    aiJob?.cancel()
                    _uiState.update { it.copy(isAiThinking = false) }
                    break
                }
            }
        }
    }

    fun onPlayerMove(move: ChessMove) {
        val snap = _uiState.value
        if (snap.termination !is GameTermination.InProgress || snap.isAiThinking) return
        if (snap.vsAiEnabled && snap.boardState.sideToMove != snap.playerColor) return

        viewModelScope.launch {
            val prevState = snap.boardState
            val mover = prevState.sideToMove
            val san = PgnCodec.toSan(prevState, move)
            val nextState = prevState.applyMove(move)
            val term = ChessMoveGenerator.gameTermination(nextState)

            var guidedNote: String? = null
            var evalScore = snap.evalScoreCpWhite
            var mateIn: Int? = null

            withContext(Dispatchers.Default) {
                val evalBefore = if (snap.guidedTrainingMode) {
                    ChessSearchEngine.evaluatePosition(prevState, depth = 2, timeLimitMs = 220L)
                } else null
                val evalAfter = ChessSearchEngine.evaluatePosition(nextState, depth = 2, timeLimitMs = 240L)
                evalScore = evalAfter.scoreCpWhite
                mateIn = evalAfter.mateInMoves

                if (evalBefore != null && evalBefore.bestMove?.toUci() != move.toUci()) {
                    val cpBefore = if (mover == PieceColor.WHITE) evalBefore.scoreCpWhite else -evalBefore.scoreCpWhite
                    val cpAfter = if (mover == PieceColor.WHITE) evalAfter.scoreCpWhite else -evalAfter.scoreCpWhite
                    val loss = max(0, cpBefore - cpAfter)
                    if (loss >= 120) {
                        guidedNote = "Coach Alert: $san drops ~${"%.1f".format(loss / 100.0)} pawns. Stronger was ${evalBefore.bestMoveSan} — check hanging pieces or opponent counterplay before committing."
                    }
                }
            }

            _uiState.update { cur ->
                if (cur.termination !is GameTermination.InProgress) return@update cur
                val inc = cur.timeControl.incrementMs
                val updatedWhiteMs = if (cur.timeControl.isTimed && mover == PieceColor.WHITE && cur.moveHistory.isNotEmpty()) {
                    cur.whiteTimeMs + inc
                } else cur.whiteTimeMs
                val updatedBlackMs = if (cur.timeControl.isTimed && mover == PieceColor.BLACK) {
                    cur.blackTimeMs + inc
                } else cur.blackTimeMs

                cur.copy(
                    boardState = nextState,
                    moveHistory = cur.moveHistory + move,
                    sanHistory = cur.sanHistory + san,
                    stateSnapshots = cur.stateSnapshots + nextState,
                    whiteTimeMs = updatedWhiteMs,
                    blackTimeMs = updatedBlackMs,
                    evalScoreCpWhite = evalScore,
                    evalMateInMoves = mateIn,
                    termination = term,
                    guidedWarning = guidedNote,
                    pgnStatusMessage = null,
                    reviewPly = null
                )
            }

            if (term is GameTermination.InProgress) {
                ensureClockRunning()
                if (snap.vsAiEnabled) {
                    triggerAiReply()
                }
            } else {
                clockJob?.cancel()
            }
        }
    }

    private fun triggerAiReply() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiThinking = true) }
            val current = _uiState.value
            val thinkingBudgetMs = if (current.timeControl.isTimed) 520L else 900L
            val aiEval = withContext(Dispatchers.Default) {
                ChessSearchEngine.chooseAiMove(
                    state = current.boardState,
                    difficulty = current.aiDifficulty,
                    style = current.aiStyle,
                    timeLimitMs = thinkingBudgetMs
                )
            }
            val move = aiEval.bestMove
            if (move == null) {
                _uiState.update { it.copy(isAiThinking = false) }
                return@launch
            }
            val latest = _uiState.value
            if (latest.termination !is GameTermination.InProgress) {
                _uiState.update { it.copy(isAiThinking = false) }
                return@launch
            }
            val mover = latest.boardState.sideToMove
            val san = PgnCodec.toSan(latest.boardState, move)
            val nextState = latest.boardState.applyMove(move)
            val term = ChessMoveGenerator.gameTermination(nextState)

            _uiState.update { cur ->
                val inc = cur.timeControl.incrementMs
                val updatedWhiteMs = if (cur.timeControl.isTimed && mover == PieceColor.WHITE && cur.moveHistory.isNotEmpty()) {
                    cur.whiteTimeMs + inc
                } else cur.whiteTimeMs
                val updatedBlackMs = if (cur.timeControl.isTimed && mover == PieceColor.BLACK) {
                    cur.blackTimeMs + inc
                } else cur.blackTimeMs

                cur.copy(
                    boardState = nextState,
                    moveHistory = cur.moveHistory + move,
                    sanHistory = cur.sanHistory + san,
                    stateSnapshots = cur.stateSnapshots + nextState,
                    whiteTimeMs = updatedWhiteMs,
                    blackTimeMs = updatedBlackMs,
                    evalScoreCpWhite = aiEval.scoreCpWhite,
                    evalMateInMoves = aiEval.mateInMoves,
                    termination = term,
                    isAiThinking = false,
                    reviewPly = null
                )
            }
            if (term is GameTermination.InProgress) {
                ensureClockRunning()
            } else {
                clockJob?.cancel()
            }
        }
    }

    fun undoMove() {
        aiJob?.cancel()
        clockJob?.cancel()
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
        val newTerm = ChessMoveGenerator.gameTermination(restored)
        _uiState.update {
            it.copy(
                boardState = restored,
                moveHistory = newMoves,
                sanHistory = newSans,
                stateSnapshots = newSnaps,
                termination = newTerm,
                isAiThinking = false,
                guidedWarning = null,
                reviewPly = null
            )
        }
        if (newTerm is GameTermination.InProgress && newMoves.isNotEmpty()) {
            ensureClockRunning()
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
            val variant = _uiState.value.variant
            val state = ChessBoardState.fromFen(fen, variant = variant)
            aiJob?.cancel()
            clockJob?.cancel()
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
            clockJob?.cancel()
            val headerVariant = ChessVariant.entries.firstOrNull {
                it.displayName.equals(parsed.headers["Variant"], ignoreCase = true)
            } ?: ChessVariant.STANDARD
            var state = ChessBoardState.fromFen(parsed.initialFen, variant = headerVariant)
            val snapshots = mutableListOf(state)
            parsed.moves.forEach { move ->
                state = state.applyMove(move)
                snapshots.add(state)
            }
            _uiState.update {
                it.copy(
                    variant = headerVariant,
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
                    depth = 2,
                    variant = snap.variant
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

            if (saveResultToCloud) {
                val latest = _uiState.value
                if (latest.savedGameId != null) {
                    updateSavedGameAnalysisInternal(latest.savedGameId, snap, analyzed, profile)
                } else if (!latest.gameSaved) {
                    saveGameInternal(snap, analyzed, profile)
                }
            }

            if (initialFocusPly != null) {
                fetchAiCoachExplanationForPly(initialFocusPly, provider)
            }
        }
    }

    fun saveFinishedGameIfNeeded(profile: UserProfile?) {
        val snap = _uiState.value
        if (snap.gameSaved || snap.moveHistory.isEmpty() || snap.termination is GameTermination.InProgress) {
            return
        }
        viewModelScope.launch {
            saveGameInternal(snap = snap, analyzed = emptyList(), profile = profile)
        }
    }

    private suspend fun updateSavedGameAnalysisInternal(
        gameId: String,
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

        repository.updateSavedGameAnalysis(
            userId = userId,
            gameId = gameId,
            accuracyPercent = accuracy,
            blunderCount = blunders,
            mistakeCount = mistakes,
            inaccuracyCount = inaccuracies,
            analysisSummary = summary
        ).onFailure { err ->
            _uiState.update { it.copy(pgnStatusMessage = "Analysis saved locally; cloud update failed: ${err.localizedMessage}") }
        }
        repository.upsertLessonProgress(
            userId = userId,
            topicId = "ana_self",
            branchId = "GAME_ANALYSIS",
            phaseNumber = 8,
            status = LessonStatus.COMPLETED,
            accuracyPercent = accuracy
        )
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
        val accuracy = if (analyzed.isEmpty()) {
            80
        } else if (snap.playerColor == PieceColor.WHITE) {
            _uiState.value.analysisAccuracyWhite
        } else {
            _uiState.value.analysisAccuracyBlack
        }
        val summary = if (analyzed.isEmpty()) {
            "${snap.variant.displayName} • ${snap.termination.label()}"
        } else {
            "Accuracy $accuracy% | Blunders: $blunders, Mistakes: $mistakes, Inaccuracies: $inaccuracies"
        }

        val term = snap.termination
        val winner = term.winnerOrNull()
        val playerWon = winner != null && winner == snap.playerColor
        val playerLost = winner != null && winner != snap.playerColor
        val isDraw = term !is GameTermination.InProgress && winner == null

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
        ).onSuccess { newGameId ->
            _uiState.update { it.copy(gameSaved = true, savedGameId = newGameId, pgnStatusMessage = "Game saved to cloud history.") }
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
            if (analyzed.isNotEmpty()) {
                repository.upsertLessonProgress(
                    userId = userId,
                    topicId = "ana_self",
                    branchId = "GAME_ANALYSIS",
                    phaseNumber = 8,
                    status = LessonStatus.COMPLETED,
                    accuracyPercent = accuracy
                )
            }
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
        }.onFailure { err ->
            _uiState.update {
                it.copy(pgnStatusMessage = "Could not save game to Firebase: ${err.localizedMessage ?: "Check connection & sign-in."}")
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

    override fun onCleared() {
        aiJob?.cancel()
        clockJob?.cancel()
        super.onCleared()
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
