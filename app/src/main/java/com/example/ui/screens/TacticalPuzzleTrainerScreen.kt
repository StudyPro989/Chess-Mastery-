package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.ChessMoveGenerator
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.curriculum.TacticalPuzzleEntry
import com.example.curriculum.TacticsAndCheckmatesData
import com.example.ui.components.AcademyCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.InteractiveChessboard
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.EvalInaccuracy
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGrey
import kotlinx.coroutines.delay

enum class PuzzleTrainerMode(val label: String) {
    STUDY("Study"),
    RUSH("Puzzle Rush")
}

private data class SolutionStepSnapshot(
    val plyIndex: Int,
    val label: String,
    val move: ChessMove,
    val stateAfter: ChessBoardState
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TacticalPuzzleTrainerScreen(
    initialPuzzleId: String? = null,
    puzzleRating: Long,
    puzzleStreak: Long,
    weakThemes: List<String>,
    boardTheme: ChessBoardTheme,
    onPuzzleCompleted: (TacticalPuzzleEntry, Boolean, Long, Int) -> Unit,
    onBack: () -> Unit,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM
) {
    val puzzles = TacticsAndCheckmatesData.tacticalPuzzles
    val themes = remember { listOf("All") + puzzles.map { it.theme }.distinct() }
    var selectedTheme by remember { mutableStateOf("All") }
    val filteredPool = remember(selectedTheme) {
        if (selectedTheme == "All") puzzles else puzzles.filter { it.theme == selectedTheme }
    }

    var trainerMode by remember { mutableStateOf(PuzzleTrainerMode.STUDY) }
    var rushLives by remember { mutableIntStateOf(3) }
    var rushScore by remember { mutableIntStateOf(0) }
    var rushCombo by remember { mutableIntStateOf(0) }
    var rushBestScore by remember { mutableIntStateOf(0) }
    var remainingSeconds by remember { mutableIntStateOf(180) }
    var rushGameOver by remember { mutableStateOf(false) }

    var activePuzzle by remember(initialPuzzleId) {
        mutableStateOf(
            puzzles.firstOrNull { it.id == initialPuzzleId }
                ?: puzzles.firstOrNull { it.theme in weakThemes }
                ?: puzzles.first()
        )
    }

    var boardState by remember(activePuzzle.id) { mutableStateOf(ChessBoardState.fromFen(activePuzzle.fen)) }
    var lastMove by remember(activePuzzle.id) { mutableStateOf<ChessMove?>(null) }
    var boardFlipped by remember(activePuzzle.id) {
        mutableStateOf(ChessBoardState.fromFen(activePuzzle.fen).sideToMove == PieceColor.BLACK)
    }
    var pendingReplyUci by remember(activePuzzle.id) { mutableStateOf<String?>(null) }
    var stepIdx by remember(activePuzzle.id) { mutableIntStateOf(0) }
    var hintsUsed by remember(activePuzzle.id) { mutableIntStateOf(0) }
    var feedback by remember(activePuzzle.id) { mutableStateOf<String?>(null) }
    var solved by remember(activePuzzle.id) { mutableStateOf(false) }
    var solutionRevealed by remember(activePuzzle.id) { mutableStateOf(false) }
    var failedOnce by remember(activePuzzle.id) { mutableStateOf(false) }
    var wrongSquareHighlight by remember(activePuzzle.id) { mutableStateOf<Square?>(null) }
    var startTimeMs by remember(activePuzzle.id) { mutableLongStateOf(System.currentTimeMillis()) }

    // Interactive Sandbox variation explorer
    var sandboxMode by remember(activePuzzle.id) { mutableStateOf(false) }
    var sandboxBoard by remember(activePuzzle.id) { mutableStateOf(ChessBoardState.fromFen(activePuzzle.fen)) }
    var sandboxLastMove by remember(activePuzzle.id) { mutableStateOf<ChessMove?>(null) }

    // Interactive Solution Replay state
    var isAnimatingSolution by remember(activePuzzle.id) { mutableStateOf(false) }
    var replayPly by remember(activePuzzle.id) { mutableIntStateOf(-1) }

    val solutionSnapshots = remember(activePuzzle.id) {
        buildList {
            var cur = ChessBoardState.fromFen(activePuzzle.fen)
            val startColor = cur.sideToMove
            activePuzzle.solutionMovesUci.forEachIndexed { idx, uci ->
                val mv = ChessMoveGenerator.findMove(cur, uci) ?: return@forEachIndexed
                val san = PgnCodec.toSan(cur, mv)
                val moveNum = (idx / 2) + 1
                val prefix = if ((startColor == PieceColor.WHITE && idx % 2 == 0) || (startColor == PieceColor.BLACK && idx % 2 == 1)) {
                    "$moveNum."
                } else {
                    "$moveNum..."
                }
                cur = cur.applyMove(mv)
                add(SolutionStepSnapshot(idx, "$prefix$san", mv, cur))
            }
        }
    }

    // Countdown timer for Puzzle Rush
    LaunchedEffect(trainerMode, rushGameOver) {
        if (trainerMode == PuzzleTrainerMode.RUSH && !rushGameOver) {
            while (remainingSeconds > 0 && trainerMode == PuzzleTrainerMode.RUSH && !rushGameOver) {
                delay(1000L)
                remainingSeconds--
            }
            if (remainingSeconds <= 0 && trainerMode == PuzzleTrainerMode.RUSH) {
                rushGameOver = true
                rushBestScore = maxOf(rushBestScore, rushScore)
            }
        }
    }

    // Choreographed opponent forced reply (420ms after player move so player sees both glide smoothly)
    LaunchedEffect(pendingReplyUci, activePuzzle.id) {
        val replyUci = pendingReplyUci ?: return@LaunchedEffect
        delay(420L)
        val replyMove = ChessMoveGenerator.findMove(boardState, replyUci)
        if (replyMove != null) {
            boardState = boardState.applyMove(replyMove)
            lastMove = replyMove
            stepIdx += 1
        }
        pendingReplyUci = null
    }

    // Step-by-step animated Solution Reveal
    LaunchedEffect(isAnimatingSolution, activePuzzle.id) {
        if (!isAnimatingSolution) return@LaunchedEffect
        val base = ChessBoardState.fromFen(activePuzzle.fen)
        boardState = base
        lastMove = null
        replayPly = -1
        delay(260L)
        for (snap in solutionSnapshots) {
            boardState = snap.stateAfter
            lastMove = snap.move
            replayPly = snap.plyIndex
            delay(700L)
        }
        stepIdx = activePuzzle.solutionMovesUci.size
        isAnimatingSolution = false
    }

    fun advanceToPuzzle(next: TacticalPuzzleEntry) {
        activePuzzle = next
    }

    fun selectNextInPool() {
        val pool = filteredPool.ifEmpty { puzzles }
        val curIdx = pool.indexOfFirst { it.id == activePuzzle.id }
        val next = pool[(curIdx + 1) % pool.size]
        advanceToPuzzle(next)
    }

    fun selectPrevInPool() {
        val pool = filteredPool.ifEmpty { puzzles }
        val curIdx = pool.indexOfFirst { it.id == activePuzzle.id }.coerceAtLeast(0)
        val prev = pool[(curIdx - 1 + pool.size) % pool.size]
        advanceToPuzzle(prev)
    }

    fun resetCurrentPuzzle() {
        boardState = ChessBoardState.fromFen(activePuzzle.fen)
        lastMove = null
        pendingReplyUci = null
        stepIdx = 0
        solved = false
        solutionRevealed = false
        isAnimatingSolution = false
        replayPly = -1
        wrongSquareHighlight = null
        feedback = null
        sandboxMode = false
        sandboxBoard = ChessBoardState.fromFen(activePuzzle.fen)
        sandboxLastMove = null
        startTimeMs = System.currentTimeMillis()
    }

    fun restartRushSession() {
        rushLives = 3
        rushScore = 0
        rushCombo = 0
        remainingSeconds = 180
        rushGameOver = false
        resetCurrentPuzzle()
        selectNextInPool()
    }

    val currentExpectedUci = if (!solved && !solutionRevealed && !sandboxMode && pendingReplyUci == null) {
        activePuzzle.solutionMovesUci.getOrNull(stepIdx)
    } else null

    val hintArrowPair: Pair<Square, Square>? = remember(hintsUsed, currentExpectedUci, replayPly, solutionSnapshots, sandboxMode) {
        if (sandboxMode) return@remember null
        if (replayPly in solutionSnapshots.indices) {
            val mv = solutionSnapshots[replayPly].move
            return@remember mv.from to mv.to
        }
        if (hintsUsed >= 2 && currentExpectedUci != null && currentExpectedUci.length >= 4) {
            val f = Square.fromAlgebraic(currentExpectedUci.substring(0, 2))
            val t = Square.fromAlgebraic(currentExpectedUci.substring(2, 4))
            if (f != null && t != null) f to t else null
        } else null
    }

    val highlightedSquares: Set<Square> = remember(hintsUsed, currentExpectedUci, wrongSquareHighlight, replayPly, sandboxMode) {
        if (sandboxMode) return@remember emptySet()
        buildSet {
            wrongSquareHighlight?.let { add(it) }
            if (replayPly in solutionSnapshots.indices) {
                val mv = solutionSnapshots[replayPly].move
                add(mv.from)
                add(mv.to)
            } else if (hintsUsed >= 1 && currentExpectedUci != null && currentExpectedUci.length >= 4) {
                Square.fromAlgebraic(currentExpectedUci.substring(0, 2))?.let { add(it) }
                Square.fromAlgebraic(currentExpectedUci.substring(2, 4))?.let { add(it) }
            }
        }
    }

    val playerStepsTotal = remember(activePuzzle.solutionMovesUci) {
        (activePuzzle.solutionMovesUci.size + 1) / 2
    }
    val playerStepsDone = remember(stepIdx, solved) {
        if (solved) playerStepsTotal else ((stepIdx + 1) / 2).coerceAtMost(playerStepsTotal)
    }

    val onBoardMove: (ChessMove) -> Unit = { move ->
        if (sandboxMode) {
            sandboxBoard = sandboxBoard.applyMove(move)
            sandboxLastMove = move
        } else if (!solved && !solutionRevealed && pendingReplyUci == null && !isAnimatingSolution && !(trainerMode == PuzzleTrainerMode.RUSH && rushGameOver)) {
            val expectedUci = activePuzzle.solutionMovesUci.getOrNull(stepIdx)
            if (move.toUci() == expectedUci) {
                wrongSquareHighlight = null
                val afterMove = boardState.applyMove(move)
                boardState = afterMove
                lastMove = move
                val nextIdx = stepIdx + 1
                stepIdx = nextIdx
                if (nextIdx >= activePuzzle.solutionMovesUci.size) {
                    solved = true
                    replayPly = solutionSnapshots.lastIndex
                    val elapsed = System.currentTimeMillis() - startTimeMs
                    if (trainerMode == PuzzleTrainerMode.RUSH) {
                        rushCombo++
                        val pointsEarned = (100 + (activePuzzle.difficulty * 25)) * rushCombo.coerceAtMost(4)
                        rushScore += pointsEarned
                        rushBestScore = maxOf(rushBestScore, rushScore)
                        feedback = "Solved! +$pointsEarned pts (x${rushCombo.coerceAtMost(4)} combo) • ${activePuzzle.explanation}"
                    } else {
                        feedback = "Solved cleanly! ${activePuzzle.explanation}"
                    }
                    onPuzzleCompleted(
                        activePuzzle,
                        !failedOnce && !solutionRevealed,
                        elapsed,
                        hintsUsed
                    )
                } else {
                    feedback = "Great forcing move! Watch the opponent's forced reply..."
                    pendingReplyUci = activePuzzle.solutionMovesUci[nextIdx]
                }
            } else {
                failedOnce = true
                wrongSquareHighlight = move.to
                val san = PgnCodec.toSan(boardState, move)
                if (trainerMode == PuzzleTrainerMode.RUSH) {
                    rushCombo = 0
                    rushLives = (rushLives - 1).coerceAtLeast(0)
                    if (rushLives <= 0) {
                        rushGameOver = true
                        rushBestScore = maxOf(rushBestScore, rushScore)
                        feedback = "$san misses the tactic—Rush finished! Final score: $rushScore."
                    } else {
                        feedback = "$san is not the forcing line ($rushLives ${if (rushLives == 1) "life" else "lives"} left). Scan checks & captures!"
                    }
                } else {
                    feedback = "$san is not the strongest forcing continuation. Tap Hint for a visual radar or Sandbox to test why."
                }
                onPuzzleCompleted(
                    activePuzzle,
                    false,
                    System.currentTimeMillis() - startTimeMs,
                    hintsUsed
                )
            }
        }
    }

    val displayedBoard = if (sandboxMode) sandboxBoard else boardState
    val displayedLastMove = if (sandboxMode) sandboxLastMove else lastMove
    val boardInteractive = if (sandboxMode) {
        true
    } else {
        !solved && !solutionRevealed && pendingReplyUci == null && !isAnimatingSolution &&
            !(trainerMode == PuzzleTrainerMode.RUSH && rushGameOver)
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Tactical Puzzle Trainer", color = IvoryText)
                        Text(
                            text = if (trainerMode == PuzzleTrainerMode.RUSH) "Puzzle Rush • 3 Lives" else "Interactive Calculation Studio",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tactics_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { boardFlipped = !boardFlipped },
                        modifier = Modifier.testTag("tactics_flip_button")
                    ) {
                        Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "Flip board", tint = ChampagneGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("tactics_screen")
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                TacticsInteractiveHeader(
                    puzzleRating = puzzleRating,
                    puzzleStreak = puzzleStreak,
                    trainerMode = trainerMode,
                    rushLives = rushLives,
                    rushScore = rushScore,
                    rushCombo = rushCombo,
                    rushBestScore = rushBestScore,
                    remainingSeconds = remainingSeconds,
                    rushGameOver = rushGameOver,
                    onSelectMode = { mode ->
                        trainerMode = mode
                        if (mode == PuzzleTrainerMode.RUSH) {
                            restartRushSession()
                        } else {
                            rushGameOver = false
                        }
                    },
                    onRestartRush = ::restartRushSession
                )
            }

            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                val isTabletSplit = maxWidth >= 760.dp
                if (isTabletSplit) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier.weight(0.85f).fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            val boardSize = minOf(
                                maxWidth * 0.92f,
                                (maxHeight - 88.dp),
                                boardSizePreset.tabletMaxDp.dp
                            ).coerceAtLeast(210.dp)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                InteractiveChessboard(
                                    boardState = displayedBoard,
                                    theme = boardTheme,
                                    flipped = boardFlipped,
                                    interactive = boardInteractive,
                                    lastMove = displayedLastMove,
                                    suggestedArrow = hintArrowPair,
                                    highlightedSquares = highlightedSquares,
                                    onMoveSelected = onBoardMove,
                                    modifier = Modifier.size(boardSize)
                                )
                                Spacer(Modifier.height(8.dp))
                                PuzzleBoardStatusStrip(
                                    sideToMove = displayedBoard.sideToMove,
                                    sandboxMode = sandboxMode,
                                    pendingReply = pendingReplyUci != null,
                                    playerStepsDone = playerStepsDone,
                                    playerStepsTotal = playerStepsTotal,
                                    onToggleSandbox = {
                                        sandboxMode = !sandboxMode
                                        if (sandboxMode) {
                                            sandboxBoard = boardState
                                            sandboxLastMove = lastMove
                                        }
                                    }
                                )
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.weight(1.15f).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                TacticsThemeFilterRow(
                                    themes = themes,
                                    selectedTheme = selectedTheme,
                                    onSelectTheme = { theme ->
                                        selectedTheme = theme
                                        val next = if (theme == "All") puzzles.first() else puzzles.firstOrNull { it.theme == theme }
                                        if (next != null) advanceToPuzzle(next)
                                    }
                                )
                            }
                        item {
                            val poolIndex = filteredPool.indexOfFirst { it.id == activePuzzle.id }.coerceAtLeast(0)
                            TacticsInteractiveDetailCard(
                                activePuzzle = activePuzzle,
                                poolPosition = poolIndex + 1,
                                poolTotal = filteredPool.size.coerceAtLeast(1),
                                hintsUsed = hintsUsed,
                                feedback = feedback,
                                solved = solved,
                                solutionRevealed = solutionRevealed,
                                failedOnce = failedOnce,
                                sandboxMode = sandboxMode,
                                rushGameOver = trainerMode == PuzzleTrainerMode.RUSH && rushGameOver,
                                solutionSnapshots = solutionSnapshots,
                                activeReplayPly = replayPly,
                                onHint = { if (hintsUsed < activePuzzle.hints.size) hintsUsed++ },
                                onRevealSolution = {
                                    solutionRevealed = true
                                    sandboxMode = false
                                    isAnimatingSolution = true
                                    feedback = "Solution revealed: ${activePuzzle.explanation}"
                                    if (!solved) {
                                        onPuzzleCompleted(
                                            activePuzzle,
                                            false,
                                            System.currentTimeMillis() - startTimeMs,
                                            hintsUsed
                                        )
                                    }
                                },
                                onReplayPly = { snap ->
                                    isAnimatingSolution = false
                                    sandboxMode = false
                                    boardState = snap.stateAfter
                                    lastMove = snap.move
                                    replayPly = snap.plyIndex
                                },
                                onRetry = ::resetCurrentPuzzle,
                                onPrev = ::selectPrevInPool,
                                onNext = ::selectNextInPool
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TacticsThemeFilterRow(
                            themes = themes,
                            selectedTheme = selectedTheme,
                            onSelectTheme = { theme ->
                                selectedTheme = theme
                                val next = if (theme == "All") puzzles.first() else puzzles.firstOrNull { it.theme == theme }
                                if (next != null) advanceToPuzzle(next)
                            }
                        )
                    }
                    item {
                        val portraitSize = minOf(
                            maxWidth - 32.dp,
                            maxHeight * 0.42f,
                            boardSizePreset.portraitMaxDp.dp
                        ).coerceAtLeast(200.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            InteractiveChessboard(
                                boardState = displayedBoard,
                                theme = boardTheme,
                                flipped = boardFlipped,
                                interactive = boardInteractive,
                                lastMove = displayedLastMove,
                                suggestedArrow = hintArrowPair,
                                highlightedSquares = highlightedSquares,
                                onMoveSelected = onBoardMove,
                                modifier = Modifier.size(portraitSize)
                            )
                            Spacer(Modifier.height(6.dp))
                            PuzzleBoardStatusStrip(
                                sideToMove = displayedBoard.sideToMove,
                                sandboxMode = sandboxMode,
                                pendingReply = pendingReplyUci != null,
                                playerStepsDone = playerStepsDone,
                                playerStepsTotal = playerStepsTotal,
                                onToggleSandbox = {
                                    sandboxMode = !sandboxMode
                                    if (sandboxMode) {
                                        sandboxBoard = boardState
                                        sandboxLastMove = lastMove
                                    }
                                }
                            )
                        }
                    }
                    item {
                        val poolIndex = filteredPool.indexOfFirst { it.id == activePuzzle.id }.coerceAtLeast(0)
                        TacticsInteractiveDetailCard(
                            activePuzzle = activePuzzle,
                            poolPosition = poolIndex + 1,
                            poolTotal = filteredPool.size.coerceAtLeast(1),
                            hintsUsed = hintsUsed,
                            feedback = feedback,
                            solved = solved,
                            solutionRevealed = solutionRevealed,
                            failedOnce = failedOnce,
                            sandboxMode = sandboxMode,
                            rushGameOver = trainerMode == PuzzleTrainerMode.RUSH && rushGameOver,
                            solutionSnapshots = solutionSnapshots,
                            activeReplayPly = replayPly,
                            onHint = { if (hintsUsed < activePuzzle.hints.size) hintsUsed++ },
                            onRevealSolution = {
                                solutionRevealed = true
                                sandboxMode = false
                                isAnimatingSolution = true
                                feedback = "Solution revealed: ${activePuzzle.explanation}"
                                if (!solved) {
                                    onPuzzleCompleted(
                                        activePuzzle,
                                        false,
                                        System.currentTimeMillis() - startTimeMs,
                                        hintsUsed
                                    )
                                }
                            },
                            onReplayPly = { snap ->
                                isAnimatingSolution = false
                                sandboxMode = false
                                boardState = snap.stateAfter
                                lastMove = snap.move
                                replayPly = snap.plyIndex
                            },
                            onRetry = ::resetCurrentPuzzle,
                            onPrev = ::selectPrevInPool,
                            onNext = ::selectNextInPool
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun PuzzleBoardStatusStrip(
    sideToMove: PieceColor,
    sandboxMode: Boolean,
    pendingReply: Boolean,
    playerStepsDone: Int,
    playerStepsTotal: Int,
    onToggleSandbox: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when {
                    sandboxMode -> "Sandbox Mode • Test any line freely"
                    pendingReply -> "Opponent playing forced reply..."
                    else -> "${if (sideToMove == PieceColor.WHITE) "White" else "Black"} to find the tactic ($playerStepsDone/$playerStepsTotal)"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (sandboxMode) EvalBest else ChampagneGold
            )
            if (!sandboxMode && playerStepsTotal > 1) {
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (playerStepsDone.toFloat() / playerStepsTotal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(0.75f).height(4.dp).clip(RoundedCornerShape(4.dp)),
                    color = MetallicGold,
                    trackColor = CharcoalSlate
                )
            }
        }
        FilterChip(
            selected = sandboxMode,
            onClick = onToggleSandbox,
            leadingIcon = { Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text(if (sandboxMode) "Exit Sandbox" else "Sandbox") },
            modifier = Modifier.testTag("tactics_sandbox_button"),
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = DeepGoldContainer,
                selectedLabelColor = ChampagneGold
            )
        )
    }
}

@Composable
private fun TacticsThemeFilterRow(
    themes: List<String>,
    selectedTheme: String,
    onSelectTheme: (String) -> Unit
) {
    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        themes.forEach { theme ->
            FilterChip(
                selected = selectedTheme == theme,
                onClick = { onSelectTheme(theme) },
                label = { Text(theme) }
            )
        }
    }
}

@Composable
private fun TacticsInteractiveHeader(
    puzzleRating: Long,
    puzzleStreak: Long,
    trainerMode: PuzzleTrainerMode,
    rushLives: Int,
    rushScore: Int,
    rushCombo: Int,
    rushBestScore: Int,
    remainingSeconds: Int,
    rushGameOver: Boolean,
    onSelectMode: (PuzzleTrainerMode) -> Unit,
    onRestartRush: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = DeepGoldContainer, border = BorderStroke(1.dp, MetallicGold), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "Rating $puzzleRating",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Streak", tint = MetallicGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("$puzzleStreak", style = MaterialTheme.typography.labelMedium, color = IvoryText)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PuzzleTrainerMode.entries.forEach { mode ->
                    FilterChip(
                        selected = trainerMode == mode,
                        onClick = { onSelectMode(mode) },
                        leadingIcon = if (mode == PuzzleTrainerMode.RUSH) {
                            { Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(15.dp)) }
                        } else null,
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("tactics_mode_${mode.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepGoldContainer,
                            selectedLabelColor = ChampagneGold
                        )
                    )
                }
            }
        }

        AnimatedVisibility(visible = trainerMode == PuzzleTrainerMode.RUSH) {
            Surface(
                color = ElevatedGraphite,
                border = BorderStroke(1.dp, if (rushGameOver) EvalBlunder.copy(alpha = 0.6f) else MetallicGold.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("tactics_rush_hearts")
                    ) {
                        repeat(3) { idx ->
                            Icon(
                                imageVector = if (idx < rushLives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Rush life ${idx + 1}",
                                tint = if (idx < rushLives) EvalBlunder else WarmGrey.copy(alpha = 0.5f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (remainingSeconds <= 20) EvalBlunder else IvoryText
                    )
                    Text(
                        text = "Score $rushScore${if (rushCombo > 1) " (x${rushCombo.coerceAtMost(4)})" else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (rushGameOver) {
                        GoldOutlinedButton(
                            text = "New Rush (Best $rushBestScore)",
                            onClick = onRestartRush
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TacticsInteractiveDetailCard(
    activePuzzle: TacticalPuzzleEntry,
    poolPosition: Int,
    poolTotal: Int,
    hintsUsed: Int,
    feedback: String?,
    solved: Boolean,
    solutionRevealed: Boolean,
    failedOnce: Boolean,
    sandboxMode: Boolean,
    rushGameOver: Boolean,
    solutionSnapshots: List<SolutionStepSnapshot>,
    activeReplayPly: Int,
    onHint: () -> Unit,
    onRevealSolution: () -> Unit,
    onReplayPly: (SolutionStepSnapshot) -> Unit,
    onRetry: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val isSpecialPuzzle = activePuzzle.id.startsWith("tac_special_")
    AcademyCard(accentBorder = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${activePuzzle.theme.uppercase()} • ${activePuzzle.ratingEstimate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetallicGold
                )
                if (isSpecialPuzzle) {
                    Surface(
                        color = DeepGoldContainer,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(12.dp))
                            Text("SPECIAL", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(activePuzzle.difficulty.coerceIn(1, 5)) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(13.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text("$poolPosition/$poolTotal", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(activePuzzle.title, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(activePuzzle.prompt, style = MaterialTheme.typography.bodyMedium, color = WarmGrey)

        if (hintsUsed > 0) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = ElevatedGraphite,
                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (hintsUsed == 1) "VISUAL RADAR ACTIVE (SQUARE HIGHLIGHT)" else "TACTICAL ARROW ACTIVE ON BOARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = MetallicGold
                    )
                    activePuzzle.hints.take(hintsUsed).forEachIndexed { idx, h ->
                        Text("Hint ${idx + 1}: $h", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = solved && !solutionRevealed,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.72f))
        ) {
            Surface(
                color = EvalBest.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EvalBest.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (!failedOnce && hintsUsed == 0) "Clean Tactical Solve! +Streak" else "Tactic Completed",
                        style = MaterialTheme.typography.labelLarge,
                        color = EvalBest,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap moves below to replay",
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryText
                    )
                }
            }
        }

        if (!feedback.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    solved -> EvalBest
                    solutionRevealed -> ChampagneGold
                    failedOnce -> EvalBlunder
                    else -> EvalInaccuracy
                }
            )
        }

        if ((solved || solutionRevealed) && solutionSnapshots.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text("INTERACTIVE SOLUTION REPLAY", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                solutionSnapshots.forEach { snap ->
                    FilterChip(
                        selected = activeReplayPly == snap.plyIndex,
                        onClick = { onReplayPly(snap) },
                        label = { Text(snap.label, fontFamily = JetBrainsMonoFontFamily) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepGoldContainer,
                            selectedLabelColor = ChampagneGold
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            GoldOutlinedButton(
                text = if (hintsUsed == 0) "Radar Hint" else "Arrow Hint ($hintsUsed/${activePuzzle.hints.size})",
                onClick = onHint,
                enabled = !solved && !solutionRevealed && !sandboxMode && !rushGameOver && hintsUsed < activePuzzle.hints.size,
                modifier = Modifier.weight(1f),
                testTag = "tactics_hint_button"
            )
            if (!solved && !solutionRevealed) {
                GoldOutlinedButton(
                    text = "Solution",
                    onClick = onRevealSolution,
                    enabled = !rushGameOver,
                    modifier = Modifier.weight(1f),
                    testTag = "tactics_solution_button"
                )
            } else {
                GoldOutlinedButton(
                    text = "Retry",
                    onClick = onRetry,
                    modifier = Modifier.weight(1f),
                    testTag = "tactics_retry_button"
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onRetry,
                modifier = Modifier.size(48.dp).testTag("tactics_reset_icon")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Reset puzzle", tint = WarmGrey)
            }
            GoldOutlinedButton(
                text = "Prev",
                onClick = onPrev,
                modifier = Modifier.weight(0.7f),
                testTag = "tactics_prev_button"
            )
            GoldPrimaryButton(
                text = "Next Puzzle",
                onClick = onNext,
                modifier = Modifier.weight(1.3f),
                testTag = "tactics_next_button"
            )
        }
    }
}
