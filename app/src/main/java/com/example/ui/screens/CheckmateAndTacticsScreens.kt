package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.ChessMoveGenerator
import com.example.chess.GameTermination
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.curriculum.CheckmatePatternEntry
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
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.EvalInaccuracy
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGrey
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckmateAcademyScreen(
    initialPatternId: String? = null,
    boardTheme: ChessBoardTheme,
    onPatternCompleted: (CheckmatePatternEntry, Boolean) -> Unit,
    onBack: () -> Unit,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM
) {
    val patterns = TacticsAndCheckmatesData.checkmatePatterns
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Classic Pattern", "Defend", "Mate in 3")
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") patterns else patterns.filter { it.category == selectedCategory }
    }
    var activePattern by remember(initialPatternId) {
        mutableStateOf(patterns.firstOrNull { it.id == initialPatternId } ?: patterns.first())
    }
    var demoMode by remember(activePattern.id) { mutableStateOf(false) }
    var boardState by remember(activePattern.id, demoMode) {
        mutableStateOf(
            ChessBoardState.fromFen(if (demoMode) activePattern.demoFen else activePattern.puzzleFen)
        )
    }
    var stepIdx by remember(activePattern.id, demoMode) { mutableIntStateOf(0) }
    var feedback by remember(activePattern.id) { mutableStateOf<String?>(null) }
    var solved by remember(activePattern.id) { mutableStateOf(false) }

    val onBoardMove: (ChessMove) -> Unit = { move ->
        val expectedUci = activePattern.solutionMovesUci.getOrNull(stepIdx)
        val afterMove = boardState.applyMove(move)
        val deliversFinalMate = stepIdx >= activePattern.solutionMovesUci.lastIndex &&
            ChessMoveGenerator.gameTermination(afterMove) is GameTermination.Checkmate
        if (move.toUci() == expectedUci || deliversFinalMate) {
            var nextState = afterMove
            var nextIdx = stepIdx + 1
            if (nextIdx < activePattern.solutionMovesUci.size) {
                val replyUci = activePattern.solutionMovesUci[nextIdx]
                val replyMove = ChessMoveGenerator.findMove(nextState, replyUci)
                if (replyMove != null) {
                    nextState = nextState.applyMove(replyMove)
                    nextIdx++
                }
            }
            boardState = nextState
            stepIdx = nextIdx
            if (nextIdx >= activePattern.solutionMovesUci.size) {
                solved = true
                feedback = "Solved! ${activePattern.solutionExplanation}"
                onPatternCompleted(activePattern, true)
            } else {
                feedback = "Good move! Opponent forced to reply—finish the mate!"
            }
        } else {
            val san = PgnCodec.toSan(boardState, move)
            feedback = "Not $san — check escape squares and forcing checks around the enemy king."
            onPatternCompleted(activePattern, false)
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = { Text("Checkmate Academy", color = IvoryText) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("checkmate_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("checkmate_screen")
        ) {
            val isTabletSplit = maxWidth >= 760.dp
            if (isTabletSplit) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.weight(0.85f).fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        val boardSize = minOf(
                            maxWidth * 0.92f,
                            (maxHeight - 72.dp),
                            boardSizePreset.tabletMaxDp.dp
                        ).coerceAtLeast(210.dp)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            InteractiveChessboard(
                                boardState = boardState,
                                theme = boardTheme,
                                interactive = !demoMode && !solved,
                                onMoveSelected = onBoardMove,
                                modifier = Modifier.size(boardSize)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (demoMode) "Concept Demo Mode" else "${if (boardState.sideToMove == PieceColor.WHITE) "White" else "Black"} to mate",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1.15f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            CheckmateFilterSelectors(
                                categories = categories,
                                selectedCategory = selectedCategory,
                                onSelectCategory = { selectedCategory = it },
                                filtered = filtered,
                                activePattern = activePattern,
                                onSelectPattern = { pat ->
                                    activePattern = pat
                                    demoMode = false
                                    stepIdx = 0
                                    feedback = null
                                    solved = false
                                }
                            )
                        }
                        item {
                            CheckmatePatternDetailCard(
                                activePattern = activePattern,
                                demoMode = demoMode,
                                solved = solved,
                                feedback = feedback,
                                onToggleDemo = { demoMode = !demoMode; stepIdx = 0; feedback = null },
                                onPlayDemo = {
                                    var st = ChessBoardState.fromFen(activePattern.demoFen)
                                    activePattern.demoMovesUci.forEach { uci ->
                                        ChessMoveGenerator.findMove(st, uci)?.let { st = st.applyMove(it) }
                                    }
                                    boardState = st
                                },
                                onReset = {
                                    boardState = ChessBoardState.fromFen(activePattern.puzzleFen)
                                    stepIdx = 0
                                    solved = false
                                    feedback = null
                                }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        CheckmateFilterSelectors(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it },
                            filtered = filtered,
                            activePattern = activePattern,
                            onSelectPattern = { pat ->
                                activePattern = pat
                                demoMode = false
                                stepIdx = 0
                                feedback = null
                                solved = false
                            }
                        )
                    }
                    item {
                        val portraitSize = minOf(
                            maxWidth - 32.dp,
                            maxHeight * 0.43f,
                            boardSizePreset.portraitMaxDp.dp
                        ).coerceAtLeast(200.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            InteractiveChessboard(
                                boardState = boardState,
                                theme = boardTheme,
                                interactive = !demoMode && !solved,
                                onMoveSelected = onBoardMove,
                                modifier = Modifier.size(portraitSize)
                            )
                        }
                    }
                    item {
                        CheckmatePatternDetailCard(
                            activePattern = activePattern,
                            demoMode = demoMode,
                            solved = solved,
                            feedback = feedback,
                            onToggleDemo = { demoMode = !demoMode; stepIdx = 0; feedback = null },
                            onPlayDemo = {
                                var st = ChessBoardState.fromFen(activePattern.demoFen)
                                activePattern.demoMovesUci.forEach { uci ->
                                    ChessMoveGenerator.findMove(st, uci)?.let { st = st.applyMove(it) }
                                }
                                boardState = st
                            },
                            onReset = {
                                boardState = ChessBoardState.fromFen(activePattern.puzzleFen)
                                stepIdx = 0
                                solved = false
                                feedback = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckmateFilterSelectors(
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    filtered: List<CheckmatePatternEntry>,
    activePattern: CheckmatePatternEntry,
    onSelectPattern: (CheckmatePatternEntry) -> Unit
) {
    Column {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                FilterChip(selected = selectedCategory == cat, onClick = { onSelectCategory(cat) }, label = { Text(cat) })
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filtered.forEach { pat ->
                FilterChip(
                    selected = activePattern.id == pat.id,
                    onClick = { onSelectPattern(pat) },
                    label = { Text(pat.name) }
                )
            }
        }
    }
}

@Composable
private fun CheckmatePatternDetailCard(
    activePattern: CheckmatePatternEntry,
    demoMode: Boolean,
    solved: Boolean,
    feedback: String?,
    onToggleDemo: () -> Unit,
    onPlayDemo: () -> Unit,
    onReset: () -> Unit
) {
    AcademyCard(accentBorder = true) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(activePattern.name, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            FilterChip(
                selected = demoMode,
                onClick = onToggleDemo,
                label = { Text(if (demoMode) "Puzzle Mode" else "Demo Concept") }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(if (demoMode) activePattern.ideaExplanation else activePattern.puzzlePrompt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        if (demoMode) {
            Spacer(Modifier.height(8.dp))
            GoldOutlinedButton(
                text = "Play Demo Pattern",
                onClick = onPlayDemo
            )
        }
        if (!feedback.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(feedback, style = MaterialTheme.typography.bodySmall, color = if (solved) EvalBest else EvalInaccuracy)
        }
        Spacer(Modifier.height(8.dp))
        Text("PIECE ROLES", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        activePattern.pieceRoles.forEach { role ->
            Text("• $role", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
        }
        Spacer(Modifier.height(8.dp))
        GoldOutlinedButton(
            text = "Reset Drill",
            onClick = onReset
        )
    }
}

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
    var timedMode by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(180) }

    var activePuzzle by remember(initialPuzzleId) {
        mutableStateOf(
            puzzles.firstOrNull { it.id == initialPuzzleId }
                ?: puzzles.firstOrNull { it.theme in weakThemes }
                ?: puzzles.first()
        )
    }
    var boardState by remember(activePuzzle.id) { mutableStateOf(ChessBoardState.fromFen(activePuzzle.fen)) }
    var stepIdx by remember(activePuzzle.id) { mutableIntStateOf(0) }
    var hintsUsed by remember(activePuzzle.id) { mutableIntStateOf(0) }
    var feedback by remember(activePuzzle.id) { mutableStateOf<String?>(null) }
    var solved by remember(activePuzzle.id) { mutableStateOf(false) }
    var failedOnce by remember(activePuzzle.id) { mutableStateOf(false) }
    var startTimeMs by remember(activePuzzle.id) { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(timedMode) {
        if (timedMode) {
            remainingSeconds = 180
            while (remainingSeconds > 0 && timedMode) {
                delay(1000L)
                remainingSeconds--
            }
        }
    }

    val onPuzzleMove: (ChessMove) -> Unit = { move ->
        val expectedUci = activePuzzle.solutionMovesUci.getOrNull(stepIdx)
        if (move.toUci() == expectedUci) {
            var nextState = boardState.applyMove(move)
            var nextIdx = stepIdx + 1
            if (nextIdx < activePuzzle.solutionMovesUci.size) {
                ChessMoveGenerator.findMove(nextState, activePuzzle.solutionMovesUci[nextIdx])?.let {
                    nextState = nextState.applyMove(it)
                    nextIdx++
                }
            }
            boardState = nextState
            stepIdx = nextIdx
            if (nextIdx >= activePuzzle.solutionMovesUci.size) {
                solved = true
                feedback = "Solved! ${activePuzzle.explanation}"
                onPuzzleCompleted(
                    activePuzzle,
                    !failedOnce,
                    System.currentTimeMillis() - startTimeMs,
                    hintsUsed
                )
            } else {
                feedback = "Right forcing move! Keep calculating the finish."
            }
        } else {
            failedOnce = true
            val san = PgnCodec.toSan(boardState, move)
            feedback = "$san is not the strongest forcing continuation. Scan checks, captures, and undefended pieces."
            onPuzzleCompleted(
                activePuzzle,
                false,
                System.currentTimeMillis() - startTimeMs,
                hintsUsed
            )
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = { Text("Tactical Puzzle Trainer", color = IvoryText) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tactics_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("tactics_screen")
        ) {
            val isTabletSplit = maxWidth >= 760.dp
            if (isTabletSplit) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.weight(0.85f).fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        val boardSize = minOf(
                            maxWidth * 0.92f,
                            (maxHeight - 72.dp),
                            boardSizePreset.tabletMaxDp.dp
                        ).coerceAtLeast(210.dp)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            InteractiveChessboard(
                                boardState = boardState,
                                theme = boardTheme,
                                interactive = !solved && (!timedMode || remainingSeconds > 0),
                                onMoveSelected = onPuzzleMove,
                                modifier = Modifier.size(boardSize)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${if (boardState.sideToMove == PieceColor.WHITE) "White" else "Black"} to find the best move",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1.15f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            TacticsHeaderAndThemes(
                                puzzleRating = puzzleRating,
                                puzzleStreak = puzzleStreak,
                                timedMode = timedMode,
                                remainingSeconds = remainingSeconds,
                                onToggleTimed = { timedMode = !timedMode },
                                themes = themes,
                                selectedTheme = selectedTheme,
                                onSelectTheme = { theme ->
                                    selectedTheme = theme
                                    val next = if (theme == "All") puzzles.first() else puzzles.firstOrNull { it.theme == theme }
                                    if (next != null) activePuzzle = next
                                }
                            )
                        }
                        item {
                            TacticsPuzzleDetailCard(
                                activePuzzle = activePuzzle,
                                hintsUsed = hintsUsed,
                                feedback = feedback,
                                solved = solved,
                                onHint = { if (hintsUsed < activePuzzle.hints.size) hintsUsed++ },
                                onNext = {
                                    val pool = if (selectedTheme == "All") puzzles else puzzles.filter { it.theme == selectedTheme }
                                    val curIdx = pool.indexOfFirst { it.id == activePuzzle.id }
                                    activePuzzle = pool[(curIdx + 1) % pool.size]
                                }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TacticsHeaderAndThemes(
                            puzzleRating = puzzleRating,
                            puzzleStreak = puzzleStreak,
                            timedMode = timedMode,
                            remainingSeconds = remainingSeconds,
                            onToggleTimed = { timedMode = !timedMode },
                            themes = themes,
                            selectedTheme = selectedTheme,
                            onSelectTheme = { theme ->
                                selectedTheme = theme
                                val next = if (theme == "All") puzzles.first() else puzzles.firstOrNull { it.theme == theme }
                                if (next != null) activePuzzle = next
                            }
                        )
                    }
                    item {
                        val portraitSize = minOf(
                            maxWidth - 32.dp,
                            maxHeight * 0.43f,
                            boardSizePreset.portraitMaxDp.dp
                        ).coerceAtLeast(200.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            InteractiveChessboard(
                                boardState = boardState,
                                theme = boardTheme,
                                interactive = !solved && (!timedMode || remainingSeconds > 0),
                                onMoveSelected = onPuzzleMove,
                                modifier = Modifier.size(portraitSize)
                            )
                        }
                    }
                    item {
                        TacticsPuzzleDetailCard(
                            activePuzzle = activePuzzle,
                            hintsUsed = hintsUsed,
                            feedback = feedback,
                            solved = solved,
                            onHint = { if (hintsUsed < activePuzzle.hints.size) hintsUsed++ },
                            onNext = {
                                val pool = if (selectedTheme == "All") puzzles else puzzles.filter { it.theme == selectedTheme }
                                val curIdx = pool.indexOfFirst { it.id == activePuzzle.id }
                                activePuzzle = pool[(curIdx + 1) % pool.size]
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticsHeaderAndThemes(
    puzzleRating: Long,
    puzzleStreak: Long,
    timedMode: Boolean,
    remainingSeconds: Int,
    onToggleTimed: () -> Unit,
    themes: List<String>,
    selectedTheme: String,
    onSelectTheme: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = DeepGoldContainer, border = BorderStroke(1.dp, MetallicGold), shape = RoundedCornerShape(8.dp)) {
                    Text("Rating: $puzzleRating", style = MaterialTheme.typography.labelMedium, color = ChampagneGold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Streak", tint = MetallicGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("$puzzleStreak", style = MaterialTheme.typography.labelMedium, color = IvoryText)
                }
            }
            FilterChip(
                selected = timedMode,
                onClick = onToggleTimed,
                leadingIcon = { Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(if (timedMode) "${remainingSeconds}s" else "Timed") }
            )
        }
        Spacer(Modifier.height(6.dp))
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
}

@Composable
private fun TacticsPuzzleDetailCard(
    activePuzzle: TacticalPuzzleEntry,
    hintsUsed: Int,
    feedback: String?,
    solved: Boolean,
    onHint: () -> Unit,
    onNext: () -> Unit
) {
    AcademyCard(accentBorder = true) {
        Text("${activePuzzle.theme.uppercase()} • EST. ${activePuzzle.ratingEstimate}", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Spacer(Modifier.height(4.dp))
        Text(activePuzzle.title, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(activePuzzle.prompt, style = MaterialTheme.typography.bodyMedium, color = WarmGrey)
        if (hintsUsed > 0) {
            Spacer(Modifier.height(8.dp))
            activePuzzle.hints.take(hintsUsed).forEachIndexed { idx, h ->
                Text("Hint ${idx + 1}: $h", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
            }
        }
        if (!feedback.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(feedback, style = MaterialTheme.typography.bodySmall, color = if (solved) EvalBest else EvalBlunder)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoldOutlinedButton(
                text = "Hint ($hintsUsed/${activePuzzle.hints.size})",
                onClick = onHint,
                enabled = !solved && hintsUsed < activePuzzle.hints.size,
                modifier = Modifier.weight(1f),
                testTag = "tactics_hint_button"
            )
            GoldPrimaryButton(
                text = "Next Puzzle",
                onClick = onNext,
                modifier = Modifier.weight(1f),
                testTag = "tactics_next_button"
            )
        }
    }
}
